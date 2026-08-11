package it.ioeluncinetto.psrv.catalog.dto;

/** EP01/EP02 - riga di elenco (9/10 DET congelati nel rapporto FP). */
public record ProductSummaryDto(
        String sku,
        String name,
        String slug,
        CategoryRefDto category,
        int priceCents,
        String currency,
        String imageUrl,
        String yarn,
        AvailabilityStatus availability,
        int availableQty,
        boolean purchasable) {
}
