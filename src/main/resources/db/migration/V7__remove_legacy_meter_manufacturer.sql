-- Use meter_model_id as the sole meter -> meter_models reference.
-- Keep this migration resilient when an environment missed the earlier V4
-- column addition; V4 remains the normal source of the relationship/index/FK.
ALTER TABLE meters
    ADD COLUMN IF NOT EXISTS meter_model_id UUID;

ALTER TABLE meters_version
    ADD COLUMN IF NOT EXISTS meter_model_id UUID;

-- Preserve rows where the legacy column already contains a meter_models ID.
UPDATE meters m
   SET meter_model_id = m.meter_manufacturer
  FROM meter_models mm
 WHERE m.meter_model_id IS NULL
   AND m.meter_manufacturer = mm.id
   AND m.org_id = mm.org_id;

UPDATE meters_version mv
   SET meter_model_id = mv.meter_manufacturer
  FROM meter_models mm
 WHERE mv.meter_model_id IS NULL
   AND mv.meter_manufacturer = mm.id
   AND mv.org_id = mm.org_id;

-- Replace views that depended on the old column before dropping it.
CREATE OR REPLACE VIEW public.vw_meter_summary AS
SELECT vt.id AS meter_id,
       vt.org_id,
       vt.customer_id,
       vt.account_number AS meter_account_number,
       vt.meter_number,
       vt.cin AS meter_cin,
       vt.sim_number,
       vt.meter_class,
       vt.meter_category,
       vt.meter_stage,
       vt.status,
       vt.region,
       vt.node_id,
       n.name AS bhub_name,
       vt.service_center,
       vt.substation,
       vt.feeder,
       vt.dss,
       c.vat,
       vt.type,
       vt.old_sgc,
       vt.new_sgc,
       vt.old_krn,
       vt.new_krn,
       vt.old_tariff_index,
       vt.new_tariff_index,
       t.id AS tariff_id,
       t.name AS tariff_name,
       t.tariff_rate,
       b.id AS band_id,
       b.name AS band_name,
       b.hour AS band_hour,
       ev.connection_type,
       ev.online_time,
       ev.offline_time,
       md.ct_ratio_num AS md_ct_ratio_num,
       md.ct_ratio_denom AS md_ct_ratio_denom,
       md.volt_ratio_num AS md_volt_ratio_num,
       md.volt_ratio_denom AS md_volt_ratio_denom,
       md.multiplier AS md_multiplier,
       md.meter_rating AS md_meter_ration,
       md.initial_reading AS md_initial_reading,
       md.dial AS md_dial,
       mm.meter_model::character varying AS smart_meter_model,
       mm.protocol::character varying AS smart_meter_protocol,
       cda.id AS adjustment_id,
       cda.debit AS debit_amount,
       cda.balance AS balance_after_adjustment,
       cda.type AS adjustment_type,
       cda.status AS adjustment_status,
       COALESCE(sum(cdp.credit), 0::numeric) AS credit_amount,
       pm.debit_payment_mode,
       pm.debit_payment_plan,
       pm.credit_payment_mode,
       pm.credit_payment_plan,
       lc.name AS liability_name,
       lc.code AS liability_code,
       concat(c.firstname, ' ', c.lastname) AS customer_fullname,
       concat(lo.house_no, ',', lo.street_name, ',', lo.city, ',', lo.state) AS address,
       mm.manufacturer::character varying(150) AS manufacturer_name,
       vt.created_at,
       vt.updated_at,
       cda.created_at AS cda_created_at,
       cda.updated_at AS cda_updated_at
FROM meters vt
LEFT JOIN customers c ON vt.customer_id::text = c.customer_id::text
LEFT JOIN meter_assign_locations lo ON vt.id = lo.meter_id
LEFT JOIN payment_mode pm ON pm.meter_id = vt.id AND pm.status = true
LEFT JOIN md_meters_info md ON vt.id = md.meter_id
LEFT JOIN meter_models mm ON mm.id = vt.meter_model_id AND mm.org_id = vt.org_id
LEFT JOIN tariffs t ON vt.tariff = t.id
LEFT JOIN bands b ON t.band_id = b.id
LEFT JOIN credit_debit_adjustment cda ON cda.meter_id = vt.id
LEFT JOIN credit_debit_payment cdp ON cdp.credit_debit_adj_id = cda.id
LEFT JOIN liability_cause lc ON lc.id = cda.liability_cause_id
LEFT JOIN vw_node_summary n ON n.node_id = vt.node_id
LEFT JOIN meters_connection_event ev ON ev.meter_no::text = vt.meter_number::text
GROUP BY vt.id, vt.org_id, vt.customer_id, vt.account_number, vt.meter_number, vt.cin,
         vt.meter_class, vt.meter_category, vt.meter_stage, vt.status, vt.region,
         vt.sim_number, vt.node_id, vt.service_center, vt.substation, n.name, c.vat,
         vt.type, vt.old_sgc, vt.new_sgc, vt.old_krn, vt.new_krn, vt.old_tariff_index,
         vt.new_tariff_index, t.id, t.name, t.tariff_rate, b.id, b.name, b.hour,
         md.ct_ratio_num, md.ct_ratio_denom, md.volt_ratio_num, md.volt_ratio_denom,
         md.multiplier, md.meter_rating, md.initial_reading, md.dial, mm.meter_model,
         mm.protocol, cda.id, cda.debit, cda.balance, cda.type, cda.status,
         pm.debit_payment_mode, pm.debit_payment_plan, pm.credit_payment_mode,
         pm.credit_payment_plan, lc.name, lc.code, c.firstname, c.lastname,
         lo.house_no, lo.street_name, lo.city, lo.state, mm.manufacturer,
         vt.created_at, vt.updated_at, cda.created_at, cda.updated_at,
         ev.connection_type, ev.online_time, ev.offline_time;

CREATE OR REPLACE VIEW public.vw_meter_event_summary AS
SELECT el.id AS event_id,
       el.meter_serial,
       el.event_name,
       el.event_time,
       el.event_code,
       el.current_threshold,
       el.created_at,
       et.id AS event_type_id,
       et.name AS event_type_name,
       et.description AS event_type_desc,
       et.obis_code,
       vt.id AS meter_id,
       vt.org_id,
       vt.cin AS meter_cin,
       COALESCE(mm.protocol IS NOT NULL
                AND mm.authentication IS NOT NULL
                AND mm.password IS NOT NULL, false) AS smart_status,
       vt.meter_category,
       mm.meter_model::character varying AS meter_model,
       vt.node_id,
       vt.dss,
       t.name AS tariff_name,
       t.tariff_rate,
       b.name AS band_name,
       b.hour AS band_hour,
       concat(c.firstname, ' ', c.lastname) AS customer_fullname,
       concat(lo.house_no, ',', lo.street_name, ',', lo.city, ',', lo.state) AS address
FROM event_log el
LEFT JOIN event_type et ON et.id = el.event_type_id
LEFT JOIN meters vt ON vt.meter_number::text = el.meter_serial::text
LEFT JOIN meter_models mm ON mm.id = vt.meter_model_id AND mm.org_id = vt.org_id
LEFT JOIN customers c ON vt.customer_id::text = c.customer_id::text
LEFT JOIN meter_assign_locations lo ON vt.id = lo.meter_id
LEFT JOIN tariffs t ON vt.tariff = t.id
LEFT JOIN bands b ON t.band_id = b.id;

-- ALTER TABLE meters DROP COLUMN meter_manufacturer;
-- ALTER TABLE meters_version DROP COLUMN meter_manufacturer;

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
