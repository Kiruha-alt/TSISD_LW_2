package by.student.deposit;

import by.student.deposit.model.Deposit;
import by.student.deposit.service.DepositCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Модульные тесты бизнес-логики.
 */
@DisplayName("Тесты калькулятора вкладов")
class DepositCalculatorTest {

    private DepositCalculator calculator;

    @BeforeEach
    void setUp() {
        // Каждый тест получает новый экземпляр сервиса.
        calculator = new DepositCalculator();
    }

    @Test
    @DisplayName("Простые проценты: 1000 BYN, 10%, 3 года = 1300")
    void simpleInterest() {
        Deposit deposit =
                new Deposit(1000, 10, 3, false);

        assertEquals(
                1300.0,
                calculator.calculateSimple(deposit),
                0.001);
    }

    @Test
    @DisplayName("Сложные проценты: 1000 BYN, 10%, 3 года = 1331")
    void compoundInterest() {
        Deposit deposit =
                new Deposit(1000, 10, 3, true);

        assertEquals(
                1331.0,
                calculator.calculateCompound(deposit),
                0.001);
    }

    @Test
    @DisplayName("calculateTotal выбирает режим капитализации")
    void totalDependsOnCapitalization() {
        Deposit simple =
                new Deposit(1000, 10, 3, false);
        Deposit compound =
                new Deposit(1000, 10, 3, true);

        assertEquals(
                1300.0,
                calculator.calculateTotal(simple),
                0.001);

        assertEquals(
                1331.0,
                calculator.calculateTotal(compound),
                0.001);
    }

    @Test
    @DisplayName("Начисленные проценты положительны")
    void interestIsPositive() {
        Deposit deposit =
                new Deposit(1000, 10, 3, true);

        assertTrue(
                calculator.calculateInterest(deposit) > 0);
    }

    @Test
    @DisplayName("Отрицательная сумма вызывает исключение")
    void negativePrincipalIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Deposit(-100, 10, 3, false));
    }

    @Test
    @DisplayName("Нулевой срок вызывает исключение")
    void zeroYearsIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Deposit(1000, 10, 0, false));
    }

    @Test
    @DisplayName("Отрицательная ставка вызывает исключение")
    void negativeRateIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Deposit(1000, -1, 3, false));
    }

    @Test
    @DisplayName("Нулевая ставка не изменяет сумму")
    void zeroRateDoesNotChangePrincipal() {
        Deposit deposit =
                new Deposit(1000, 0, 5, false);

        assertEquals(
                1000.0,
                calculator.calculateTotal(deposit),
                0.001);
    }

    @Test
    @DisplayName("Отчёт содержит ключевые поля")
    void reportContainsKeyFields() {
        Deposit deposit =
                new Deposit(1000, 10, 3, true);

        String report =
                calculator.buildReport(deposit);

        assertAll(
                () -> assertTrue(
                        report.contains("Итоговая сумма")),
                () -> assertTrue(
                        report.contains("Начислено процентов")),
                () -> assertTrue(
                        report.contains("Капитализация"))
        );
    }

    // --- Дополнительные сценарии (граничные значения). ---

    @Test
    @DisplayName("Срок 1 год: капитализация совпадает с простыми процентами")
    void oneYearCompoundEqualsSimple() {
        Deposit deposit =
                new Deposit(1000, 10, 1, true);

        assertEquals(
                1100.0,
                calculator.calculateCompound(deposit),
                0.001);
    }

    @ParameterizedTest(name = "Ставка {0}% за 1 год: итог = {1} BYN")
    @CsvSource({
            "0,   1000.0",
            "10,  1100.0",
            "100, 2000.0"
    })
    @DisplayName("Простые проценты для набора ставок")
    void simpleInterestForRates(double rate, double expected) {
        Deposit deposit =
                new Deposit(1000, rate, 1, false);

        assertEquals(
                expected,
                calculator.calculateSimple(deposit),
                0.001);
    }
}
