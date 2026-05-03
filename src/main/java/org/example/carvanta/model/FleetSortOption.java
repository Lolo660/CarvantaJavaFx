package org.example.carvanta.model;

import java.util.Comparator;

public enum FleetSortOption {
    BY_ID(Comparator.comparingInt(Car::getCarId)),
    BY_BRAND(Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER)),
    BY_MODEL(Comparator.comparing(Car::getModel, String.CASE_INSENSITIVE_ORDER)),
    BY_CATEGORY(Comparator.comparing(Car::getCategory, String.CASE_INSENSITIVE_ORDER)),
    AVAILABILITY_THEN_ID(
            Comparator.comparing(Car::isAvailable).reversed().thenComparingInt(Car::getCarId));

    private final Comparator<Car> comparator;

    FleetSortOption(Comparator<Car> comparator) {
        this.comparator = comparator;
    }

    public Comparator<Car> comparator() {
        return comparator;
    }
}
