package it.ioeluncinetto.psrv.shared.web;

import jakarta.enterprise.context.RequestScoped;

/**
 * Contiene l'X-Correlation-Id della richiesta corrente (Solution Design, capitolo 3.1
 * e RNF06): valorizzato da {@link CorrelationIdFilter}, letto da chiunque ne abbia
 * bisogno nello stesso ciclo di richiesta (log, corpi di errore).
 */
@RequestScoped
public class CorrelationContext {

    private String correlationId;

    public String correlationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }
}
