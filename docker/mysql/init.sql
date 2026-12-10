-- Une base logique par service qui persiste des données (aucune base partagée entre services).
-- Exécuté une seule fois, à la première création du conteneur, avec le compte root.
CREATE DATABASE IF NOT EXISTS patient_db      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS praticien_db    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS rdv_db          CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS notification_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON patient_db.*      TO 'santeplus'@'%';
GRANT ALL PRIVILEGES ON praticien_db.*    TO 'santeplus'@'%';
GRANT ALL PRIVILEGES ON rdv_db.*          TO 'santeplus'@'%';
GRANT ALL PRIVILEGES ON notification_db.* TO 'santeplus'@'%';
FLUSH PRIVILEGES;
