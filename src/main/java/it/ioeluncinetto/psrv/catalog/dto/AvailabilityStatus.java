package it.ioeluncinetto.psrv.catalog.dto;

/**
 * Disponibilità sintetizzata lato server (Solution Design, capitolo 3.3): P-UI non
 * conosce le soglie commerciali, riceve solo il valore già calcolato.
 */
public enum AvailabilityStatus {
    DISPONIBILE,
    ULTIMI_PEZZI,
    ESAURITO;

    public static AvailabilityStatus of(int stockQty, int lowStockThreshold) {
        if (stockQty <= 0) {
            return ESAURITO;
        }
        if (stockQty <= lowStockThreshold) {
            return ULTIMI_PEZZI;
        }
        return DISPONIBILE;
    }
}
