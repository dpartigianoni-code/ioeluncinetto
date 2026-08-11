package it.ioeluncinetto.psrv.cart.dto;

public record CartLineDto(
        String sku,
        String name,
        String imageUrl,
        int unitPriceCents,
        int quantity,
        int subtotalCents,
        int maxSelectableQty,
        boolean stillPurchasable) {
}
