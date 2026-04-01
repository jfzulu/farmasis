package dev.jfzulu.farmasis.entity;

public enum ProductCategory {
    MEDICAMENTO("Medicamento"),
    EQUIPO_MEDICO("Equipo Médico");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
