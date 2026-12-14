-- Establish the new meter -> meter_models relationship without dropping or
-- modifying the legacy meter_manufacturer / md_meters_info / smart_meter_info
-- columns and tables. The reference stays nullable during the application
-- cutover so existing records remain readable until they are explicitly
-- associated with a meter_models row.

ALTER TABLE meters
    ADD COLUMN IF NOT EXISTS meter_model_id UUID;

ALTER TABLE meters_version
    ADD COLUMN IF NOT EXISTS meter_model_id UUID;

-- Backfill only unambiguous matches. meter_models is unique by organization,
-- manufacturer, and serial number; meters use meter_number as the physical
-- meter serial/number. Do not guess when more than one row matches.
WITH candidates AS (
    SELECT m.id AS meter_id, mm.id AS meter_model_id,
           COUNT(*) OVER (PARTITION BY m.id) AS match_count
    FROM meters m
    JOIN meter_models mm
      ON mm.org_id = m.org_id
     AND LOWER(BTRIM(mm.serial_no)) = LOWER(BTRIM(m.meter_number))
    WHERE m.meter_model_id IS NULL
      AND m.meter_number IS NOT NULL
)
UPDATE meters m
SET meter_model_id = c.meter_model_id
FROM candidates c
WHERE m.id = c.meter_id
  AND c.match_count = 1;

UPDATE meters_version mv
   SET meter_model_id = m.meter_model_id
  FROM meters m
 WHERE mv.meter_id = m.id
   AND mv.org_id = m.org_id
   AND mv.meter_model_id IS NULL
   AND m.meter_model_id IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_meter_models_org_id_id
    ON meter_models (org_id, id);

CREATE INDEX IF NOT EXISTS idx_meters_org_meter_model_id
    ON meters (org_id, meter_model_id);

CREATE INDEX IF NOT EXISTS idx_meters_version_org_meter_model_id
    ON meters_version (org_id, meter_model_id);

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_meters_meter_model') THEN
        ALTER TABLE meters
            ADD CONSTRAINT fk_meters_meter_model
            FOREIGN KEY (org_id, meter_model_id) REFERENCES meter_models (org_id, id)
            ON UPDATE CASCADE ON DELETE RESTRICT;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_meters_version_meter_model') THEN
        ALTER TABLE meters_version
            ADD CONSTRAINT fk_meters_version_meter_model
            FOREIGN KEY (org_id, meter_model_id) REFERENCES meter_models (org_id, id)
            ON UPDATE CASCADE ON DELETE RESTRICT;
    END IF;
END $$;
