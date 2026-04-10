-- Asignacion de roles para pruebas manuales
-- Requisito: los usuarios deben existir en tabla users (registrados por /api/v1/auth/register)

-- 1) CLIENTE -> diegoramosg3b@gmail.com
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = 'CLIENTE'
WHERE u.email = 'diegoramosg3b@gmail.com'
ON CONFLICT DO NOTHING;

-- 2) ADMIN_NEGOCIO -> admin.sprint2a@demo.com
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = 'ADMIN_NEGOCIO'
WHERE u.email = 'admin.sprint2a@demo.com'
ON CONFLICT DO NOTHING;

-- 3) STAFF -> staff.sprint2a@demo.com
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = 'STAFF'
WHERE u.email = 'staff.sprint2a@demo.com'
ON CONFLICT DO NOTHING;

-- 4) SUPER_ADMIN -> superadmin.sprint2a@demo.com
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
JOIN roles r ON r.name = 'SUPER_ADMIN'
WHERE u.email = 'superadmin.sprint2a@demo.com'
ON CONFLICT DO NOTHING;

-- Opcional: convertir tu usuario personal en admin o super admin
-- INSERT INTO user_roles (user_id, role_id)
-- SELECT u.id, r.id
-- FROM users u
-- JOIN roles r ON r.name = 'ADMIN_NEGOCIO'
-- WHERE u.email = 'diegoramosg3b@gmail.com'
-- ON CONFLICT DO NOTHING;

-- INSERT INTO user_roles (user_id, role_id)
-- SELECT u.id, r.id
-- FROM users u
-- JOIN roles r ON r.name = 'SUPER_ADMIN'
-- WHERE u.email = 'diegoramosg3b@gmail.com'
-- ON CONFLICT DO NOTHING;
