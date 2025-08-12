package model;

import enums.UserRole;

public class Customer extends User {
    public Customer(String id, String name) { super(id, name, UserRole.CUSTOMER); }
}
