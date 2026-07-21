-- Demo data. Run after create_database.sql.
-- Passwords: admin / Admin@123, all other users User@123 (see root README).
-- lina.saleh is deactivated on purpose to demo the inactive-login case.

USE task_management_db;

INSERT INTO users (id, username, name, email, password, role, active) VALUES
  (1, 'admin',       'Admin', 'admin@example.com', '$2y$10$MOGx/e7Vmp7TbWcZkVGCe.JouBSYTS1Oam./ybn1HDsQU26kTl2Iu', 'ADMIN', TRUE),
  (2, 'john.doe',    'John Doe',             'john.doe@example.com',       '$2y$10$SXZsv3mGVZzb2rr3.tTsq.wSdpRN1qKhPO9WtAO6wvXdo9HXsLARu', 'USER',  TRUE),
  (3, 'sara.ahmed',  'Sara Ahmed',           'sara.ahmed@example.com',     '$2y$10$9gsbiCCrCCQR0FVg7KOhXOhWbkmzUEzp53kjUbNlQyFrixMfn6UrK', 'USER',  TRUE),
  (4, 'omar.khalil', 'Omar Khalil',          'omar.khalil@example.com',    '$2y$10$eTw0Lh2yR6Z13SW9FIUmae8XEovK8Y5lkHXCBFAolAiiFDUjXFTh2', 'USER',  TRUE),
  (5, 'lina.saleh',  'Lina Saleh',           'lina.saleh@example.com',     '$2y$10$SgTAj6PdzwP4O0YfIdtg4eo9eCl1OE7eIqON2uCRR4zDfJXOStdn2', 'USER',  FALSE);

INSERT INTO tasks (id, title, description, assignee_id, status, due_date) VALUES
  (1, 'Prepare project kickoff document',   'Draft the kickoff document covering scope, milestones, and stakeholders.',            2, 'COMPLETED',   '2026-07-10'),
  (2, 'Design login page mockup',           'Create a responsive mockup for the login page following the Bootstrap style guide.',  3, 'COMPLETED',   '2026-07-14'),
  (3, 'Implement user search endpoint',     'Add search and filtering by name, role, and status to the users API.',                2, 'IN_PROGRESS', '2026-07-24'),
  (4, 'Write database backup runbook',      'Document the steps to back up and restore the MariaDB database.',                     4, 'IN_PROGRESS', '2026-07-27'),
  (5, 'Review security configuration',      'Audit JWT expiry settings, CORS rules, and endpoint role restrictions.',              3, 'PENDING',     '2026-07-30'),
  (6, 'Fix task table pagination',          'Task list breaks when more than 50 rows are returned; investigate and fix.',          2, 'PENDING',     '2026-08-03'),
  (7, 'Update onboarding guide',            'Refresh the onboarding guide with the new environment setup instructions.',           4, 'PENDING',     '2026-08-07'),
  (8, 'Prepare monthly status report',      'Compile July metrics and summarize progress for the monthly report.',                 3, 'PENDING',     '2026-08-10');

INSERT INTO comments (task_id, author_id, content, created_at) VALUES
  (1, 1, 'Please make sure the stakeholder list includes the QA team.',            '2026-07-08 09:15:00'),
  (1, 2, 'Added QA and DevOps. Document is ready for review.',                     '2026-07-09 14:30:00'),
  (1, 1, 'Reviewed and approved. Marking as completed.',                           '2026-07-10 10:05:00'),
  (3, 2, 'Filtering by role works; still finishing the combined name+status case.','2026-07-17 11:20:00'),
  (3, 1, 'Sounds good, keep the query readable and split it if it grows.',         '2026-07-17 16:45:00'),
  (4, 4, 'Backup section drafted, restore steps still pending verification.',      '2026-07-18 08:50:00'),
  (5, 3, 'Will start this after the mockup handoff on Monday.',                    '2026-07-18 13:10:00');
