package service;

import interfaces.Observer;
import interfaces.Subject;
import model.Dish;
import model.Restaurant;

import java.util.*;
import java.util.stream.Collectors;

/*
 RestaurantService holds all restaurants, acts as Subject for price updates.
 */
public class RestaurantService implements Subject {
    private Map<String, Restaurant> restaurants = new LinkedHashMap<>();
    private List<Observer> observers = new ArrayList<>();

    public void addRestaurant(Restaurant r){
        restaurants.put(r.getId(), r);
        registerObserver(r); // register as observer of others
    }

    public Optional<Restaurant> getRestaurant(String id){ return Optional.ofNullable(restaurants.get(id)); }

    public List<Restaurant> getAll(){ return new ArrayList<>(restaurants.values()); }

    public void removeRestaurant(String id){ restaurants.remove(id); }

    @Override
    public void registerObserver(Observer o){ observers.add(o); }

    @Override
    public void removeObserver(Observer o){ observers.remove(o); }

    @Override
    public void notifyObservers(String dishName, double newPrice, String sourceRestaurantId){
        // when source reduces price by >15% we called this
        for(Observer o : observers){
            // don't notify source restaurant itself
            if(o instanceof Restaurant){
                Restaurant r = (Restaurant) o;
                if(!r.getId().equals(sourceRestaurantId)){
                    r.updatePrice(dishName, newPrice, sourceRestaurantId);
                }
            }
        }
    }

    public List<Restaurant> activeRestaurants(){
        return restaurants.values().stream().filter(Restaurant::isActive).collect(Collectors.toList());
    }
}
