package it.ioeluncinetto.psrv.shared.error;

import java.util.List;

import it.ioeluncinetto.psrv.shared.web.CorrelationContext;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Traduce le violazioni di Jakarta Bean Validation sui parametri delle risorse in
 * application/problem+json, riportando tutti i campi non validi in un'unica risposta
 * (RNF01), mai il primo errore incontrato.
 */
@Provider
public class ConstraintViolationProblemMapper implements ExceptionMapper<ConstraintViolationException> {

    private static final String PROBLEM_JSON = "application/problem+json";

    @Inject
    CorrelationContext correlationContext;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<FieldError> errors = exception.getConstraintViolations().stream()
                .map(this::toFieldError)
                .toList();

        boolean isQuantity = errors.stream().anyMatch(e -> e.field().toLowerCase().contains("quantity"));
        ErrorCode code = isQuantity ? ErrorCode.QUANTITA_NON_VALIDA : ErrorCode.CRITERI_NON_VALIDI;

        ProblemDetail body = ProblemDetail.of(
                code,
                "Uno o più parametri non sono validi. Correggi i campi indicati.",
                correlationContext.correlationId(),
                errors);
        return Response.status(code.httpStatus())
                .type(PROBLEM_JSON)
                .entity(body)
                .build();
    }

    private FieldError toFieldError(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath().toString();
        String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
        return new FieldError(field, "VALORE_NON_VALIDO", violation.getMessage());
    }
}
