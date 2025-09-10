insert into users(birth_date, id, email, name, surname)values('2003-05-25', 1, 'valeria.cinicia@gmail.com', 'Valeria', 'Cinicia')
insert into credentials(id, user_id, password, role, username)values(1, 1, '$2a$10$iqbF12pMc5sIl1LPhsxMieAIPDDdh.GpIZFT2ZIw7DnYbTN9KIpR.', 'ADMIN', 'valeria.cinicia@gmail.com')

insert into users(birth_date, id, email, name, surname)values('2000-07-29', 2, 'damiano.cinicia@gmail.com', 'Damiano', 'Cinicia')
insert into credentials(id, user_id, password, role, username)values(2, 2, '$2a$10$ULskT1iK.9ffwux47Db5jOEcLO3Dm7U1CCXKQL7bIzxK64W3nIi2C', 'USER', 'damiano.cinicia@gmail.com')


select setval('users_seq', (SELECT MAX(id) FROM users));
select setval('credentials_seq', (SELECT MAX(id) FROM credentials));


INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (1, 'LAM1', 'pure nickel strip', '4.72A', '7.08A', '9.44A', 19.0, 'pure nickel strip 0.1mm x 5mm', '/images/nickel-strip-5mm-x-0-1mm.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (2, 'LAM2', 'pure nickel strip', '6.61A', '9.92A', '13.22A', 21.0, 'pure nickel strip 0.1mm x 7mm', '/images/nickel-strip-5mm-x-0-1mm.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (3, 'LAM3', 'pure nickel strip', '9.92A', '14.88A', '19.83A', 20.0, 'pure nickel strip 0.15mm x 7mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (4, 'LAM4', 'pure nickel strip', '11.33A', '17A', '22.67A', 21.0, 'pure nickel strip 0.15mm x 8mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (5, 'LAM5', 'pure nickel strip', '14.17A', '21.25A', '28.33A', 22.0, 'pure nickel strip 0.15mm x 10mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (6, 'LAM6', 'pure nickel strip', '17A', '25.5A', '34A', 24.0, 'pure nickel strip 0.15mm x 12mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (7, 'LAM7', 'pure nickel strip', '13.22A', '19.83A', '26.44A', 19.5, 'pure nickel strip 0.2mm x 7mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (8, 'LAM8', 'pure nickel strip', '18.89A', '28.33A', '37.78A', 20.0, 'pure nickel strip 0.2mm x 10mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (9, 'LAM9', 'pure nickel strip', '22.67A', '34A', '45.33A', 22.0, 'pure nickel strip 0.2mm x 12mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (10, 'LAM10', 'pure nickel strip', '47.22A', '70.83A', '94.44A', 23.0, 'pure nickel strip 0.2mm x 25mm', '/images/0.25.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (11, 'LAM11', 'pure nickel strip', '56.67A', '85A', '113.33A', 23.5, 'pure nickel strip 0.2mm x 30mm', '/images/0.25.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (12, 'LAM12', 'pure nickel strip', '94.44A', '141.67A', '188.89A', 25.0, 'pure nickel strip 0.2mm x 50mm', '/images/0.2-50.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (13, 'LAM13', 'pure nickel strip', '19.83A', '29.75A', '39.67A', 20.2, 'pure nickel strip 0.3mm x 7mm', '/images/photo2.png');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (14, 'LAM14', 'steel strip', '1A', '1.5A', '2A', 20.0, 'steel strip 0.1mm x 5mm', '/images/0.15mm-x-15mm.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (15, 'LAM15', 'steel strip', '1.5A', '2.25', '3A', 20.0, 'steel strip 0.1mm x 7mm', '/images/0.15mm-x-15mm.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (16, 'LAM16', 'steel strip', '2.3A', '3.45A', '4.6A', 21.0, 'steel strip 0.15mm x 7mm', '/images/0.15mm-x-15mm.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (17, 'LAM17', 'steel strip', '3.29A', '4.93A', '6.57A', 21.0, 'steel strip 0.15mm x 10mm', '/images/0.15mm-x-15mm.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (18, 'LAM18', 'steel strip', '3.2A', '4.8A', '6.4A', 21.0, 'steel strip 0.2mm x 7mm', '/images/0.15mm-x-15mm.jpg');
INSERT INTO lamierino (id, codice, materiale, optimal, acceptable, poor, prezzo_medio, descrizione, url_image) VALUES (19, 'LAM19', 'steel strip', '4.9A', '7.35A', '9.8A', 21.0, 'steel strip 0.3mm x 7mm', '/images/0.15mm-x-15mm.jpg');
