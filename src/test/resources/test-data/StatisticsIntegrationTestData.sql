INSERT INTO station (id, external_station_id, name) VALUES (1, '100', 'Hlavní nádraží');
INSERT INTO station (id, external_station_id, name) VALUES (2, '101', 'Náměstí Svobody');
INSERT INTO station (id, external_station_id, name) VALUES (3, '102', 'Česká');
INSERT INTO station (id, external_station_id, name) VALUES (4, '103', 'Mendlovo náměstí');
INSERT INTO station (id, external_station_id, name) VALUES (5, '104', 'Výstaviště');

-- Total 10 rides
INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (1, 'RIDE-001', 'CLASSIC_BIKE', '2026-05-14 08:00:00', '2026-05-14 08:30:00', 1, 2, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER'); -- 30m, THU 8h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (2, 'RIDE-002', 'ELECTRIC_BIKE', '2026-05-14 08:15:00', '2026-05-14 08:45:00', 1, 3, 49.1951, 16.6068, 49.2000, 16.6100, 'CASUAL'); -- 30m, THU 8h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (3, 'RIDE-003', 'CLASSIC_BIKE', '2026-05-14 09:00:00', '2026-05-14 09:45:00', 2, 4, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER'); -- 45m, THU 9h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (4, 'RIDE-004', 'ELECTRIC_BIKE', '2026-05-15 16:00:00', '2026-05-15 16:15:00', 3, 1, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER'); -- 15m, FRI 16h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (5, 'RIDE-005', 'CLASSIC_BIKE', '2026-05-15 17:00:00', '2026-05-15 18:00:00', 4, 5, 49.1951, 16.6068, 49.2000, 16.6100, 'CASUAL'); -- 60m, FRI 17h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (6, 'RIDE-006', 'ELECTRIC_BIKE', '2026-05-16 10:00:00', '2026-05-16 10:20:00', 1, 2, 49.1951, 16.6068, 49.2000, 16.6100, 'CASUAL'); -- 20m, SAT 10h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (7, 'RIDE-007', 'CLASSIC_BIKE', '2026-05-16 14:00:00', '2026-05-16 14:10:00', 2, 3, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER'); -- 10m, SAT 14h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (8, 'RIDE-008', 'ELECTRIC_BIKE', '2026-05-17 11:00:00', '2026-05-17 11:30:00', 5, 1, 49.1951, 16.6068, 49.2000, 16.6100, 'CASUAL'); -- 30m, SUN 11h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (9, 'RIDE-009', 'CLASSIC_BIKE', '2026-05-17 11:00:00', '2026-05-17 12:00:00', 5, 2, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER'); -- 60m, SUN 11h

INSERT INTO ride (id, external_ride_id, bike_type, started_at, ended_at, start_station_id, end_station_id, start_lat, start_lng, end_lat, end_lng, user_type)
VALUES (10, 'RIDE-010', 'CLASSIC_BIKE', '2026-05-18 07:00:00', '2026-05-18 07:45:00', 1, 2, 49.1951, 16.6068, 49.2000, 16.6100, 'MEMBER'); -- 45m, MON 7h

ALTER SEQUENCE station_id_seq RESTART WITH 6;
ALTER SEQUENCE ride_sequence RESTART WITH 11;
