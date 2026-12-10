// Dibantu AI untuk mendefinisikan interface kemampuan khusus kamar dengan meteran listrik token
package model;

public interface MeteranListrikToken {
    double getSisaKwh();
    double batasMinimalKwh();

    default boolean tokenKritis() {
        return getSisaKwh() < batasMinimalKwh();
    }
}
