package it.ioeluncinetto.psrv.shared.error;

import java.util.List;

/**
 * Corpo application/problem+json (Solution Design, capitolo 7.2).
 * "detail" e' scritto per il cliente e mostrabile cosi' com'e'; non contiene mai
 * nomi di tabelle, eccezioni, query o dati di altri clienti (RNF03, RNF06).
 */
public record ProblemDetail(
        String type,
        String title,
        int status,
        String code,
        String detail,
        String correlationId,
        List<FieldError> errors) {

    // Dominio non ancora definitivo (Solution Design 14.3, punto 14): placeholder di sviluppo.
    private static final String TYPE_BASE = "https://api.ioeluncinetto.it/errors/";

    public static ProblemDetail of(ErrorCode code, String detail, String correlationId, List<FieldError> errors) {
        return new ProblemDetail(
                TYPE_BASE + code.slug(),
                code.title(),
                code.httpStatus(),
                code.name(),
                detail,
                correlationId,
                errors == null ? List.of() : errors);
    }
}
