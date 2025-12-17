
public class TaxiSystemMain {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Запуск системы управления беспилотными такси ===\n");
        
        // Создаем диспетчера
        Dispatcher dispatcher = new Dispatcher();
        
        // Создаем такси с разными стартовыми позициями
        Taxi[] taxis = {
            new Taxi("TX-001", new Point(0, 0), dispatcher),
            new Taxi("TX-002", new Point(5, 5), dispatcher),
            new Taxi("TX-003", new Point(10, 10), dispatcher),
            new Taxi("TX-004", new Point(2, 8), dispatcher),
            new Taxi("TX-005", new Point(8, 2), dispatcher)
        };
        
        // Регистрируем такси у диспетчера
        for (Taxi taxi : taxis) {
            dispatcher.addTaxi(taxi);
        }
        
        // Запускаем генератор клиентов
        CustomerGenerator generator = new CustomerGenerator(dispatcher);
        generator.start();
        
        // Запускаем такси
        for (Taxi taxi : taxis) {
            taxi.start();
        }
        
        // Запускаем монитор для периодического вывода статуса
        Thread monitorThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(5000);
                    dispatcher.printStatus();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        monitorThread.setName("System-Monitor");
        monitorThread.start();
        
        // Запускаем диспетчерскую логику в отдельном потоке
        Thread dispatcherThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Thread.sleep(500);
                    dispatcher.findAndAssignTaxi();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        });
        dispatcherThread.setName("Dispatcher-Thread");
        dispatcherThread.start();
        
        // Даем системе поработать 30 секунд
        Thread.sleep(30000);
        
        System.out.println("\n=== Завершение работы системы ===\n");
        
        // Останавливаем все потоки
        generator.interrupt();
        dispatcherThread.interrupt();
        monitorThread.interrupt();
        
        for (Taxi taxi : taxis) {
            taxi.interrupt();
        }
        
        // Ждем завершения потоков
        generator.join();
        dispatcherThread.join();
        monitorThread.join();
        
        for (Taxi taxi : taxis) {
            taxi.join();
        }
        
        // Финальный статус
        System.out.println("\n=== Финальная статистика ===");
        dispatcher.printStatus();
        System.out.println("Система завершила работу");
    }
}