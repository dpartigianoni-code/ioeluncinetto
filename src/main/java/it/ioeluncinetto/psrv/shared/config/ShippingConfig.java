package it.ioeluncinetto.psrv.shared.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithName;

/**
 * filovivo.shipping.* - Solution Design, capitolo 8.2. Un solo metodo di spedizione (Requirements 7).
 */
@ConfigMapping(prefix = "filovivo.shipping")
public interface ShippingConfig {

    @WithName("flat-cents")
    int flatCents();

    @WithName("free-threshold-cents")
    int freeThresholdCents();

    String country();
}
