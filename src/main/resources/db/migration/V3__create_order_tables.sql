CREATE TABLE orders
(
    id               BIGINT         NOT NULL,
    status           VARCHAR(20)    NOT NULL,
    created_at       DATETIME(6),
    updated_at       DATETIME(6),
    user_id          BIGINT         NOT NULL,
    name             VARCHAR(255)   NOT NULL,
    total_price      DECIMAL(19, 2) NOT NULL,
    order_status     VARCHAR(20)    NOT NULL,
    recipient_name   VARCHAR(100)   NOT NULL,
    phone_number     VARCHAR(20)    NOT NULL,
    zip_code         VARCHAR(10)    NOT NULL,
    address          VARCHAR(255)   NOT NULL,
    address_detail   VARCHAR(255)   NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE INDEX idx_orders_lookup ON orders (user_id, id);

CREATE TABLE order_item
(
    id                  BIGINT         NOT NULL,
    status              VARCHAR(20)    NOT NULL,
    created_at          DATETIME(6),
    updated_at          DATETIME(6),
    order_id            BIGINT         NOT NULL,
    product_id          BIGINT         NOT NULL,
    product_name        VARCHAR(255)   NOT NULL,
    thumbnail_url       VARCHAR(512)   NOT NULL,
    short_description   VARCHAR(255)   NOT NULL,
    product_option_id   BIGINT         NOT NULL,
    product_option_name VARCHAR(255)   NOT NULL,
    quantity            INT            NOT NULL,
    unit_price          DECIMAL(19, 2) NOT NULL,
    total_price         DECIMAL(19, 2) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE INDEX idx_order_item_lookup ON order_item (order_id);
