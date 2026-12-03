USE medical_test_tracking_system;

-- Replace the placeholder with your own password before running.
INSERT IGNORE INTO staff (full_name, username, password, role)
VALUES ('System Administrator', 'admin', SHA2('CHANGE_THIS_PASSWORD', 256), 'Administrator');