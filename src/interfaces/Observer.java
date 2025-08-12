package interfaces;

public interface Observer {
    void updatePrice(String dishName, double newPrice, String sourceRestaurantId);
}
