package it.ioeluncinetto.psrv.shared.error;

import it.ioeluncinetto.psrv.shared.web.CorrelationContext;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/**
 * Rete di sicurezza finale: qualunque eccezione non prevista diventa 500 generico
 * con correlation ID, mai uno stack trace verso il cliente (RNF03, RNF06,
 * Solution Design capitolo 7.2). L'eccezione reale resta nei log del server.
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GenericExceptionMapper.class);
    private static final String PROBLEM_JSON = "application/problem+json";

    @Inject
    CorrelationContext correlationContext;

    @Override
    public Response toResponse(Throwable exception) {
        String correlationId = correlationContext.correlationId();
        LOG.errorf(exception, "Errore interno non gestito [correlationId=%s]", correlationId);

        ProblemDetail body = ProblemDetail.of(
                ErrorCode.ERRORE_INTERNO,
                "Si è verificato un errore imprevisto. Riprova più tardi; se il problema persiste conserva questo riferimento.",
                correlationId,
                java.util.List.of());
        return Response.status(ErrorCode.ERRORE_INTERNO.httpStatus())
                .type(PROBLEM_JSON)
                .entity(body)
                .build();
    }
}
