-- Repair required legacy columns added by earlier Hibernate naming-strategy mismatches.
-- Defaults preserve existing values and allow the application to omit these unused columns.
ALTER TABLE cliente
    MODIFY COLUMN puntos_acumulados INT NOT NULL DEFAULT 0;

ALTER TABLE repartidor
    MODIFY COLUMN calificacion_promedio DECIMAL(3,2) NOT NULL DEFAULT 0.00;

-- These duplicate snake_case columns are not used by the current entity mappings.
-- Keep their existing values, but allow inserts that populate the mapped camelCase columns.
ALTER TABLE pedido
    MODIFY COLUMN fecha_pedido DATETIME(6) NULL;

ALTER TABLE ventas
    MODIFY COLUMN precio_unitario DECIMAL(12,2) NULL,
    MODIFY COLUMN fecha_venta DATETIME(6) NULL;

ALTER TABLE pago
    MODIFY COLUMN metodo_pago VARCHAR(50) NULL,
    MODIFY COLUMN fecha_pago DATETIME(6) NULL,
    MODIFY COLUMN estado_pago VARCHAR(40) NULL;

ALTER TABLE entrega
    MODIFY COLUMN estado_entrega VARCHAR(40) NULL;

-- Older schemas can retain required snake_case duplicates after the naming strategy changed.
ALTER TABLE pqrs
    MODIFY COLUMN fecha_reclamo DATETIME(6) NULL,
    MODIFY COLUMN tipo_reclamo VARCHAR(50) NULL;
