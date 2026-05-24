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

### 2. Možnosti spuštění

Projekt lze spustit dvěma způsoby:

#### A) Vývojový režim (Local Dev Mode) - Doporučeno pro testování API
Spustí pouze infrastrukturu v Dockeru, backend běží lokálně připojený na oddělenou dev databázi.

1. Spuštění infrastruktury (Keycloak + PostgreSQL dev a prod):
   ```bash
   docker-compose up -d
   ```
2. Spuštění backendu (využije profil `dev` a dev databázi na portu `5433`):
   ```bash
   ./gradlew bootRun --args='--spring.profiles.active=dev'
   ```
> 💡 Pro testování API v tomto režimu využijte připravené HTTP requesty ve složce [`debug-requests/`](debug-requests/README.md).

#### B) Produkční režim (Plně v Dockeru)
Spustí celou aplikaci (databázi, Keycloak i backend) kompletně v Dockeru. Backend se připojí na hlavní produkční databázi na portu `5432`.

```bash
docker-compose --profile prod up -d --build
```
*(Backend poběží v kontejneru `bikesharing_backend` na výchozím portu **8090**).*

### 3. Přístup k aplikaci

- **Vývojový režim (Dev)**:
  - API: **http://localhost:8091**
  - Swagger UI: **http://localhost:8091/swagger**
- **Produkční režim (Docker)**:
  - API: **http://localhost:8090**
  - Swagger UI: **http://localhost:8090/swagger**
- **Keycloak Admin**: **http://localhost:8080** (přihlášení: `admin` / `123`)

## Testování

Před spuštěním testů se ujistěte, že jste v kořenové složce projektu:

```bash
cd ea_ls2025-2026_xharasta
```

Na Windows například:

```powershell
cd C:\Users\lazek\Desktop\EAprojekt\ea_ls2025-2026_xharasta
```

Nejdříve spusťte Docker infrastrukturu:

```bash
docker-compose up -d
```

Testy používají databázi `test`. Pokud ještě neexistuje, vytvořte ji v PostgreSQL kontejneru:

```bash
docker exec -it bike_sharing psql -U postgres -d template1 -c "CREATE DATABASE test;"
```

> Pokud databáze už existuje, příkaz může zahlásit chybu `database "test" already exists`. V takovém případě pokračujte dál.

Spuštění testů:

```bash
./gradlew test
```

Na Windows v PowerShellu:

```powershell
.\gradlew.bat test
```

Úspěšný běh končí výpisem `BUILD SUCCESSFUL`.

### Performance testy

Performance test GET endpointů se spouští samostatně, aby nezpomaloval běžné testy. Test pokrývá GET endpointy napříč doménami:

- `defect`
- `evaluation`
- `ride`
- `station`
- `statistics`
- `user`

```bash
./gradlew performanceTest
```

Na Windows v PowerShellu:

```powershell
.\gradlew.bat performanceTest
```

Ve výchozím nastavení vygeneruje `100000` jízd za jeden měsíc, k nim testovací uživatele, defekty a hodnocení, a ověří, že každý měřený GET endpoint doběhne do `10000 ms`.
V konzoli vypisuje časy jednotlivých endpointů ve formátu `Performance: GET ... took ... ms`.

Pokud chcete test spustit znovu i ve chvíli, kdy Gradle hlásí `up-to-date`, použijte:

```bash
./gradlew performanceTest --rerun-tasks
```

Na Windows:

```powershell
.\gradlew.bat performanceTest --rerun-tasks
```

Hodnoty lze upravit přes systémové properties, například:

```bash
./gradlew performanceTest -Dperformance.rows=200000 -Dperformance.relatedRows=2000 -Dperformance.maxEndpointMillis=5000
```

Na Windows:

```powershell
.\gradlew.bat performanceTest -Dperformance.rows=200000 -Dperformance.relatedRows=2000 -Dperformance.maxEndpointMillis=5000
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
