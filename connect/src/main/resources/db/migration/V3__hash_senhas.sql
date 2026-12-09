CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE usuarios
SET senha = crypt(senha, gen_salt('bf', 10))
WHERE senha NOT LIKE '$2%';