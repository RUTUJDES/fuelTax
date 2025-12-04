CREATE TABLE tax_jurisdiction(id BIGSERIAL PRIMARY KEY,code VARCHAR(32) NOT NULL UNIQUE,name VARCHAR(128) NOT NULL, base_rate NUMERIC(10,4) NOT NULL, effective_date DATE NOT NULL )
CREATE TABLE fuel_tax_calculation(id BIGSERIAL PRIMARY KEY, code VARCHAR(64) NOT NULL,jurisdiction_id BIGINT NOT NULL REFERENCES tax_jurisdiction(id), fuel_quantity NUMERIC(14,4)
NOT NULL, price_per_gallon NUMERIC (14,4) NOT NULL,calculated_tax NUMERIC(14,4) NOT NULL, calculated_on TIMESTAMP WITHOUT TIME ZONE NOT NULL);

CREATE INDEX idx_fuel_tax_cal_shipment ON fuel_tax_calculation (shipment_id);
CREATE INDEX idx_tax_jurisdiction_code ON tax_jurisdiction (code);