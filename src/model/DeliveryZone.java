package model;

public enum DeliveryZone {
    KATHMANDU_VALLEY("Kathmandu Valley", 150.0),
    POKHARA("Pokhara", 350.0),
    CHITWAN("Chitwan", 300.0),
    BUTWAL("Butwal", 400.0),
    BIRATNAGAR("Biratnagar", 550.0);

    private final String label;
    private final double baseFee;

    DeliveryZone(String label, double baseFee) {
        this.label = label;
        this.baseFee = baseFee;
    }

    public String getLabel() {
        return label;
    }

    public double getBaseFee() {
        return baseFee;
    }

    @Override
    public String toString() {
        return label;
    }
}
