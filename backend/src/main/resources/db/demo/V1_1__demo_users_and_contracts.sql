-- Demonstration data, loaded only when the "demo" location is enabled (see docker-compose.yml).
-- Every account uses the password documented in the README.
-- Dates are relative to the migration date so that the data set stays consistent over time.

insert into app_user (email, password_hash, first_name, last_name, role, created_at) values
    ('nathalie.fournier@horizon-assurances.example', '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Nathalie', 'Fournier', 'ADMIN',          now() - interval '420 days'),
    ('julien.mercier@horizon-assurances.example',    '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Julien',   'Mercier',  'CLAIMS_HANDLER', now() - interval '410 days'),
    ('sophie.lambert@horizon-assurances.example',    '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Sophie',   'Lambert',  'CLAIMS_HANDLER', now() - interval '380 days'),
    ('karim.benali@horizon-assurances.example',      '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Karim',    'Benali',   'CLAIMS_HANDLER', now() - interval '200 days'),
    ('claire.dubois@example.com',                    '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Claire',   'Dubois',   'POLICYHOLDER',   now() - interval '400 days'),
    ('thomas.girard@example.com',                    '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Thomas',   'Girard',   'POLICYHOLDER',   now() - interval '390 days'),
    ('amandine.roux@example.com',                    '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Amandine', 'Roux',     'POLICYHOLDER',   now() - interval '700 days'),
    ('olivier.petit@example.com',                    '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Olivier',  'Petit',    'POLICYHOLDER',   now() - interval '250 days'),
    ('leila.haddad@example.com',                     '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Leïla',    'Haddad',   'POLICYHOLDER',   now() - interval '150 days'),
    ('marc.lefevre@example.com',                     '{bcrypt}$2a$10$InKGlvuYayZ6U3tMtlhU8.tPpB6.osQEXH7EiXlNX0dnlu295QAxS', 'Marc',     'Lefèvre',  'POLICYHOLDER',   now() - interval '90 days');

insert into insurance_contract (contract_number, holder_id, type, insured_object, start_date, end_date,
                                terminated_on, coverage_ceiling, deductible)
select c.contract_number, u.id, c.type, c.insured_object, c.start_date, c.end_date, c.terminated_on,
       c.coverage_ceiling, c.deductible
from (values
    ('AUT-2025-004821', 'claire.dubois@example.com', 'AUTO', 'Peugeot 308 SW, FG-215-RT',
        current_date - 400, current_date + 330, null::date, 25000.00, 300.00),
    ('HAB-2025-011734', 'claire.dubois@example.com', 'HOME', 'Appartement T3, 14 rue des Tanneurs, 69001 Lyon',
        current_date - 380, current_date + 350, null::date, 150000.00, 250.00),
    ('AUT-2025-005317', 'thomas.girard@example.com', 'AUTO', 'Renault Clio V, GH-482-KL',
        current_date - 300, current_date + 65, null::date, 15000.00, 400.00),
    ('HAB-2025-012089', 'thomas.girard@example.com', 'HOME', 'Maison individuelle, 7 allée des Charmes, 44300 Nantes',
        current_date - 290, current_date + 75, null::date, 280000.00, 450.00),
    ('AUT-2024-002956', 'thomas.girard@example.com', 'AUTO', 'Volkswagen Golf VII, DX-903-MP',
        current_date - 650, current_date + 80, current_date - 60, 18000.00, 400.00),
    ('HAB-2024-008412', 'amandine.roux@example.com', 'HOME', 'Studio, 32 cours Victor Hugo, 33000 Bordeaux',
        current_date - 700, current_date - 335, null::date, 60000.00, 200.00),
    ('HAB-2025-013560', 'amandine.roux@example.com', 'HOME', 'Appartement T2, 5 rue Sainte-Catherine, 33000 Bordeaux',
        current_date - 330, current_date + 35, null::date, 90000.00, 200.00),
    ('AUT-2025-006140', 'olivier.petit@example.com', 'AUTO', 'Tesla Model 3, HB-127-ZS',
        current_date - 250, current_date + 115, null::date, 45000.00, 500.00),
    ('HAB-2026-000873', 'leila.haddad@example.com', 'HOME', 'Maison, 18 chemin de la Garonne, 31400 Toulouse',
        current_date - 150, current_date + 215, null::date, 300000.00, 500.00),
    ('AUT-2026-000412', 'marc.lefevre@example.com', 'AUTO', 'Citroën C4, HK-558-BN',
        current_date - 90, current_date + 275, null::date, 18000.00, 350.00)
) as c (contract_number, holder_email, type, insured_object, start_date, end_date, terminated_on,
        coverage_ceiling, deductible)
join app_user u on u.email = c.holder_email;
