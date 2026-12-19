-- Development activities. Run once, after the account, contact and deal seed files.
INSERT INTO activities (deal_id, user_id, type, notes, activity_date) VALUES
  ((SELECT id FROM deals WHERE title = 'Acme annual license'),
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'CALL', 'Intro call with Jane about licensing needs.', now() - interval '5 days'),
  ((SELECT id FROM deals WHERE title = 'Acme annual license'),
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'EMAIL', 'Sent the pricing proposal.', now() - interval '3 days'),
  ((SELECT id FROM deals WHERE title = 'Globex platform migration'),
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'MEETING', 'Kick-off meeting with the engineering team.', now() - interval '2 days'),
  ((SELECT id FROM deals WHERE title = 'Globex platform migration'),
   (SELECT id FROM users WHERE email = 'admin@crm.local'),
   'NOTE', 'Budget approved by Priya; waiting for legal review.', now() - interval '1 day');