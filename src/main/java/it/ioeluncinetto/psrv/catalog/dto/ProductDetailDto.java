package it.ioeluncinetto.psrv.catalog.dto;

/** EP03 - scheda di dettaglio (9 DET congelati nel rapporto FP). */
public record ProductDetailDto(
        String sku,
        String name,
        String slug,
        String description,
        CategoryRefDto category,
        int priceCents,
        String currency,
        String imageUrl,
        String yarn,
        String sizes,
        String workHours,
        int availableQty,
        boolean purchasable) {
}
