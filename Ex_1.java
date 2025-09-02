package HomeWorks;

import java.util.function.*;

class Calculator {
    // Статическая переменная для получения экземпляра калькулятора
    static Supplier<Calculator> instance = Calculator::new;

    // Бинарные операторы для основных математических операций
    BinaryOperator<Integer> plus = (x, y) -> x + y;
    BinaryOperator<Integer> minus = (x, y) -> x - y;
    BinaryOperator<Integer> multiply = (x, y) -> x * y;

    // Безопасное деление с обработкой деления на ноль
    BinaryOperator<Integer> divide = (x, y) -> {
        if (y == 0) {
            throw new ArithmeticException("Деление на ноль невозможно");
        }
        return x / y;
    };

    // Унарные операторы
    UnaryOperator<Integer> pow = x -> x * x;
    UnaryOperator<Integer> abs = x -> x > 0 ? x : x * -1;

    // Предикат для проверки положительного числа
    Predicate<Integer> isPositive = x -> x > 0;

    // Consumer для вывода в консоль
    Consumer<Integer> println = System.out::println;

    // Дополнительные методы для безопасных операций
    public Integer safeDivide(Integer x, Integer y) {
        try {
            return divide.apply(x, y);
        } catch (ArithmeticException e) {
            System.out.println("Ошибка: " + e.getMessage());
            return null; // или можно вернуть 0, Integer.MAX_VALUE и т.д.
        }
    }

    // Метод для безопасного выполнения операций
    public void performSafeOperation(String operation, Integer x, Integer y) {
        try {
            Integer result = null;
            switch (operation) {
                case "plus": result = plus.apply(x, y); break;
                case "minus": result = minus.apply(x, y); break;
                case "multiply": result = multiply.apply(x, y); break;
                case "divide": result = divide.apply(x, y); break;
                default: System.out.println("Неизвестная операция"); return;
            }
            println.accept(result);
        } catch (ArithmeticException e) {
            System.out.println("Ошибка при выполнении операции: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Неожиданная ошибка: " + e.getMessage());
        }
    }
}

public class Ex_1 {
    public static void main(String[] args) {
        Calculator calc = Calculator.instance.get();

        // Пример 1: Обычные операции (работают корректно)
        System.out.println("=== Пример 1: Корректные операции ===");
        int a = calc.plus.apply(5, 3);
        int b = calc.minus.apply(10, 4);
        int c = calc.multiply.apply(2, 6);

        calc.println.accept(a); // 8
        calc.println.accept(b); // 6
        calc.println.accept(c); // 12

        // Пример 2: Безопасное деление
        System.out.println("\n=== Пример 2: Безопасное деление ===");
        Integer result1 = calc.safeDivide(10, 2);
        if (result1 != null) {
            calc.println.accept(result1); // 5
        }

        Integer result2 = calc.safeDivide(10, 0);
        if (result2 != null) {
            calc.println.accept(result2);
        }
        // Выведет: Ошибка: Деление на ноль невозможно

        // Пример 3: Использование безопасного метода операций
        System.out.println("\n=== Пример 3: Безопасные операции ===");
        calc.performSafeOperation("plus", 5, 3);      // 8
        calc.performSafeOperation("minus", 10, 4);    // 6
        calc.performSafeOperation("multiply", 2, 6);  // 12
        calc.performSafeOperation("divide", 10, 2);   // 5
        calc.performSafeOperation("divide", 10, 0);   // Ошибка при выполнении операции: Деление на ноль невозможно

        // Пример 4: Дополнительные операции
        System.out.println("\n=== Пример 4: Дополнительные операции ===");
        int squared = calc.pow.apply(5);
        int absolute = calc.abs.apply(-7);
        boolean positive = calc.isPositive.test(10);

        calc.println.accept(squared);    // 25
        calc.println.accept(absolute);   // 7
        System.out.println("Положительное число: " + positive); // true
    }
}