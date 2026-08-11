package it.ioeluncinetto.psrv.catalog.mapper;

import it.ioeluncinetto.psrv.catalog.dto.SortOption;

/** Parametro unico passato ai mapper MyBatis di ricerca/conteggio/faccette. */
public class ProductSearchParams {

    private final String q;
    private final String categoryCode;
    private final SortOption sort;
    private final int offset;
    private final int limit;

    public ProductSearchParams(String q, String categoryCode, SortOption sort, int offset, int limit) {
        this.q = q;
        this.categoryCode = categoryCode;
        this.sort = sort;
        this.offset = offset;
        this.limit = limit;
    }

    public String getQ() {
        return q;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public SortOption getSort() {
        return sort;
    }

    public int getOffset() {
        return offset;
    }

    public int getLimit() {
        return limit;
    }
}
