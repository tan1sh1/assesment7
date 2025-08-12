package patterns;

import model.Dish;

public abstract class DishDecorator extends Dish {
    protected Dish dish;
    public DishDecorator(Dish dish) {
        super(dish.getId(), dish.getName(), dish.getBasePrice());
        this.dish = dish;
    }
    @Override
    public double getPrice() {
        return dish.getPrice();
    }
}
