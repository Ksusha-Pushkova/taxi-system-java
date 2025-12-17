
import java.util.concurrent.locks.ReentrantLock;

public class Taxi extends Thread {
    private final String id;
    private final Point baseLocation;
    private Point currentLocation;
    private RideRequest currentRequest;
    private TaxiStatus status;
    private final Dispatcher dispatcher;
    private final ReentrantLock lock;
    private int completedRides;
    
    public enum TaxiStatus {
        AVAILABLE, BUSY, MOVING_TO_CLIENT, ON_TRIP
    }
    
    public Taxi(String id, Point baseLocation, Dispatcher dispatcher) {
        this.id = id;
        this.baseLocation = baseLocation;
        this.currentLocation = baseLocation;
        this.dispatcher = dispatcher;
        this.status = TaxiStatus.AVAILABLE;
        this.lock = new ReentrantLock();
        this.completedRides = 0;
        setName("Taxi-" + id);
    }
    
    @Override
    public void run() {
        System.out.printf("Такси %s начало работу в точке %s\n", id, currentLocation);
        
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // Ждем назначения заказа
                RideRequest request = dispatcher.assignRequestToTaxi(this);
                if (request != null) {
                    processRide(request);
                }
                Thread.sleep(100); // Небольшая пауза для предотвращения busy-waiting
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.printf("Такси %s завершило работу. Обслужено поездок: %d\n", 
            id, completedRides);
    }
    
    private void processRide(RideRequest request) throws InterruptedException {
        lock.lock();
        try {
            currentRequest = request;
            status = TaxiStatus.MOVING_TO_CLIENT;
        } finally {
            lock.unlock();
        }
        
        System.out.printf("Такси %s приняло заказ #%s\n", id, request.getId());
        
        // Едем к клиенту
        double distanceToClient = currentLocation.distanceTo(request.getPickupLocation());
        System.out.printf("Такси %s едет к клиенту %s. Расстояние: %.1f\n", 
            id, request.getPassengerName(), distanceToClient);
        Thread.sleep((long)(distanceToClient * 100)); // Имитация времени поездки
        
        // Забираем клиента
        lock.lock();
        try {
            currentLocation = request.getPickupLocation();
            status = TaxiStatus.ON_TRIP;
        } finally {
            lock.unlock();
        }
        
        System.out.printf("Такси %s забрало клиента %s\n", id, request.getPassengerName());
        
        // Перевозим клиента к пункту назначения
        double tripDistance = request.calculateDistance();
        System.out.printf("Такси %s везет клиента %s. Расстояние: %.1f\n", 
            id, request.getPassengerName(), tripDistance);
        Thread.sleep((long)(tripDistance * 100)); // Имитация времени поездки
        
        // Доставили клиента
        lock.lock();
        try {
            currentLocation = request.getDestination();
            status = TaxiStatus.AVAILABLE;
            currentRequest = null;
            completedRides++;
        } finally {
            lock.unlock();
        }
        
        System.out.printf("Такси %s доставило клиента %s. Всего поездок: %d\n", 
            id, request.getPassengerName(), completedRides);
        
        // Уведомляем диспетчера
        dispatcher.rideCompleted(this, request);
    }
    
    public boolean isAvailable() {
        lock.lock();
        try {
            return status == TaxiStatus.AVAILABLE;
        } finally {
            lock.unlock();
        }
    }
    
    public Point getCurrentLocation() {
        lock.lock();
        try {
            return currentLocation;
        } finally {
            lock.unlock();
        }
    }
    
    public String getTaxiId() { return id; }
    public int getCompletedRides() { return completedRides; }
    
    public TaxiStatus getStatus() {
        lock.lock();
        try {
            return status;
        } finally {
            lock.unlock();
        }
    }
}