ALTER TABLE purchases
    ADD COLUMN referensi CHAR(32) NULL,
    ADD CONSTRAINT uk_purchases_referensi UNIQUE (referensi);
ALTER TABLE sales
    ADD COLUMN referensi CHAR(32) NULL,
    ADD CONSTRAINT uk_sales_referensi UNIQUE (referensi);
