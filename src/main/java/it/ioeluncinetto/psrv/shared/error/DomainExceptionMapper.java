package it.ioeluncinetto.psrv.shared.error;

import it.ioeluncinetto.psrv.shared.web.CorrelationContext;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {

    private static final String PROBLEM_JSON = "application/problem+json";

    @Inject
    CorrelationContext correlationContext;

    @Override
    public Response toResponse(DomainException exception) {
        ProblemDetail body = ProblemDetail.of(
                exception.code(),
                exception.getMessage(),
                correlationContext.correlationId(),
                exception.errors());
        return Response.status(exception.code().httpStatus())
                .type(PROBLEM_JSON)
                .entity(body)
                .build();
    }
}
