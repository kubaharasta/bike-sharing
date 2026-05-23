INSERT INTO station (id, external_station_id, name) VALUES (1, '100', 'Hlavní nádraží');
INSERT INTO station (id, external_station_id, name) VALUES (2, '101', 'Náměstí Svobody');

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (1, 'RIDE-001', 'CLASSIC_BIKE', '2026-05-14 08:00:00', '2026-05-14 08:30:00', 1, 2, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER');

INSERT INTO bike_user (id, keycloak_id, first_name, last_name, email) VALUES ('11111111-1111-1111-1111-111111111111', 'k-1', 'Ivo', 'Novak', 'ivo@example.com');
INSERT INTO bike_user (id, keycloak_id, first_name, last_name, email) VALUES ('22222222-2222-2222-2222-222222222222', 'k-2', 'Marie', 'Novakova', 'marie@example.com');

ALTER SEQUENCE station_id_seq RESTART WITH 3;
ALTER SEQUENCE ride_sequence RESTART WITH 2;