package ru.naburnm8.rootcause.engine.data

import ru.naburnm8.rootcause.engine.campaign.Ticket
import ru.naburnm8.rootcause.engine.campaign.TicketPriority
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

private data class TicketDto(
    val scenario: CaseDefinition,
    val priority: TicketPriority,
    val description: String,
    val steps: List<String>,
    val expected: String,
    val actual: String
) {
    fun toDomain() = Ticket(scenario, priority, description, steps, expected, actual)
}

internal fun startingTickets(): List<Ticket> = listOf(
    scenario(
        id = "OMNI-101",
        title = "The Crash",
        priority = TicketPriority.MEDIUM,
        description = "Приложение вылетает при открытии карточки товара.",
        screenTitle = "Каталог · Уценка",
        action = "Открыть карточку лампы",
        expected = "Карточка открывается даже у товара без фотографии.",
        actual = "При открытии уценённой лампы приложение закрывается.",
        tool = "logcat",
        diagnostic = "Посмотреть стек ошибки",
        diagnosticResult = "ProductImage: поле imageUrl пустое. Сбой происходит при построении карточки.",
        hypothesis = "Карточка предполагает, что фото есть у каждого товара",
        verification = "Карточка с фото открылась. Тот же товар без фото вызвал сбой.",
        fix = "Показывать заглушку при отсутствии фото",
        passingTest = "Обе карточки открылись. У лампы без фото видна заглушка.",
        alternative = "Подставить пустую строку вместо ссылки",
        failingTest = "Загрузчик считает пустую строку некорректной ссылкой. Карточка всё ещё падает."
    ),
    TicketDto(
        scenario = duplicateOrderCase(),
        priority = TicketPriority.HIGH,
        description = "После тайм-аута оформления пользователи иногда получают два заказа.",
        steps = listOf("Открыть оформление заказа.", "Нажать «Оформить заказ».", "Проверить историю заказов."),
        expected = "Один заказ после одного оформления.",
        actual = "В истории появились два заказа на одну сумму."
    ),
    scenario(
        id = "OMNI-103",
        title = "Stale Order Status",
        priority = TicketPriority.MEDIUM,
        description = "В истории заказов показывается устаревший статус доставки.",
        screenTitle = "История заказов · Заказ #2041",
        action = "Обновить статус",
        expected = "После обновления статус меняется на «Доставлен».",
        actual = "После обновления по-прежнему показано «В пути».",
        tool = "network",
        diagnostic = "Сравнить сохранённый ответ и снимок сервера",
        diagnosticResult = "Локальный кэш содержит «В пути». В снимке ответа уже стоит «Доставлен».",
        hypothesis = "Ручное обновление читает кэш вместо свежего состояния",
        verification = "При обходе кэша тот же заказ сразу получает статус «Доставлен».",
        fix = "Перепроверять кэш при ручном обновлении",
        passingTest = "Обновление показало «Доставлен». При повторном открытии новый статус сохранён.",
        alternative = "Сократить время жизни кэша",
        failingTest = "Ручное обновление внутри нового срока всё ещё показывает старый статус."
    ),
    scenario(
        id = "OMNI-104",
        title = "Slow Product List",
        priority = TicketPriority.HIGH,
        description = "При прокрутке каталога появляются рывки.",
        screenTitle = "Каталог · Новинки",
        action = "Быстро прокрутить список",
        expected = "Список прокручивается плавно.",
        actual = "При появлении новых карточек кадры пропускаются.",
        tool = "profiler",
        diagnostic = "Изучить трассировку кадра",
        diagnosticResult = "Декодирование фото занимает 43 мс на потоке интерфейса.",
        hypothesis = "Каталог декодирует полноразмерные фото на потоке интерфейса",
        verification = "При подмене фото заглушками кадры снова укладываются в 16 мс.",
        fix = "Готовить миниатюры в фоне",
        passingTest = "При быстрой прокрутке список остаётся плавным, а миниатюры появляются по мере готовности.",
        alternative = "Уменьшить размер превью только в разметке",
        failingTest = "Разметка стала компактнее, но исходные фото по-прежнему декодируются на потоке интерфейса."
    ),
    scenario(
        id = "OMNI-105",
        title = "Concurrent Cart Updates",
        priority = TicketPriority.CRITICAL,
        description = "При быстрых нажатиях количество товара меняется неверно.",
        screenTitle = "Корзина · Кофе",
        action = "Дважды быстро нажать «+»",
        expected = "Количество меняется с 1 на 3.",
        actual = "Количество меняется с 1 на 2.",
        tool = "logcat",
        diagnostic = "Проверить порядок обновлений",
        diagnosticResult = "Обе операции прочитали количество 1 и записали количество 2.",
        hypothesis = "Два обновления используют один и тот же снимок корзины",
        verification = "При последовательном исполнении второе обновление читает 2, итоговое количество равно 3.",
        fix = "Обновлять количество атомарно",
        passingTest = "Два быстрых нажатия дают 3; добавление и удаление подряд сохраняют исходное количество.",
        alternative = "Заблокировать кнопку до конца обновления",
        failingTest = "Второе нажатие теряется, количество остаётся равным 2."
    )
).map(TicketDto::toDomain)

private fun scenario(
    id: String,
    title: String,
    priority: TicketPriority,
    description: String,
    screenTitle: String,
    action: String,
    expected: String,
    actual: String,
    tool: String,
    diagnostic: String,
    diagnosticResult: String,
    hypothesis: String,
    verification: String,
    fix: String,
    passingTest: String,
    alternative: String,
    failingTest: String
): TicketDto = TicketDto(
    scenario = CaseDefinition(
        id = id,
        title = title,
        softDeadline = 20,
        hardDeadline = 32,
        initialScreenId = "initial",
        screens = listOf(
            RunnerScreen("initial", listOf(RunnerNode.Title(screenTitle), RunnerNode.Action(action, "reproduce"))),
            RunnerScreen("symptom", listOf(RunnerNode.Title(screenTitle), RunnerNode.Body(actual),
                RunnerNode.Action("Вернуться", "back")))
        ),
        transitions = listOf(
            RunnerTransition("initial", "reproduce", "symptom", 2, setOf("E1"), actual),
            RunnerTransition("symptom", "back", "initial", message = "App Runner: исходный экран")
        ),
        diagnostics = listOf(CaseDiagnosticAction("inspect", tool, diagnostic, 4, diagnosticResult, setOf("E2"))),
        clues = listOf(CaseClue("E1", actual, "App Runner"), CaseClue("E2", diagnosticResult, diagnostic)),
        hypotheses = listOf(
            Hypothesis("cause", hypothesis, "Проверь причину повторным запуском контролируемого сценария.",
                listOf(HypothesisEvidenceRequirement(setOf("E1", "E2"))),
                listOf(HypothesisVerificationOption("verify", tool, 4, HypothesisVerificationOutcome.CONFIRMED, verification)))
        ),
        fixes = listOf(
            CaseFix("workaround", alternative, 3, hypothesisId = "cause", testResult = failingTest),
            CaseFix("solution", fix, 5, hypothesisId = "cause", testResult = passingTest, passesTest = true)
        )
    ),
    priority = priority,
    description = description,
    steps = listOf("Открыть «$screenTitle» в App Runner.", "Выполнить действие «$action»."),
    expected = expected,
    actual = actual
)
