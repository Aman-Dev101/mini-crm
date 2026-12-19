-- Development contacts. Run once, after dev-seed.sql.
INSERT INTO contacts (account_id, first_name, last_name, email, phone, job_title) VALUES
  ((SELECT id FROM accounts WHERE name = 'Acme Corp'), 'Jane',  'Doe',    'jane.doe@acme.example',        '+1-555-0101',     'Procurement Manager'),
  ((SELECT id FROM accounts WHERE name = 'Acme Corp'), 'Rahul', 'Verma',  'rahul.verma@acme.example',     '+91-98000-00001', 'CTO'),
  ((SELECT id FROM accounts WHERE name = 'Globex'),    'Priya', 'Sharma', 'priya.sharma@globex.example',  '+91-98000-00002', 'Head of Engineering');