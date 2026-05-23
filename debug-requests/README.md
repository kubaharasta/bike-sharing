# Debug Requests

HTTP soubory pro ruční testování API.

---

## Soubory

| Soubor | Popis |
|--------|-------|
| `auth.http` | ⬅️ **Začni tady** — přihlášení přes Keycloak, získání JWT tokenu |
| `rides.http` | CRUD operace nad jízdami |
| `stations.http` | CRUD operace nad stanicemi |
| `statistics.http` | Všechny statistické endpointy (veřejné, bez tokenu) |
| `users.http` | Uživatelský profil |

---

## Spuštění (krok za krokem)

### 1. Spusť infrastrukturu (PostgreSQL + Keycloak)

```
docker-compose up -d
```

> ⚠️ Backend kontejner se **nespustí automaticky** — port 8090 zůstane volný pro lokální `bootRun`.
> Spuštěné kontejnery: `bike_sharing` (port 5432), `bike_sharing_dev` (port 5433), `keycloak` (port 8080)

### 2. Spusť backend lokálně

```
./gradlew bootRun --args='--spring.profiles.active=dev'
```

> Použije **samostatnou dev databázi** `bike_sharing_dev` na portu 5433 — hlavní data zůstanou nedotčena.
> Backend bude dostupný na `http://localhost:8091`.

### 3. Získej JWT token — otevři `auth.http`

Spusť jeden z loginů a zkopíruj hodnotu `access_token` z odpovědi:

```
"access_token": "eyJhbGci...  <-- toto zkopíruj"
```

### 4. Vlož token do souboru, který chceš použít

Na začátku `rides.http` nebo `stations.http` nahraď starý token:

```
@adminToken = eyJhbGci...  ← sem vlož token admin-user
@userToken  = eyJhbGci...  ← sem vlož token user
```

### 5. Odesílej requesty

---

## Uživatelé v Keycloaku

| Username | Heslo | Role | Použití |
|----------|-------|------|---------|
| `admin-user` | `123` | USER + **ADMIN** | POST, PUT, DELETE operace |
| `user` | `123` | USER | Pouze `/users` endpoint |

---

## Oprávnění

| Endpoint | GET | POST / PUT / DELETE |
|----------|-----|---------------------|
| `/rides` | ✅ Veřejné | 🔒 ADMIN |
| `/stations` | ✅ Veřejné | 🔒 ADMIN |
| `/statistics/**` | ✅ Veřejné | — |
| `/users` | 🔑 USER / ADMIN | 🔑 USER / ADMIN |

---

## Alternativa — Docker backend (produkční režim)

Pokud chceš spustit backend jako Docker kontejner (připojený k `bike_sharing` DB na portu 5432):

```
docker-compose --profile prod up -d
```

> 💡 V tomto režimu běží backend v Dockeru na výchozím portu **8090** (`http://localhost:8090`). 
> Lokální vývoj (bootRun) běží na portu **8091**, takže mohou běžet oba současně bez kolize!
