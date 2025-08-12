package interfaces;

public interface Subject {
    void registerObserver(Observer o);
    void removeObserver(Observer o);
    void notifyObservers(String dishName, double newPrice, String sourceRestaurantId);
}
