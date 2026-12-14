-- Dual tariff support.
--
-- V5 added tariff_type and the six dual_* columns to `meters` only. Every edit/approve
-- round-trip stages a row in `meters_version`, so the same columns are required there or
-- the values are silently lost on approval.
--
-- Canonical stored values are the lowercase literals 'single' and 'dual'.
-- A 'single' meter must carry no dual_* values; a 'dual' meter must carry both the
-- single and the dual tariff fields.

ALTER TABLE meters_version
    ADD COLUMN IF NOT EXISTS tariff_type VARCHAR(100) NOT NULL DEFAULT 'single tariff',
    ADD COLUMN IF NOT EXISTS dual_old_sgc VARCHAR DEFAULT NULL,
    ADD COLUMN IF NOT EXISTS dual_new_sgc VARCHAR DEFAULT NULL,
    ADD COLUMN IF NOT EXISTS dual_new_krn VARCHAR DEFAULT NULL,
    ADD COLUMN IF NOT EXISTS dual_old_krn VARCHAR DEFAULT NULL,
    ADD COLUMN IF NOT EXISTS dual_old_tariff_index BIGINT DEFAULT NULL,
    ADD COLUMN IF NOT EXISTS dual_new_tariff_index BIGINT DEFAULT NULL;

-- Normalise anything already stored to the canonical lowercase values.
UPDATE meters
   SET tariff_type = LOWER(BTRIM(tariff_type))
 WHERE tariff_type IS NOT NULL;

UPDATE meters_version
   SET tariff_type = LOWER(BTRIM(tariff_type))
 WHERE tariff_type IS NOT NULL;

UPDATE meters
   SET tariff_type = 'single tariff'
 WHERE tariff_type IS NULL OR tariff_type = '';

UPDATE meters_version
   SET tariff_type = 'single tariff'
 WHERE tariff_type IS NULL OR tariff_type = '';

-- A 'single' meter carries no dual fields.
UPDATE meters
   SET dual_old_sgc = NULL,
       dual_new_sgc = NULL,
       dual_new_krn = NULL,
       dual_old_krn = NULL,
       dual_old_tariff_index = NULL,
       dual_new_tariff_index = NULL
 WHERE tariff_type = 'single tariff';

UPDATE meters_version
   SET dual_old_sgc = NULL,
       dual_new_sgc = NULL,
       dual_new_krn = NULL,
       dual_old_krn = NULL,
       dual_old_tariff_index = NULL,
       dual_new_tariff_index = NULL
 WHERE tariff_type = 'single tariff';

-- A 'dual' meter must have every dual field. Rows that cannot satisfy the rule are
-- demoted to 'single' rather than failing the migration.
UPDATE meters
   SET tariff_type = 'single tariff'
 WHERE tariff_type = 'dual tariff'
   AND (dual_old_sgc IS NULL
        OR dual_new_sgc IS NULL
        OR dual_new_krn IS NULL
        OR dual_old_krn IS NULL
        OR dual_old_tariff_index IS NULL
        OR dual_new_tariff_index IS NULL);

UPDATE meters_version
   SET tariff_type = 'single tariff'
 WHERE tariff_type = 'dual tariff'
   AND (dual_old_sgc IS NULL
        OR dual_new_sgc IS NULL
        OR dual_new_krn IS NULL
        OR dual_old_krn IS NULL
        OR dual_old_tariff_index IS NULL
        OR dual_new_tariff_index IS NULL);

ALTER TABLE meters
    DROP CONSTRAINT IF EXISTS ck_meters_tariff_type;

ALTER TABLE meters
    ADD CONSTRAINT ck_meters_tariff_type
        CHECK (tariff_type IN ('single tariff', 'dual tariff'));

ALTER TABLE meters_version
    DROP CONSTRAINT IF EXISTS ck_meters_version_tariff_type;

ALTER TABLE meters_version
    ADD CONSTRAINT ck_meters_version_tariff_type
        CHECK (tariff_type IN ('single tariff', 'dual tariff'));

ALTER TABLE meters
    DROP CONSTRAINT IF EXISTS ck_meters_dual_tariff_fields;

ALTER TABLE meters
    ADD CONSTRAINT ck_meters_dual_tariff_fields
        CHECK (tariff_type = 'single tariff'
               OR (dual_old_sgc IS NOT NULL
                   AND dual_new_sgc IS NOT NULL
                   AND dual_new_krn IS NOT NULL
                   AND dual_old_krn IS NOT NULL
                   AND dual_old_tariff_index IS NOT NULL
                   AND dual_new_tariff_index IS NOT NULL));

ALTER TABLE meters_version
    DROP CONSTRAINT IF EXISTS ck_meters_version_dual_tariff_fields;

ALTER TABLE meters_version
    ADD CONSTRAINT ck_meters_version_dual_tariff_fields
        CHECK (tariff_type = 'single tariff'
               OR (dual_old_sgc IS NOT NULL
                   AND dual_new_sgc IS NOT NULL
                   AND dual_new_krn IS NOT NULL
                   AND dual_old_krn IS NOT NULL
                   AND dual_old_tariff_index IS NOT NULL
                   AND dual_new_tariff_index IS NOT NULL));


ALTER TABLE meters_version
    DROP COLUMN IF EXISTS smart_status;