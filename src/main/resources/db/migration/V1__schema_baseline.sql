-- P001 - schema fisico di baseline (PKG-P001-SD-1.0, capitolo 4)
-- Otto tabelle applicative + una tabella tecnica di deduplica webhook.
-- Nessun dato applicativo in questo script (vedi V2, V3).

-- ---------------------------------------------------------------------------
-- DF01 Catalogo prodotti (ILF)
-- ---------------------------------------------------------------------------

CREATE TABLE category (
    id          SMALLINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code        VARCHAR(32)  NOT NULL UNIQUE,
    name        VARCHAR(60)  NOT NULL,
    sort_order  SMALLINT     NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT true
);

CREATE TABLE product (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku             VARCHAR(16)   NOT NULL UNIQUE,
    slug            VARCHAR(120)  NOT NULL UNIQUE,
    name            VARCHAR(120)  NOT NULL,
    description     TEXT          NOT NULL,
    category_id     SMALLINT      NOT NULL REFERENCES category(id) ON DELETE RESTRICT,
    price_cents     INTEGER       NOT NULL CHECK (price_cents > 0),
    currency        CHAR(3)       NOT NULL DEFAULT 'EUR',
    stock_qty       INTEGER       NOT NULL CHECK (stock_qty >= 0),
    published       BOOLEAN       NOT NULL DEFAULT false,
    image_url       VARCHAR(255)  NOT NULL,
    yarn            VARCHAR(120),
    sizes           VARCHAR(120),
    work_hours      VARCHAR(120),
    search_vector   TSVECTOR GENERATED ALWAYS AS (
                        to_tsvector('italian',
                            coalesce(name, '') || ' ' ||
                            coalesce(description, '') || ' ' ||
                            coalesce(yarn, ''))
                    ) STORED,
    version         INTEGER       NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------------
-- DF02 Carrello (ILF)
-- ---------------------------------------------------------------------------

CREATE TABLE cart (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    status      VARCHAR(16)  NOT NULL DEFAULT 'ATTIVO', -- ATTIVO, CONVERTITO, SCADUTO
    expires_at  TIMESTAMPTZ  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE cart_item (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cart_id     UUID     NOT NULL REFERENCES cart(id) ON DELETE CASCADE,
    product_id  BIGINT   NOT NULL REFERENCES product(id) ON DELETE RESTRICT,
    quantity    SMALLINT NOT NULL CHECK (quantity BETWEEN 1 AND 10),
    added_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (cart_id, product_id)
);

-- ---------------------------------------------------------------------------
-- DF03 Ordine (ILF)
-- ---------------------------------------------------------------------------

CREATE SEQUENCE order_number_seq START WITH 1;

CREATE TABLE customer_order (
    id                        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_ref                 VARCHAR(16)  NOT NULL UNIQUE,
    order_number              VARCHAR(20)  UNIQUE,
    status                    VARCHAR(24)  NOT NULL, -- macchina a stati, capitolo 6.1
    cart_id                   UUID         NOT NULL REFERENCES cart(id) ON DELETE RESTRICT,
    customer_first_name       VARCHAR(60)  NOT NULL,
    customer_last_name        VARCHAR(60)  NOT NULL,
    customer_email            VARCHAR(120) NOT NULL,
    customer_phone            VARCHAR(20)  NOT NULL,
    ship_street                VARCHAR(120) NOT NULL,
    ship_postal_code           CHAR(5)      NOT NULL CHECK (ship_postal_code ~ '^[0-9]{5}$'),
    ship_city                  VARCHAR(60)  NOT NULL,
    ship_province               CHAR(2)      NOT NULL,
    ship_country                 CHAR(2)      NOT NULL DEFAULT 'IT',
    privacy_accepted_at        TIMESTAMPTZ  NOT NULL,
    privacy_policy_version     VARCHAR(16)  NOT NULL,
    goods_total_cents          INTEGER      NOT NULL CHECK (goods_total_cents >= 0),
    shipping_cents             INTEGER      NOT NULL CHECK (shipping_cents >= 0),
    grand_total_cents          INTEGER      NOT NULL CHECK (grand_total_cents >= 0),
    currency                   CHAR(3)      NOT NULL DEFAULT 'EUR',
    confirmation_token_hash    CHAR(64),
    confirmed_at               TIMESTAMPTZ,
    version                    INTEGER      NOT NULL DEFAULT 0,
    created_at                 TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at                 TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE order_item (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id          UUID         NOT NULL REFERENCES customer_order(id) ON DELETE CASCADE,
    product_id        BIGINT       NOT NULL REFERENCES product(id) ON DELETE RESTRICT,
    sku               VARCHAR(16)  NOT NULL,
    product_name      VARCHAR(120) NOT NULL,
    unit_price_cents  INTEGER      NOT NULL,
    quantity          SMALLINT     NOT NULL CHECK (quantity >= 1),
    subtotal_cents    INTEGER      NOT NULL,
    UNIQUE (order_id, product_id)
);

CREATE TABLE payment_attempt (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id            UUID         NOT NULL REFERENCES customer_order(id) ON DELETE RESTRICT,
    provider             VARCHAR(20)  NOT NULL DEFAULT 'STRIPE',
    idempotency_key       VARCHAR(64)  NOT NULL UNIQUE,
    session_id            VARCHAR(120) UNIQUE,
    payment_intent_id     VARCHAR(120),
    amount_cents          INTEGER      NOT NULL,
    status                 VARCHAR(24)  NOT NULL, -- CREATA, AUTORIZZATA, CATTURATA, RIFIUTATA, SCADUTA, ANNULLATA
    failure_code           VARCHAR(60),
    created_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------------
-- Dato tecnico di deduplica (nessuna funzione dati, capitolo 4.1)
-- ---------------------------------------------------------------------------

CREATE TABLE processed_webhook_event (
    event_id     VARCHAR(64)  PRIMARY KEY,
    event_type   VARCHAR(60)  NOT NULL,
    order_id     UUID,
    received_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------------
-- Indici (capitolo 4.3) - dimensionati per 10.000 prodotti / 200 utenti concorrenti (RNF02)
-- ---------------------------------------------------------------------------

CREATE INDEX idx_product_search_vector ON product USING GIN (search_vector);
CREATE INDEX idx_product_published_category ON product (published, category_id, id DESC);
CREATE INDEX idx_product_published_price ON product (published, price_cents);

CREATE INDEX idx_cart_expires_at ON cart (expires_at);

CREATE UNIQUE INDEX uq_customer_order_open_cart
    ON customer_order (cart_id)
    WHERE status IN ('BOZZA', 'IN_PAGAMENTO');

CREATE INDEX idx_customer_order_confirmation_token ON customer_order (confirmation_token_hash);
CREATE INDEX idx_order_item_order_id ON order_item (order_id);
