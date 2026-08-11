package it.ioeluncinetto.psrv.cart;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import it.ioeluncinetto.psrv.cart.dto.CartDto;
import it.ioeluncinetto.psrv.cart.dto.CartLineDto;
import it.ioeluncinetto.psrv.cart.dto.CreateCartResponseDto;
import it.ioeluncinetto.psrv.cart.mapper.CartItemMapper;
import it.ioeluncinetto.psrv.cart.mapper.CartLineRow;
import it.ioeluncinetto.psrv.cart.mapper.CartMapper;
import it.ioeluncinetto.psrv.cart.mapper.CartRow;
import it.ioeluncinetto.psrv.catalog.mapper.ProductMapper;
import it.ioeluncinetto.psrv.catalog.mapper.ProductRow;
import it.ioeluncinetto.psrv.shared.config.CartConfig;
import it.ioeluncinetto.psrv.shared.config.ShippingConfig;
import it.ioeluncinetto.psrv.shared.error.DomainException;
import it.ioeluncinetto.psrv.shared.error.ErrorCode;
import it.ioeluncinetto.psrv.shared.error.FieldError;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

/**
 * Regole di EP04 (aggiungere), EP05 (visualizzare), EP06 (modificare quantità) ed
 * EP07 (rimuovere). Legge DF01 (Catalogo prodotti) in sola lettura per prezzo,
 * nome, immagine e stock corrente: nessuno snapshot è conservato nel carrello
 * (Solution Design, capitolo 3.5).
 */
@ApplicationScoped
public class CartService {

    @Inject
    CartMapper cartMapper;

    @Inject
    CartItemMapper cartItemMapper;

    @Inject
    ProductMapper productMapper;

    @Inject
    CartConfig cartConfig;

    @Inject
    ShippingConfig shippingConfig;

    @Transactional
    public CreateCartResponseDto createCart() {
        UUID id = UUID.randomUUID();
        OffsetDateTime expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plus(cartConfig.ttl());
        cartMapper.insert(id, expiresAt);
        return new CreateCartResponseDto(id.toString(), expiresAt);
    }

    public CartDto getCart(String cartIdRaw) {
        CartRow cart = loadActiveCart(parseCartId(cartIdRaw));
        return buildCartDto(cart);
    }

    @Transactional
    public CartDto addItem(String cartIdRaw, String sku, int requestedQuantity) {
        CartRow cart = loadActiveCart(parseCartId(cartIdRaw));
        ProductRow product = requirePurchasableProduct(sku);

        Integer existingQuantity = cartItemMapper.findQuantity(cart.getId(), product.getId());
        int newQuantity = (existingQuantity == null ? 0 : existingQuantity) + requestedQuantity;
        validateQuantity(newQuantity, product);

        if (existingQuantity == null) {
            if (cartItemMapper.countLines(cart.getId()) >= cartConfig.maxLines()) {
                throw new DomainException(ErrorCode.CARRELLO_PIENO,
                        "Hai raggiunto il numero massimo di articoli diversi nel carrello ("
                                + cartConfig.maxLines() + "). Rimuovi un capo per aggiungerne un altro.");
            }
            cartItemMapper.insertItem(cart.getId(), product.getId(), newQuantity);
        } else {
            cartItemMapper.updateItemQuantity(cart.getId(), product.getId(), newQuantity);
        }

        touch(cart);
        return buildCartDto(cart);
    }

    @Transactional
    public CartDto updateItem(String cartIdRaw, String sku, int quantity) {
        CartRow cart = loadActiveCart(parseCartId(cartIdRaw));
        ProductRow product = requirePurchasableProduct(sku);
        validateQuantity(quantity, product);

        int updated = cartItemMapper.updateItemQuantity(cart.getId(), product.getId(), quantity);
        if (updated == 0) {
            throw new DomainException(ErrorCode.RIGA_CARRELLO_NON_TROVATA, "Questo prodotto non è nel carrello.");
        }

        touch(cart);
        return buildCartDto(cart);
    }

    @Transactional
    public CartDto removeItem(String cartIdRaw, String sku) {
        CartRow cart = loadActiveCart(parseCartId(cartIdRaw));
        ProductRow product = productMapper.findBySku(sku);
        int deleted = product == null ? 0 : cartItemMapper.deleteItem(cart.getId(), product.getId());
        if (deleted == 0) {
            throw new DomainException(ErrorCode.RIGA_CARRELLO_NON_TROVATA, "Questo prodotto non è nel carrello.");
        }

        touch(cart);
        return buildCartDto(cart);
    }

    private ProductRow requirePurchasableProduct(String sku) {
        ProductRow product = productMapper.findBySku(sku);
        if (product == null) {
            throw new DomainException(ErrorCode.PRODOTTO_NON_DISPONIBILE, "Questo prodotto non esiste.");
        }
        if (!product.isPublished() || product.getStockQty() <= 0) {
            throw new DomainException(ErrorCode.PRODOTTO_NON_ACQUISTABILE,
                    "Questo prodotto non è più acquistabile. Il carrello non è stato modificato.");
        }
        return product;
    }

    private void validateQuantity(int quantity, ProductRow product) {
        if (quantity < 1 || quantity > cartConfig.maxQuantityPerLine()) {
            throw new DomainException(ErrorCode.QUANTITA_NON_VALIDA,
                    "La quantità deve essere un numero intero da 1 a " + cartConfig.maxQuantityPerLine() + ".");
        }
        if (quantity > product.getStockQty()) {
            throw new DomainException(ErrorCode.STOCK_INSUFFICIENTE,
                    "Sono disponibili " + product.getStockQty() + " pezzi di " + product.getName()
                            + ". Il carrello non è stato modificato.",
                    List.of(new FieldError("quantity", "MAX_STOCK", "Massimo " + product.getStockQty() + " pezzi.")));
        }
    }

    private void touch(CartRow cart) {
        OffsetDateTime expiresAt = OffsetDateTime.now(ZoneOffset.UTC).plus(cartConfig.ttl());
        cartMapper.touch(cart.getId(), expiresAt);
        cart.setExpiresAt(expiresAt);
    }

    private CartRow loadActiveCart(UUID cartId) {
        CartRow cart = cartMapper.findById(cartId);
        if (cart == null) {
            throw new DomainException(ErrorCode.CARRELLO_NON_TROVATO, "Carrello non trovato.");
        }
        if (cart.getExpiresAt().isBefore(OffsetDateTime.now(ZoneOffset.UTC))) {
            throw new DomainException(ErrorCode.CARRELLO_SCADUTO,
                    "Il carrello è scaduto. Ricomincia da un nuovo carrello.");
        }
        return cart;
    }

    private UUID parseCartId(String raw) {
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            throw new DomainException(ErrorCode.CARRELLO_NON_TROVATO, "Carrello non trovato.");
        }
    }

    private CartDto buildCartDto(CartRow cart) {
        List<CartLineRow> rows = cartItemMapper.findLinesByCartId(cart.getId());
        List<CartLineDto> lines = rows.stream().map(this::toLineDto).toList();

        int itemCount = lines.stream().mapToInt(CartLineDto::quantity).sum();
        int goodsTotalCents = lines.stream().mapToInt(CartLineDto::subtotalCents).sum();
        int shippingCents = (goodsTotalCents == 0 || goodsTotalCents >= shippingConfig.freeThresholdCents())
                ? 0
                : shippingConfig.flatCents();

        return new CartDto(
                cart.getId().toString(),
                itemCount,
                lines,
                goodsTotalCents,
                shippingCents,
                goodsTotalCents + shippingCents,
                "EUR",
                lines.isEmpty(),
                cart.getExpiresAt());
    }

    private CartLineDto toLineDto(CartLineRow row) {
        boolean stillPurchasable = row.isPublished() && row.getStockQty() > 0;
        int maxSelectableQty = Math.max(0, Math.min(cartConfig.maxQuantityPerLine(), row.getStockQty()));
        return new CartLineDto(
                row.getSku(), row.getName(), row.getImageUrl(), row.getUnitPriceCents(),
                row.getQuantity(), row.getUnitPriceCents() * row.getQuantity(),
                maxSelectableQty, stillPurchasable);
    }
}
