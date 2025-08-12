package patterns;

import model.Dish;

public class ExtraCheeseDecorator extends DishDecorator {
    private double extra = 30.0;
    public ExtraCheeseDecorator(Dish dish) { super(dish); }
    @Override
    public double getPrice() { return dish.getPrice() + extra; }
}
