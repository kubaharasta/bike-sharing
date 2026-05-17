# EA Projekt – Bike Sharing Dashboard

Týmový projekt do předmětu Enterprise aplikace (LS 2025/2026) na PEF MENDELU.

## Spuštění projektu

### 1. Stažení dat

Data jízd pocházejí z veřejného datasetu **Divvy Bike Sharing**.

1. Přejdi na: **https://divvy-tripdata.s3.amazonaws.com/index.html**
2. Stáhni nejnovější soubor – aktuálně **`202604-divvy-tripdata.zip`**
3. Rozbal archiv a výsledný CSV soubor přejmenuj / ulož jako:

```
src/main/resources/data/rides.csv
```

> Pokud složka `src/main/resources/data/` neexistuje, vytvoř ji ručně.

### 2. Spuštění infrastruktury (Docker)

```bash
docker-compose up -d
```

Spustí:
- PostgreSQL na portu `5432` (db: `bike_sharing`, user: `postgres`, heslo: `123`)
- Keycloak na portu `8080` (admin: `admin` / `123`)

### 3. Spuštění aplikace

```bash
./gradlew bootRun
```

Aplikace běží na **http://localhost:8090** (nebo dle konfigurace v `application.properties`).

### 4. Swagger UI

Po spuštění je API dokumentace dostupná na **http://localhost:8090/swagger**.

---

## Testování

Před spuštěním testů je potřeba vytvořit databázi `test` v PostgreSQL (Docker musí běžet):

```bash
docker exec -it bike_sharing psql -U postgres -d template1 -c "CREATE DATABASE test;"
```

Spuštění testů:

```bash
./gradlew test
```

---

## Struktura projektu

```
src/main/java/cz/mendelu/bikesharing/
├── domain/
│   ├── ride/
│   ├── station/
│   ├── statistics/
│   └── user/
└── utils/

src/main/resources/
├── data/
│   └── rides.csv
└── db/changelog/
```