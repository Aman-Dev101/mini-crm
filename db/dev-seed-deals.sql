-- Development deals. Run once, after dev-seed.sql and dev-seed-contacts.sql.
INSERT INTO deals (account_id, contact_id, owner_id, title, amount, stage, expected_close_date) VALUES
  ((SELECT id FROM accounts WHERE name = 'Acme Corp'),
   (SELECT id FROM contacts WHERE email = 'jane.doe@acme.example'),
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'Acme annual license', 25000.00, 'LEAD', '2027-02-15'),
  ((SELECT id FROM accounts WHERE name = 'Acme Corp'),
   (SELECT id FROM contacts WHERE email = 'rahul.verma@acme.example'),
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'Acme support renewal', 9000.00, 'QUALIFIED', '2027-01-31'),
  ((SELECT id FROM accounts WHERE name = 'Globex'),
   (SELECT id FROM contacts WHERE email = 'priya.sharma@globex.example'),
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'Globex platform migration', 80000.00, 'QUALIFIED', '2027-03-20'),
  ((SELECT id FROM accounts WHERE name = 'Globex'),
   NULL,
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'Globex pilot project', 12000.00, 'WON', '2026-12-10');