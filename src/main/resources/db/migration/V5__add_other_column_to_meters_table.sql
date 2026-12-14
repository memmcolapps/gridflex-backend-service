

ALTER TABLE meters
    ADD COLUMN tariff_type VARCHAR(100) NOT NULL DEFAULT 'single tariff',
    ADD COLUMN dual_old_sgc VARCHAR DEFAULT NULL,
    ADD COLUMN dual_new_sgc VARCHAR DEFAULT NULL,
    ADD COLUMN dual_new_krn VARCHAR DEFAULT NULL,
    ADD COLUMN dual_old_krn VARCHAR DEFAULT NULL,
    ADD COLUMN dual_old_tariff_index BIGINT DEFAULT NULL,
    ADD COLUMN dual_new_tariff_index BIGINT DEFAULT NULL;

ALTER TABLE meters
    DROP COLUMN IF EXISTS smart_status;