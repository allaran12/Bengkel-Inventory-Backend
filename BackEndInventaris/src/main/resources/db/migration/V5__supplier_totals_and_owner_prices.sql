-- Wholesale is a supplier invoice total, not a quantity tier on retail sales.
ALTER TABLE products DROP CHECK chk_products_grosir;
ALTER TABLE products
    DROP COLUMN harga_grosir,
    DROP COLUMN minimum_grosir,
    ADD COLUMN harga_diskon DECIMAL(15,2) NULL,
    ADD COLUMN harga_disetujui BIT(1) NOT NULL DEFAULT b'1',
    ADD COLUMN selisih_modal DECIMAL(15,2) NOT NULL DEFAULT 0,
    ADD CONSTRAINT chk_products_discount CHECK (harga_diskon IS NULL OR
        (harga_diskon > 0 AND harga_diskon < harga_jual));

ALTER TABLE sale_details ADD COLUMN total_modal DECIMAL(15,2) NULL;
UPDATE sale_details SET total_modal = subtotal - keuntungan;
ALTER TABLE sale_details MODIFY total_modal DECIMAL(15,2) NOT NULL,
    ADD CONSTRAINT chk_sale_details_cost CHECK (total_modal >= 0);
