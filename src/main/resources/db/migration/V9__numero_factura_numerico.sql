-- V9: el número de factura pasa a ser numérico: tienda (32) + código postal de Palmira (763531) + consecutivo de al
-- menos 4 dígitos. La primera factura es 327635310001. Los borradores quedan con el número corto de su contador, que
-- nunca llega a chocar con una factura. La aplicación toma la tienda y el código postal de application.properties;
-- aquí van escritos solo para convertir las ventas que ya existieran (F-000001 -> 327635310001, B-000007 -> 7).
-- No borra datos. Una migración ya aplicada NO se edita.

ALTER TABLE detalle_venta DROP FOREIGN KEY fk_detalle_venta;

UPDATE ventas
SET numero_factura = CASE
    WHEN numero_factura LIKE 'F-%' THEN CONCAT('32763531',
        LPAD(CAST(SUBSTRING(numero_factura, 3) AS UNSIGNED),
             GREATEST(CHAR_LENGTH(CAST(SUBSTRING(numero_factura, 3) AS UNSIGNED)), 4), '0'))
    ELSE CAST(CAST(SUBSTRING(numero_factura, 3) AS UNSIGNED) AS CHAR)
END
WHERE numero_factura LIKE 'F-%' OR numero_factura LIKE 'B-%';

UPDATE detalle_venta
SET numero_factura = CASE
    WHEN numero_factura LIKE 'F-%' THEN CONCAT('32763531',
        LPAD(CAST(SUBSTRING(numero_factura, 3) AS UNSIGNED),
             GREATEST(CHAR_LENGTH(CAST(SUBSTRING(numero_factura, 3) AS UNSIGNED)), 4), '0'))
    ELSE CAST(CAST(SUBSTRING(numero_factura, 3) AS UNSIGNED) AS CHAR)
END
WHERE numero_factura LIKE 'F-%' OR numero_factura LIKE 'B-%';

ALTER TABLE ventas MODIFY COLUMN numero_factura BIGINT NOT NULL;
ALTER TABLE detalle_venta MODIFY COLUMN numero_factura BIGINT NOT NULL;

ALTER TABLE detalle_venta
    ADD CONSTRAINT fk_detalle_venta FOREIGN KEY (numero_factura) REFERENCES ventas (numero_factura);
