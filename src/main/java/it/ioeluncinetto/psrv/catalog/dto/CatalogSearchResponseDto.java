package it.ioeluncinetto.psrv.catalog.dto;

import java.util.List;

/** EP01/EP02 - risposta di GET /api/v1/catalog/products (Solution Design, capitolo 3.3). */
public record CatalogSearchResponseDto(
        List<ProductSummaryDto> items,
        int page,
        int size,
        long totalElements,
        int totalPages,
        FacetsDto facets,
        AppliedCriteriaDto appliedCriteria,
        String message) {
}
