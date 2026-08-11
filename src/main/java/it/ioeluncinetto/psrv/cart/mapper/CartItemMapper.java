package it.ioeluncinetto.psrv.cart.mapper;

import java.util.List;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CartItemMapper {

    List<CartLineRow> findLinesByCartId(@Param("cartId") UUID cartId);

    Integer findQuantity(@Param("cartId") UUID cartId, @Param("productId") Long productId);

    int countLines(@Param("cartId") UUID cartId);

    void insertItem(@Param("cartId") UUID cartId, @Param("productId") Long productId, @Param("quantity") int quantity);

    /** @return righe aggiornate: 0 se la riga non esiste. */
    int updateItemQuantity(@Param("cartId") UUID cartId, @Param("productId") Long productId, @Param("quantity") int quantity);

    /** @return righe eliminate: 0 se la riga non esiste. */
    int deleteItem(@Param("cartId") UUID cartId, @Param("productId") Long productId);
}
