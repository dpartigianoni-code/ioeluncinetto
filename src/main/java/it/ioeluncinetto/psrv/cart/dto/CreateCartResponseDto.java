package it.ioeluncinetto.psrv.cart.dto;

import java.time.OffsetDateTime;

/** POST /api/v1/carts - creazione tecnica del contenitore, nessun EP (Solution Design 3.2). */
public record CreateCartResponseDto(String cartId, OffsetDateTime expiresAt) {
}
