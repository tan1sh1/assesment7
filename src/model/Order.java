package model;

import enums.OrderStatus;
import interfaces.DiscountStrategy;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Order {
    private String id;
    private String customerId;
    private String restaurantId;
    private Dish dish;
    private double addonsCost;
    private double basePrice;
    private double gst; // 5%
    private double discountAmount;
    private OrderStatus status;
    private LocalDateTime orderedAt;
    private static int idCounter = 1;

    public Order(String customerId, String restaurantId, Dish dish) {
        this.id = String.valueOf(idCounter++);
        this.customerId = customerId; this.restaurantId = restaurantId; this.dish = dish;
        this.basePrice = dish.getBasePrice();
        this.addonsCost = dish.getAddOns().stream().mapToDouble(d -> d.getPrice()).sum();
        this.gst = 0.05;
        this.status = OrderStatus.PLACED;
        this.orderedAt = LocalDateTime.now();
    }

    public double calculateTotal(DiscountStrategy discountStrategy) {
        double subtotal = basePrice + addonsCost;
        double gstAmt = subtotal * gst;
        double discount = discountStrategy == null ? 0 : discountStrategy.applyDiscount(this);
        this.discountAmount = discount;
        return subtotal + gstAmt - discount;
    }

    // getters
    public String getId(){ return id; }
    public String getCustomerId(){ return customerId; }
    public String getRestaurantId(){ return restaurantId; }
    public Dish getDish(){ return dish; }
    public double getBasePrice(){ return basePrice; }
    public double getAddonsCost(){ return addonsCost; }
    public double getGstPercent(){ return gst; }
    public double getDiscountAmount(){ return discountAmount; }
    public OrderStatus getStatus(){ return status; }
    public void setStatus(OrderStatus s){ status = s; }
    public LocalDateTime getOrderedAt(){ return orderedAt; }
}
