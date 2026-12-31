package controller;

import java.time.LocalDate;
import java.util.List;
import model.DeliveryZone;
import model.Parcel;
import model.ParcelRepository;

public class ParcelController {
    private final ParcelRepository repository;

    public ParcelController(ParcelRepository repository) {
        this.repository = repository;
    }

    public List<Parcel> getAllParcels() {
        return repository.findAll();
    }

    public List<String> getQueueItems() {
        return repository.getIntakeQueueSnapshot();
    }

    public String addParcel(String trackingId, String title, DeliveryZone zone, String weightText, String status) {
        String validationError = validate(trackingId, title, weightText);
        if (validationError != null) {
            return validationError;
        }
        if (repository.existsByTrackingId(trackingId)) {
            return "Tracking ID already exists.";
        }
        double weight = Double.parseDouble(weightText.trim());
        Parcel parcel = new Parcel(trackingId, title, zone, weight, status, LocalDate.now());
        repository.addParcel(parcel);
        return null;
    }

    public String updateParcel(String originalTrackingId, String trackingId, String title, DeliveryZone zone, String weightText, String status) {
        String validationError = validate(trackingId, title, weightText);
        if (validationError != null) {
            return validationError;
        }
        if (!originalTrackingId.equalsIgnoreCase(trackingId.trim()) && repository.existsByTrackingId(trackingId)) {
            return "Another parcel already uses that Tracking ID.";
        }
        double weight = Double.parseDouble(weightText.trim());
        Parcel updated = new Parcel(trackingId, title, zone, weight, status, LocalDate.now());
        boolean ok = repository.updateParcel(originalTrackingId, updated);
        return ok ? null : "Selected parcel could not be updated.";
    }

    public boolean deleteParcel(String trackingId) {
        return repository.deleteByTrackingId(trackingId);
    }

    public List<Parcel> search(String query, String mode) {
        return repository.search(query, mode);
    }

    public List<Parcel> sort(List<Parcel> list, String field, boolean ascending) {
        return repository.sort(list, field, ascending);
    }

    public int getTotalCount() {
        return repository.findAll().size();
    }

    public long getPendingCount() {
        return repository.countByStatus("Pending");
    }

    public long getTransitCount() {
        return repository.countByStatus("In Transit");
    }

    public double getTotalRevenue() {
        return repository.getTotalRevenue();
    }

    private String validate(String trackingId, String title, String weightText) {
        if (trackingId == null || trackingId.trim().isEmpty()) {
            return "Tracking ID is required.";
        }
        if (title == null || title.trim().isEmpty()) {
            return "Parcel title is required.";
        }
        try {
            double weight = Double.parseDouble(weightText.trim());
            if (weight <= 0) {
                return "Weight must be greater than 0 kg.";
            }
        } catch (NumberFormatException ex) {
            return "Enter a valid numeric weight (non-negative kg).";
        }
        return null;
    }
}
