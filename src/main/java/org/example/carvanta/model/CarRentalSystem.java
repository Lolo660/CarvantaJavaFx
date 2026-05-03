package org.example.carvanta.model;

import org.example.carvanta.exceptions.CarNotAvailableException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CarRentalSystem {

    private List<Car> cars = new ArrayList<>();

    private Map<String, List<Car>> carsByCategory = new HashMap<>();

    private Set<String> categories = new HashSet<>();
    private final File dataFile;
    private final RentalLogger rentalLogger;

    public CarRentalSystem(String carsDataFile, String rentalHistoryFile) {
        this.dataFile = new File(carsDataFile);
        this.rentalLogger = new RentalLogger(new File(rentalHistoryFile));
    }

    public void addCar(Car car) {

        cars.add(car);

        categories.add(car.getCategory());

        carsByCategory.putIfAbsent(car.getCategory(), new ArrayList<>());
        carsByCategory.get(car.getCategory()).add(car);
    }

    public void showCategories() {

        System.out.println("\nAvailable Categories:");

        for (String category : categories) {
            System.out.println("- " + category);
        }
    }

    public void showCarsByCategory(String category) {

        List<Car> categoryCars = carsByCategory.get(category);

        if (categoryCars == null) {
            System.out.println("No such category!");
            return;
        }

        System.out.println("\nCars in " + category + ":");

        for (Car car : categoryCars) {
            if (car.isAvailable()) {
                car.displayCar();
            }
        }
    }

    public String removeCar(int carId) {

        Car carToRemove = null;

        for (Car car : cars) {
            if (car.getCarId() == carId) {
                carToRemove = car;
                break;
            }
        }

        if (carToRemove != null) {

            cars.remove(carToRemove);

            carsByCategory.get(carToRemove.getCategory()).remove(carToRemove);

            saveData();
            return "Car removed successfully.";
        }
        return "Car not found.";
    }

    private Car findCar(int id) {
        for (Car car : cars) {
            if (car.getCarId() == id) {
                return car;
            }
        }
        return null;
    }

    public String rentCar(Customer customer, int carId, int days)
            throws CarNotAvailableException {

        if (days <= 0) {
            throw new IllegalArgumentException("Days must be greater than 0");
        }

        Car car = findCar(carId);

        if (car == null) {
            throw new IllegalArgumentException("Invalid Car ID");
        }

        if (!car.isAvailable()) {
            throw new CarNotAvailableException("Car already rented!");
        }

        car.rent();
        rentalLogger.logRentalTransaction(customer, car, "RENTED", days);
        saveData();
        return "Car rented successfully!";
    }

    public String returnCar(int carId) {

        Car car = findCar(carId);

        if (car == null) {
            throw new IllegalArgumentException("Invalid Car ID");
        }

        car.giveBack();
        rentalLogger.logRentalTransaction(new Customer(0, "Unknown"), car, "RETURNED", 0);
        saveData();
        return "Car returned successfully!";
    }

    public List<Car> getFleetSnapshot() {
        return List.copyOf(cars);
    }

    public int nextSuggestedCarId() {
        int max = 0;
        for (Car c : cars) {
            max = Math.max(max, c.getCarId());
        }
        return max + 1;
    }

    public boolean loadData() {
        if (!dataFile.exists()) {
            return false;
        }

        try (BufferedReader reader = Files.newBufferedReader(dataFile.toPath(), StandardCharsets.UTF_8)) {
            cars.clear();
            carsByCategory.clear();
            categories.clear();

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                if (parts.length != 5) {
                    continue;
                }

                int id = Integer.parseInt(parts[0]);
                String brand = parts[1];
                String model = parts[2];
                String category = parts[3];
                boolean available = Boolean.parseBoolean(parts[4]);

                addCarWithoutSaving(new Car(id, brand, model, category, available));
            }

            return true;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read cars from file.", e);
        }
    }

    public void saveData() {
        File parent = dataFile.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }

        List<String> lines = new ArrayList<>();

        for (Car car : cars) {
            String line = car.getCarId() + "|" + car.getBrand() + "|" + car.getModel() + "|" + car.getCategory() + "|" + car.isAvailable();
            lines.add(line);
        }

        try {
            if (!dataFile.exists() && !dataFile.createNewFile()) {
                throw new IOException("Unable to create data file.");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to prepare data file.", e);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(dataFile.toPath(), StandardCharsets.UTF_8)) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save cars to file.", e);
        }
    }

    private void addCarWithoutSaving(Car car) {
        cars.add(car);
        categories.add(car.getCategory());
        carsByCategory.putIfAbsent(car.getCategory(), new ArrayList<>());
        carsByCategory.get(car.getCategory()).add(car);
    }

    public void displayRentalHistory() {
        rentalLogger.displayRentalHistory();
    }

    public void exportRentalHistoryToCSV(String csvFileName) {
        rentalLogger.exportToCSV(csvFileName);
    }

    public String exportRentalHistoryCsvResult(String csvFileName) {
        return rentalLogger.exportToCsvResult(csvFileName);
    }

    public String buildInventoryOverviewReport() {
        if (categories.isEmpty()) {
            return "No fleet records are loaded.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== INVENTORY OVERVIEW ===\n\n");
        List<String> sorted = new ArrayList<>(categories);
        Collections.sort(sorted);
        int total = 0;
        int availableCount = 0;
        for (String cat : sorted) {
            sb.append("--- ").append(cat).append(" ---\n");
            sb.append(vehicleTableHeader());
            for (Car car : carsByCategory.get(cat)) {
                total++;
                if (car.isAvailable()) {
                    availableCount++;
                }
                sb.append(vehicleTableRow(car));
            }
            sb.append('\n');
        }
        sb.append(String.format("Fleet total: %d units  |  Available: %d  |  On rent: %d%n",
                total, availableCount, total - availableCount));
        return sb.toString().strip();
    }

    public String buildCategoryFleetReport(String category) {
        if (category == null || category.isBlank()) {
            return "Enter a category to display matching vehicles.";
        }
        String cat = category.trim();
        List<Car> list = carsByCategory.get(cat);
        if (list == null) {
            return String.format(
                    "No category named \"%s\". Use the exact label (e.g. SUV, Electric, Hybrid, Sedan).",
                    cat);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== CATEGORY: ").append(cat).append(" ===\n\n");
        sb.append(vehicleTableHeader());
        int avail = 0;
        for (Car car : list) {
            if (car.isAvailable()) {
                avail++;
            }
            sb.append(vehicleTableRow(car));
        }
        sb.append(String.format("%nVehicles listed: %d  |  Available now: %d%n", list.size(), avail));
        return sb.toString().strip();
    }

    public String buildActivityLogDisplay() {
        return rentalLogger.buildActivityLogDisplay();
    }

    private static String vehicleTableHeader() {
        return String.format("  %-5s %-14s %-18s %-10s%n", "ID", "Brand", "Model", "Status");
    }

    private static String vehicleTableRow(Car car) {
        String status = car.isAvailable() ? "Available" : "On rent";
        return String.format(
                "  %-5d %-14s %-18s %-10s%n",
                car.getCarId(),
                trimField(car.getBrand(), 14),
                trimField(car.getModel(), 18),
                status);
    }

    private static String trimField(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max - 1) + "\u2026";
    }

    public void clearRentalHistory() {
        rentalLogger.clearHistory();
    }
}
