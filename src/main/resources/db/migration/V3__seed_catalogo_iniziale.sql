-- Catalogo dimostrativo per lo sviluppo locale.
--
-- Requirements (capitolo 7) prevede 60 prodotti attivi caricati dall'operatore tecnico
-- tramite script versionato: qui sono seminati i 12 capi gia' descritti nel prototipo
-- P001, sufficienti a esercitare ricerca, filtri, paginazione e carrello in sviluppo.
-- Il caricamento del catalogo completo resta un'attivita' dell'operatore tecnico
-- (Solution Design, capitolo 4.5) e va fatto con un ulteriore script versionato.

INSERT INTO product (sku, slug, name, description, category_id, price_cents, stock_qty, published, image_url, yarn, sizes, work_hours) VALUES
('AB-101', 'abito-marea', 'Abito Marea',
 'Abito lungo a punto rete con corpetto a maglia stretta e gonna svasata. Il filato e'' tinto in piccoli lotti, quindi ogni capo ha una gradazione leggermente diversa. Si indossa sopra la sottoveste inclusa.',
 (SELECT id FROM category WHERE code = 'ABITI'), 18900, 3, true, '/assets/catalogo/ab-101.webp', 'Cotone egiziano 100%', 'S · M · L', '18 ore di lavorazione'),

('AB-102', 'abito-filanda', 'Abito Filanda',
 'Midi con scollo quadrato e maniche a sbuffo, lavorato a ventagli. Il lino ammorbidisce lavaggio dopo lavaggio e la trama resta ferma anche con il caldo.',
 (SELECT id FROM category WHERE code = 'ABITI'), 21500, 2, true, '/assets/catalogo/ab-102.webp', 'Lino e cotone', 'S · M · L · XL', '24 ore di lavorazione'),

('AB-103', 'miniabito-solstizio', 'Miniabito Solstizio',
 'Corto, a maglia fitta, con spalline regolabili e bordo a conchiglie. Pensato per il mare, sopra il costume, ma tiene bene anche con un sandalo basso.',
 (SELECT id FROM category WHERE code = 'ABITI'), 15900, 5, true, '/assets/catalogo/ab-103.webp', 'Cotone ritorto', 'XS · S · M', '14 ore di lavorazione'),

('AB-104', 'abito-lunaria', 'Abito Lunaria',
 'Pezzo unico da sera, a punto stella, con sottoveste in seta. Il mohair crea un alone morbido attorno alla trama. Un solo esemplare disponibile.',
 (SELECT id FROM category WHERE code = 'ABITI'), 24900, 1, true, '/assets/catalogo/ab-104.webp', 'Mohair e seta', 'Taglia unica', '32 ore di lavorazione'),

('TP-201', 'top-conchiglia', 'Top Conchiglia',
 'Top corto con motivo a conchiglie e allacciatura sulla schiena. Il punto lascia passare l''aria e il cotone mercerizzato mantiene la lucentezza.',
 (SELECT id FROM category WHERE code = 'TOP'), 7900, 8, true, '/assets/catalogo/tp-201.webp', 'Cotone mercerizzato', 'S · M · L', '7 ore di lavorazione'),

('TP-202', 'coprispalle-bruma', 'Coprispalle Bruma',
 'Coprispalle triangolare a punto rete larga, con frange annodate a mano. Leggero da tenere in borsa per le sere di mezza stagione.',
 (SELECT id FROM category WHERE code = 'TOP'), 9500, 4, true, '/assets/catalogo/tp-202.webp', 'Alpaca leggera', 'Taglia unica', '11 ore di lavorazione'),

('TP-203', 'crop-ventaglio', 'Crop Ventaglio',
 'Top a maniche corte con motivo a ventagli aperti sul davanti. Lavorazione in un unico pezzo, senza cuciture laterali.',
 (SELECT id FROM category WHERE code = 'TOP'), 6900, 0, true, '/assets/catalogo/tp-203.webp', 'Cotone bio', 'XS · S · M', '6 ore di lavorazione'),

('BR-301', 'borsa-granny-market', 'Borsa Granny Market',
 'Shopper a mattonelle granny square unite a mano, con fodera interna in cotone e tasca porta-chiavi. Regge la spesa di una settimana senza deformarsi.',
 (SELECT id FROM category WHERE code = 'BORSE'), 8900, 6, true, '/assets/catalogo/br-301.webp', 'Cotone spesso ritorto', '38 × 34 cm', '9 ore di lavorazione'),

('BR-302', 'pochette-nodo', 'Pochette Nodo',
 'Pochette rigida a punto basso fitto con chiusura a nodo e tracolla removibile. La rafia mantiene la forma anche da vuota.',
 (SELECT id FROM category WHERE code = 'BORSE'), 5500, 9, true, '/assets/catalogo/br-302.webp', 'Rafia naturale', '26 × 16 cm', '5 ore di lavorazione'),

('BR-303', 'zaino-trama', 'Zaino Trama',
 'Zaino a corda con coulisse, patta anteriore e spallacci imbottiti. Fodera idrorepellente e fondo rinforzato: pensato per l''uso quotidiano.',
 (SELECT id FROM category WHERE code = 'BORSE'), 12500, 3, true, '/assets/catalogo/br-303.webp', 'Corda di cotone', '30 × 40 × 12 cm', '16 ore di lavorazione'),

('BR-304', 'borsa-rete-estate', 'Borsa Rete Estate',
 'Rete morbida che si allarga con il contenuto e si ripiega in tasca quando e'' vuota. Manici lunghi, si porta anche a spalla.',
 (SELECT id FROM category WHERE code = 'BORSE'), 7200, 12, true, '/assets/catalogo/br-304.webp', 'Cotone riciclato', '32 × 30 cm', '6 ore di lavorazione'),

('AC-401', 'cappello-cloche', 'Cappello Cloche',
 'Cloche a tesa corta con nastro in grosgrain, lavorata in tondo senza cuciture. Si arrotola in valigia e riprende la forma.',
 (SELECT id FROM category WHERE code = 'ACCESSORI'), 4800, 7, true, '/assets/catalogo/ac-401.webp', 'Rafia e cotone', '56 · 58 cm', '5 ore di lavorazione'),

('AC-402', 'scaldacollo-riccio', 'Scaldacollo Riccio',
 'Scaldacollo ad anello a punto riccio, doppio giro. Merino non trattata, morbida sul collo e senza prurito.',
 (SELECT id FROM category WHERE code = 'ACCESSORI'), 3900, 10, true, '/assets/catalogo/ac-402.webp', 'Lana merino', 'Taglia unica', '4 ore di lavorazione');
