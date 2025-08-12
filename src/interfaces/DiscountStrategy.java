package interfaces;

import model.Order;

public interface DiscountStrategy {
    double applyDiscount(Order order);
}
