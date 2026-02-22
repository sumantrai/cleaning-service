-- ============================================================
-- V2: Seed Data — Vehicles + Cleaners (Flyway-safe)
-- ============================================================

INSERT INTO vehicles (name, license_plate) VALUES
    ('Vehicle Alpha',   'CS-001-A'),
    ('Vehicle Bravo',   'CS-002-B'),
    ('Vehicle Charlie', 'CS-003-C'),
    ('Vehicle Delta',   'CS-004-D'),
    ('Vehicle Echo',    'CS-005-E');

-- ============================================================
-- Cleaners mapped via vehicle lookup (NO HARDCODED IDS)
-- ============================================================

INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Alice Johnson','alice.johnson@cleanpro.com','+1-555-0101', id FROM vehicles WHERE license_plate='CS-001-A';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Bob Martinez','bob.martinez@cleanpro.com','+1-555-0102', id FROM vehicles WHERE license_plate='CS-001-A';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Carol White','carol.white@cleanpro.com','+1-555-0103', id FROM vehicles WHERE license_plate='CS-001-A';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'David Brown','david.brown@cleanpro.com','+1-555-0104', id FROM vehicles WHERE license_plate='CS-001-A';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Eve Wilson','eve.wilson@cleanpro.com','+1-555-0105', id FROM vehicles WHERE license_plate='CS-001-A';


INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Frank Davis','frank.davis@cleanpro.com','+1-555-0201', id FROM vehicles WHERE license_plate='CS-002-B';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Grace Miller','grace.miller@cleanpro.com','+1-555-0202', id FROM vehicles WHERE license_plate='CS-002-B';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Henry Taylor','henry.taylor@cleanpro.com','+1-555-0203', id FROM vehicles WHERE license_plate='CS-002-B';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Iris Anderson','iris.anderson@cleanpro.com','+1-555-0204', id FROM vehicles WHERE license_plate='CS-002-B';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Jack Thomas','jack.thomas@cleanpro.com','+1-555-0205', id FROM vehicles WHERE license_plate='CS-002-B';


INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Karen Jackson','karen.jackson@cleanpro.com','+1-555-0301', id FROM vehicles WHERE license_plate='CS-003-C';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Liam Harris','liam.harris@cleanpro.com','+1-555-0302', id FROM vehicles WHERE license_plate='CS-003-C';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Mia Martin','mia.martin@cleanpro.com','+1-555-0303', id FROM vehicles WHERE license_plate='CS-003-C';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Noah Garcia','noah.garcia@cleanpro.com','+1-555-0304', id FROM vehicles WHERE license_plate='CS-003-C';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Olivia Lee','olivia.lee@cleanpro.com','+1-555-0305', id FROM vehicles WHERE license_plate='CS-003-C';


INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Peter Walker','peter.walker@cleanpro.com','+1-555-0401', id FROM vehicles WHERE license_plate='CS-004-D';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Quinn Hall','quinn.hall@cleanpro.com','+1-555-0402', id FROM vehicles WHERE license_plate='CS-004-D';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Rachel Allen','rachel.allen@cleanpro.com','+1-555-0403', id FROM vehicles WHERE license_plate='CS-004-D';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Sam Young','sam.young@cleanpro.com','+1-555-0404', id FROM vehicles WHERE license_plate='CS-004-D';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Tina King','tina.king@cleanpro.com','+1-555-0405', id FROM vehicles WHERE license_plate='CS-004-D';


INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Uma Scott','uma.scott@cleanpro.com','+1-555-0501', id FROM vehicles WHERE license_plate='CS-005-E';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Victor Green','victor.green@cleanpro.com','+1-555-0502', id FROM vehicles WHERE license_plate='CS-005-E';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Wendy Adams','wendy.adams@cleanpro.com','+1-555-0503', id FROM vehicles WHERE license_plate='CS-005-E';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Xavier Baker','xavier.baker@cleanpro.com','+1-555-0504', id FROM vehicles WHERE license_plate='CS-005-E';
INSERT INTO cleaners (name, email, phone, vehicle_id)
SELECT 'Yara Nelson','yara.nelson@cleanpro.com','+1-555-0505', id FROM vehicles WHERE license_plate='CS-005-E';