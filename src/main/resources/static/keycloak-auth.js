/**
 * Keycloak Authorization Code Flow
 *
 * Configuration is extracted from the data attributes on the body tag:
 * data-keycloak-url    = "http://localhost:8080"
 * data-keycloak-realm  = "EA"
 * data-keycloak-client = "web-app"
 */

const keycloak = (() => {
    const config = {
        url:      document.body.dataset.keycloakUrl    || "http://localhost:8080",
        realm:    document.body.dataset.keycloakRealm  || "EA",
        clientId: document.body.dataset.keycloakClient || "web-app"
    };

    const TOKEN_KEY   = "kc_access_token";
    const REFRESH_KEY = "kc_refresh_token";
    const EXPIRES_KEY = "kc_expires_at";
    const STATE_KEY   = "kc_state";

    console.log("[Keycloak] Config:", config);

    // --- Token storage ---
    function saveTokens(data) {
        sessionStorage.setItem(TOKEN_KEY,   data.access_token);
        sessionStorage.setItem(REFRESH_KEY, data.refresh_token || "");
        sessionStorage.setItem(EXPIRES_KEY, Date.now() + (data.expires_in - 10) * 1000);
        console.log("[Keycloak] Tokens saved, expires in", data.expires_in, "s");
    }

    function clearTokens() {
        sessionStorage.removeItem(TOKEN_KEY);
        sessionStorage.removeItem(REFRESH_KEY);
        sessionStorage.removeItem(EXPIRES_KEY);
        sessionStorage.removeItem(STATE_KEY);
    }

    function isTokenValid() {
        const token   = sessionStorage.getItem(TOKEN_KEY);
        const expires = sessionStorage.getItem(EXPIRES_KEY);
        return !!(token && expires && Date.now() < Number(expires));
    }

    // --- CSRF protection ---
    function randomState() {
        return Math.random().toString(36).slice(2) + Math.random().toString(36).slice(2);
    }

    // --- Helper to build Base OAuth2 parameters ---
    function buildAuthParams(redirectPath, state) {
        const redirectUri = window.location.origin + (redirectPath || "/dashboard");
        const params = new URLSearchParams({
            client_id:     config.clientId,
            redirect_uri:  redirectUri,
            response_type: "code",
            scope:         "openid",
            state:         state
        });

        return params.toString();
    }

    // --- Keycloak Login Redirect ---
    function login(redirectPath) {
        const state = randomState();
        sessionStorage.setItem(STATE_KEY, state);

        const params = buildAuthParams(redirectPath, state);
        const authUrl = `${config.url}/realms/${config.realm}/protocol/openid-connect/auth?${params}`;

        console.log("[Keycloak] Redirecting to login:", authUrl);
        window.location.href = authUrl;
    }

    // --- Keycloak Registration Redirect ---
    function register(options = {}) {
        const state = randomState();
        sessionStorage.setItem(STATE_KEY, state);

        const redirectPath = options.redirectUri ? new URL(options.redirectUri).pathname : "/dashboard";
        const params = buildAuthParams(redirectPath, state);

        const regUrl = `${config.url}/realms/${config.realm}/protocol/openid-connect/registrations?${params}`;

        console.log("[Keycloak] Redirecting to registration:", regUrl);
        window.location.href = regUrl;
    }

    async function handleCallback() {
        const params      = new URLSearchParams(window.location.search);
        const code        = params.get("code");
        const returnState = params.get("state");
        const savedState  = sessionStorage.getItem(STATE_KEY);

        console.log("[Keycloak] handleCallback - code:", !!code, "state match:", returnState === savedState);

        if (!code) {
            console.warn("[Keycloak] No code in URL");
            return false;
        }

        const redirectUri = window.location.origin + "/dashboard";
        const body = new URLSearchParams({
            grant_type:   "authorization_code",
            client_id:    config.clientId,
            code:         code,
            redirect_uri: redirectUri
        });

        try {
            const response = await fetch(
                `${config.url}/realms/${config.realm}/protocol/openid-connect/token`,
                {
                    method:  "POST",
                    body:    body,
                    headers: { "Content-Type": "application/x-www-form-urlencoded" }
                }
            );

            const data = await response.json();
            console.log("[Keycloak] Token response status:", response.status);

            if (!response.ok) {
                console.error("[Keycloak] Token exchange failed:", data);
                clearTokens();
                return false;
            }

            saveTokens(data);
            sessionStorage.removeItem(STATE_KEY);

            // clean up URL
            window.history.replaceState({}, "", "/dashboard");
            return true;
        } catch (err) {
            console.error("[Keycloak] Token exchange error:", err);
            clearTokens();
            return false;
        }
    }

    // --- refresh access token ---
    async function refreshToken() {
        const refreshTok = sessionStorage.getItem(REFRESH_KEY);
        if (!refreshTok) return false;

        const body = new URLSearchParams({
            grant_type:    "refresh_token",
            client_id:     config.clientId,
            refresh_token: refreshTok
        });

        try {
            const response = await fetch(
                `${config.url}/realms/${config.realm}/protocol/openid-connect/token`,
                {
                    method:  "POST",
                    body:    body,
                    headers: { "Content-Type": "application/x-www-form-urlencoded" }
                }
            );
            if (!response.ok) { clearTokens(); return false; }
            saveTokens(await response.json());
            return true;
        } catch {
            clearTokens();
            return false;
        }
    }

    // --- get valid access token ---
    async function getToken() {
        if (isTokenValid()) return sessionStorage.getItem(TOKEN_KEY);
        if (await refreshToken()) return sessionStorage.getItem(TOKEN_KEY);
        return null;
    }

    // --- logout user ---
    async function logout() {
        const refreshTok = sessionStorage.getItem(REFRESH_KEY);
        if (refreshTok) {
            const body = new URLSearchParams({
                client_id:     config.clientId,
                refresh_token: refreshTok
            });
            try {
                await fetch(
                    `${config.url}/realms/${config.realm}/protocol/openid-connect/logout`,
                    {
                        method:  "POST",
                        body:    body,
                        headers: { "Content-Type": "application/x-www-form-urlencoded" }
                    }
                );
            } catch { }
        }
        clearTokens();
        window.location.href = "/";
    }

    /**
     * Use on the dashboard page:
     * - If URL has ?code= → exchange it for tokens
     * - If token is valid → allow access
     * - Otherwise → redirect to homepage
     */
    async function requireAuth() {
        const urlParams  = new URLSearchParams(window.location.search);
        const hasCode    = urlParams.has("code");

        if (hasCode) {
            console.log("[Keycloak] Handling OAuth2 callback...");
            const ok = await handleCallback();
            if (!ok) {
                console.warn("[Keycloak] Callback failed, redirecting to login");
                window.location.href = "/";
                return false;
            }
            return true;
        }

        if (isTokenValid()) {
            console.log("[Keycloak] Token is valid");
            return true;
        }

        if (await refreshToken()) {
            console.log("[Keycloak] Token refreshed successfully");
            return true;
        }

        console.warn("[Keycloak] Not authenticated, redirecting to login");
        window.location.href = "/";
        return false;
    }

    async function authFetch(url, options = {}) {
        const token   = await getToken();
        const headers = {
            ...(options.headers || {}),
            ...(token ? { Authorization: `Bearer ${token}` } : {})
        };
        return fetch(url, { ...options, headers });
    }

    return { login, register, logout, getToken, requireAuth, authFetch, isTokenValid };
})();
