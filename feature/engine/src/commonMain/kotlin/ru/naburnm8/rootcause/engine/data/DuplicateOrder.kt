package ru.naburnm8.rootcause.engine.data

import ru.naburnm8.rootcause.engine.case.CaseClue
import ru.naburnm8.rootcause.engine.case.CaseDefinition
import ru.naburnm8.rootcause.engine.case.CaseDiagnosticAction
import ru.naburnm8.rootcause.engine.case.CaseFix
import ru.naburnm8.rootcause.engine.case.hypothesis.Hypothesis
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisEvidenceRequirement
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisVerificationOption
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisVerificationOutcome
import ru.naburnm8.rootcause.engine.runner.RunnerNode
import ru.naburnm8.rootcause.engine.runner.RunnerScreen
import ru.naburnm8.rootcause.engine.runner.RunnerTransition

internal fun duplicateOrderCase() = CaseDefinition(
    id = "OMNI-102", title = "Duplicate Order", softDeadline = 30, hardDeadline = 45,
    initialScreenId = "checkout",
    screens = listOf(
        RunnerScreen("checkout", listOf(RunnerNode.Title("Omni · Checkout"), RunnerNode.Body("Корзина · 2 товара"),
            RunnerNode.Info("Итого", "1 280 ₽"), RunnerNode.Action("Оформить заказ", "submit"))),
        RunnerScreen("timeout", listOf(RunnerNode.Title("Ошибка соединения"),
            RunnerNode.Body("Не удалось получить ответ сервера."), RunnerNode.Action("История заказов", "open_orders"))),
        RunnerScreen("orders", listOf(RunnerNode.Title("История заказов"),
            RunnerNode.Info("Заказ #2041", "1 280 ₽ · Оформлен"),
            RunnerNode.Info("Заказ #2042", "1 280 ₽ · Оформлен"),
            RunnerNode.Action("Вернуться к оформлению", "back")))
    ),
    transitions = listOf(
        RunnerTransition("checkout", "submit", "timeout", 2, message = "App Runner: тайм-аут"),
        RunnerTransition("timeout", "open_orders", "orders", 1, setOf("E1"), "App Runner: два заказа"),
        RunnerTransition("orders", "back", "checkout", message = "App Runner: экран оформления")
    ),
    diagnostics = listOf(
        CaseDiagnosticAction("logcat_read", "logcat", "Прочитать Logcat", 4,
            "Logcat: SocketTimeoutException; RetryPolicy attempt 2", setOf("E2")),
        CaseDiagnosticAction("network_read", "network", "Исследовать запросы", 5,
            "Network: POST /orders отправлен повторно", setOf("E3")),
        CaseDiagnosticAction("network_ids", "network", "Изучить ответы сервера", 4,
            "Network: получены два разных orderId", setOf("E4"))
    ),
    clues = listOf(
        CaseClue("E1", "После оформления возникли два заказа", "App Runner"),
        CaseClue("E2", "Тайм-аут и автоматический retry", "Logcat"),
        CaseClue("E3", "Повторный POST /orders", "Network Inspector"),
        CaseClue("E4", "Сервер создал два разных orderId", "Network Inspector")
    ),
    hypotheses = listOf(
        Hypothesis("H2", "Повторная отправка запроса", "Клиент повторяет запрос после тайм-аута.",
            listOf(HypothesisEvidenceRequirement(setOf("E2", "E3"))),
            listOf(
                HypothesisVerificationOption(
                    "verify_retry", "network", 5, HypothesisVerificationOutcome.CONFIRMED,
                    "Повторная отправка запроса подтверждена"
                )
            )),
        Hypothesis("H3", "Нет защиты от повторной операции", "Повторная команда создаёт второй заказ.",
            listOf(HypothesisEvidenceRequirement(setOf("E3", "E4")), HypothesisEvidenceRequirement(setOf("E1", "E4"), minAnalysisRank = 1)),
            listOf(
                HypothesisVerificationOption("verify_idempotency", "network", 6, HypothesisVerificationOutcome.CONFIRMED,
                "Повторное выполнение создаёт новый заказ: гипотеза подтверждена")))
    ),
    fixes = listOf(
        CaseFix("disable_retry", "Отключить автоматический повтор", 3,
            hypothesisId = "H2", testResult = "Повтор после тайм-аута больше не отправляется автоматически, но ручная попытка всё ещё создаёт дубликат."),
        CaseFix("idempotency_key", "Переиспользовать ключ операции при повторе", 7,
            hypothesisId = "H3", testResult = "Автоматический и ручной повторы возвращают исходный номер заказа.",
            passesTest = true)
    )
)
