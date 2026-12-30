ALTER TABLE products
    ADD COLUMN short_description VARCHAR(300) NULL,
    ADD COLUMN long_description_html LONGTEXT NULL,
    ADD COLUMN download_url VARCHAR(500) NULL;
