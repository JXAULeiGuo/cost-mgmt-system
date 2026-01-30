-- V1__init.sql
-- PostgreSQL 14+ recommended
-- Flyway baseline migration for Cost Management System (MVP)

BEGIN;

-- -------------------------------------------------------------------
-- Extensions
-- -------------------------------------------------------------------
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- -------------------------------------------------------------------
-- Utility: updated_at trigger
-- -------------------------------------------------------------------
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
  NEW.updated_at = NOW();
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- -------------------------------------------------------------------
-- Base tables: org / user / rbac
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS org (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  name            varchar(200) NOT NULL,
  status          varchar(20)  NOT NULL DEFAULT 'ACTIVE',
  created_at      timestamptz  NOT NULL DEFAULT NOW(),
  updated_at      timestamptz  NOT NULL DEFAULT NOW(),
  CONSTRAINT org_status_chk CHECK (status IN ('ACTIVE','DISABLED'))
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_org_name ON org(name);

-- NOTE: "user" is reserved-ish in SQL contexts, use app_user
CREATE TABLE IF NOT EXISTS app_user (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  username        varchar(100) NOT NULL,
  password_hash   varchar(200) NULL,
  display_name    varchar(200) NOT NULL,
  email           varchar(200) NULL,
  status          varchar(20)  NOT NULL DEFAULT 'ACTIVE',
  created_at      timestamptz  NOT NULL DEFAULT NOW(),
  updated_at      timestamptz  NOT NULL DEFAULT NOW(),
  CONSTRAINT user_status_chk CHECK (status IN ('ACTIVE','DISABLED'))
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_user_org_username ON app_user(org_id, username);
CREATE INDEX IF NOT EXISTS ix_user_org_id ON app_user(org_id);

CREATE TABLE IF NOT EXISTS role (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  name            varchar(100) NOT NULL,
  created_at      timestamptz  NOT NULL DEFAULT NOW(),
  updated_at      timestamptz  NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_role_org_name ON role(org_id, name);

CREATE TABLE IF NOT EXISTS permission (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  code            varchar(80)  NOT NULL,
  name            varchar(200) NOT NULL,
  created_at      timestamptz  NOT NULL DEFAULT NOW(),
  updated_at      timestamptz  NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_permission_code ON permission(code);

CREATE TABLE IF NOT EXISTS role_permission (
  role_id         uuid NOT NULL REFERENCES role(id) ON DELETE CASCADE,
  permission_id   uuid NOT NULL REFERENCES permission(id) ON DELETE CASCADE,
  PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE IF NOT EXISTS user_role (
  user_id         uuid NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
  role_id         uuid NOT NULL REFERENCES role(id) ON DELETE CASCADE,
  PRIMARY KEY (user_id, role_id)
);

-- updated_at triggers
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_org_updated_at') THEN
    CREATE TRIGGER trg_org_updated_at BEFORE UPDATE ON org
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_user_updated_at') THEN
    CREATE TRIGGER trg_user_updated_at BEFORE UPDATE ON app_user
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_role_updated_at') THEN
    CREATE TRIGGER trg_role_updated_at BEFORE UPDATE ON role
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_permission_updated_at') THEN
    CREATE TRIGGER trg_permission_updated_at BEFORE UPDATE ON permission
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Project / Section / Member
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS project (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  code            varchar(80)  NOT NULL,
  name            varchar(200) NOT NULL,
  location        varchar(200) NULL,
  owner_unit      varchar(200) NULL,
  contractor_unit varchar(200) NULL,
  start_date      date NULL,
  end_date        date NULL,
  status          varchar(20) NOT NULL DEFAULT 'ACTIVE',
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW(),
  CONSTRAINT project_status_chk CHECK (status IN ('ACTIVE','CLOSED','ARCHIVED'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_project_org_code ON project(org_id, code);
CREATE INDEX IF NOT EXISTS ix_project_org_id ON project(org_id);

CREATE TABLE IF NOT EXISTS section (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id      uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  code            varchar(80)  NOT NULL,
  name            varchar(200) NOT NULL,
  status          varchar(20)  NOT NULL DEFAULT 'ACTIVE',
  created_at      timestamptz  NOT NULL DEFAULT NOW(),
  updated_at      timestamptz  NOT NULL DEFAULT NOW(),
  CONSTRAINT section_status_chk CHECK (status IN ('ACTIVE','CLOSED','ARCHIVED'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_section_project_code ON section(project_id, code);
CREATE INDEX IF NOT EXISTS ix_section_project_id ON section(project_id);

CREATE TABLE IF NOT EXISTS project_member (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id      uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  user_id         uuid NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
  role_in_project varchar(50) NOT NULL, -- PM/QS/FIN/AUDIT/...
  data_scope      varchar(30) NOT NULL DEFAULT 'SECTION_ALL', -- SECTION_ALL / SECTION_LIST
  section_ids     uuid[] NULL, -- when SECTION_LIST, store allowed section ids
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW(),
  CONSTRAINT member_scope_chk CHECK (data_scope IN ('SECTION_ALL','SECTION_LIST'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_member_project_user ON project_member(project_id, user_id);
CREATE INDEX IF NOT EXISTS ix_member_user ON project_member(user_id);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_project_updated_at') THEN
    CREATE TRIGGER trg_project_updated_at BEFORE UPDATE ON project
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_section_updated_at') THEN
    CREATE TRIGGER trg_section_updated_at BEFORE UPDATE ON section
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_member_updated_at') THEN
    CREATE TRIGGER trg_member_updated_at BEFORE UPDATE ON project_member
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Master data: cost_code / resource / price / fee_rule / tax_rule
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cost_code (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  code            varchar(80)  NOT NULL,
  name            varchar(200) NOT NULL,
  parent_code     varchar(80)  NULL,
  level           int NOT NULL DEFAULT 1,
  is_enabled      boolean NOT NULL DEFAULT true,
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_cost_code_org_code ON cost_code(org_id, code);
CREATE INDEX IF NOT EXISTS ix_cost_code_org_parent ON cost_code(org_id, parent_code);

CREATE TABLE IF NOT EXISTS resource (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  type            varchar(20) NOT NULL, -- LABOR/MATERIAL/MACHINE
  code            varchar(80) NOT NULL,
  name            varchar(200) NOT NULL,
  spec            varchar(200) NULL,
  unit            varchar(50)  NOT NULL,
  is_enabled      boolean NOT NULL DEFAULT true,
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW(),
  CONSTRAINT resource_type_chk CHECK (type IN ('LABOR','MATERIAL','MACHINE'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_resource_org_code ON resource(org_id, code);
CREATE INDEX IF NOT EXISTS ix_resource_org_type ON resource(org_id, type);

CREATE TABLE IF NOT EXISTS price_book (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  region          varchar(200) NOT NULL,
  price_month     varchar(7)   NOT NULL, -- YYYY-MM
  source          varchar(20)  NOT NULL, -- INFO/CONTRACT/INQUIRY/MANUAL
  currency        varchar(10)  NOT NULL DEFAULT 'CNY',
  created_at      timestamptz  NOT NULL DEFAULT NOW(),
  updated_at      timestamptz  NOT NULL DEFAULT NOW(),
  CONSTRAINT price_source_chk CHECK (source IN ('INFO','CONTRACT','INQUIRY','MANUAL'))
);
CREATE INDEX IF NOT EXISTS ix_price_book_org_month ON price_book(org_id, price_month);

CREATE TABLE IF NOT EXISTS price_item (
  id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  price_book_id         uuid NOT NULL REFERENCES price_book(id) ON DELETE CASCADE,
  resource_id           uuid NOT NULL REFERENCES resource(id),
  unit_price_excl_tax   numeric(18,2) NOT NULL,
  tax_rate              numeric(6,4)  NOT NULL DEFAULT 0,
  unit_price_incl_tax   numeric(18,2) NOT NULL,
  created_at            timestamptz   NOT NULL DEFAULT NOW(),
  updated_at            timestamptz   NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_price_item_book_resource ON price_item(price_book_id, resource_id);
CREATE INDEX IF NOT EXISTS ix_price_item_resource ON price_item(resource_id);

CREATE TABLE IF NOT EXISTS fee_rule (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  name            varchar(200) NOT NULL,
  rule_json       jsonb NOT NULL,
  is_enabled      boolean NOT NULL DEFAULT true,
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS ix_fee_rule_org_enabled ON fee_rule(org_id, is_enabled);

CREATE TABLE IF NOT EXISTS tax_rule (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  name            varchar(200) NOT NULL,
  tax_rate        numeric(6,4) NOT NULL DEFAULT 0,
  is_enabled      boolean NOT NULL DEFAULT true,
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS ix_tax_rule_org_enabled ON tax_rule(org_id, is_enabled);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_cost_code_updated_at') THEN
    CREATE TRIGGER trg_cost_code_updated_at BEFORE UPDATE ON cost_code
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_resource_updated_at') THEN
    CREATE TRIGGER trg_resource_updated_at BEFORE UPDATE ON resource
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_price_book_updated_at') THEN
    CREATE TRIGGER trg_price_book_updated_at BEFORE UPDATE ON price_book
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_price_item_updated_at') THEN
    CREATE TRIGGER trg_price_item_updated_at BEFORE UPDATE ON price_item
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_fee_rule_updated_at') THEN
    CREATE TRIGGER trg_fee_rule_updated_at BEFORE UPDATE ON fee_rule
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_tax_rule_updated_at') THEN
    CREATE TRIGGER trg_tax_rule_updated_at BEFORE UPDATE ON tax_rule
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- BOQ (清单) / Pricing
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS boq_version (
  id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id         uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  section_id         uuid NOT NULL REFERENCES section(id) ON DELETE CASCADE,
  version_no         varchar(40) NOT NULL, -- V1/V2
  name               varchar(200) NOT NULL,
  status             varchar(20) NOT NULL DEFAULT 'DRAFT',
  fee_rule_id        uuid NULL REFERENCES fee_rule(id),
  tax_rule_id        uuid NULL REFERENCES tax_rule(id),
  currency           varchar(10) NOT NULL DEFAULT 'CNY',

  total_excl_tax     numeric(18,2) NOT NULL DEFAULT 0,
  tax_amount         numeric(18,2) NOT NULL DEFAULT 0,
  total_incl_tax     numeric(18,2) NOT NULL DEFAULT 0,

  submitted_at       timestamptz NULL,
  approved_at        timestamptz NULL,
  locked_at          timestamptz NULL,

  snapshot_json      jsonb NULL,
  snapshot_hash      varchar(128) NULL,
  snapshot_by        uuid NULL REFERENCES app_user(id),

  created_by         uuid NULL REFERENCES app_user(id),
  created_at         timestamptz NOT NULL DEFAULT NOW(),
  updated_at         timestamptz NOT NULL DEFAULT NOW(),

  CONSTRAINT boq_status_chk CHECK (status IN ('DRAFT','IN_REVIEW','APPROVED','LOCKED'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_boq_version_section_no ON boq_version(section_id, version_no);
CREATE INDEX IF NOT EXISTS ix_boq_version_project_section ON boq_version(project_id, section_id);
CREATE INDEX IF NOT EXISTS ix_boq_version_status ON boq_version(status);

CREATE TABLE IF NOT EXISTS boq_item (
  id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  boq_version_id     uuid NOT NULL REFERENCES boq_version(id) ON DELETE CASCADE,
  parent_id          uuid NULL REFERENCES boq_item(id) ON DELETE SET NULL,

  item_code          varchar(80)  NOT NULL,
  item_name          varchar(400) NOT NULL,
  item_type          varchar(20)  NOT NULL DEFAULT 'BOQ', -- BOQ/MEASURE/OTHER/FEE/TAX
  unit               varchar(50)  NOT NULL,
  quantity           numeric(18,4) NOT NULL DEFAULT 0,

  unit_price_excl_tax numeric(18,4) NOT NULL DEFAULT 0,
  amount_excl_tax     numeric(18,2)  NOT NULL DEFAULT 0,
  tax_rate            numeric(6,4)   NOT NULL DEFAULT 0,
  tax_amount          numeric(18,2)  NOT NULL DEFAULT 0,
  amount_incl_tax     numeric(18,2)  NOT NULL DEFAULT 0,

  cost_code          varchar(80) NULL,
  remark             varchar(500) NULL,

  created_at         timestamptz NOT NULL DEFAULT NOW(),
  updated_at         timestamptz NOT NULL DEFAULT NOW(),

  CONSTRAINT boq_item_type_chk CHECK (item_type IN ('BOQ','MEASURE','OTHER','FEE','TAX'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_boq_item_version_code ON boq_item(boq_version_id, item_code);
CREATE INDEX IF NOT EXISTS ix_boq_item_version_parent ON boq_item(boq_version_id, parent_id);
CREATE INDEX IF NOT EXISTS ix_boq_item_cost_code ON boq_item(cost_code);

CREATE TABLE IF NOT EXISTS boq_resource_line (
  id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  boq_item_id        uuid NOT NULL REFERENCES boq_item(id) ON DELETE CASCADE,
  resource_id        uuid NOT NULL REFERENCES resource(id),

  consume_qty        numeric(18,6) NOT NULL DEFAULT 0,
  unit_price_excl_tax numeric(18,4) NOT NULL DEFAULT 0,
  amount_excl_tax     numeric(18,2)  NOT NULL DEFAULT 0,

  price_source       varchar(20) NOT NULL DEFAULT 'MANUAL', -- PRICE_BOOK/MANUAL
  price_ref_id       uuid NULL, -- price_item.id when PRICE_BOOK
  remark             varchar(500) NULL,

  created_at         timestamptz NOT NULL DEFAULT NOW(),
  updated_at         timestamptz NOT NULL DEFAULT NOW(),
  CONSTRAINT boq_line_price_source_chk CHECK (price_source IN ('PRICE_BOOK','MANUAL'))
);
CREATE INDEX IF NOT EXISTS ix_boq_line_item ON boq_resource_line(boq_item_id);
CREATE INDEX IF NOT EXISTS ix_boq_line_resource ON boq_resource_line(resource_id);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_boq_version_updated_at') THEN
    CREATE TRIGGER trg_boq_version_updated_at BEFORE UPDATE ON boq_version
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_boq_item_updated_at') THEN
    CREATE TRIGGER trg_boq_item_updated_at BEFORE UPDATE ON boq_item
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_boq_line_updated_at') THEN
    CREATE TRIGGER trg_boq_line_updated_at BEFORE UPDATE ON boq_resource_line
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Contract
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS contract (
  id                uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id         uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  section_id         uuid NOT NULL REFERENCES section(id) ON DELETE CASCADE,

  contract_no        varchar(100) NOT NULL,
  name               varchar(200) NOT NULL,
  party_a            varchar(200) NULL,
  party_b            varchar(200) NULL,

  pricing_mode       varchar(20) NOT NULL DEFAULT 'UNIT_PRICE', -- LUMP_SUM/UNIT_PRICE
  tax_included       boolean NOT NULL DEFAULT true,
  tax_rate           numeric(6,4) NOT NULL DEFAULT 0,

  amount_excl_tax    numeric(18,2) NOT NULL DEFAULT 0,
  tax_amount         numeric(18,2) NOT NULL DEFAULT 0,
  amount_incl_tax    numeric(18,2) NOT NULL DEFAULT 0,

  sign_date          date NULL,
  start_date         date NULL,
  end_date           date NULL,

  status             varchar(20) NOT NULL DEFAULT 'DRAFT', -- DRAFT/IN_REVIEW/APPROVED/ARCHIVED
  remark             varchar(500) NULL,

  snapshot_json      jsonb NULL,
  snapshot_hash      varchar(128) NULL,

  created_by         uuid NULL REFERENCES app_user(id),
  created_at         timestamptz NOT NULL DEFAULT NOW(),
  updated_at         timestamptz NOT NULL DEFAULT NOW(),

  CONSTRAINT contract_status_chk CHECK (status IN ('DRAFT','IN_REVIEW','APPROVED','ARCHIVED')),
  CONSTRAINT contract_pricing_mode_chk CHECK (pricing_mode IN ('LUMP_SUM','UNIT_PRICE'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_contract_section_no ON contract(section_id, contract_no);
CREATE INDEX IF NOT EXISTS ix_contract_project_section ON contract(project_id, section_id);
CREATE INDEX IF NOT EXISTS ix_contract_status ON contract(status);

CREATE TABLE IF NOT EXISTS contract_item (
  id                 uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  contract_id         uuid NOT NULL REFERENCES contract(id) ON DELETE CASCADE,
  ref_boq_item_id     uuid NULL REFERENCES boq_item(id),

  item_code           varchar(80)  NOT NULL,
  item_name           varchar(400) NOT NULL,
  unit                varchar(50)  NOT NULL,

  quantity            numeric(18,4) NOT NULL DEFAULT 0,
  unit_price_excl_tax numeric(18,4) NOT NULL DEFAULT 0,
  amount_excl_tax     numeric(18,2)  NOT NULL DEFAULT 0,
  tax_rate            numeric(6,4)   NOT NULL DEFAULT 0,
  tax_amount          numeric(18,2)  NOT NULL DEFAULT 0,
  amount_incl_tax     numeric(18,2)  NOT NULL DEFAULT 0,

  cost_code           varchar(80) NULL,
  remark              varchar(500) NULL,

  created_at          timestamptz NOT NULL DEFAULT NOW(),
  updated_at          timestamptz NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_contract_item_code ON contract_item(contract_id, item_code);
CREATE INDEX IF NOT EXISTS ix_contract_item_ref_boq ON contract_item(ref_boq_item_id);
CREATE INDEX IF NOT EXISTS ix_contract_item_cost_code ON contract_item(cost_code);

CREATE TABLE IF NOT EXISTS payment_term (
  id                   uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  contract_id           uuid NOT NULL REFERENCES contract(id) ON DELETE CASCADE,
  advance_rate          numeric(6,4) NOT NULL DEFAULT 0,
  retention_rate        numeric(6,4) NOT NULL DEFAULT 0,
  advance_deduct_rate   numeric(6,4) NOT NULL DEFAULT 0,
  term_json             jsonb NULL,
  created_at            timestamptz NOT NULL DEFAULT NOW(),
  updated_at            timestamptz NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_payment_term_contract ON payment_term(contract_id);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_contract_updated_at') THEN
    CREATE TRIGGER trg_contract_updated_at BEFORE UPDATE ON contract
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_contract_item_updated_at') THEN
    CREATE TRIGGER trg_contract_item_updated_at BEFORE UPDATE ON contract_item
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_payment_term_updated_at') THEN
    CREATE TRIGGER trg_payment_term_updated_at BEFORE UPDATE ON payment_term
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Variation (变更)
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS variation (
  id                   uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id            uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  section_id            uuid NOT NULL REFERENCES section(id) ON DELETE CASCADE,
  contract_id           uuid NULL REFERENCES contract(id) ON DELETE SET NULL,

  variation_no          varchar(100) NOT NULL,
  title                varchar(200) NOT NULL,
  reason               varchar(500) NULL,
  type                 varchar(20) NOT NULL DEFAULT 'OTHERS', -- DESIGN/SITE/CLAIM/OTHERS

  status               varchar(20) NOT NULL DEFAULT 'DRAFT',
  amount_delta_excl_tax numeric(18,2) NOT NULL DEFAULT 0,
  tax_amount           numeric(18,2) NOT NULL DEFAULT 0,
  amount_delta_incl_tax numeric(18,2) NOT NULL DEFAULT 0,

  created_by           uuid NULL REFERENCES app_user(id),
  submitted_at         timestamptz NULL,
  approved_at          timestamptz NULL,

  snapshot_json        jsonb NULL,
  snapshot_hash        varchar(128) NULL,

  created_at           timestamptz NOT NULL DEFAULT NOW(),
  updated_at           timestamptz NOT NULL DEFAULT NOW(),

  CONSTRAINT variation_status_chk CHECK (status IN ('DRAFT','IN_REVIEW','APPROVED','REJECTED','VOID')),
  CONSTRAINT variation_type_chk CHECK (type IN ('DESIGN','SITE','CLAIM','OTHERS'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_variation_section_no ON variation(section_id, variation_no);
CREATE INDEX IF NOT EXISTS ix_variation_project_section ON variation(project_id, section_id);
CREATE INDEX IF NOT EXISTS ix_variation_contract ON variation(contract_id);
CREATE INDEX IF NOT EXISTS ix_variation_status ON variation(status);

CREATE TABLE IF NOT EXISTS variation_item (
  id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  variation_id           uuid NOT NULL REFERENCES variation(id) ON DELETE CASCADE,

  ref_boq_item_id         uuid NULL REFERENCES boq_item(id),
  ref_contract_item_id    uuid NULL REFERENCES contract_item(id),

  item_code              varchar(80)  NOT NULL,
  item_name              varchar(400) NOT NULL,
  unit                   varchar(50)  NOT NULL,

  quantity_delta         numeric(18,4) NOT NULL DEFAULT 0,
  unit_price_excl_tax    numeric(18,4) NOT NULL DEFAULT 0,
  amount_delta_excl_tax  numeric(18,2) NOT NULL DEFAULT 0,

  tax_rate               numeric(6,4)  NOT NULL DEFAULT 0,
  tax_amount             numeric(18,2) NOT NULL DEFAULT 0,
  amount_delta_incl_tax  numeric(18,2) NOT NULL DEFAULT 0,

  cost_code              varchar(80) NULL,
  remark                 varchar(500) NULL,

  created_at             timestamptz NOT NULL DEFAULT NOW(),
  updated_at             timestamptz NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS ix_variation_item_variation ON variation_item(variation_id);
CREATE INDEX IF NOT EXISTS ix_variation_item_ref_contract ON variation_item(ref_contract_item_id);
CREATE INDEX IF NOT EXISTS ix_variation_item_ref_boq ON variation_item(ref_boq_item_id);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_variation_updated_at') THEN
    CREATE TRIGGER trg_variation_updated_at BEFORE UPDATE ON variation
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_variation_item_updated_at') THEN
    CREATE TRIGGER trg_variation_item_updated_at BEFORE UPDATE ON variation_item
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Measurement (计量)
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS measurement (
  id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id             uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  section_id             uuid NOT NULL REFERENCES section(id) ON DELETE CASCADE,
  contract_id            uuid NOT NULL REFERENCES contract(id) ON DELETE CASCADE,

  period_no              varchar(20) NOT NULL, -- 2026-01
  start_date             date NOT NULL,
  end_date               date NOT NULL,

  status                 varchar(20) NOT NULL DEFAULT 'DRAFT',

  amount_period_excl_tax numeric(18,2) NOT NULL DEFAULT 0,
  tax_amount             numeric(18,2) NOT NULL DEFAULT 0,
  amount_period_incl_tax numeric(18,2) NOT NULL DEFAULT 0,

  amount_cum_excl_tax    numeric(18,2) NOT NULL DEFAULT 0,
  amount_cum_incl_tax    numeric(18,2) NOT NULL DEFAULT 0,

  payable_incl_tax       numeric(18,2) NOT NULL DEFAULT 0,

  created_by             uuid NULL REFERENCES app_user(id),
  submitted_at           timestamptz NULL,
  approved_at            timestamptz NULL,

  snapshot_json          jsonb NULL,
  snapshot_hash          varchar(128) NULL,

  created_at             timestamptz NOT NULL DEFAULT NOW(),
  updated_at             timestamptz NOT NULL DEFAULT NOW(),

  CONSTRAINT measurement_status_chk CHECK (status IN ('DRAFT','IN_REVIEW','APPROVED','REJECTED'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_measurement_contract_period ON measurement(contract_id, period_no);
CREATE INDEX IF NOT EXISTS ix_measurement_project_section ON measurement(project_id, section_id);
CREATE INDEX IF NOT EXISTS ix_measurement_status ON measurement(status);

CREATE TABLE IF NOT EXISTS measurement_line (
  id                    uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  measurement_id         uuid NOT NULL REFERENCES measurement(id) ON DELETE CASCADE,

  ref_contract_item_id   uuid NULL REFERENCES contract_item(id),
  ref_boq_item_id        uuid NULL REFERENCES boq_item(id),

  item_code              varchar(80)  NOT NULL,
  item_name              varchar(400) NOT NULL,
  unit                   varchar(50)  NOT NULL,

  qty_period             numeric(18,4) NOT NULL DEFAULT 0,
  qty_cum                numeric(18,4) NOT NULL DEFAULT 0,

  unit_price_excl_tax    numeric(18,4) NOT NULL DEFAULT 0,
  amount_period_excl_tax numeric(18,2) NOT NULL DEFAULT 0,

  tax_rate               numeric(6,4)  NOT NULL DEFAULT 0,
  tax_amount             numeric(18,2) NOT NULL DEFAULT 0,
  amount_period_incl_tax numeric(18,2) NOT NULL DEFAULT 0,

  remark                 varchar(500) NULL,

  created_at             timestamptz NOT NULL DEFAULT NOW(),
  updated_at             timestamptz NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS ix_measurement_line_measurement ON measurement_line(measurement_id);
CREATE INDEX IF NOT EXISTS ix_measurement_line_ref_contract_item ON measurement_line(ref_contract_item_id);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_measurement_updated_at') THEN
    CREATE TRIGGER trg_measurement_updated_at BEFORE UPDATE ON measurement
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_measurement_line_updated_at') THEN
    CREATE TRIGGER trg_measurement_line_updated_at BEFORE UPDATE ON measurement_line
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Finance: payment application / payment / invoice
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payment_application (
  id                   uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id            uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  section_id            uuid NOT NULL REFERENCES section(id) ON DELETE CASCADE,
  contract_id           uuid NOT NULL REFERENCES contract(id) ON DELETE CASCADE,
  measurement_id        uuid NULL REFERENCES measurement(id) ON DELETE SET NULL,

  apply_no              varchar(100) NOT NULL,
  status                varchar(20) NOT NULL DEFAULT 'DRAFT',
  amount_apply_incl_tax numeric(18,2) NOT NULL DEFAULT 0,
  remark                varchar(500) NULL,

  created_by            uuid NULL REFERENCES app_user(id),
  submitted_at          timestamptz NULL,
  approved_at           timestamptz NULL,

  created_at            timestamptz NOT NULL DEFAULT NOW(),
  updated_at            timestamptz NOT NULL DEFAULT NOW(),

  CONSTRAINT payapp_status_chk CHECK (status IN ('DRAFT','IN_REVIEW','APPROVED','REJECTED'))
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_payapp_contract_apply_no ON payment_application(contract_id, apply_no);
CREATE INDEX IF NOT EXISTS ix_payapp_status ON payment_application(status);

CREATE TABLE IF NOT EXISTS payment (
  id                   uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id            uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  contract_id           uuid NOT NULL REFERENCES contract(id) ON DELETE CASCADE,
  payment_application_id uuid NULL REFERENCES payment_application(id) ON DELETE SET NULL,

  pay_date              date NOT NULL,
  payee                 varchar(200) NOT NULL,
  bank_account_masked   varchar(100) NULL,
  amount_incl_tax       numeric(18,2) NOT NULL DEFAULT 0,
  voucher_file_id       uuid NULL, -- file_object.id
  remark                varchar(500) NULL,

  created_at            timestamptz NOT NULL DEFAULT NOW(),
  updated_at            timestamptz NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS ix_payment_contract ON payment(contract_id);
CREATE INDEX IF NOT EXISTS ix_payment_pay_date ON payment(pay_date);

CREATE TABLE IF NOT EXISTS invoice (
  id                   uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  project_id            uuid NOT NULL REFERENCES project(id) ON DELETE CASCADE,
  contract_id           uuid NOT NULL REFERENCES contract(id) ON DELETE CASCADE,

  invoice_no            varchar(100) NOT NULL,
  invoice_date          date NOT NULL,

  amount_excl_tax       numeric(18,2) NOT NULL DEFAULT 0,
  tax_amount            numeric(18,2) NOT NULL DEFAULT 0,
  amount_incl_tax       numeric(18,2) NOT NULL DEFAULT 0,

  file_id               uuid NULL, -- file_object.id
  remark                varchar(500) NULL,

  created_at            timestamptz NOT NULL DEFAULT NOW(),
  updated_at            timestamptz NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_invoice_contract_no ON invoice(contract_id, invoice_no);
CREATE INDEX IF NOT EXISTS ix_invoice_date ON invoice(invoice_date);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_payment_application_updated_at') THEN
    CREATE TRIGGER trg_payment_application_updated_at BEFORE UPDATE ON payment_application
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_payment_updated_at') THEN
    CREATE TRIGGER trg_payment_updated_at BEFORE UPDATE ON payment
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;

  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_invoice_updated_at') THEN
    CREATE TRIGGER trg_invoice_updated_at BEFORE UPDATE ON invoice
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- File / Attachment
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS file_object (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  bucket          varchar(100) NOT NULL,
  object_key      varchar(500) NOT NULL,
  filename        varchar(300) NOT NULL,
  size_bytes      bigint NOT NULL DEFAULT 0,
  content_type    varchar(200) NULL,
  sha256          varchar(128) NULL,
  created_by      uuid NULL REFERENCES app_user(id),
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_file_org_key ON file_object(org_id, bucket, object_key);
CREATE INDEX IF NOT EXISTS ix_file_org ON file_object(org_id);

CREATE TABLE IF NOT EXISTS biz_attachment (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  biz_type        varchar(40) NOT NULL, -- BOQ_VERSION/CONTRACT/VARIATION/MEASUREMENT/PAYMENT/INVOICE/...
  biz_id          uuid NOT NULL,
  file_id         uuid NOT NULL REFERENCES file_object(id) ON DELETE CASCADE,
  created_at      timestamptz NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS ix_attachment_biz ON biz_attachment(biz_type, biz_id);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_file_object_updated_at') THEN
    CREATE TRIGGER trg_file_object_updated_at BEFORE UPDATE ON file_object
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Workflow (lightweight approval tasks)
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS approval_task (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  biz_type        varchar(40) NOT NULL,
  biz_id          uuid NOT NULL,

  node_key        varchar(60) NOT NULL,
  node_name       varchar(120) NOT NULL,

  assignee_user_id uuid NULL REFERENCES app_user(id),
  assignee_role_id uuid NULL REFERENCES role(id),

  status          varchar(20) NOT NULL DEFAULT 'PENDING',
  comment         varchar(500) NULL,
  acted_at        timestamptz NULL,

  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW(),
  CONSTRAINT approval_status_chk CHECK (status IN ('PENDING','APPROVED','REJECTED'))
);
CREATE INDEX IF NOT EXISTS ix_approval_biz ON approval_task(biz_type, biz_id);
CREATE INDEX IF NOT EXISTS ix_approval_assignee_user ON approval_task(assignee_user_id);
CREATE INDEX IF NOT EXISTS ix_approval_status ON approval_task(status);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_approval_task_updated_at') THEN
    CREATE TRIGGER trg_approval_task_updated_at BEFORE UPDATE ON approval_task
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

-- -------------------------------------------------------------------
-- Audit log
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS audit_log (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  user_id         uuid NULL REFERENCES app_user(id),
  action          varchar(60) NOT NULL, -- CREATE/UPDATE/SUBMIT/APPROVE/REJECT/IMPORT/EXPORT/VOID/...
  biz_type        varchar(40) NOT NULL,
  biz_id          uuid NOT NULL,

  summary_before  jsonb NULL,
  summary_after   jsonb NULL,

  ip              varchar(60) NULL,
  user_agent      varchar(300) NULL,
  trace_id        varchar(80) NULL,

  created_at      timestamptz NOT NULL DEFAULT NOW()
);
CREATE INDEX IF NOT EXISTS ix_audit_biz ON audit_log(biz_type, biz_id);
CREATE INDEX IF NOT EXISTS ix_audit_org_time ON audit_log(org_id, created_at);

-- -------------------------------------------------------------------
-- Import job (for Excel imports)
-- -------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS import_job (
  id              uuid PRIMARY KEY DEFAULT gen_random_uuid(),
  org_id          uuid NOT NULL REFERENCES org(id),
  project_id      uuid NULL REFERENCES project(id) ON DELETE SET NULL,
  biz_type        varchar(40) NOT NULL, -- BOQ/PRICE/CONTRACT/MEASUREMENT...
  target_id       uuid NULL,            -- e.g., boq_version_id
  status          varchar(20) NOT NULL DEFAULT 'PENDING', -- PENDING/RUNNING/SUCCESS/FAILED
  total_rows      int NOT NULL DEFAULT 0,
  success_rows    int NOT NULL DEFAULT 0,
  failed_rows     int NOT NULL DEFAULT 0,
  report_json     jsonb NULL,           -- row-level errors summary
  idempotency_key varchar(80) NULL,
  created_by      uuid NULL REFERENCES app_user(id),
  created_at      timestamptz NOT NULL DEFAULT NOW(),
  updated_at      timestamptz NOT NULL DEFAULT NOW(),
  CONSTRAINT import_job_status_chk CHECK (status IN ('PENDING','RUNNING','SUCCESS','FAILED'))
);
CREATE INDEX IF NOT EXISTS ix_import_job_org_time ON import_job(org_id, created_at);
CREATE UNIQUE INDEX IF NOT EXISTS ux_import_job_idem ON import_job(org_id, idempotency_key);

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_trigger WHERE tgname = 'trg_import_job_updated_at') THEN
    CREATE TRIGGER trg_import_job_updated_at BEFORE UPDATE ON import_job
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();
  END IF;
END$$;

COMMIT;
