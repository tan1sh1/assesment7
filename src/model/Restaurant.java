package model;

import enums.UserRole;
import interfaces.Observer;

import java.util.*;
import java.util.stream.Collectors;

/*
 Restaurant implements Observer (reacts to other restaurants' price drops).
 */
public class Restaurant extends model.User implements Observer {
    private String id;
    private String name;
    private String ownerId;
    private Map<String, Dish> menu = new LinkedHashMap<>();
    private boolean active = true;
    private double revenue = 0.0;
    private List<Rating> ratings = new ArrayList<>();

    public Restaurant(String id, String name, String ownerId){
        super(id, name, UserRole.RESTAURANT_OWNER);
        this.id = id; this.name = name; this.ownerId = ownerId;
    }

    public String getId(){ return id; }
    public String getOwnerId(){ return ownerId; }

    public void addDish(Dish dish){
        menu.put(dish.getId(), dish);
        checkActive();
    }
    public void removeDish(String dishId){
        menu.remove(dishId);
        checkActive();
    }
    public List<Dish> getMenu(){ return new ArrayList<>(menu.values()); }
    public Optional<Dish> getDishById(String id){ return Optional.ofNullable(menu.get(id)); }

    public void changeDishPrice(String dishId, double newPrice, Restaurant sourceForNotify, double percentChange, java.util.function.Consumer<Void> notifier) {
        Dish d = menu.get(dishId);
        if(d!=null){
            double old = d.getBasePrice();
            d.setBasePrice(newPrice);
            // If reduced by > 15% (percentChange negative and magnitude > 15)
            if(percentChange < -15.0 && notifier != null && sourceForNotify!=null){
                notifier.accept(null); // let restaurantService notify others
            }
        }
    }

    public boolean isActive(){ return active; }
    private void checkActive(){
        if(menu.size() < 5) active = false;
        else active = true;
    }

    public void addRevenue(double amt){ revenue += amt; }
    public double getRevenue(){ return revenue; }

    public void addRating(Rating r){ ratings.add(r); }

    public double getAverageRating(){
        return ratings.stream().mapToInt(Rating::getStars).average().orElse(0.0);
    }

    // Observer.updatePrice implementation: react by reducing price by 5% if have same dish name
    @Override
    public void updatePrice(String dishName, double newPrice, String sourceRestaurantId) {
        // find dish with same name
        List<Dish> same = menu.values().stream()
                .filter(d -> d.getName().equalsIgnoreCase(dishName))
                .collect(Collectors.toList());
        for(Dish d : same){
            double old = d.getBasePrice();
            double reduced = old - (old * 0.05); // reduce by 5%
            d.setBasePrice(reduced);
        }
    }
}
