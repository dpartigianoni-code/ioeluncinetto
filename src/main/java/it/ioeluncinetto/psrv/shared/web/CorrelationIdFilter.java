package it.ioeluncinetto.psrv.shared.web;

import java.io.IOException;
import java.util.UUID;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.MDC;

/**
 * Header X-Correlation-Id: accettato in ingresso e sempre restituito; se assente e'
 * generato da P-SRV. Compare in ogni riga di log e in ogni corpo di errore (Solution
 * Design, capitolo 3.1 e RNF06).
 */
@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class CorrelationIdFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String MDC_KEY = "correlationId";

    @ConfigProperty(name = "filovivo.correlation.header")
    String headerName;

    @Inject
    CorrelationContext correlationContext;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String incoming = requestContext.getHeaderString(headerName);
        String id = (incoming == null || incoming.isBlank()) ? UUID.randomUUID().toString() : incoming;
        correlationContext.setCorrelationId(id);
        MDC.put(MDC_KEY, id);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        responseContext.getHeaders().putSingle(headerName, correlationContext.correlationId());
        MDC.remove(MDC_KEY);
    }
}
