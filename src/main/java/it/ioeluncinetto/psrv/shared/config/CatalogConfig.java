package it.ioeluncinetto.psrv.shared.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithName;

/**
 * filovivo.catalog.* - Solution Design, capitolo 8.2.
 */
@ConfigMapping(prefix = "filovivo.catalog")
public interface CatalogConfig {

    PageSize pageSize();

    Search search();

    @WithName("low-stock-threshold")
    int lowStockThreshold();

    interface PageSize {
        @WithName("default")
        int defaultValue();

        int max();
    }

    interface Search {
        @WithName("min-length")
        int minLength();

        @WithName("max-length")
        int maxLength();
    }
}
