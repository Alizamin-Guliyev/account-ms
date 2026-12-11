-- Test datası. Bütün istifadəçilərin şifrəsi: Password123 (bazada BCrypt hash kimi saxlanılır)
-- ON CONFLICT sayəsində servis yenidən başlayanda təkrar insert olmur.

INSERT INTO users (id, first_name, last_name, email, password, role, created_at) VALUES
  (1, 'Admin',  'Adminov',   'admin@bank.az',  '$2a$10$OctC2fMJGwFVc5ZV4wytMu9/KYEzxOziocqj6Ht0dFnwp9.8RnGpC', 'ADMIN', now()),
  (2, 'Əli',    'Həsənov',   'ali@bank.az',    '$2a$10$OctC2fMJGwFVc5ZV4wytMu9/KYEzxOziocqj6Ht0dFnwp9.8RnGpC', 'USER',  now()),
  (3, 'Leyla',  'Məmmədova', 'leyla@bank.az',  '$2a$10$OctC2fMJGwFVc5ZV4wytMu9/KYEzxOziocqj6Ht0dFnwp9.8RnGpC', 'USER',  now()),
  (4, 'Rəşad',  'Quliyev',   'rashad@bank.az', '$2a$10$OctC2fMJGwFVc5ZV4wytMu9/KYEzxOziocqj6Ht0dFnwp9.8RnGpC', 'USER',  now()),
  (5, 'Nigar',  'Əliyeva',   'nigar@bank.az',  '$2a$10$OctC2fMJGwFVc5ZV4wytMu9/KYEzxOziocqj6Ht0dFnwp9.8RnGpC', 'USER',  now())
ON CONFLICT (id) DO NOTHING;

INSERT INTO accounts (id, account_number, currency, balance, status, user_id, created_at) VALUES
  (1, 'AZ1000000000000001', 'AZN', 1500.00, 'ACTIVE',  2, now()),
  (2, 'AZ1000000000000002', 'USD',  800.00, 'ACTIVE',  2, now()),
  (3, 'AZ1000000000000003', 'AZN', 2300.50, 'ACTIVE',  3, now()),
  (4, 'AZ1000000000000004', 'EUR',  450.00, 'ACTIVE',  3, now()),
  (5, 'AZ1000000000000005', 'AZN',  100.00, 'BLOCKED', 4, now()),
  (6, 'AZ1000000000000006', 'USD', 3200.00, 'ACTIVE',  4, now()),
  (7, 'AZ1000000000000007', 'AZN',    0.00, 'CLOSED',  5, now()),
  (8, 'AZ1000000000000008', 'EUR',  990.00, 'ACTIVE',  1, now())
ON CONFLICT (id) DO NOTHING;

-- Açıq id-lərlə insert etdiyimiz üçün identity sayğacını irəli çəkirik
SELECT setval(pg_get_serial_sequence('users', 'id'), (SELECT MAX(id) FROM users));
SELECT setval(pg_get_serial_sequence('accounts', 'id'), (SELECT MAX(id) FROM accounts));
