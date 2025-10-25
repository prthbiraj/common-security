INSERT INTO permissions (name) VALUES
('USER_READ'),
('USER_WRITE'),
('ADMIN_READ'),
('ADMIN_WRITE');

INSERT INTO roles (name) VALUES
('ROLE_USER'),
('ROLE_ADMIN');

INSERT INTO roles_permissions (role_id, permission_id) VALUES
(1, 1),
(1, 2),
(2, 1),
(2, 2),
(2, 3),
(2, 4);

INSERT INTO users (username, password, email, enabled) VALUES
('alice', 'test123', 'alice@example.com', true),
('bob', 'test123', 'bob@example.com', true);

INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1),
(2, 2);

INSERT INTO mfa_secrets (user_id, secret_key, active) VALUES
(1, 'MFASECRET123', true),
(2, 'MFASECRET456', true);

INSERT INTO sessions (user_id, jwt_token, expires_at) VALUES
(1, 'sample-jwt-token-1', DATEADD('DAY', 1, CURRENT_TIMESTAMP())),
(2, 'sample-jwt-token-2', DATEADD('DAY', 1, CURRENT_TIMESTAMP()));
