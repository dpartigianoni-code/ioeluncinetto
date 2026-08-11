package it.ioeluncinetto.psrv.catalog.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** Strato Mapper del modulo catalog: nessuna decisione, solo SQL parametrico (Solution Design 2.2). */
@Mapper
public interface ProductMapper {

    List<ProductRow> search(ProductSearchParams params);

    long count(ProductSearchParams params);

    List<CategoryFacetRow> categoryFacets(ProductSearchParams params);

    ProductRow findBySku(@Param("sku") String sku);
}
