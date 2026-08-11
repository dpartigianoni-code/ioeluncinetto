package it.ioeluncinetto.psrv.catalog.dto;

import java.util.Arrays;
import java.util.Optional;

/** Valori ammessi per il parametro "sort" (Solution Design, capitolo 3.3). */
public enum SortOption {
    NOVITA("novita"),
    NOME("nome"),
    PREZZO_ASC("prezzo_asc"),
    PREZZO_DESC("prezzo_desc");

    private final String queryValue;

    SortOption(String queryValue) {
        this.queryValue = queryValue;
    }

    public String queryValue() {
        return queryValue;
    }

    public static Optional<SortOption> fromQueryValue(String value) {
        return Arrays.stream(values()).filter(s -> s.queryValue.equals(value)).findFirst();
    }
}
