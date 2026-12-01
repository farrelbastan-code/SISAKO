// Dibantu AI untuk menyusun enum StatusKamar beserta label tampilan UI
package model;

public enum StatusKamar {
    TERSEDIA("Tersedia"),
    TERISI("Terisi"),
    PERBAIKAN("Perbaikan");

    private final String label;

    StatusKamar(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean bolehDisewa() {
        return this == TERSEDIA;
    }

    public static StatusKamar dariTeks(String teks) {
        if (teks == null) return TERSEDIA;
        for (StatusKamar s : values()) {
            if (s.name().equalsIgnoreCase(teks.trim()) || s.label.equalsIgnoreCase(teks.trim())) {
                return s;
            }
        }
        return TERSEDIA;
    }
}