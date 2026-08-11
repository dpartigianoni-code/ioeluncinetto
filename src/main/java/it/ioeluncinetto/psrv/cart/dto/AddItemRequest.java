package it.ioeluncinetto.psrv.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Il limite superiore (1-10, filovivo.cart.max-quantity-per-line) è una regola di
 * dominio dipendente dalla configurazione: resta autorevole nel Service, non qui
 * (evita due sorgenti di verità sullo stesso valore).
 */
public record AddItemRequest(
        @NotBlank String sku,
        @NotNull @Min(1) Integer quantity) {
}
