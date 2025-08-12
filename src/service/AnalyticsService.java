package service;

import model.Dish;
import model.Order;
import model.Restaurant;

import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {
    private OrderService orderService;

    public AnalyticsService(OrderService orderService){ this.orderService = orderService; }

    public List<String> top3DishesOverall(List<Restaurant> restaurants){
        Map<String, Long> counts = new HashMap<>();
        for(Restaurant r : restaurants){
            List<Order> ords = orderService.ordersForRestaurant(r.getId());
            for(Order o : ords){
                counts.put(o.getDish().getName(), counts.getOrDefault(o.getDish().getName(), 0L)+1);
            }
        }
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String,Long>comparingByValue().reversed())
                .limit(3).map(Map.Entry::getKey).collect(Collectors.toList());
    }

    public String restaurantWithHighestRevenue(List<Restaurant> restaurants){
        return restaurants.stream().max(Comparator.comparingDouble(Restaurant::getRevenue))
                .map(Restaurant::getName).orElse("N/A");
    }

    public String dishWithHighestAvgRating(List<Restaurant> restaurants){
        return restaurants.stream()
                .flatMap(r -> r.getMenu().stream())
                .max(Comparator.comparingDouble(Dish::getPrice)) // placeholder: rating stored in restaurant
                .map(Dish::getName).orElse("N/A");
    }
}
