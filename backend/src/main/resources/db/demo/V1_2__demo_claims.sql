-- Demonstration claims covering every status, including files that the nightly follow-up job
-- will remind (documents requested 17 days ago) or close (32 days ago, already reminded).

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '2253 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'GLASS_BREAKAGE', 'CLOSED', current_date - 95, 'Impact sur le pare-brise côté conducteur après projection d''un gravillon par un poids lourd sur la rocade. La fissure s''est étendue sur une trentaine de centimètres.', 620.00,
           (select id from app_user where email = 'karim.benali@horizon-assurances.example'), 580.00, 180.00,
           null, null,
           now() - interval '2253 hours', now() - interval '1789 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2025-005317'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'thomas.girard@example.com', now() - interval '2253 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'karim.benali@horizon-assurances.example', now() - interval '2203 hours', null),
    ('UNDER_REVIEW', 'ACCEPTED', 'karim.benali@horizon-assurances.example', now() - interval '2105 hours', 'Devis du réparateur agréé conforme au barème.'),
    ('ACCEPTED', 'INDEMNIFIED', 'karim.benali@horizon-assurances.example', now() - interval '1911 hours', 'Virement émis au réparateur.'),
    ('INDEMNIFIED', 'CLOSED', 'karim.benali@horizon-assurances.example', now() - interval '1789 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '9549 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'WATER_DAMAGE', 'CLOSED', current_date - 400, 'Infiltration par la fenêtre de toit après plusieurs jours de fortes pluies. Plafond taché et faux plafond de la pièce principale à remplacer.', 1100.00,
           (select id from app_user where email = 'julien.mercier@horizon-assurances.example'), 1100.00, 900.00,
           null, null,
           now() - interval '9549 hours', now() - interval '8869 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2024-008412'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'amandine.roux@example.com', now() - interval '9549 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'julien.mercier@horizon-assurances.example', now() - interval '9475 hours', null),
    ('UNDER_REVIEW', 'ACCEPTED', 'julien.mercier@horizon-assurances.example', now() - interval '9233 hours', 'Rapport de l''expert reçu, dommages confirmés.'),
    ('ACCEPTED', 'INDEMNIFIED', 'julien.mercier@horizon-assurances.example', now() - interval '9111 hours', null),
    ('INDEMNIFIED', 'CLOSED', 'julien.mercier@horizon-assurances.example', now() - interval '8869 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '4989 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'GLASS_BREAKAGE', 'CLOSED', current_date - 210, 'Baie vitrée du salon fissurée par la chute d''une branche lors d''un coup de vent. Vitrier contacté, devis joint.', 480.00,
           (select id from app_user where email = 'sophie.lambert@horizon-assurances.example'), 455.00, 205.00,
           null, null,
           now() - interval '4989 hours', now() - interval '4549 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2025-011734'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'claire.dubois@example.com', now() - interval '4989 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'sophie.lambert@horizon-assurances.example', now() - interval '4939 hours', null),
    ('UNDER_REVIEW', 'ACCEPTED', 'sophie.lambert@horizon-assurances.example', now() - interval '4793 hours', null),
    ('ACCEPTED', 'INDEMNIFIED', 'sophie.lambert@horizon-assurances.example', now() - interval '4671 hours', null),
    ('INDEMNIFIED', 'CLOSED', 'sophie.lambert@horizon-assurances.example', now() - interval '4549 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '3573 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'GLASS_BREAKAGE', 'CLOSED', current_date - 150, 'Vitre arrière gauche brisée lors d''une tentative de vol, rien n''a été dérobé dans l''habitacle. Dépôt de plainte effectué.', 1250.00,
           (select id from app_user where email = 'karim.benali@horizon-assurances.example'), 1250.00, 750.00,
           null, null,
           now() - interval '3573 hours', now() - interval '3109 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2025-006140'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'olivier.petit@example.com', now() - interval '3573 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'karim.benali@horizon-assurances.example', now() - interval '3523 hours', null),
    ('UNDER_REVIEW', 'ACCEPTED', 'karim.benali@horizon-assurances.example', now() - interval '3353 hours', null),
    ('ACCEPTED', 'INDEMNIFIED', 'karim.benali@horizon-assurances.example', now() - interval '3231 hours', null),
    ('INDEMNIFIED', 'CLOSED', 'karim.benali@horizon-assurances.example', now() - interval '3109 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '3069 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'WATER_DAMAGE', 'INDEMNIFIED', current_date - 130, 'Rupture du groupe de sécurité du chauffe-eau dans le cellier. Placo et revêtement de sol endommagés sur environ 8 m².', 2600.00,
           (select id from app_user where email = 'julien.mercier@horizon-assurances.example'), 2300.00, 1800.00,
           null, null,
           now() - interval '3069 hours', now() - interval '2387 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2026-000873'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'leila.haddad@example.com', now() - interval '3069 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'julien.mercier@horizon-assurances.example', now() - interval '3019 hours', null),
    ('UNDER_REVIEW', 'DOCUMENTS_REQUESTED', 'julien.mercier@horizon-assurances.example', now() - interval '2873 hours', 'Merci de transmettre la facture d''intervention du plombier.'),
    ('DOCUMENTS_REQUESTED', 'UNDER_REVIEW', 'leila.haddad@example.com', now() - interval '2727 hours', 'Facture du plombier ajoutée au dossier.'),
    ('UNDER_REVIEW', 'ACCEPTED', 'julien.mercier@horizon-assurances.example', now() - interval '2629 hours', null),
    ('ACCEPTED', 'INDEMNIFIED', 'julien.mercier@horizon-assurances.example', now() - interval '2387 hours', 'Virement émis sur le compte de l''assurée.')
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '2373 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'VEHICLE_THEFT', 'CLOSED', current_date - 100, 'Véhicule volé dans la nuit devant le domicile. Plainte déposée le lendemain matin, les deux clés sont en ma possession.', 14500.00,
           (select id from app_user where email = 'sophie.lambert@horizon-assurances.example'), 13800.00, 13400.00,
           null, null,
           now() - interval '2373 hours', now() - interval '1549 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2024-002956'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'thomas.girard@example.com', now() - interval '2373 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'sophie.lambert@horizon-assurances.example', now() - interval '2323 hours', null),
    ('UNDER_REVIEW', 'ACCEPTED', 'julien.mercier@horizon-assurances.example', now() - interval '1913 hours', 'Acceptation validée en second regard, proposée par Sophie Lambert.'),
    ('ACCEPTED', 'INDEMNIFIED', 'sophie.lambert@horizon-assurances.example', now() - interval '1671 hours', null),
    ('INDEMNIFIED', 'CLOSED', 'sophie.lambert@horizon-assurances.example', now() - interval '1549 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '1629 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'VANDALISM', 'CLOSED', current_date - 70, 'Carrosserie rayée sur toute la longueur côté passager, constatée au matin sur le parking de la résidence.', 1200.00,
           (select id from app_user where email = 'sophie.lambert@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '1629 hours', now() - interval '1383 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2025-006140'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'olivier.petit@example.com', now() - interval '1629 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'sophie.lambert@horizon-assurances.example', now() - interval '1579 hours', null),
    ('UNDER_REVIEW', 'REJECTED', 'sophie.lambert@horizon-assurances.example', now() - interval '1433 hours', 'Les rayures sont antérieures à la souscription d''après le rapport d''expertise.'),
    ('REJECTED', 'CLOSED', 'sophie.lambert@horizon-assurances.example', now() - interval '1383 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '1053 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'VANDALISM', 'REJECTED', current_date - 45, 'Rétroviseur extérieur droit arraché pendant la nuit, véhicule stationné dans la rue. Aucun témoin.', 260.00,
           (select id from app_user where email = 'sophie.lambert@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '1053 hours', now() - interval '905 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2025-004821'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'claire.dubois@example.com', now() - interval '1053 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'sophie.lambert@horizon-assurances.example', now() - interval '1003 hours', null),
    ('UNDER_REVIEW', 'REJECTED', 'sophie.lambert@horizon-assurances.example', now() - interval '905 hours', 'Le montant des dommages est inférieur à la franchise contractuelle de 300 €.')
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '1173 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'FIRE', 'ACCEPTED', current_date - 50, 'Départ de feu dans la cuisine suite à un court-circuit de la hotte. Cuisine détruite, suie dans le séjour. Intervention des pompiers, rapport d''intervention disponible.', 45000.00,
           (select id from app_user where email = 'karim.benali@horizon-assurances.example'), 42000.00, 41500.00,
           null, null,
           now() - interval '1173 hours', now() - interval '713 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2026-000873'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'leila.haddad@example.com', now() - interval '1173 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'karim.benali@horizon-assurances.example', now() - interval '1123 hours', null),
    ('UNDER_REVIEW', 'ACCEPTED', 'sophie.lambert@horizon-assurances.example', now() - interval '713 hours', 'Acceptation validée en second regard, proposée par Karim Benali.')
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '933 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'BURGLARY', 'DOCUMENTS_REQUESTED', current_date - 40, 'Cambriolage pendant un week-end d''absence, porte d''entrée forcée. Ordinateur portable, appareil photo et bijoux dérobés. Plainte déposée au commissariat.', 2900.00,
           (select id from app_user where email = 'julien.mercier@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '933 hours', now() - interval '761 hours', now() - interval '403 hours'
    from insurance_contract ct where ct.contract_number = 'HAB-2025-013560'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'amandine.roux@example.com', now() - interval '933 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'julien.mercier@horizon-assurances.example', now() - interval '883 hours', null),
    ('UNDER_REVIEW', 'DOCUMENTS_REQUESTED', 'julien.mercier@horizon-assurances.example', now() - interval '761 hours', 'Merci de joindre le récépissé de dépôt de plainte et les factures des objets volés.')
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '573 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'STORM', 'DOCUMENTS_REQUESTED', current_date - 25, 'Tempête dans la nuit : une vingtaine de tuiles arrachées et une gouttière tombée sur la terrasse. Bâche posée en urgence par un couvreur.', 6200.00,
           (select id from app_user where email = 'sophie.lambert@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '573 hours', now() - interval '401 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2025-012089'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'thomas.girard@example.com', now() - interval '573 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'sophie.lambert@horizon-assurances.example', now() - interval '523 hours', null),
    ('UNDER_REVIEW', 'DOCUMENTS_REQUESTED', 'sophie.lambert@horizon-assurances.example', now() - interval '401 hours', 'Merci de transmettre le devis du couvreur et des photos de la toiture.')
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '453 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'GLASS_BREAKAGE', 'UNDER_REVIEW', current_date - 20, 'Impact de gravillon sur l''autoroute A7, fissure d''une vingtaine de centimètres sur le pare-brise.', 390.00,
           (select id from app_user where email = 'karim.benali@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '453 hours', now() - interval '355 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2026-000412'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'marc.lefevre@example.com', now() - interval '453 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'karim.benali@horizon-assurances.example', now() - interval '355 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '261 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'WATER_DAMAGE', 'UNDER_REVIEW', current_date - 12, 'Fuite sur la colonne d''eau de l''immeuble. Infiltration dans la salle de bains et le couloir, peinture et parquet à reprendre. Le syndic a été prévenu.', 3400.00,
           (select id from app_user where email = 'julien.mercier@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '261 hours', now() - interval '211 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2025-011734'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'claire.dubois@example.com', now() - interval '261 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'julien.mercier@horizon-assurances.example', now() - interval '211 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '189 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'COLLISION', 'UNDER_REVIEW', current_date - 9, 'Collision avec un véhicule ayant franchi un feu rouge à une intersection. Face avant enfoncée, airbags déclenchés, véhicule remorqué au garage.', 19000.00,
           (select id from app_user where email = 'julien.mercier@horizon-assurances.example'), 18500.00, 18000.00,
           (select id from app_user where email = 'julien.mercier@horizon-assurances.example'), now() - interval '43 hours',
           now() - interval '189 hours', now() - interval '139 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2025-006140'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'olivier.petit@example.com', now() - interval '189 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'julien.mercier@horizon-assurances.example', now() - interval '139 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '189 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'WATER_DAMAGE', 'DOCUMENTS_REQUESTED', current_date - 9, 'Rupture d''un flexible sous l''évier de la cuisine, meuble bas et plinthes gorgés d''eau.', 1750.00,
           (select id from app_user where email = 'karim.benali@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '189 hours', now() - interval '113 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2025-012089'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'thomas.girard@example.com', now() - interval '189 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'karim.benali@horizon-assurances.example', now() - interval '163 hours', null),
    ('UNDER_REVIEW', 'DOCUMENTS_REQUESTED', 'karim.benali@horizon-assurances.example', now() - interval '113 hours', 'Merci d''envoyer des photos des dégâts et le devis du cuisiniste.')
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '117 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'BURGLARY', 'UNDER_REVIEW', current_date - 6, 'Tentative d''effraction par la baie vitrée : vitrage et volet roulant endommagés, rien n''a été dérobé.', 5200.00,
           (select id from app_user where email = 'sophie.lambert@horizon-assurances.example'), null, null,
           null, null,
           now() - interval '117 hours', now() - interval '91 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2026-000873'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'leila.haddad@example.com', now() - interval '117 hours', null),
    ('DECLARED', 'UNDER_REVIEW', 'sophie.lambert@horizon-assurances.example', now() - interval '91 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '69 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'WATER_DAMAGE', 'DECLARED', current_date - 3, 'Fuite de la machine à laver pendant la nuit, parquet de la pièce principale gondolé sur plusieurs lames.', 850.00,
           null, null, null,
           null, null,
           now() - interval '69 hours', now() - interval '69 hours', null
    from insurance_contract ct where ct.contract_number = 'HAB-2025-013560'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'amandine.roux@example.com', now() - interval '69 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '45 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'COLLISION', 'DECLARED', current_date - 3, 'Accrochage en marche arrière sur le parking d''un centre commercial. Pare-chocs arrière et feu gauche endommagés, constat amiable signé avec l''autre conducteur.', 1850.00,
           null, null, null,
           null, null,
           now() - interval '45 hours', now() - interval '45 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2025-004821'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'claire.dubois@example.com', now() - interval '45 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;

with new_claim as (
    insert into claim (reference, contract_id, type, status, incident_date, description, estimated_amount,
                       assigned_handler_id, assessed_amount, indemnity_amount, approval_requested_by_id,
                       approval_requested_at, declared_at, status_changed_at, documents_reminder_sent_at)
    select 'SIN-' || extract(year from now() - interval '5 hours')::int || '-' || lpad(nextval('claim_reference_seq')::text, 6, '0'),
           ct.id, 'COLLISION', 'DECLARED', current_date - 1, 'Choc avant contre un poteau en manœuvrant dans un parking souterrain. Calandre et capot enfoncés.', 2400.00,
           null, null, null,
           null, null,
           now() - interval '5 hours', now() - interval '5 hours', null
    from insurance_contract ct where ct.contract_number = 'AUT-2026-000412'
    returning id)
insert into claim_status_change (claim_id, from_status, to_status, changed_by_id, origin, changed_at, comment)
select new_claim.id, h.from_status, h.to_status, u.id, 'USER', h.changed_at, h.comment
from new_claim
cross join (values
    (null, 'DECLARED', 'marc.lefevre@example.com', now() - interval '5 hours', null)
) as h (from_status, to_status, email, changed_at, comment)
join app_user u on u.email = h.email;
