package pattern;

import interfaces.DiscountStrategy;
import model.Order;

public class FlatDiscount implements DiscountStrategy {
    private double amount;
    public FlatDiscount(double amount){ this.amount = amount; }
    @Override
    public double applyDiscount(Order order){ return amount; }
}
