ALTER TABLE products
    ADD COLUMN harga_grosir DECIMAL(15,2) NULL,
    ADD COLUMN minimum_grosir INT NULL,
    ADD CONSTRAINT chk_products_grosir CHECK (
        (harga_grosir IS NULL AND minimum_grosir IS NULL) OR
        (harga_grosir IS NOT NULL AND minimum_grosir IS NOT NULL AND minimum_grosir >= 2
         AND harga_grosir > 0 AND harga_grosir >= harga_beli AND harga_grosir < harga_jual)
    );

-- Keep existing references intact, even for legacy duplicates. Reserve each name once.
ALTER TABLE suppliers ADD COLUMN nama_unik VARCHAR(100) COLLATE utf8mb4_unicode_ci NULL;
UPDATE suppliers s JOIN (
    SELECT MIN(id) AS first_id,
           TRIM(REGEXP_REPLACE(nama_supplier, '[[:space:]]+', ' ')) COLLATE utf8mb4_unicode_ci AS normalized
    FROM suppliers GROUP BY normalized
) names_used ON names_used.first_id = s.id
SET s.nama_unik = names_used.normalized;
ALTER TABLE suppliers ADD CONSTRAINT uk_suppliers_nama_unik UNIQUE (nama_unik);

INSERT INTO roles (nama_role) VALUES ('OWNER');
