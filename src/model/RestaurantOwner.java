package model;

import enums.UserRole;

public class RestaurantOwner extends User {
    public RestaurantOwner(String id, String name) { super(id, name, UserRole.RESTAURANT_OWNER); }
}
