-- WRAMPATH: add an explicitly separate company-level contact channel.
-- Run once against the existing wrampath database. Does not delete or overwrite data.
SET @schema_name = DATABASE();
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@schema_name AND TABLE_NAME='startups' AND COLUMN_NAME='company_contact_email')=0, 'ALTER TABLE startups ADD COLUMN company_contact_email VARCHAR(190) NULL', 'SELECT "company_contact_email already exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@schema_name AND TABLE_NAME='startups' AND COLUMN_NAME='company_contact_type')=0, 'ALTER TABLE startups ADD COLUMN company_contact_type VARCHAR(60) NULL', 'SELECT "company_contact_type already exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@schema_name AND TABLE_NAME='startups' AND COLUMN_NAME='company_contact_source')=0, 'ALTER TABLE startups ADD COLUMN company_contact_source VARCHAR(350) NULL', 'SELECT "company_contact_source already exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = IF((SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@schema_name AND TABLE_NAME='startups' AND COLUMN_NAME='company_contact_verified_date')=0, 'ALTER TABLE startups ADD COLUMN company_contact_verified_date DATE NULL', 'SELECT "company_contact_verified_date already exists"');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
