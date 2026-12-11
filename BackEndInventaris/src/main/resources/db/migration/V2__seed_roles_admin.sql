INSERT INTO roles (nama_role) VALUES ('ADMIN'), ('OPERATOR');

INSERT INTO users (username, password_hash, role_id, status)
SELECT 'admin', '${admin-password-hash}', id, 'ACTIVE'
FROM roles
WHERE nama_role = 'ADMIN';
