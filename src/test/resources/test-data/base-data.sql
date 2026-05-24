INSERT INTO station (id, external_station_id, name) VALUES (1, '100', 'Hlavní nádraží');
INSERT INTO station (id, external_station_id, name) VALUES (2, '101', 'Náměstí Svobody');

INSERT INTO bike_user (id, keycloak_id, first_name, last_name, email) VALUES (CAST('11111111-1111-1111-1111-111111111111' AS UUID), 'admin-user-id', 'Admin', 'User', 'admin@example.com');
INSERT INTO bike_user (id, keycloak_id, first_name, last_name, email) VALUES (CAST('22222222-2222-2222-2222-222222222222' AS UUID), 'k-2', 'Marie', 'Novakova', 'marie@example.com');

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type, user_id)
VALUES (1, 'RIDE-001', 'CLASSIC_BIKE', '2026-05-14 08:00:00', '2026-05-14 08:30:00', 1, 2, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER', CAST('11111111-1111-1111-1111-111111111111' AS UUID));



ALTER SEQUENCE station_id_seq RESTART WITH 3;
ALTER SEQUENCE ride_sequence RESTART WITH 2;