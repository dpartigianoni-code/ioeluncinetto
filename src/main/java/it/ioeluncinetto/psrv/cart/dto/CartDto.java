package it.ioeluncinetto.psrv.cart.dto;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Rappresentazione completa del carrello, restituita identica da tutte le
 * operazioni EP04-EP07 (Solution Design, capitolo 3.5): ogni operazione
 * ricalcola e restituisce i totali, mai solo la riga toccata.
 */
public record CartDto(
        String cartId,
        int itemCount,
        List<CartLineDto> lines,
        int goodsTotalCents,
        int shippingCents,
        int grandTotalCents,
        String currency,
        boolean empty,
        OffsetDateTime expiresAt) {
}
