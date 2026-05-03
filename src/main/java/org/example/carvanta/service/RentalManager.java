package org.example.carvanta.service;

import org.example.carvanta.exceptions.CarNotAvailableException;
import org.example.carvanta.model.Car;
import org.example.carvanta.model.CarRentalSystem;
import org.example.carvanta.model.Customer;
import org.example.carvanta.model.generic.CollectionOps;

import java.util.List;

public final class RentalManager {

    private final CarRentalSystem system;

    public RentalManager(CarRentalSystem system) {
        this.system = system;
    }

    public CarRentalSystem getSystem() {
        return system;
    }

    public boolean bootstrapFleetFromDiskOrSeed() {
        boolean loaded = system.loadData();
        if (!loaded) {
            seedDemoFleet();
            system.saveData();
        }
        return loaded;
    }

    private void seedDemoFleet() {
        system.addCar(new Car(1, "Toyota", "RAV4", "SUV"));
        system.addCar(new Car(2, "BMW", "X5", "SUV"));
        system.addCar(new Car(3, "Range Rover", "Sport", "SUV"));
        system.addCar(new Car(4, "Mercedes", "GLA", "SUV"));

        system.addCar(new Car(5, "Tesla", "Model 3", "Electric"));
        system.addCar(new Car(6, "Nissan", "Leaf", "Electric"));
        system.addCar(new Car(7, "Hyundai", "Kona", "Electric"));
        system.addCar(new Car(8, "BMW", "i3", "Electric"));

        system.addCar(new Car(9, "Toyota", "Prius", "Hybrid"));
        system.addCar(new Car(10, "Honda", "Insight", "Hybrid"));
        system.addCar(new Car(11, "Ford", "Escape", "Hybrid"));
        system.addCar(new Car(12, "Hyundai", "Ioniq", "Hybrid"));

        system.addCar(new Car(13, "Toyota", "Corolla", "Sedan"));
        system.addCar(new Car(14, "Honda", "Civic", "Sedan"));
        system.addCar(new Car(15, "BMW", "3 Series", "Sedan"));
        system.addCar(new Car(16, "Audi", "A4", "Sedan"));
    }

    public List<Car> fleetSnapshot() {
        return system.getFleetSnapshot();
    }

    public String addVehicle(String brand, String model, String category) {
        if (brand == null || brand.isBlank()) {
            return "Error: Brand is required.";
        }
        if (model == null || model.isBlank()) {
            return "Error: Model is required.";
        }
        if (category == null || category.isBlank()) {
            return "Error: Category is required.";
        }
        int id = system.nextSuggestedCarId();
        system.addCar(new Car(id, brand.trim(), model.trim(), category.trim()));
        system.saveData();
        return "Vehicle added successfully (ID " + id + ").";
    }

    public String removeVehicle(int carId) {
        return system.removeCar(carId);
    }

    public String rent(Customer customer, int carId, int days) throws CarNotAvailableException {
        return system.rentCar(customer, carId, days);
    }

    public String returnVehicle(int carId) {
        return system.returnCar(carId);
    }

    public boolean fleetRowMatches(Car car, String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return true;
        }
        String q = rawQuery.trim().toLowerCase();
        return Integer.toString(car.getCarId()).contains(q)
                || car.getBrand().toLowerCase().contains(q)
                || car.getModel().toLowerCase().contains(q)
                || car.getCategory().toLowerCase().contains(q);
    }

    public List<Car> vehiclesMatching(String query) {
        return CollectionOps.filter(fleetSnapshot(), car -> fleetRowMatches(car, query));
    }
}
