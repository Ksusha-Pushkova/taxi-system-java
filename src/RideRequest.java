
import java.time.LocalDateTime;

public class RideRequest {
    private final String id;
    private final Point pickupLocation;
    private final Point destination;
    private final LocalDateTime timestamp;
    private final String passengerName;
    
    public RideRequest(String id, Point pickupLocation, Point destination, String passengerName) {
        this.id = id;
        this.pickupLocation = pickupLocation;
        this.destination = destination;
        this.timestamp = LocalDateTime.now();
        this.passengerName = passengerName;
    }
    
    public String getId() { return id; }
    public Point getPickupLocation() { return pickupLocation; }
    public Point getDestination() { return destination; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getPassengerName() { return passengerName; }
    
    public double calculateDistance() {
        return pickupLocation.distanceTo(destination);
    }
    
    @Override
    public String toString() {
        return String.format("Заказ #%s от %s: %s -> %s", 
            id, passengerName, pickupLocation, destination);
    }
}