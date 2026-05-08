INSERT INTO role VALUES (1, 'ROLE_ADMIN');
INSERT INTO role VALUES (2, 'ROLE_DOCTOR');
INSERT INTO role VALUES (3, 'ROLE_PATIENT');
INSERT INTO role VALUES (4, 'ROLE_SECRETARY');

-- password for all users: Testing1!

INSERT INTO hospuser (locked, role_id, lastchangepassword, lastlogondatetime, email, username, userpassword) VALUES (0, 1, '2026-05-01 10:00:00', '2026-05-01 10:00:00', 'admin@nyc.com', 'admin', '$2a$12$qXI/R1U0/F2nc8.yH.qkQ.S0Su8pqBqb2nne/0zIMyPf28lIbpGTW');

INSERT INTO hospuser (locked, role_id, lastchangepassword, lastlogondatetime, email, username, userpassword) VALUES (0, 4, '2026-05-01 10:00:00', '2026-05-01 10:00:00', 'secretary@nyc.com', 'secretary', '$2a$12$qXI/R1U0/F2nc8.yH.qkQ.S0Su8pqBqb2nne/0zIMyPf28lIbpGTW');

INSERT INTO hospuser (locked, role_id, lastchangepassword, lastlogondatetime, email, username, userpassword) VALUES (0, 2, '2026-05-01 10:00:00', '2026-05-01 10:00:00', 'doctor@nyc.com', 'doctor', '$2a$12$qXI/R1U0/F2nc8.yH.qkQ.S0Su8pqBqb2nne/0zIMyPf28lIbpGTW');

INSERT INTO hospuser (locked, role_id, lastchangepassword, lastlogondatetime, email, username, userpassword) VALUES (0, 2, '2026-05-01 10:00:00', '2026-05-01 10:00:00', 'doctor2@nyc.com', 'doctor2', '$2a$12$qXI/R1U0/F2nc8.yH.qkQ.S0Su8pqBqb2nne/0zIMyPf28lIbpGTW');

INSERT INTO hospuser (locked, role_id, lastchangepassword, lastlogondatetime, email, username, userpassword) VALUES (0, 3, NULL, '2025-03-14 10:33:40', 'patient@nyc.com', 'patient', '$2a$12$qXI/R1U0/F2nc8.yH.qkQ.S0Su8pqBqb2nne/0zIMyPf28lIbpGTW');
