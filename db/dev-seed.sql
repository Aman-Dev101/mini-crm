-- Development seed data. The password hash is a placeholder; real BCrypt users come with JWT login.
INSERT INTO users (full_name, email, password_hash, role)
VALUES ('Dev Admin', 'admin@crm.local', 'placeholder-not-a-real-hash', 'ADMIN');

INSERT INTO accounts (name, industry, website, owner_id) VALUES
  ('Acme Corp', 'Manufacturing', 'https://acme.example', (SELECT id FROM users WHERE email = 'admin@crm.local')),
  ('Globex',    'Software',      'https://globex.example', (SELECT id FROM users WHERE email = 'admin@crm.local'));