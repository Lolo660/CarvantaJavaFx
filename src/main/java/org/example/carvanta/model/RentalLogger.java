package org.example.carvanta.model;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RentalLogger {

    private final File logFile;
    private static final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public RentalLogger(File logFile) {
        this.logFile = logFile;
    }

    public void logRentalTransaction(Customer customer, Car car, String action, int days) {
        String timestamp = LocalDateTime.now().format(dateFormatter);
        String logEntry = String.format("%s | Customer: %s (ID: %d) | Car: %s %s (ID: %d) | Action: %s | Days: %d",
                timestamp, customer.getName(), customer.getId(),
                car.getBrand(), car.getModel(), car.getCarId(),
                action, days);

        try {
            if (logFile.getParentFile() != null) {
                logFile.getParentFile().mkdirs();
            }
            try (BufferedWriter writer = Files.newBufferedWriter(
                    logFile.toPath(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(logEntry);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error writing to rental log: " + e.getMessage());
        }
    }

    public void displayRentalHistory() {
        if (!logFile.exists()) {
            System.out.println("No rental history available.");
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(logFile.toPath(), StandardCharsets.UTF_8)) {
            System.out.println("\n===== RENTAL HISTORY =====");
            String line;
            int count = 0;

            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    System.out.println(line);
                    count++;
                }
            }

            if (count == 0) {
                System.out.println("No rental transactions recorded.");
            } else {
                System.out.println("\nTotal Transactions: " + count);
            }
        } catch (IOException e) {
            System.out.println("Error reading rental log: " + e.getMessage());
        }
    }

    public List<String> getRentalHistory() {
        List<String> history = new ArrayList<>();

        if (!logFile.exists()) {
            return history;
        }

        try (BufferedReader reader = Files.newBufferedReader(logFile.toPath(), StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    history.add(line);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading rental log: " + e.getMessage());
        }

        return history;
    }

    public void clearHistory() {
        try {
            if (logFile.getParentFile() != null) {
                logFile.getParentFile().mkdirs();
            }
            Files.writeString(logFile.toPath(), "", StandardCharsets.UTF_8);
            System.out.println("Rental history cleared.");
        } catch (IOException e) {
            System.out.println("Error clearing rental log: " + e.getMessage());
        }
    }

    public void exportToCSV(String csvFileName) {
        System.out.println(exportToCsvResult(csvFileName));
    }

    public String exportToCsvResult(String csvFileName) {
        List<String> history = getRentalHistory();
        if (history.isEmpty()) {
            return "No rental history available to export.";
        }
        try (BufferedWriter writer = Files.newBufferedWriter(
                Path.of(csvFileName),
                StandardCharsets.UTF_8)) {
            writer.write("Timestamp,Customer Name,Customer ID,Car Brand,Car Model,Car ID,Action,Days");
            writer.newLine();
            for (String transaction : history) {
                String csvLine = transaction.replace(" | ", ",")
                        .replace("Customer: ", "")
                        .replace(" (ID: ", ",")
                        .replace(")", "")
                        .replace("Car: ", "")
                        .replace("Action: ", "")
                        .replace("Days: ", "");
                writer.write(csvLine);
                writer.newLine();
            }
            return String.format(
                    "Export completed: %d row(s) written to%n%s",
                    history.size(),
                    Path.of(csvFileName).toAbsolutePath());
        } catch (IOException e) {
            return "CSV export failed: " + e.getMessage();
        }
    }

    public String buildActivityLogDisplay() {
        List<String> history = getRentalHistory();
        if (history.isEmpty()) {
            return "No rental transactions are recorded yet.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== INSIGHTS: RENTAL ACTIVITY ===\n\n");
        sb.append(String.format("Total log entries: %d%n%n", history.size()));
        int n = 1;
        for (String line : history) {
            sb.append(String.format("%4d. %s%n", n++, line));
        }
        return sb.toString().strip();
    }
}
