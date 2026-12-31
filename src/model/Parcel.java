package model;

import java.time.LocalDate;
import java.util.Objects;

public class Parcel {
    private String trackingId;
    private String title;
    private DeliveryZone zone;
    private double weightKg;
    private double fee;
    private String status;
    private LocalDate createdDate;

    public Parcel(String trackingId, String title, DeliveryZone zone, double weightKg, String status, LocalDate createdDate) {
        this.trackingId = trackingId.trim();
        this.title = title.trim();
        this.zone = zone;
        this.weightKg = weightKg;
        this.status = status;
        this.createdDate = createdDate;
        this.fee = calculateFee(zone, weightKg);
    }

    public static double calculateFee(DeliveryZone zone, double weightKg) {
        return zone.getBaseFee() + (weightKg * 50.0);
    }

    public String getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title.trim();
    }

    public DeliveryZone getZone() {
        return zone;
    }

    public void setZone(DeliveryZone zone) {
        this.zone = zone;
        this.fee = calculateFee(this.zone, this.weightKg);
    }

    public double getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(double weightKg) {
        this.weightKg = weightKg;
        this.fee = calculateFee(this.zone, this.weightKg);
    }

    public double getFee() {
        return fee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Parcel)) return false;
        Parcel parcel = (Parcel) o;
        return Objects.equals(trackingId, parcel.trackingId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trackingId);
    }
}
