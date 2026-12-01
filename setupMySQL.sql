-- To delete (Don't run this unless deleting)
USE loandb;
DROP TABLE IF EXISTS log_in, loan, customer;

-- To create (Run this before backend)
CREATE DATABASE IF NOT EXISTS loandb;
CREATE USER IF NOT EXISTS 'loanapp'@'localhost' IDENTIFIED BY 'loanapp';
GRANT ALL PRIVILEGES ON loandb.* TO 'loanapp'@'localhost';
FLUSH PRIVILEGES;
 
-- The backend creates the tables (customer, loan, log_in) and the starter rows
-- (admin/admin and customer/customer) the first time it starts.
