-- password = admin123
INSERT INTO users (id, username, password) VALUES (1, 'admin', '$2a$10$mKhg49kzTJfHS.aZGgCmM./bpBTv.1KQNwxcDeLxpTxW0PAwfy2ju');

-- password = user123
INSERT INTO users (id, username, password) VALUES (2, 'user', '$2a$10$FNiCmthksOSKtU5UVLPEY.8m.MBWDa/RTkAFUquvuVx6fODW15koW');

INSERT INTO user_roles (user_id, roles) VALUES (1, 'ROLE_ADMIN');
INSERT INTO user_roles (user_id, roles) VALUES (1, 'ROLE_USER');
INSERT INTO user_roles (user_id, roles) VALUES (2, 'ROLE_USER');