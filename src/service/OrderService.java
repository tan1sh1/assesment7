package service;

import interfaces.DiscountStrategy;
import model.Order;
import model.Restaurant;

import java.util.*;

public class OrderService {
    private Map<String, List<Order>> orderHistoryByCustomer = new HashMap<>();
    private Map<String, List<Order>> orderHistoryByRestaurant = new HashMap<>();

    public Order placeOrder(String customerId, Restaurant restaurant, Order order, DiscountStrategy discountStrategy){
        double total = order.calculateTotal(discountStrategy);
        // update restaurant revenue
        restaurant.addRevenue(total);
        // save order history
        orderHistoryByCustomer.computeIfAbsent(customerId, k -> new ArrayList<>()).add(order);
        orderHistoryByRestaurant.computeIfAbsent(restaurant.getId(), k -> new ArrayList<>()).add(order);
        return order;
    }

    public List<Order> ordersForCustomer(String customerId){
        return orderHistoryByCustomer.getOrDefault(customerId, Collections.emptyList());
    }

    public List<Order> ordersForRestaurant(String restaurantId){
        return orderHistoryByRestaurant.getOrDefault(restaurantId, Collections.emptyList());
    }
}
