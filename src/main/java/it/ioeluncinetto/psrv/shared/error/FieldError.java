package it.ioeluncinetto.psrv.shared.error;

/** Un singolo errore di campo nel corpo problem+json (RNF01: tutti insieme, mai a cascata). */
public record FieldError(String field, String code, String message) {
}
