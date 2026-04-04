-- 为 spot 表补齐地理与扩展字段，修复 MyBatis-Plus 通用查询报错
-- 兼容 MySQL 5.7+：通过 information_schema 判断后再执行 ALTER

SET @db_name = DATABASE();

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
      AND TABLE_NAME = 'spot'
      AND COLUMN_NAME = 'longitude'
  ),
  'SELECT 1',
  'ALTER TABLE `spot` ADD COLUMN `longitude` DOUBLE NULL COMMENT ''longitude'' AFTER `spotStatus`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
      AND TABLE_NAME = 'spot'
      AND COLUMN_NAME = 'latitude'
  ),
  'SELECT 1',
  'ALTER TABLE `spot` ADD COLUMN `latitude` DOUBLE NULL COMMENT ''latitude'' AFTER `longitude`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
      AND TABLE_NAME = 'spot'
      AND COLUMN_NAME = 'rating'
  ),
  'SELECT 1',
  'ALTER TABLE `spot` ADD COLUMN `rating` DOUBLE NULL COMMENT ''rating'' AFTER `latitude`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
      AND TABLE_NAME = 'spot'
      AND COLUMN_NAME = 'phone'
  ),
  'SELECT 1',
  'ALTER TABLE `spot` ADD COLUMN `phone` VARCHAR(32) NULL COMMENT ''phone'' AFTER `rating`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
