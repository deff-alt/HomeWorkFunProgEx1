package HomeWorks;

// Функциональный интерфейс OnTaskDoneListener
@FunctionalInterface
interface OnTaskDoneListener {
    void onDone(String result);
}

// Функциональный интерфейс для обработки ошибок
@FunctionalInterface
interface OnTaskErrorListener {
    void onError(String error);
}

// Класс Worker
class Worker {
    private OnTaskDoneListener callback;
    private OnTaskErrorListener errorCallback;

    // Конструктор с одним listener (базовая версия)
    public Worker(OnTaskDoneListener callback) {
        this.callback = callback;
    }

    // Конструктор с двумя listener (расширенная версия с обработкой ошибок)
    public Worker(OnTaskDoneListener callback, OnTaskErrorListener errorCallback) {
        this.callback = callback;
        this.errorCallback = errorCallback;
    }

    // Базовая версия метода start (все задачи выполняются успешно)
    public void start() {
        for (int i = 0; i < 100; i++) {
            callback.onDone("Task " + i + " is done");
        }
    }

    // Расширенная версия с имитацией ошибок
    public void startWithErrors() {
        for (int i = 0; i < 100; i++) {
            if (i == 33) {
                if (errorCallback != null) {
                    errorCallback.onError("Task " + i + " failed with error");
                }
            } else {
                callback.onDone("Task " + i + " is done");
            }
        }
    }

    // Версия с задержкой для имитации реальной работы
    public void startWithDelay() {
        for (int i = 0; i < 100; i++) {
            try {
                // Имитация времени выполнения задачи
                Thread.sleep(10);
                callback.onDone("Task " + i + " is done (processed in 10ms)");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                if (errorCallback != null) {
                    errorCallback.onError("Task " + i + " interrupted");
                }
                break;
            }
        }
    }
}

// Класс Main с различными вариантами использования
public class Ex_2 {
    public static void main(String[] args) {
        System.out.println("=== Базовый вариант ===");

        // Базовый вариант с выводом в консоль
        OnTaskDoneListener listener = System.out::println;
        Worker worker = new Worker(listener);
        worker.start();

        System.out.println("\n=== Расширенный вариант с обработкой ошибок ===");

        // Вариант с обработкой ошибок
        OnTaskDoneListener doneListener = result -> System.out.println("✅ " + result);
        OnTaskErrorListener errorListener = error -> System.out.println("❌ " + error);

        Worker advancedWorker = new Worker(doneListener, errorListener);
        advancedWorker.startWithErrors();

        System.out.println("\n=== Вариант с кастомной логикой ===");

        // Вариант с дополнительной логикой обработки
        OnTaskDoneListener customListener = result -> {
            String[] parts = result.split(" ");
            int taskNumber = Integer.parseInt(parts[1]);
            if (taskNumber % 10 == 0) {
                System.out.println("🎉 Special task completed: " + result);
            } else {
                System.out.println("✓ " + result);
            }
        };

        Worker customWorker = new Worker(customListener);
        customWorker.start();

        System.out.println("\n=== Вариант с сбором статистики ===");

        // Вариант со сбором статистики
        class TaskStatistics {
            private int completed = 0;
            private int failed = 0;

            public void incrementCompleted() { completed++; }
            public void incrementFailed() { failed++; }
            public void printStats() {
                System.out.println("Статистика: Выполнено: " + completed + ", Ошибок: " + failed);
            }
        }

        TaskStatistics stats = new TaskStatistics();

        OnTaskDoneListener statsDoneListener = result -> {
            stats.incrementCompleted();
            System.out.println(result);
        };

        OnTaskErrorListener statsErrorListener = error -> {
            stats.incrementFailed();
            System.out.println(error);
        };

        Worker statsWorker = new Worker(statsDoneListener, statsErrorListener);
        statsWorker.startWithErrors();
        stats.printStats();

        System.out.println("\n=== Вариант с фильтрацией задач ===");

        // Вариант с фильтрацией определенных задач
        OnTaskDoneListener filteredListener = result -> {
            if (!result.contains("33") && !result.contains("66") && !result.contains("99")) {
                System.out.println(result);
            }
        };

        Worker filteredWorker = new Worker(filteredListener);
        filteredWorker.start();

        System.out.println("\n=== Вариант с асинхронным выполнением ===");

        // Асинхронное выполнение
        System.out.println("Запуск асинхронных задач...");

        Thread workerThread = new Thread(() -> {
            Worker asyncWorker = new Worker(System.out::println);
            asyncWorker.startWithDelay();
        });

        workerThread.start();

        // Главный поток продолжает работу
        System.out.println("Главный поток продолжает работу...");

        try {
            workerThread.join(); // Ожидаем завершения workerThread
            System.out.println("Все асинхронные задачи завершены!");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Работа прервана");
        }
    }
}