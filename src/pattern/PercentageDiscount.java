package pattern;

import interfaces.DiscountStrategy;
import model.Order;

public class PercentageDiscount implements DiscountStrategy {
    private double percent; // 0.1 = 10%
    public PercentageDiscount(double percent){ this.percent = percent; }
    @Override
    public double applyDiscount(Order order){
        double subtotal = order.getBasePrice() + order.getAddonsCost();
        return subtotal * percent;
    }
}
