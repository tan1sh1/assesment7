import java.util.*;
import java.time.LocalDateTime;

public class Main {

    static Scanner sc = new Scanner(System.in);

    // Data stores
    static Map<String, Restaurant> restaurants = new HashMap<>();
    static Map<String, List<Order>> customerOrders = new HashMap<>();
    static RatingsManager ratingsManager = new RatingsManager();

    // Addon fixed prices
    static Map<Integer, Addon> availableAddons = Map.of(
            1, new Addon("Extra Cheese", 30),
            2, new Addon("Double Chicken", 80),
            3, new Addon("Spicy Sauce", 20)
    );

    // Main method
    public static void main(String[] args) {
        seedData();
        mainMenu();
    }

    static void mainMenu() {
        while (true) {
            System.out.println("\n--- FOOD DELIVERY APP ---");
            System.out.println("Select Role:");
            System.out.println("1. Customer");
            System.out.println("2. Restaurant Owner");
            System.out.println("3. System Admin");
            System.out.println("4. Exit");
            System.out.print("Choice: ");
            int choice = readInt();

            switch (choice) {
                case 1 -> customerMenu();
                case 2 -> restaurantOwnerMenu();
                case 3 -> systemAdminMenu();
                case 4 -> {
                    System.out.println("Bye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ===================== CUSTOMER =====================
    static void customerMenu() {
        System.out.print("Enter your Customer Name (unique): ");
        String customerName = sc.nextLine().trim();
        while (true) {
            System.out.println("\n--- CUSTOMER MENU ---");
            System.out.println("1. Browse Restaurants");
            System.out.println("2. View Order History");
            System.out.println("3. Rate a Dish");
            System.out.println("4. Back");
            System.out.print("Choice: ");
            int choice = readInt();
            switch (choice) {
                case 1 -> placeOrder(customerName);
                case 2 -> viewOrderHistory(customerName);
                case 3 -> rateDish(customerName);
                case 4 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void placeOrder(String customerName) {
        if (restaurants.isEmpty()) {
            System.out.println("No restaurants available.");
            return;
        }
        System.out.println("Available Restaurants:");
        restaurants.values().stream()
                .filter(r -> !r.isBlocked() && r.getDishes().size() >= 5)
                .forEach(r -> System.out.println(r.id + ". " + r.name));
        System.out.print("Enter Restaurant ID to order from: ");
        String rid = sc.nextLine().trim();
        Restaurant r = restaurants.get(rid);
        if (r == null || r.isBlocked() || r.getDishes().size() < 5) {
            System.out.println("Invalid or blocked restaurant or insufficient menu size.");
            return;
        }
        System.out.println("Menu:");
        r.getDishes().forEach(d -> System.out.println(d));
        System.out.print("Enter Dish ID to order: ");
        String dishId = sc.nextLine().trim();
        Dish dish = r.getDish(dishId);
        if (dish == null) {
            System.out.println("Invalid dish.");
            return;
        }

        // Select add-ons
        List<Addon> selectedAddons = new ArrayList<>();
        while (true) {
            System.out.println("Select add-ons (enter number), 0 to finish:");
            availableAddons.forEach((k, v) -> System.out.println(k + ". " + v.name + " Rs." + v.price));
            int addonChoice = readInt();
            if (addonChoice == 0) break;
            Addon addon = availableAddons.get(addonChoice);
            if (addon != null) {
                selectedAddons.add(addon);
                System.out.println(addon.name + " added.");
            } else {
                System.out.println("Invalid add-on.");
            }
        }

        Order order = new Order(customerName, r.id, dish, selectedAddons);
        int total = order.calculateTotal();

        System.out.println("Order summary:");
        System.out.println(order);
        System.out.println("Total (including GST 5%): Rs. " + total);

        // Save order
        customerOrders.computeIfAbsent(customerName, k -> new ArrayList<>()).add(order);
        r.addOrder(order);
        System.out.println("Order placed successfully!");
    }

    static void viewOrderHistory(String customerName) {
        List<Order> orders = customerOrders.get(customerName);
        if (orders == null || orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        System.out.println("Order History for " + customerName + ":");
        orders.forEach(o -> System.out.println(o));
    }

    static void rateDish(String customerName) {
        System.out.println("Select restaurant:");
        restaurants.values().stream()
                .filter(r -> !r.isBlocked())
                .forEach(r -> System.out.println(r.id + ". " + r.name));
        System.out.print("Enter restaurant ID: ");
        String rid = sc.nextLine().trim();
        Restaurant r = restaurants.get(rid);
        if (r == null || r.isBlocked()) {
            System.out.println("Invalid or blocked restaurant.");
            return;
        }
        System.out.println("Dishes:");
        r.getDishes().forEach(d -> System.out.println(d));
        System.out.print("Enter dish ID to rate: ");
        String dishId = sc.nextLine().trim();
        Dish d = r.getDish(dishId);
        if (d == null) {
            System.out.println("Invalid dish ID.");
            return;
        }
        System.out.print("Rate the dish (1-5): ");
        int stars = readInt();
        if (stars < 1 || stars > 5) {
            System.out.println("Invalid rating.");
            return;
        }
        Rating rating = new Rating(customerName, dishId, stars);
        ratingsManager.addRating(rating);
        System.out.println("Thank you! You rated " + d.name + " with " + stars + " stars.");
    }

    // ===================== RESTAURANT OWNER =====================
    static void restaurantOwnerMenu() {
        System.out.print("Enter your Restaurant ID: ");
        String rid = sc.nextLine().trim();
        Restaurant r = restaurants.get(rid);
        if (r == null) {
            System.out.println("Invalid Restaurant ID.");
            return;
        }
        if (r.isBlocked()) {
            System.out.println("Your restaurant is currently blocked.");
            return;
        }
        while (true) {
            System.out.println("\n--- RESTAURANT OWNER MENU (" + r.name + ") ---");
            System.out.println("1. Add Dish");
            System.out.println("2. Change Dish Price");
            System.out.println("3. View Dishes and Ratings");
            System.out.println("4. View Competing Restaurants Prices");
            System.out.println("5. Back");
            System.out.print("Choice: ");
            int choice = readInt();
            switch (choice) {
                case 1 -> addDish(r);
                case 2 -> changeDishPrice(r);
                case 3 -> viewDishRatings(r);
                case 4 -> viewCompetitionPrices(r);
                case 5 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void addDish(Restaurant r) {
        System.out.print("Enter Dish Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter base price: ");
        int price = readInt();
        String dishId = r.nextDishId();
        Dish newDish = new Dish(dishId, name, price);
        r.addDish(newDish);
        System.out.println("Dish added.");
    }

    static void changeDishPrice(Restaurant r) {
        System.out.println("Dishes:");
        r.getDishes().forEach(d -> System.out.println(d));
        System.out.print("Enter Dish ID to change price: ");
        String dishId = sc.nextLine().trim();
        Dish dish = r.getDish(dishId);
        if (dish == null) {
            System.out.println("Invalid dish ID.");
            return;
        }
        System.out.print("Enter new price: ");
        int newPrice = readInt();

        double oldPrice = dish.basePrice;
        dish.basePrice = newPrice;
        System.out.println("Price updated.");

        // Check for price war condition (if price reduced > 15%)
        if (newPrice < oldPrice && (oldPrice - newPrice) / oldPrice > 0.15) {
            System.out.println("Price war triggered! Other restaurants will adjust prices...");
            triggerPriceWar(r, dishId, newPrice);
        }
    }

    static void viewDishRatings(Restaurant r) {
        System.out.println("Dish Ratings:");
        for (Dish d : r.getDishes()) {
            double avg = ratingsManager.getAverageRating(d.id);
            System.out.printf("%s: %.2f stars\n", d.name, avg);
        }
    }

    static void viewCompetitionPrices(Restaurant r) {
        System.out.println("Competition Prices for your dishes:");
        for (Dish myDish : r.getDishes()) {
            System.out.println("Dish: " + myDish.name);
            for (Restaurant other : restaurants.values()) {
                if (other == r) continue;
                Dish d = other.getDishByName(myDish.name);
                if (d != null) {
                    System.out.printf("  %s: Rs. %d\n", other.name, d.basePrice);
                }
            }
        }
    }

    // ===================== SYSTEM ADMIN =====================
    static void systemAdminMenu() {
        while (true) {
            System.out.println("\n--- SYSTEM ADMIN MENU ---");
            System.out.println("1. Block/Unblock Restaurant");
            System.out.println("2. View Top 3 Most Ordered Dishes");
            System.out.println("3. View Restaurant with Highest Revenue");
            System.out.println("4. Back");
            System.out.print("Choice: ");
            int choice = readInt();
            switch (choice) {
                case 1 -> blockUnblockRestaurant();
                case 2 -> top3MostOrderedDishes();
                case 3 -> restaurantWithHighestRevenue();
                case 4 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    static void blockUnblockRestaurant() {
        System.out.println("Restaurants:");
        restaurants.values().forEach(r -> System.out.println(r.id + ". " + r.name + " (Blocked: " + r.isBlocked() + ")"));
        System.out.print("Enter restaurant ID to block/unblock: ");
        String rid = sc.nextLine().trim();
        Restaurant r = restaurants.get(rid);
        if (r == null) {
            System.out.println("Invalid restaurant ID.");
            return;
        }
        r.setBlocked(!r.isBlocked());
        System.out.println(r.name + " is now " + (r.isBlocked() ? "blocked" : "unblocked") + ".");
    }

    static void top3MostOrderedDishes() {
        Map<String, Integer> dishCount = new HashMap<>();
        for (Restaurant r : restaurants.values()) {
            for (Order o : r.getOrders()) {
                dishCount.put(o.dish.name, dishCount.getOrDefault(o.dish.name, 0) + 1);
            }
        }
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(dishCount.entrySet());
        sorted.sort((a,b) -> b.getValue() - a.getValue());
        System.out.println("Top 3 Most Ordered Dishes:");
        for (int i = 0; i < Math.min(3, sorted.size()); i++) {
            System.out.println((i+1) + ". " + sorted.get(i).getKey() + " (" + sorted.get(i).getValue() + " orders)");
        }
    }

    static void restaurantWithHighestRevenue() {
        Restaurant top = null;
        int maxRevenue = 0;
        for (Restaurant r : restaurants.values()) {
            int rev = r.getTotalRevenue();
            if (rev > maxRevenue) {
                maxRevenue = rev;
                top = r;
            }
        }
        if (top == null) {
            System.out.println("No revenue data.");
            return;
        }
        System.out.println("Restaurant with Highest Revenue: " + top.name + " Rs." + maxRevenue);
    }

    // ===================== PRICE WAR OBSERVER (Simplified) =====================
    static void triggerPriceWar(Restaurant triggeringRestaurant, String dishId, int newPrice) {
        Dish triggeringDish = triggeringRestaurant.getDish(dishId);
        if (triggeringDish == null) return;

        for (Restaurant r : restaurants.values()) {
            if (r == triggeringRestaurant || r.isBlocked()) continue;

            Dish d = r.getDishByName(triggeringDish.name);
            if (d != null) {
                int oldPrice = d.basePrice;
                int adjustedPrice = (int)(oldPrice - (oldPrice * 0.05));
                d.basePrice = adjustedPrice;
                System.out.println("Adjusted price of " + d.name + " in " + r.name + " to Rs." + adjustedPrice);
            }
        }
    }

    // ===================== UTILITIES =====================
    static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, try again: ");
            }
        }
    }

    // ===================== DATA SEED =====================
    static void seedData() {
        Restaurant r1 = new Restaurant("1", "Pizza Hut");
        r1.addDish(new Dish("1", "Margherita", 250));
        r1.addDish(new Dish("2", "Pepperoni", 300));
        r1.addDish(new Dish("3", "Farmhouse", 350));
        r1.addDish(new Dish("4", "Veg Extravaganza", 400));
        r1.addDish(new Dish("5", "Chicken Supreme", 450));
        restaurants.put(r1.id, r1);

        Restaurant r2 = new Restaurant("2", "Domino's");
        r2.addDish(new Dish("1", "Margherita", 270));
        r2.addDish(new Dish("2", "Pepperoni", 320));
        r2.addDish(new Dish("3", "Farmhouse", 360));
        r2.addDish(new Dish("4", "Veggie Paradise", 380));
        r2.addDish(new Dish("5", "Chicken Fiesta", 460));
        restaurants.put(r2.id, r2);
    }

    // ===================== CLASSES =====================

    static class Addon {
        String name;
        int price;
        public Addon(String name, int price) {
            this.name = name;
            this.price = price;
        }
        public String toString() {
            return name + " (Rs." + price + ")";
        }
    }

    static class Dish {
        String id;
        String name;
        int basePrice;

        public Dish(String id, String name, int basePrice) {
            this.id = id;
            this.name = name;
            this.basePrice = basePrice;
        }

        public String toString() {
            double avgRating = ratingsManager.getAverageRating(this.id);
            return id + ". " + name + " (Rs " + basePrice + ") [Avg Rating: " + String.format("%.2f", avgRating) + "]";
        }
    }

    static class Restaurant {
        String id;
        String name;
        private Map<String, Dish> dishes = new HashMap<>();
        private List<Order> orders = new ArrayList<>();
        private boolean blocked = false;

        public Restaurant(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public void addDish(Dish d) {
            dishes.put(d.id, d);
        }

        public Dish getDish(String dishId) {
            return dishes.get(dishId);
        }

        public Dish getDishByName(String name) {
            for (Dish d : dishes.values()) {
                if (d.name.equalsIgnoreCase(name)) return d;
            }
            return null;
        }

        public Collection<Dish> getDishes() {
            return dishes.values();
        }

        public void addOrder(Order order) {
            orders.add(order);
        }

        public List<Order> getOrders() {
            return orders;
        }

        public boolean isBlocked() {
            return blocked;
        }

        public void setBlocked(boolean val) {
            blocked = val;
        }

        public int getTotalRevenue() {
            int sum = 0;
            for (Order o : orders) sum += o.calculateTotal();
            return sum;
        }

        public String nextDishId() {
            return String.valueOf(dishes.size() + 1);
        }
    }

    static class Order {
        String customerName;
        String restaurantId;
        Dish dish;
        List<Addon> addons;
        LocalDateTime orderTime;

        public Order(String customerName, String restaurantId, Dish dish, List<Addon> addons) {
            this.customerName = customerName;
            this.restaurantId = restaurantId;
            this.dish = dish;
            this.addons = addons;
            this.orderTime = LocalDateTime.now();
        }

        public int calculateTotal() {
            int base = dish.basePrice;
            int addonSum = addons.stream().mapToInt(a -> a.price).sum();
            double total = base + addonSum;
            double gst = total * 0.05;
            total += gst;
            return (int)Math.round(total);
        }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Dish: ").append(dish.name).append(" Rs.").append(dish.basePrice).append("\n");
            if (!addons.isEmpty()) {
                sb.append("Add-ons:\n");
                for (Addon a : addons) sb.append("  - ").append(a.name).append(" Rs.").append(a.price).append("\n");
            }
            double subtotal = dish.basePrice + addons.stream().mapToInt(a -> a.price).sum();
            double gst = subtotal * 0.05;
            sb.append("GST (5%): Rs.").append(String.format("%.2f", gst)).append("\n");
            sb.append("Order Time: ").append(orderTime).append("\n");
            return sb.toString();
        }
    }

    static class Rating {
        String customerId;
        String dishId;
        int stars; // 1-5

        public Rating(String customerId, String dishId, int stars) {
            this.customerId = customerId;
            this.dishId = dishId;
            this.stars = stars;
        }
    }

    static class RatingsManager {
        Map<String, List<Rating>> ratingsMap = new HashMap<>();

        void addRating(Rating r) {
            ratingsMap.computeIfAbsent(r.dishId, k -> new ArrayList<>()).add(r);
        }

        double getAverageRating(String dishId) {
            List<Rating> list = ratingsMap.get(dishId);
            if (list == null || list.isEmpty()) return 0.0;
            return list.stream().mapToInt(r -> r.stars).average().orElse(0.0);
        }
    }
}
