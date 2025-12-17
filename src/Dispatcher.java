
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Dispatcher {
    private final BlockingQueue<RideRequest> requestQueue;
    private final List<Taxi> taxis;
    private final Map<String, RideRequest> activeRequests;
    private final AtomicInteger requestCounter;
    private final Object assignmentLock = new Object();
    
    public Dispatcher() {
        this.requestQueue = new LinkedBlockingQueue<>();
        this.taxis = new CopyOnWriteArrayList<>();
        this.activeRequests = new ConcurrentHashMap<>();
        this.requestCounter = new AtomicInteger(1);
    }
    
    public void addTaxi(Taxi taxi) {
        taxis.add(taxi);
        System.out.printf("Диспетчер: Такси %s добавлено в систему\n", taxi.getTaxiId());
    }
    
    public void submitRequest(RideRequest request) {
        try {
            requestQueue.put(request);
            activeRequests.put(request.getId(), request);
            System.out.printf("Диспетчер: Получен заказ %s\n", request);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public RideRequest assignRequestToTaxi(Taxi taxi) throws InterruptedException {
        if (!taxi.isAvailable()) {
            return null;
        }
        
        // Ищем подходящий заказ для такси
        RideRequest request = requestQueue.poll(100, TimeUnit.MILLISECONDS);
        if (request != null) {
            activeRequests.remove(request.getId());
            return request;
        }
        
        return null;
    }
    
    public void findAndAssignTaxi() {
        synchronized (assignmentLock) {
            if (requestQueue.isEmpty()) {
                return;
            }
            
            // Ищем ближайшее свободное такси для первого заказа в очереди
            RideRequest request = requestQueue.peek();
            if (request == null) return;
            
            Taxi nearestTaxi = null;
            double minDistance = Double.MAX_VALUE;
            
            for (Taxi taxi : taxis) {
                if (taxi.isAvailable()) {
                    double distance = taxi.getCurrentLocation().distanceTo(request.getPickupLocation());
                    if (distance < minDistance) {
                        minDistance = distance;
                        nearestTaxi = taxi;
                    }
                }
            }
            
            if (nearestTaxi != null) {
                try {
                    // Удаляем заказ из очереди и назначаем такси
                    requestQueue.poll();
                    System.out.printf("Диспетчер: Назначаем заказ #%s такси %s (расстояние: %.1f)\n",
                        request.getId(), nearestTaxi.getTaxiId(), minDistance);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    public void rideCompleted(Taxi taxi, RideRequest request) {
        System.out.printf("Диспетчер: Такси %s завершило заказ #%s\n", 
            taxi.getTaxiId(), request.getId());
    }
    
    public String generateRequestId() {
        return "R" + requestCounter.getAndIncrement();
    }
    
    public int getQueueSize() {
        return requestQueue.size();
    }
    
    public void printStatus() {
        System.out.println("\n=== Статус системы ===");
        System.out.println("Заказов в очереди: " + requestQueue.size());
        System.out.println("Такси в системе: " + taxis.size());
        
        for (Taxi taxi : taxis) {
            System.out.printf("Такси %s: %s | Поездок: %d | Позиция: %s\n",
                taxi.getTaxiId(), taxi.getStatus(), taxi.getCompletedRides(), 
                taxi.getCurrentLocation());
        }
        System.out.println("====================\n");
    }
}