

CREATE TABLE meter_models (
                              id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
                              org_id UUID NOT NULL,

                              manufacturer VARCHAR(150) NOT NULL,
                              meter_model VARCHAR(150) NOT NULL,
                              meter_class VARCHAR(100) NOT NULL,
                              serial_no VARCHAR(150) NOT NULL,

                              protocol VARCHAR(100),
                              authentication VARCHAR(100),
                              password TEXT,

                              ct_ration_numerator NUMERIC(20, 3),
                              ct_ration_denominator NUMERIC(20, 3),
                              vt_ration_numerator NUMERIC(20, 3),
                              vt_ration_denominator NUMERIC(20, 3),

                              multiplier NUMERIC(20, 3),
                              rating NUMERIC(20, 3),
                              initial_reading NUMERIC(20, 3),
                              dial VARCHAR(100),

                              longitude NUMERIC(10, 4),
                              latitude NUMERIC(10, 4),

                              created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uq_meter_models_org_manufacturer_serial
    ON meter_models (
                     org_id,
                     LOWER(BTRIM(manufacturer)),
                     LOWER(BTRIM(serial_no))
        );

CREATE INDEX idx_meter_models_org_created_at
    ON meter_models (org_id, created_at DESC);

CREATE INDEX idx_meter_models_org_meter_model
    ON meter_models (org_id, LOWER(BTRIM(meter_model)));
