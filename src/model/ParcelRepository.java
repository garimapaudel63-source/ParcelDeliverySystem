package model;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

public class ParcelRepository {
    private final List<Parcel> parcels = new ArrayList<>();
    private final Deque<String> intakeQueue = new ArrayDeque<>();

    public ParcelRepository() {
        seedData();
    }

    private void seedData() {
        addParcel(new Parcel("TRK-101", "Laptop Bag", DeliveryZone.KATHMANDU_VALLEY, 2.4, "Pending", LocalDate.now().minusDays(2)));
        addParcel(new Parcel("TRK-102", "Himalayan Tea Box", DeliveryZone.POKHARA, 5.0, "In Transit", LocalDate.now().minusDays(1)));
        addParcel(new Parcel("TRK-103", "Medical Supplies", DeliveryZone.CHITWAN, 8.2, "Delivered", LocalDate.now()));
        addParcel(new Parcel("TRK-104", "Document Folder", DeliveryZone.KATHMANDU_VALLEY, 0.8, "Pending", LocalDate.now()));
        addParcel(new Parcel("TRK-105", "Electronics Kit", DeliveryZone.BIRATNAGAR, 3.5, "In Transit", LocalDate.now().minusDays(3)));
    }

    public List<Parcel> findAll() {
        return new ArrayList<>(parcels);
    }

    public List<String> getIntakeQueueSnapshot() {
        return new ArrayList<>(intakeQueue);
    }

    public boolean existsByTrackingId(String trackingId) {
        return parcels.stream().anyMatch(p -> p.getTrackingId().equalsIgnoreCase(trackingId.trim()));
    }

    public void addParcel(Parcel parcel) {
        parcels.add(parcel);
        intakeQueue.addLast(parcel.getTrackingId() + " (" + parcel.getStatus() + ")");
    }

    public boolean updateParcel(String originalTrackingId, Parcel updated) {
        for (int i = 0; i < parcels.size(); i++) {
            if (parcels.get(i).getTrackingId().equalsIgnoreCase(originalTrackingId)) {
                parcels.set(i, updated);
                return true;
            }
        }
        return false;
    }

    public boolean deleteByTrackingId(String trackingId) {
        boolean removed = parcels.removeIf(p -> p.getTrackingId().equalsIgnoreCase(trackingId));
        if (removed) {
            intakeQueue.removeIf(entry -> entry.startsWith(trackingId + " "));
        }
        return removed;
    }

    public List<Parcel> search(String query, String mode) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            return findAll();
        }
        List<Parcel> results = new ArrayList<>();
        for (Parcel p : parcels) {
            boolean match = switch (mode) {
                case "Tracking ID" -> p.getTrackingId().toLowerCase(Locale.ROOT).contains(q);
                case "Zone" -> p.getZone().getLabel().toLowerCase(Locale.ROOT).contains(q);
                case "Status" -> p.getStatus().toLowerCase(Locale.ROOT).contains(q);
                default -> p.getTrackingId().toLowerCase(Locale.ROOT).contains(q)
                        || p.getTitle().toLowerCase(Locale.ROOT).contains(q)
                        || p.getZone().getLabel().toLowerCase(Locale.ROOT).contains(q)
                        || p.getStatus().toLowerCase(Locale.ROOT).contains(q);
            };
            if (match) {
                results.add(p);
            }
        }
        return results;
    }

    public List<Parcel> sort(List<Parcel> source, String field, boolean ascending) {
        List<Parcel> copy = new ArrayList<>(source);
        Comparator<Parcel> comparator = switch (field) {
            case "Tracking ID" -> Comparator.comparing(Parcel::getTrackingId, String.CASE_INSENSITIVE_ORDER);
            case "Title" -> Comparator.comparing(Parcel::getTitle, String.CASE_INSENSITIVE_ORDER);
            case "Zone" -> Comparator.comparing(p -> p.getZone().getLabel(), String.CASE_INSENSITIVE_ORDER);
            case "Fee" -> Comparator.comparingDouble(Parcel::getFee);
            case "Date" -> Comparator.comparing(Parcel::getCreatedDate);
            default -> Comparator.comparing(Parcel::getStatus, String.CASE_INSENSITIVE_ORDER);
        };
        if (!ascending) {
            comparator = comparator.reversed();
        }
        copy.sort(comparator);
        return copy;
    }

    public double getTotalRevenue() {
        return parcels.stream().mapToDouble(Parcel::getFee).sum();
    }

    public long countByStatus(String status) {
        return parcels.stream().filter(p -> p.getStatus().equalsIgnoreCase(status)).count();
    }
}
