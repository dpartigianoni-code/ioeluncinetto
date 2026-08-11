package it.ioeluncinetto.psrv.shared.error;

/**
 * Catalogo dei codici applicativi (Solution Design, capitolo 7.3).
 * Contiene solo i codici usati dai moduli implementati in questa consegna
 * (catalog, cart). I codici di checkout/pagamento/ordine restano da aggiungere
 * quando quei moduli saranno realizzati.
 */
public enum ErrorCode {

    CATALOGO_NON_DISPONIBILE(503, "Catalogo non disponibile"),
    CRITERI_NON_VALIDI(400, "Criteri di ricerca non validi"),
    PRODOTTO_NON_DISPONIBILE(404, "Prodotto non disponibile"),
    PRODOTTO_NON_ACQUISTABILE(409, "Prodotto non acquistabile"),
    QUANTITA_NON_VALIDA(400, "Quantità non valida"),
    STOCK_INSUFFICIENTE(409, "Disponibilità insufficiente"),
    CARRELLO_NON_TROVATO(404, "Carrello non trovato"),
    CARRELLO_SCADUTO(410, "Carrello scaduto"),
    CARRELLO_VUOTO(409, "Carrello vuoto"),
    CARRELLO_PIENO(409, "Carrello pieno"),
    // Non presente nel catalogo del Solution Design: aggiunto per la rimozione di una riga
    // inesistente dal carrello (RF05 / DELETE .../items/{sku}, "Riga assente: 404"),
    // caso non coperto da nessun altro codice della tabella 7.3.
    RIGA_CARRELLO_NON_TROVATA(404, "Riga del carrello non trovata"),
    ERRORE_INTERNO(500, "Errore interno");

    private final int httpStatus;
    private final String title;

    ErrorCode(int httpStatus, String title) {
        this.httpStatus = httpStatus;
        this.title = title;
    }

    public int httpStatus() {
        return httpStatus;
    }

    public String title() {
        return title;
    }

    /** Slug kebab-case usato nell'URI "type" del corpo problem+json. */
    public String slug() {
        return name().toLowerCase().replace('_', '-');
    }
}
