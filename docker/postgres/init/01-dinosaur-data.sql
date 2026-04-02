-- Datos de prueba para desarrollo local / Docker.
-- Todos los registros arrancan en ALIVE: el scheduler los pasa a ENDANGERED o EXTINCT segun extinction_date.
-- Categorias (respecto al momento en que corre el scheduler):
--   - extinction_date <= now()                    -> EXTINCT
--   - now() < extinction_date <= now() + 24h    -> ENDANGERED (solo si seguian ALIVE)
--   - extinction_date > now() + 24h             -> siguen ALIVE
-- Idempotente: ON CONFLICT (name) DO NOTHING

INSERT INTO dinosaurs (name, species, discovery_date, extinction_date, status) VALUES
    -- Varios que deben pasar a EXTINCT (extincion ya ocurrio o es ahora)
    ('Tyrannosaurus Rex', 'Theropod', TIMESTAMP '1902-08-12 10:00:00', NOW() - INTERVAL '5 minutes', 'ALIVE'),
    ('Triceratops', 'Ceratopsian', TIMESTAMP '1889-05-01 09:00:00', NOW() - INTERVAL '1 hour', 'ALIVE'),
    ('Stegosaurus', 'Stegosaur', TIMESTAMP '1877-02-15 11:30:00', NOW() - INTERVAL '1 day', 'ALIVE'),
    ('Velociraptor', 'Dromaeosaur', TIMESTAMP '1924-08-11 14:00:00', NOW() - INTERVAL '7 days', 'ALIVE'),
    ('Diplodocus', 'Sauropod', TIMESTAMP '1878-12-02 08:45:00', NOW() - INTERVAL '30 days', 'ALIVE'),

    -- Varios que deben pasar a ENDANGERED (ventana de 24 h antes de la extincion)
    ('Spinosaurus', 'Theropod', TIMESTAMP '1915-04-24 10:00:00', NOW() + INTERVAL '10 minutes', 'ALIVE'),
    ('Brachiosaurus', 'Sauropod', TIMESTAMP '1903-09-24 12:00:00', NOW() + INTERVAL '1 hour', 'ALIVE'),
    ('Apatosaurus', 'Sauropod', TIMESTAMP '1877-12-09 15:00:00', NOW() + INTERVAL '6 hours', 'ALIVE'),
    ('Ankylosaurus', 'Ankylosaur', TIMESTAMP '1908-04-01 09:30:00', NOW() + INTERVAL '12 hours', 'ALIVE'),
    ('Parasaurolophus', 'Hadrosaur', TIMESTAMP '1922-08-12 11:00:00', NOW() + INTERVAL '23 hours', 'ALIVE'),
    ('Allosaurus', 'Theropod', TIMESTAMP '1877-12-12 14:15:00', NOW() + INTERVAL '24 hours', 'ALIVE'),

    -- Varios que deben permanecer ALIVE en la primera corrida (extincion a mas de 24 h)
    ('Giganotosaurus', 'Theropod', TIMESTAMP '1995-07-20 10:00:00', NOW() + INTERVAL '25 hours', 'ALIVE'),
    ('Carnotaurus', 'Theropod', TIMESTAMP '1985-12-01 16:00:00', NOW() + INTERVAL '3 days', 'ALIVE'),
    ('Pachycephalosaurus', 'Pachycephalosaur', TIMESTAMP '1937-06-30 11:00:00', NOW() + INTERVAL '14 days', 'ALIVE'),
    ('Baryonyx', 'Theropod', TIMESTAMP '1986-01-01 09:00:00', NOW() + INTERVAL '30 days', 'ALIVE'),
    ('Iguanodon', 'Ornithopod', TIMESTAMP '1825-02-10 10:00:00', TIMESTAMP '2099-12-31 23:59:59', 'ALIVE')
ON CONFLICT (name) DO NOTHING;
