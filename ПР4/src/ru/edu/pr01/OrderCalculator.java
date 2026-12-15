package ru.edu.pr01;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Scanner;

public final class OrderCalculator {
    private static final int MAX_QUANTITY = 10_000;
    private static final double MAX_PRICE = 5_000_000;
    private static final double MAX_DISCOUNT = 30;
    private static final double VAT_RATE = 10;
    private static final Locale RUSSIAN = Locale.forLanguageTag("ru-RU");

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            int quantity = readQuantity(input);
            double price = readDecimal(input, "Цена за единицу, руб.");
            double discount = readDecimal(input, "Скидка, %");
            String error = validationError(quantity, price, discount);
            if (error != null) {
                System.out.println("Ошибка: " + error);
                return;
            }

            double base = calculateBase(quantity, price);
            double afterDiscount = applyDiscount(base, discount);
            double discountAmount = calculatePercent(base, discount);
            double vat = calculateVat(afterDiscount, VAT_RATE);
            printMoney("Базовая стоимость", base);
            printMoney("Скидка", discountAmount);
            printMoney("Стоимость после скидки", afterDiscount);
            printMoney("НДС", vat);
            printMoney("Итого", afterDiscount + vat);
        } catch (IllegalArgumentException ex) {
            System.out.println("Ошибка: " + ex.getMessage());
        }
    }

    private static String read(Scanner input, String label) {
        System.out.println(label + ":");
        if (!input.hasNextLine()) {
            throw new IllegalArgumentException("отсутствует значение поля «" + label + "».");
        }
        String value = input.nextLine().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("пустое значение поля «" + label + "».");
        }
        return value;
    }

    private static int readQuantity(Scanner input) {
        String value = read(input, "Количество");
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("количество должно быть целым числом в диапазоне от 1 до " + MAX_QUANTITY + ".");
        }
    }

    private static double readDecimal(Scanner input, String label) {
        String value = read(input, label).replace(',', '.');
        if (!value.matches("[+-]?(?:[0-9]+(?:\\.[0-9]+)?|\\.[0-9]+)")) {
            throw new IllegalArgumentException("в поле «" + label + "» требуется десятичное число.");
        }
        return Double.parseDouble(value);
    }

    private static String validationError(int quantity, double price, double discount) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            return "количество должно быть от 1 до " + MAX_QUANTITY + ".";
        }
        if (!Double.isFinite(price) || price <= 0 || price > MAX_PRICE) {
            return "цена должна быть больше 0 и не превышать " + (long) MAX_PRICE + " руб.";
        }
        if (!Double.isFinite(discount) || discount < 0 || discount > MAX_DISCOUNT) {
            return "скидка должна быть от 0 до " + (int) MAX_DISCOUNT + " %.";
        }
        return null;
    }

    public static boolean isValid(int quantity, double unitPrice, double discountPercent) {
        return validationError(quantity, unitPrice, discountPercent) == null;
    }

    public static double calculateBase(int quantity, double unitPrice) {
        return quantity * unitPrice;
    }

    private static double calculatePercent(double amount, double percent) {
        return amount * (percent / 100.0);
    }

    public static double applyDiscount(double base, double discountPercent) {
        return base - calculatePercent(base, discountPercent);
    }

    public static double calculateVat(double discounted, double vatPercent) {
        return calculatePercent(discounted, vatPercent);
    }

    public static double calculateTotal(int quantity, double unitPrice,
                                        double discountPercent, double vatPercent) {
        double base = calculateBase(quantity, unitPrice);
        double discounted = applyDiscount(base, discountPercent);
        return discounted + calculateVat(discounted, vatPercent);
    }

    private static void printMoney(String label, double amount) {
        BigDecimal display = BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
        System.out.printf(RUSSIAN, "%s: %.2f руб.%n", label, display);
    }
}
