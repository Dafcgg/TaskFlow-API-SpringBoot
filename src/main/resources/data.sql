INSERT INTO categories (name, description) VALUES
    ('Trabajo', 'Proyectos laborales y entregables'),
    ('Personal', 'Tareas del hogar y vida personal'),
    ('Estudio', 'Cursos, lecturas y prácticas')
ON DUPLICATE KEY UPDATE id = id;

UPDATE users SET role = 'USER' WHERE role IS NULL;
