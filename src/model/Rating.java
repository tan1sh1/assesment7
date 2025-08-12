package model;

import java.time.LocalDateTime;

public class Rating {
    private final String customerId;
    private final String dishId;
    private final int stars; // 1 - 5
    private final LocalDateTime timestamp;

    public Rating(String customerId, String dishId, int stars) {
        if (stars < 1 || stars > 5) {
            throw new IllegalArgumentException("Stars must be between 1 and 5");
        }
        this.customerId = customerId;
        this.dishId = dishId;
        this.stars = stars;
        this.timestamp = LocalDateTime.now();
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getDishId() {
        return dishId;
    }

    public int getStars() {
        return stars;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Rating{" +
                "customerId='" + customerId + '\'' +
                ", dishId='" + dishId + '\'' +
                ", stars=" + stars +
                ", timestamp=" + timestamp +
                '}';
    }
}
