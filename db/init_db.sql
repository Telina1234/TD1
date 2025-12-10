
CREATE DATABASE product_management_db;

CREATE USER product_manager_user WITH PASSWORD '123456';


GRANT ALL PRIVILEGES ON DATABASE product_management_db TO product_manager_user;


GRANT USAGE ON SCHEMA public TO product_manager_user;
GRANT CREATE ON SCHEMA public TO product_manager_user;
GRANT CONNECT ON DATABASE product_management_db TO product_manager_user;