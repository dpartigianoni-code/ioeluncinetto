package it.ioeluncinetto.psrv.catalog;

import java.util.ArrayList;
import java.util.List;

import org.apache.ibatis.exceptions.PersistenceException;

import it.ioeluncinetto.psrv.catalog.dto.AppliedCriteriaDto;
import it.ioeluncinetto.psrv.catalog.dto.AvailabilityStatus;
import it.ioeluncinetto.psrv.catalog.dto.CatalogSearchResponseDto;
import it.ioeluncinetto.psrv.catalog.dto.CategoryFacetDto;
import it.ioeluncinetto.psrv.catalog.dto.CategoryRefDto;
import it.ioeluncinetto.psrv.catalog.dto.FacetsDto;
import it.ioeluncinetto.psrv.catalog.dto.ProductDetailDto;
import it.ioeluncinetto.psrv.catalog.dto.ProductSummaryDto;
import it.ioeluncinetto.psrv.catalog.dto.SortOption;
import it.ioeluncinetto.psrv.catalog.mapper.CategoryFacetRow;
import it.ioeluncinetto.psrv.catalog.mapper.CategoryMapper;
import it.ioeluncinetto.psrv.catalog.mapper.ProductMapper;
import it.ioeluncinetto.psrv.catalog.mapper.ProductRow;
import it.ioeluncinetto.psrv.catalog.mapper.ProductSearchParams;
import it.ioeluncinetto.psrv.shared.config.CatalogConfig;
import it.ioeluncinetto.psrv.shared.error.DomainException;
import it.ioeluncinetto.psrv.shared.error.ErrorCode;
import it.ioeluncinetto.psrv.shared.error.FieldError;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Regole di EP01 (consultare catalogo), EP02 (cercare prodotti) ed EP03
 * (visualizzare dettaglio prodotto). Unico punto in cui la validazione è
 * autorevole per il modulo catalog (Solution Design, capitolo 2.2).
 */
@ApplicationScoped
public class CatalogService {

    @Inject
    ProductMapper productMapper;

    @Inject
    CategoryMapper categoryMapper;

    @Inject
    CatalogConfig config;

    public CatalogSearchResponseDto search(String rawQ, String rawCategory, String rawSort, int page, int rawSize) {
        List<FieldError> errors = new ArrayList<>();

        String q = normalizeBlank(rawQ);
        if (q != null && (q.length() < config.search().minLength() || q.length() > config.search().maxLength())) {
            errors.add(new FieldError("q", "LUNGHEZZA_NON_VALIDA",
                    "Inserisci almeno " + config.search().minLength() + " caratteri per cercare."));
        }

        String categoryCode = normalizeBlank(rawCategory);
        if (categoryCode != null && !categoryMapper.existsActiveByCode(categoryCode)) {
            errors.add(new FieldError("category", "CATEGORIA_SCONOSCIUTA", "Categoria non riconosciuta."));
        }

        SortOption sort = SortOption.NOVITA;
        String rawSortTrim = normalizeBlank(rawSort);
        if (rawSortTrim != null) {
            var resolved = SortOption.fromQueryValue(rawSortTrim);
            if (resolved.isEmpty()) {
                errors.add(new FieldError("sort", "VALORE_NON_VALIDO", "Ordinamento non riconosciuto."));
            } else {
                sort = resolved.get();
            }
        }

        if (page < 1) {
            errors.add(new FieldError("page", "VALORE_NON_VALIDO", "La pagina deve essere maggiore o uguale a 1."));
        }

        int size = rawSize <= 0 ? config.pageSize().defaultValue() : rawSize;
        if (size > config.pageSize().max()) {
            errors.add(new FieldError("size", "VALORE_NON_VALIDO",
                    "La dimensione pagina non può superare " + config.pageSize().max() + "."));
        }

        if (!errors.isEmpty()) {
            throw new DomainException(ErrorCode.CRITERI_NON_VALIDI,
                    "Uno o più criteri di ricerca non sono validi.", errors);
        }

        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), config.pageSize().max());
        ProductSearchParams params = new ProductSearchParams(q, categoryCode, sort, (safePage - 1) * safeSize, safeSize);

        List<ProductRow> rows;
        long total;
        List<CategoryFacetRow> facetRows;
        try {
            rows = productMapper.search(params);
            total = productMapper.count(params);
            facetRows = productMapper.categoryFacets(params);
        } catch (PersistenceException e) {
            throw new DomainException(ErrorCode.CATALOGO_NON_DISPONIBILE,
                    "Il catalogo non è al momento consultabile. Riprova tra qualche minuto.");
        }

        List<ProductSummaryDto> items = rows.stream().map(this::toSummary).toList();
        int totalPages = total == 0 ? 1 : (int) Math.ceil(total / (double) safeSize);
        String message = items.isEmpty()
                ? "Nessun capo corrisponde a questi criteri. Prova con una parola diversa o un'altra categoria."
                : null;
        List<CategoryFacetDto> facets = facetRows.stream()
                .map(f -> new CategoryFacetDto(f.getCode(), f.getName(), f.getCount()))
                .toList();

        return new CatalogSearchResponseDto(
                items, safePage, safeSize, total, totalPages,
                new FacetsDto(facets),
                new AppliedCriteriaDto(q, categoryCode, sort.queryValue()),
                message);
    }

    public ProductDetailDto getBySku(String sku) {
        ProductRow row;
        try {
            row = productMapper.findBySku(sku);
        } catch (PersistenceException e) {
            throw new DomainException(ErrorCode.CATALOGO_NON_DISPONIBILE,
                    "Il catalogo non è al momento consultabile. Riprova tra qualche minuto.");
        }
        if (row == null || !row.isPublished()) {
            throw new DomainException(ErrorCode.PRODOTTO_NON_DISPONIBILE,
                    "Questo capo non è più disponibile.");
        }
        return toDetail(row);
    }

    private ProductSummaryDto toSummary(ProductRow row) {
        return new ProductSummaryDto(
                row.getSku(), row.getName(), row.getSlug(),
                new CategoryRefDto(row.getCategoryCode(), row.getCategoryName()),
                row.getPriceCents(), row.getCurrency(), row.getImageUrl(), row.getYarn(),
                AvailabilityStatus.of(row.getStockQty(), config.lowStockThreshold()),
                row.getStockQty(), purchasable(row));
    }

    private ProductDetailDto toDetail(ProductRow row) {
        return new ProductDetailDto(
                row.getSku(), row.getName(), row.getSlug(), row.getDescription(),
                new CategoryRefDto(row.getCategoryCode(), row.getCategoryName()),
                row.getPriceCents(), row.getCurrency(), row.getImageUrl(), row.getYarn(),
                row.getSizes(), row.getWorkHours(), row.getStockQty(), purchasable(row));
    }

    /** purchasable = published && stock_qty > 0 (Solution Design, capitolo 3.4). */
    private boolean purchasable(ProductRow row) {
        return row.isPublished() && row.getStockQty() > 0;
    }

    private String normalizeBlank(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
