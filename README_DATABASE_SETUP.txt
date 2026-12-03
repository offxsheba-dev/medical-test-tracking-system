MEDICAL TEST TRACKING SYSTEM - DATABASE SETUP

1. Start MySQL in XAMPP.
2. The database should already exist with these tables:
   - patients(patient_id, surname, other_name, phone_number, gender)
   - staff(staff_id, full_name, username, password, role)
   - medical_tests(test_id, reference_no, patient_id, test_name, test_date, status)
3. In phpMyAdmin, select the medical_test_tracking_system database.
4. Open the SQL tab and run database/create_initial_admin.sql.
5. Open this project in NetBeans and make sure the MySQL Connector JAR is under Libraries.
   This project currently uses the Connector/J 5.1.48 driver class:
   com.mysql.jdbc.Driver
6. Run MedicalLogin.java (or run the project).

FIRST ADMINISTRATOR LOGIN

The initial administrator account is created using the
database setup SQL script.

For security, configure your own administrator password
before running the setup script. Do not use demo credentials
in a production environment.