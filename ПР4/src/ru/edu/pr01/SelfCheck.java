package ru.edu.pr01;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public final class SelfCheck {
    public static void main(String[] args) {
        if (!OrderCalculator.isValid(2, 100.0, 10.0)
                || OrderCalculator.isValid(0, 100.0, 10.0)
                || !Double.isFinite(OrderCalculator.calculateTotal(2, 100.0, 10.0, 20.0))
                || OrderCalculator.calculateBase(2, 100.0) != 200.0
                || Math.abs(OrderCalculator.calculateTotal(2, 100.0, 10.0, 20.0) - 216.0) >= 0.001) {
            throw new AssertionError("Исходная проверка API");
        }
        System.out.println("OK — исходная проверка API");
        expectTotal("Типовой заказ", "2\n1000\n10\n", "2000,00", "200,00",
                "1800,00", "180,00", "1980,00");
        expectTotal("Включённые нижние границы", "1\n0,01\n0\n", "0,01",
                "0,00", "0,01", "0,00", "0,01");
        expectTotal("Включённые верхние границы", "10000\n5000000\n30\n",
                "50000000000,00", "15000000000,00", "35000000000,00",
                "3500000000,00", "38500000000,00");
        expectError("Нулевое количество", "0\n100\n0\n", "количество должно быть от");
        expectError("Количество выше максимума", "10001\n100\n0\n", "количество должно быть от");
        expectError("Нулевая цена", "1\n0\n0\n", "цена должна быть");
        expectError("Цена выше максимума", "1\n5000000,01\n0\n", "цена должна быть");
        expectError("Отрицательная скидка", "1\n100\n-0,01\n", "скидка должна быть");
        expectError("Скидка выше максимума", "1\n100\n30,01\n", "скидка должна быть");
        expectError("Пустая цена", "1\n\n0\n", "пустое значение");
        expectError("Отсутствует скидка", "1\n100\n", "отсутствует значение");
        expectError("Дробное количество", "1,5\n100\n0\n", "целым числом");
        expectError("Цена неверного формата", "1\nabc\n0\n", "требуется десятичное число");
        expectError("Нечисловая скидка", "1\n100\nNaN\n", "требуется десятичное число");
        String input = "2\n1000\n10\n";
        if (!run(input).equals(run(input))) {
            throw new AssertionError("Повторный ввод дал другой результат");
        }
        System.out.println("OK — повтор независимого расчёта");
        System.out.println("Пройдены все 16 проверок.");
    }

    private static void expectTotal(String name, String input, String... values) {
        String[] labels = {"Базовая стоимость", "Скидка", "Стоимость после скидки",
                "НДС", "Итого"};
        String output = run(input);
        for (int i = 0; i < labels.length; i++) {
            String expected = labels[i] + ": " + values[i] + " руб.";
            if (!output.contains(expected) || output.contains("Ошибка:")) {
                throw new AssertionError(name + " — ожидалось «" + expected + "»\n" + output);
            }
        }
        System.out.println("OK — " + name);
    }

    private static void expectError(String name, String input, String detail) {
        String output = run(input);
        if (!output.contains("Ошибка:") || !output.contains(detail)
                || output.contains("Базовая стоимость:") || output.contains("Итого:")) {
            throw new AssertionError(name + "\n" + output);
        }
        System.out.println("OK — " + name);
    }

    private static String run(String text) {
        InputStream savedInput = System.in;
        PrintStream savedOutput = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream captured = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(text.getBytes(StandardCharsets.US_ASCII)));
            System.setOut(captured);
            OrderCalculator.main(new String[0]);
        } finally {
            System.setIn(savedInput);
            System.setOut(savedOutput);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
