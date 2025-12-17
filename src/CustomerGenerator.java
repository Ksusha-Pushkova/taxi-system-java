
import java.util.Random;

public class CustomerGenerator extends Thread {
    private final Dispatcher dispatcher;
    private final Random random;
    private final String[] passengerNames = {
        "Иван", "Мария", "Алексей", "Екатерина", "Дмитрий",
        "Ольга", "Сергей", "Анна", "Павел", "Наталья"
    };
    private final Point[] locations = {
        new Point(0, 0), new Point(5, 5), new Point(10, 0),
        new Point(0, 10), new Point(10, 10), new Point(3, 7),
        new Point(7, 3), new Point(2, 8), new Point(8, 2)
    };
    
    public CustomerGenerator(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.random = new Random();
        setName("Customer-Generator");
    }
    
    @Override
    public void run() {
        System.out.println("Генератор клиентов запущен");
        
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // Генерируем случайный запрос каждые 1-3 секунды
                Thread.sleep(1000 + random.nextInt(2000));
                
                String passengerName = passengerNames[random.nextInt(passengerNames.length)];
                Point pickup = locations[random.nextInt(locations.length)];
                Point destination;
                
                do {
                    destination = locations[random.nextInt(locations.length)];
                } while (pickup.distanceTo(destination) < 2); // Минимальное расстояние
                
                RideRequest request = new RideRequest(
                    dispatcher.generateRequestId(),
                    pickup,
                    destination,
                    passengerName
                );
                
                dispatcher.submitRequest(request);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Генератор клиентов остановлен");
    }
}