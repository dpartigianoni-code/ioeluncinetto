package it.ioeluncinetto.psrv.shared.config;

import java.time.Duration;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithName;

/**
 * filovivo.cart.* - Solution Design, capitolo 8.2.
 */
@ConfigMapping(prefix = "filovivo.cart")
public interface CartConfig {

    @WithName("max-quantity-per-line")
    int maxQuantityPerLine();

    @WithName("max-lines")
    int maxLines();

    Duration ttl();
}
