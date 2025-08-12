package model;

import interfaces.Customizable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Dish implements Customizable {
    private String id;
    private String name;
    private double basePrice;
    private List<AddOn> addOns = new ArrayList<>();

    public Dish(String id, String name, double basePrice) {
        this.id = id; this.name = name; this.basePrice = basePrice;
    }

    public String getId(){ return id; }
    public String getName(){ return name; }
    public double getBasePrice(){ return basePrice; }
    public void setBasePrice(double p){ basePrice = p; }
    public List<AddOn> getAddOns(){ return addOns; }

    @Override
    public double getPrice() {
        double addons = addOns.stream().mapToDouble(AddOn::getPrice).sum();
        return basePrice + addons;
    }

    @Override
    public String toString(){
        return String.format("%s (₹%.2f)", name, getPrice());
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof Dish)) return false;
        Dish d = (Dish) o;
        return Objects.equals(id,d.id);
    }

    @Override
    public int hashCode(){ return Objects.hash(id); }


}
