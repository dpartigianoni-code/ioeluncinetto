# ioeluncinetto - P-SRV (backend)

E-commerce per l'acquisto di abiti, borse e altri capi realizzati a mano con
l'uncinetto. Questo repository contiene **P-SRV**, il backend del progetto
P001, realizzato secondo la documentazione di progetto (Requirements,
Function Point, Architecture, Solution Design PKG-P001-SD-1.0).

Il frontend (P-UI, Angular) vive in un repository separato: `ioeluncinetto-frontend`.

## Stack

- Java 21, Quarkus (modalità JVM), Quarkus REST, CDI, Jakarta Bean Validation
- MyBatis (`io.quarkiverse.mybatis:quarkus-mybatis`) su PostgreSQL
- Flyway per le migrazioni
- Log strutturato JSON, correlation id (`X-Correlation-Id`) su ogni richiesta/risposta

## Cosa è implementato in questa consegna

| Modulo | Processi elementari | Stato |
|---|---|---|
| `catalog` | EP01 (consultare catalogo), EP02 (cercare prodotti), EP03 (dettaglio prodotto) | Implementato |
| `cart` | EP04 (aggiungere), EP05 (visualizzare), EP06 (modificare quantità), EP07 (rimuovere) | Implementato |
| `checkout` (EP08), `payment`/`order` (EP09) | Dati cliente/spedizione, sessione Stripe, macchina a stati dell'ordine, webhook | **Non ancora implementato** |

Lo schema del database (§4 del Solution Design) è completo fin da questa
consegna, incluse le tabelle `customer_order`, `order_item`, `payment_attempt`
e `processed_webhook_event`: la migrazione Flyway rispecchia l'intero modello
dati congelato, anche se il codice Java che le usa arriverà con checkout e
pagamento, seguendo l'ordine di realizzazione del capitolo 15 del Solution
Design.

Il catalogo di sviluppo (`V3__seed_catalogo_iniziale.sql`) contiene i 12
prodotti dimostrativi già usati nel prototipo, non i 60 previsti dai
Requirements: il caricamento del catalogo completo resta un'attività
dell'operatore tecnico tramite un ulteriore script versionato.

## Avvio in locale

Prerequisiti: **JDK 21** e **Maven 3.9+** installati (in questo ambiente di
sviluppo non erano disponibili né Java né Maven né Docker: la build non è
stata eseguita/validata qui — vedi "Limiti di questa consegna" più sotto).

```bash
cp .env.example .env        # personalizza se necessario
docker compose --env-file .env up -d     # avvia PostgreSQL locale
mvn quarkus:dev              # Flyway applica le migrazioni all'avvio
```

- API disponibili su `http://localhost:8080/api/v1/...`
- Sonde: `http://localhost:8080/q/health/live`, `/q/health/ready`
- CORS aperto verso `http://localhost:4200` (frontend Angular in sviluppo)

## Endpoint implementati

| Metodo | Path | Processo |
|---|---|---|
| GET | `/api/v1/catalog/products` | EP01, EP02 |
| GET | `/api/v1/catalog/products/{sku}` | EP03 |
| POST | `/api/v1/carts` | tecnico (creazione carrello) |
| GET | `/api/v1/carts/{cartId}` | EP05 |
| POST | `/api/v1/carts/{cartId}/items` | EP04 |
| PUT | `/api/v1/carts/{cartId}/items/{sku}` | EP06 |
| DELETE | `/api/v1/carts/{cartId}/items/{sku}` | EP07 |

Tutte le risposte di errore sono `application/problem+json` con
`correlationId` (capitolo 7.2 del Solution Design).

## Punti aperti ereditati dal Solution Design (§14.3)

Non ancora chiusi con il committente; da risolvere prima di realizzare
checkout e pagamento:

1. Continuità annuale della numerazione ordini (schema già predisposto,
   nessuna decisione presa).
2. Elenco definitivo delle sigle di provincia ammesse.
3. Testo e versione definitiva dell'informativa privacy
   (`filovivo.privacy.policy-version` è solo un placeholder, non ancora
   configurato in questa consegna).
4. Metodi di pagamento da abilitare su Stripe (necessario per validare la
   cattura differita).
5. Dominio definitivo di pubblicazione (CORS, URL di rientro, endpoint webhook).

## Limiti di questa consegna (ambiente di sviluppo)

Questo scaffold è stato scritto senza un ambiente con Java, Maven, Docker o
accesso a Maven Central disponibile: **non è stato possibile eseguire una
build reale (`mvn verify`) né avviare l'app**. Prima di fare affidamento sul
codice:

- Verifica la versione di `io.quarkiverse.mybatis:quarkus-mybatis` nel
  `pom.xml` (quella indicata è una stima) e le chiavi di configurazione
  `quarkus.mybatis.*` sulla documentazione corrente dell'estensione.
- Esegui `mvn compile` e `mvn quarkus:dev` per la prima verifica; correggi
  eventuali disallineamenti di API tra le versioni usate.
- Non è incluso il Maven Wrapper (`mvnw`): richiede Maven installato almeno
  una volta, oppure genera il wrapper con `mvn wrapper:wrapper`.

## Prossimi passi (capitolo 15 del Solution Design)

5. Checkout (EP08): validazione dati cliente/spedizione, congelamento ordine in `BOZZA`.
6. Pagamento (EP09): Stripe Checkout Session, webhook, macchina a stati, conferma.
7. Concorrenza e idempotenza: prove su doppio invio, notifica ripetuta, ultimo pezzo conteso.
8. Non funzionali: carico con 10.000 prodotti, accessibilità, log, vulnerabilità.
