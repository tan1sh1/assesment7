package patterns;

import model.Dish;

public class DoubleChickenDecorator extends DishDecorator {
    private double extra = 70.0;
    public DoubleChickenDecorator(Dish dish) { super(dish); }
    @Override
    public double getPrice() { return dish.getPrice() + extra; }
}
