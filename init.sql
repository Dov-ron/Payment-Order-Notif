CREATE DATABASE IF NOT EXISTS order_db;
CREATE DATABASE IF NOT EXISTS payment_db;
CREATE DATABASE IF NOT EXISTS notification_db;

GRANT ALL PRIVILEGES ON order_db.* TO 'appuser'@'%';
GRANT ALL PRIVILEGES ON payment_db.* TO 'appuser'@'%';
GRANT ALL PRIVILEGES ON notification_db.* TO 'appuser'@'%';

FLUSH PRIVILEGES;