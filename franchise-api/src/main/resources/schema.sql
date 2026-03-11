CREATE TABLE IF NOT EXISTS franchises (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS branches (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    franchise_id BIGINT       NOT NULL REFERENCES franchises (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS products (
    id        BIGSERIAL PRIMARY KEY,
    name      VARCHAR(255) NOT NULL,
    stock     INTEGER      NOT NULL DEFAULT 0,
    branch_id BIGINT       NOT NULL REFERENCES branches (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_branches_franchise_id ON branches (franchise_id);
CREATE INDEX IF NOT EXISTS idx_products_branch_id ON products (branch_id);
CREATE INDEX IF NOT EXISTS idx_products_stock ON products (branch_id, stock DESC);
