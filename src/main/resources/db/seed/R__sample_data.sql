-- Made-up sample data for local development. Never put real people's data here.
-- Loaded only by the dev profile (see spring.flyway.locations in application-dev.yml).
-- Runs only on an empty database, so it never mixes with data you entered yourself.
-- Dates are relative to today, so appointments stay in the future and some vaccines are always "expiring soon".

DO $$
DECLARE
    c1 bigint; c2 bigint; c3 bigint;
    d1 bigint; d2 bigint;
    a1 bigint; a2 bigint; a3 bigint; a4 bigint;
BEGIN
    IF EXISTS (SELECT 1 FROM customer) THEN
        RAISE NOTICE 'Sample data skipped: database is not empty';
        RETURN;
    END IF;

    INSERT INTO customer (name, mp_no, mail, address, city)
    VALUES ('Test Customer One', '5550000001', 'customer1@example.com', '1 Sample Street', 'Istanbul')
    RETURNING id INTO c1;
    INSERT INTO customer (name, mp_no, mail, address, city)
    VALUES ('Test Customer Two', '5550000002', 'customer2@example.com', '2 Sample Street', 'Ankara')
    RETURNING id INTO c2;
    INSERT INTO customer (name, mp_no, mail, address, city)
    VALUES ('Test Customer Three', '5550000003', 'customer3@example.com', '3 Sample Street', 'Izmir')
    RETURNING id INTO c3;

    INSERT INTO doctor (name, mp_no, mail, address, city)
    VALUES ('Test Vet One', '5550000101', 'vet1@example.com', '10 Clinic Road', 'Istanbul')
    RETURNING id INTO d1;
    INSERT INTO doctor (name, mp_no, mail, address, city)
    VALUES ('Test Vet Two', '5550000102', 'vet2@example.com', '20 Clinic Road', 'Ankara')
    RETURNING id INTO d2;

    INSERT INTO animal (name, species, gender, color, breed, date_of_birth, customer_id)
    VALUES ('Pamuk', 'Cat', 'Female', 'White', 'Van', CURRENT_DATE - INTERVAL '3 years', c1)
    RETURNING id INTO a1;
    INSERT INTO animal (name, species, gender, color, breed, date_of_birth, customer_id)
    VALUES ('Karabas', 'Dog', 'Male', 'Black', 'Kangal', CURRENT_DATE - INTERVAL '5 years', c1)
    RETURNING id INTO a2;
    INSERT INTO animal (name, species, gender, color, breed, date_of_birth, customer_id)
    VALUES ('Boncuk', 'Cat', 'Male', 'Grey', 'British Shorthair', CURRENT_DATE - INTERVAL '1 year', c2)
    RETURNING id INTO a3;
    INSERT INTO animal (name, species, gender, color, breed, date_of_birth, customer_id)
    VALUES ('Mavis', 'Bird', 'Female', 'Blue', 'Budgerigar', CURRENT_DATE - INTERVAL '2 years', c3)
    RETURNING id INTO a4;

    INSERT INTO vaccine (name, code, protection_start_date, protection_finish_date, animal_id) VALUES
        ('Rabies',     'RAB-001', CURRENT_DATE - INTERVAL '11 months', CURRENT_DATE + INTERVAL '10 days', a1),
        ('Leukemia',   'LEU-001', CURRENT_DATE - INTERVAL '2 months',  CURRENT_DATE + INTERVAL '10 months', a1),
        ('Rabies',     'RAB-002', CURRENT_DATE - INTERVAL '6 months',  CURRENT_DATE + INTERVAL '6 months', a2),
        ('Distemper',  'DIS-001', CURRENT_DATE - INTERVAL '2 years',   CURRENT_DATE - INTERVAL '1 year', a2),
        ('Mixed',      'MIX-001', CURRENT_DATE - INTERVAL '1 month',   CURRENT_DATE + INTERVAL '20 days', a3);

    INSERT INTO available_date (date, doctor_id) VALUES
        (CURRENT_DATE + 1, d1), (CURRENT_DATE + 2, d1), (CURRENT_DATE + 7, d1),
        (CURRENT_DATE + 1, d2), (CURRENT_DATE + 3, d2);

    INSERT INTO appointment (appointment_date, animal_id, doctor_id) VALUES
        ((CURRENT_DATE + 1) + TIME '10:00', a1, d1),
        ((CURRENT_DATE + 1) + TIME '11:00', a2, d1),
        ((CURRENT_DATE + 2) + TIME '14:00', a3, d1),
        ((CURRENT_DATE + 3) + TIME '09:00', a4, d2);
END $$;
