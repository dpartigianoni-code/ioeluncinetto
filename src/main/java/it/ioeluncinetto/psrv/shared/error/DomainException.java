package it.ioeluncinetto.psrv.shared.error;

import java.util.List;

/**
 * Violazione di una regola di dominio, autorevole lato Service (Solution Design, capitolo 2.2).
 * Tradotta in application/problem+json da {@link DomainExceptionMapper}.
 */
public class DomainException extends RuntimeException {

    private final ErrorCode code;
    private final List<FieldError> errors;

    public DomainException(ErrorCode code, String detail) {
        this(code, detail, List.of());
    }

    public DomainException(ErrorCode code, String detail, List<FieldError> errors) {
        super(detail);
        this.code = code;
        this.errors = errors;
    }

    public ErrorCode code() {
        return code;
    }

    public List<FieldError> errors() {
        return errors;
    }
}
