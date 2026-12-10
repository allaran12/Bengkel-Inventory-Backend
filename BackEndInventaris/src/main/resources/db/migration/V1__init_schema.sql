CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nama_role VARCHAR(20) NOT NULL,
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uk_roles_nama_role UNIQUE (nama_role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password_hash VARCHAR(60) NOT NULL,
    role_id BIGINT NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT chk_users_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nama_kategori VARCHAR(100) COLLATE utf8mb4_unicode_ci NOT NULL,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT uk_categories_nama_kategori UNIQUE (nama_kategori),
    CONSTRAINT chk_categories_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE suppliers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nama_supplier VARCHAR(100) NOT NULL,
    alamat VARCHAR(255),
    telepon VARCHAR(30),
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_suppliers PRIMARY KEY (id),
    INDEX idx_suppliers_nama_supplier (nama_supplier),
    CONSTRAINT chk_suppliers_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    kode_barang VARCHAR(30) NOT NULL,
    nama_barang VARCHAR(100) NOT NULL,
    category_id BIGINT NOT NULL,
    satuan VARCHAR(20) NOT NULL,
    harga_beli DECIMAL(15,2) NOT NULL DEFAULT 0,
    harga_jual DECIMAL(15,2) NOT NULL DEFAULT 0,
    stok INT NOT NULL DEFAULT 0,
    stok_minimum INT NOT NULL DEFAULT 0,
    status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT uk_products_kode_barang UNIQUE (kode_barang),
    INDEX idx_products_nama_barang (nama_barang),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT chk_products_stok CHECK (stok >= 0),
    CONSTRAINT chk_products_stok_minimum CHECK (stok_minimum >= 0),
    CONSTRAINT chk_products_harga CHECK (harga_beli >= 0 AND harga_jual >= 0),
    CONSTRAINT chk_products_status CHECK (status IN ('ACTIVE', 'INACTIVE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE purchases (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nomor_transaksi VARCHAR(25) NOT NULL,
    tanggal DATETIME NOT NULL,
    supplier_id BIGINT NOT NULL,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    created_by BIGINT NOT NULL,
    CONSTRAINT pk_purchases PRIMARY KEY (id),
    CONSTRAINT uk_purchases_nomor_transaksi UNIQUE (nomor_transaksi),
    INDEX idx_purchases_tanggal (tanggal),
    CONSTRAINT fk_purchases_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id),
    CONSTRAINT fk_purchases_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT chk_purchases_total CHECK (total >= 0),
    CONSTRAINT chk_purchases_status CHECK (status IN ('COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE purchase_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    purchase_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    jumlah INT NOT NULL,
    harga_beli DECIMAL(15,2) NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    CONSTRAINT pk_purchase_details PRIMARY KEY (id),
    CONSTRAINT uk_purchase_details_purchase_product UNIQUE (purchase_id, product_id),
    CONSTRAINT fk_purchase_details_purchase FOREIGN KEY (purchase_id) REFERENCES purchases(id),
    CONSTRAINT fk_purchase_details_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT chk_purchase_details_jumlah CHECK (jumlah > 0),
    CONSTRAINT chk_purchase_details_harga CHECK (harga_beli >= 0 AND subtotal >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sales (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nomor_transaksi VARCHAR(25) NOT NULL,
    tanggal DATETIME NOT NULL,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_modal DECIMAL(15,2) NOT NULL DEFAULT 0,
    total_keuntungan DECIMAL(15,2) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
    created_by BIGINT NOT NULL,
    CONSTRAINT pk_sales PRIMARY KEY (id),
    CONSTRAINT uk_sales_nomor_transaksi UNIQUE (nomor_transaksi),
    INDEX idx_sales_tanggal (tanggal),
    CONSTRAINT fk_sales_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT chk_sales_totals CHECK (total >= 0 AND total_modal >= 0),
    CONSTRAINT chk_sales_status CHECK (status IN ('COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE sale_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sale_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    jumlah INT NOT NULL,
    harga_jual DECIMAL(15,2) NOT NULL,
    harga_modal DECIMAL(15,2) NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    keuntungan DECIMAL(15,2) NOT NULL,
    CONSTRAINT pk_sale_details PRIMARY KEY (id),
    CONSTRAINT uk_sale_details_sale_product UNIQUE (sale_id, product_id),
    CONSTRAINT fk_sale_details_sale FOREIGN KEY (sale_id) REFERENCES sales(id),
    CONSTRAINT fk_sale_details_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT chk_sale_details_jumlah CHECK (jumlah > 0),
    CONSTRAINT chk_sale_details_prices CHECK (harga_jual >= 0 AND harga_modal >= 0 AND subtotal >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE stock_movements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    tipe VARCHAR(30) NOT NULL,
    sumber_id BIGINT,
    jumlah INT NOT NULL,
    stok_sebelum INT NOT NULL,
    stok_sesudah INT NOT NULL,
    tanggal DATETIME NOT NULL,
    created_by BIGINT NOT NULL,
    CONSTRAINT pk_stock_movements PRIMARY KEY (id),
    INDEX idx_stock_movements_product_tanggal (product_id, tanggal),
    CONSTRAINT fk_stock_movements_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_stock_movements_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT chk_stock_movements_tipe CHECK (tipe IN ('PURCHASE_IN', 'SALE_OUT', 'ADJUSTMENT_IN', 'ADJUSTMENT_OUT', 'CANCELLATION_IN', 'CANCELLATION_OUT')),
    CONSTRAINT chk_stock_movements_values CHECK (
        jumlah > 0 AND stok_sebelum >= 0 AND stok_sesudah >= 0
        AND ((tipe IN ('PURCHASE_IN', 'ADJUSTMENT_IN', 'CANCELLATION_IN') AND stok_sesudah = stok_sebelum + jumlah)
            OR (tipe IN ('SALE_OUT', 'ADJUSTMENT_OUT', 'CANCELLATION_OUT') AND stok_sesudah = stok_sebelum - jumlah))
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE stock_adjustments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    stok_sistem INT NOT NULL,
    stok_fisik INT NOT NULL,
    selisih INT NOT NULL,
    alasan VARCHAR(255) NOT NULL,
    tanggal DATETIME NOT NULL,
    created_by BIGINT NOT NULL,
    CONSTRAINT pk_stock_adjustments PRIMARY KEY (id),
    CONSTRAINT fk_stock_adjustments_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT fk_stock_adjustments_created_by FOREIGN KEY (created_by) REFERENCES users(id),
    CONSTRAINT chk_stock_adjustments_values CHECK (stok_sistem >= 0 AND stok_fisik >= 0 AND selisih = stok_fisik - stok_sistem)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE price_histories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    tipe_harga VARCHAR(10) NOT NULL,
    harga_lama DECIMAL(15,2) NOT NULL,
    harga_baru DECIMAL(15,2) NOT NULL,
    sumber_id BIGINT,
    tanggal DATETIME NOT NULL,
    CONSTRAINT pk_price_histories PRIMARY KEY (id),
    INDEX idx_price_histories_product_tanggal (product_id, tanggal),
    CONSTRAINT fk_price_histories_product FOREIGN KEY (product_id) REFERENCES products(id),
    CONSTRAINT chk_price_histories_tipe CHECK (tipe_harga IN ('BELI', 'JUAL')),
    CONSTRAINT chk_price_histories_prices CHECK (harga_lama >= 0 AND harga_baru >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT,
    aksi VARCHAR(30) NOT NULL,
    entitas VARCHAR(50),
    entitas_id BIGINT,
    waktu DATETIME NOT NULL,
    keterangan VARCHAR(255),
    CONSTRAINT pk_audit_logs PRIMARY KEY (id),
    INDEX idx_audit_logs_waktu (waktu),
    CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_audit_logs_aksi CHECK (aksi IN ('LOGIN_SUCCESS', 'LOGIN_FAILED', 'LOGOUT', 'CREATE', 'UPDATE', 'STATUS_CHANGE', 'STOCK_ADJUSTMENT', 'PRICE_CHANGE', 'BACKUP', 'RESTORE'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
