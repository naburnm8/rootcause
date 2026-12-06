package ru.naburnm8.rootcause.engine

import ru.naburnm8.rootcause.engine.case.CaseDefinition
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisVerificationOutcome
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisVerificationRecord
import ru.naburnm8.rootcause.engine.case.log.CaseLogEntry
import ru.naburnm8.rootcause.engine.case.log.CaseLogKind
import ru.naburnm8.rootcause.engine.player.PlayerProgress
import ru.naburnm8.rootcause.engine.runner.RunnerScreen

class CaseEngine(val definition: CaseDefinition) {
    init {
        require(definition.schemaVersion == EngineConstants.EXPECTED_SCHEMA_VER) { "Unsupported case schema ${definition.schemaVersion}" }
        require(definition.softDeadline in 0..definition.hardDeadline)
        require(definition.screens.any { it.id == definition.initialScreenId })
    }

    fun initialState(): CaseState = CaseState(screenId = definition.initialScreenId)

    fun screen(state: CaseState): RunnerScreen =
        definition.screens.first { it.id == state.screenId }

    fun reduce(state: CaseState, progress: PlayerProgress, action: GameAction): CaseState {
        if (state.status == CaseStatus.EXPIRED && action == GameAction.SubmitFix && state.fixTestPassed == true)
            return submitFix(state)
        if (state.status != CaseStatus.ACTIVE) return state.copy(lastResult = "Тикет уже завершён")
        return when (action) {
            is GameAction.RunnerEvent -> runnerEvent(state, action.eventId)
            is GameAction.Diagnose -> diagnose(state, progress, action.actionId)
            is GameAction.CombineClues -> combine(state, progress, action.clueIds)
            is GameAction.VerifyHypothesis -> verify(state, progress, action.hypothesisId, action.optionId)
            is GameAction.ImplementFix -> implementFix(state, progress, action.fixId)
            GameAction.TestFix -> testFix(state)
            GameAction.SubmitFix -> submitFix(state)
        }
    }

    private fun runnerEvent(state: CaseState, eventId: String): CaseState {
        val t = definition.transitions.firstOrNull { it.screenId == state.screenId && it.eventId == eventId }
            ?: return state.copy(lastResult = "Действие недоступно")
        if (!canSpend(state, t.minutes)) return noTime(state)
        return advance(state, t.minutes, t.message, CaseLogKind.RUNNER, t.reveals)
            .copy(screenId = t.nextScreenId)
    }

    private fun diagnose(
        state: CaseState,
        progress: PlayerProgress,
        id: String
    ): CaseState {
        val d = definition.diagnostics.firstOrNull { it.id == id }
            ?: return state.copy(lastResult = "Неизвестное действие")
        if (d.toolId !in progress.unlockedToolIds) return state.copy(lastResult = "Инструмент не открыт")
        if (!d.repeatable && id in state.performedDiagnosticIds) return state.copy(lastResult = d.result)
        val cost = d.costMinutes
        if (!canSpend(state, cost)) return noTime(state)
        return advance(state, cost, d.result, CaseLogKind.DIAGNOSTIC, d.reveals)
            .copy(performedDiagnosticIds = state.performedDiagnosticIds + id)
    }

    private fun combine(
        state: CaseState,
        progress: PlayerProgress,
        selected: Set<String>
    ): CaseState {
        if (selected.size < 2 || !state.revealedClueIds.containsAll(selected))
            return state.copy(lastResult = "Нужно выбрать минимум две найденные улики")
        val matched = definition.hypotheses.filter { h ->
            h.evidenceRequirements.any { it.clueIds == selected && progress.analysisRank >= it.minAnalysisRank }
        }
        val newlyFound = matched.filterNot { it.id in state.discoveredHypothesisIds }
        if (newlyFound.isEmpty()) return state.copy(lastResult = if (matched.isEmpty())
            "Эта комбинация не даёт новой гипотезы" else "Гипотеза уже открыта")
        val cost = 1 // Future: resolve from balance configuration and Analysis skills.
        if (!canSpend(state, cost)) return noTime(state)
        return advance(state, cost, "Открыта гипотеза: ${newlyFound.joinToString { it.title }}", CaseLogKind.HYPOTHESIS)
            .copy(discoveredHypothesisIds = state.discoveredHypothesisIds + newlyFound.map { it.id })
    }

    private fun verify(state: CaseState, progress: PlayerProgress, hypothesisId: String, optionId: String): CaseState {
        val hypothesis = definition.hypotheses.firstOrNull { it.id == hypothesisId }
            ?: return state.copy(lastResult = "Неизвестная гипотеза")
        if (hypothesisId !in state.discoveredHypothesisIds) return state.copy(lastResult = "Гипотеза ещё не открыта")
        if (hypothesisId in state.verificationRecords) return state.copy(lastResult = "Гипотеза уже проверена")
        val option = hypothesis.verificationOptions.firstOrNull { it.id == optionId }
            ?: return state.copy(lastResult = "Способ проверки не найден")
        if (option.toolId !in progress.unlockedToolIds) return state.copy(lastResult = "Инструмент не открыт")
        val cost = option.minutes
        if (!canSpend(state, cost)) return noTime(state)
        return advance(state, cost, option.result, CaseLogKind.VERIFICATION, option.reveals).copy(
            verificationRecords = state.verificationRecords + (hypothesisId to HypothesisVerificationRecord(
                option.id,
                option.outcome,
                option.result
            ))
        )
    }

    private fun implementFix(
        state: CaseState,
        progress: PlayerProgress,
        fixId: String
    ): CaseState {
        val fix = definition.fixes.firstOrNull { it.id == fixId }
            ?: return state.copy(lastResult = "Исправление не найдено")
        if (fix.id == state.activeFixId) return state.copy(lastResult = "Исправление уже применено")
        if (fix.requiredSkillsIds.any { (progress.skills[it] ?: 0) == 0 })
            return state.copy(lastResult = "Для исправления нужен дополнительный навык")
        if (fix.hypothesisId != null &&
            state.verificationRecords[fix.hypothesisId]?.outcome != HypothesisVerificationOutcome.CONFIRMED)
            return state.copy(lastResult = "Сначала подтверди гипотезу")
        if (!canSpend(state, fix.implementationMinutes)) return noTime(state)
        return advance(state, fix.implementationMinutes, "Применено: ${fix.title}", CaseLogKind.FIX)
            .copy(activeFixId = fix.id, fixTestPassed = null)
    }

    private fun testFix(state: CaseState): CaseState {
        val fix = definition.fixes.firstOrNull { it.id == state.activeFixId }
            ?: return state.copy(lastResult = "Сначала примени исправление")
        if (state.fixTestPassed != null) return state.copy(lastResult = fix.testResult)
        if (!canSpend(state, fix.testMinutes)) return noTime(state)
        return advance(state, fix.testMinutes, fix.testResult, CaseLogKind.FIX)
            .copy(fixTestPassed = fix.passesTest)
    }

    private fun submitFix(state: CaseState): CaseState {
        if (state.fixTestPassed != true) return state.copy(lastResult = "Исправление должно пройти проверку")
        val rating = if (state.elapsedMinutes <= definition.softDeadline) "A" else "B"
        val message = "Тикет закрыт · оценка $rating"
        return state.copy(
            status = CaseStatus.SUBMITTED,
            rating = rating,
            lastResult = message,
            log = state.log + CaseLogEntry(state.elapsedMinutes, CaseLogKind.SYSTEM, message)
        )
    }

    private fun canSpend(state: CaseState, cost: Int) =
        cost >= 0 && state.elapsedMinutes + cost <= definition.hardDeadline

    private fun noTime(state: CaseState) = state.copy(lastResult = "Недостаточно игровых минут")

    private fun advance(
        state: CaseState,
        minutes: Int,
        message: String,
        kind: CaseLogKind,
        clues: Set<String> = emptySet()
    ): CaseState {
        val elapsed = state.elapsedMinutes + minutes
        return state.copy(
            elapsedMinutes = elapsed,
            status = if (elapsed >= definition.hardDeadline) CaseStatus.EXPIRED else CaseStatus.ACTIVE,
            revealedClueIds = state.revealedClueIds + clues,
            log = state.log + CaseLogEntry(elapsed, kind, message),
            lastResult = message
        )
    }
}