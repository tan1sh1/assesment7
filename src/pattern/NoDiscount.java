package pattern;

import interfaces.DiscountStrategy;
import model.Order;

public class NoDiscount implements DiscountStrategy {
    @Override
    public double applyDiscount(Order order){ return 0.0; }
}
