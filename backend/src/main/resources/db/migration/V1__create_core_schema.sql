create table app_user (
    id            bigint generated always as identity primary key,
    email         varchar(254) not null,
    password_hash varchar(100) not null,
    first_name    varchar(80)  not null,
    last_name     varchar(80)  not null,
    role          varchar(20)  not null,
    enabled       boolean      not null default true,
    created_at    timestamptz  not null default now(),
    constraint uk_app_user_email unique (email),
    constraint ck_app_user_role check (role in ('POLICYHOLDER', 'CLAIMS_HANDLER', 'ADMIN'))
);

create table insurance_contract (
    id               bigint generated always as identity primary key,
    contract_number  varchar(20)   not null,
    holder_id        bigint        not null references app_user (id),
    type             varchar(10)   not null,
    insured_object   varchar(160)  not null,
    start_date       date          not null,
    end_date         date          not null,
    terminated_on    date,
    coverage_ceiling numeric(12, 2) not null,
    deductible       numeric(10, 2) not null,
    constraint uk_contract_number unique (contract_number),
    constraint ck_contract_type check (type in ('AUTO', 'HOME')),
    constraint ck_contract_period check (end_date > start_date),
    constraint ck_contract_ceiling check (coverage_ceiling > 0),
    constraint ck_contract_deductible check (deductible >= 0)
);

create index ix_contract_holder on insurance_contract (holder_id);

create sequence claim_reference_seq;

create table claim (
    id                         bigint generated always as identity primary key,
    reference                  varchar(20)    not null,
    contract_id                bigint         not null references insurance_contract (id),
    type                       varchar(30)    not null,
    status                     varchar(30)    not null,
    incident_date              date           not null,
    description                varchar(4000)  not null,
    estimated_amount           numeric(12, 2) not null,
    assigned_handler_id        bigint references app_user (id),
    assessed_amount            numeric(12, 2),
    indemnity_amount           numeric(12, 2),
    approval_requested_by_id   bigint references app_user (id),
    approval_requested_at      timestamptz,
    declared_at                timestamptz    not null,
    status_changed_at          timestamptz    not null,
    documents_reminder_sent_at timestamptz,
    version                    bigint         not null default 0,
    constraint uk_claim_reference unique (reference),
    constraint ck_claim_status check (status in ('DECLARED', 'UNDER_REVIEW', 'DOCUMENTS_REQUESTED',
                                                 'ACCEPTED', 'REJECTED', 'INDEMNIFIED', 'CLOSED')),
    constraint ck_claim_estimated_amount check (estimated_amount > 0),
    constraint ck_claim_assessed_amount check (assessed_amount is null or assessed_amount >= 0),
    constraint ck_claim_indemnity_amount check (indemnity_amount is null or indemnity_amount >= 0),
    constraint ck_claim_approval check ((approval_requested_by_id is null) = (approval_requested_at is null))
);

create index ix_claim_contract on claim (contract_id);
create index ix_claim_assigned_handler on claim (assigned_handler_id);
-- Serves both the handler queue (filter by status) and the nightly follow-up job (status + age).
create index ix_claim_status_changed_at on claim (status, status_changed_at);

create table claim_status_change (
    id            bigint generated always as identity primary key,
    claim_id      bigint       not null references claim (id),
    from_status   varchar(30),
    to_status     varchar(30)  not null,
    changed_by_id bigint references app_user (id),
    origin        varchar(10)  not null,
    changed_at    timestamptz  not null,
    comment       varchar(1000),
    constraint ck_status_change_origin check (origin in ('USER', 'SYSTEM')),
    constraint ck_status_change_author check ((origin = 'USER') = (changed_by_id is not null))
);

create index ix_status_change_claim on claim_status_change (claim_id, changed_at);

create table claim_document (
    id             bigint generated always as identity primary key,
    claim_id       bigint       not null references claim (id),
    file_name      varchar(255) not null,
    content_type   varchar(100) not null,
    size_bytes     bigint       not null,
    storage_key    varchar(64)  not null,
    uploaded_by_id bigint       not null references app_user (id),
    uploaded_at    timestamptz  not null,
    constraint uk_claim_document_storage_key unique (storage_key),
    constraint ck_claim_document_size check (size_bytes > 0)
);

create index ix_claim_document_claim on claim_document (claim_id);
