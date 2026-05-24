const state = {
    dashboard: null,
    usingDemoData: false,
    compareEnabled: false,
    dailyMode: "daily",
    currentView: "overview",
    reportTemplates: [],
    appliedFrom: "",
    appliedTo: "",
    filterActive: false,
    filterTimer: null,
    dashboardRequestId: 0,
    dashboardAbortController: null,
    loadingDashboard: false
};


const formatNumber = new Intl.NumberFormat("cs-CZ");
const shortNumber = new Intl.NumberFormat("en", { notation: "compact", maximumFractionDigits: 1 });
const dateFormatter = new Intl.DateTimeFormat("cs-CZ", { day: "numeric", month: "short" });

document.addEventListener("DOMContentLoaded", () => {
    loadSettings();
    setDefaultDates();
    bindEvents();
    setInitialView();
    // loadDashboard() is now called by dashboard.html AFTER Keycloak auth succeeds
});

function bindEvents() {
    document.getElementById("dateForm").addEventListener("submit", (event) => {
        event.preventDefault();
        applyDateFilter();
    });

    bindDatePickers();

    document.getElementById("filterButton")?.addEventListener("click", (event) => {
        toggleDateFilter();
        event.currentTarget.blur();
    });

    document.getElementById("refreshButton")?.addEventListener("click", (event) => {
        loadDashboard();
        event.currentTarget.blur();
    });

    document.getElementById("compareButton")?.addEventListener("click", () => {
        state.compareEnabled = !state.compareEnabled;
        updateSetting("compare", state.compareEnabled);
        syncCompareButton();
        if (state.dashboard) {
            renderDashboard(state.dashboard);
        }
        setStatus(state.compareEnabled ? "Compare: predchozi obdobi" : statusText(), state.usingDemoData);
    });

    document.querySelectorAll(".segmented button").forEach((button) => {
        button.addEventListener("click", () => {
            state.dailyMode = button.textContent.trim().toLowerCase() === "trend" ? "trend" : "daily";
            updateSetting("trend", state.dailyMode === "trend");
            syncSegmentedButtons();
            if (state.dashboard) {
                renderDashboard(state.dashboard);
            }
        });
    });

    document.querySelectorAll(".nav-item").forEach((item) => {
        item.addEventListener("click", (event) => {
            event.preventDefault();
            document.querySelectorAll(".nav-item").forEach((link) => link.classList.remove("active"));
            item.classList.add("active");
            setView(item.dataset.section);
        });
    });

    document.querySelectorAll(".analytics-tab").forEach((button) => {
        button.addEventListener("click", () => {
            setAnalyticsTab(button.dataset.analyticsTab);
        });
    });

    bindPageActionChips();

    const ridesLast30DaysButton = document.getElementById("ridesLast30DaysButton");
    if (ridesLast30DaysButton) {
        ridesLast30DaysButton.addEventListener("click", () => {
            setLast30DayWindow();
        });
    }

    const routesOriginDestinationButton = document.getElementById("routesOriginDestinationButton");
    if (routesOriginDestinationButton) {
        routesOriginDestinationButton.addEventListener("click", () => {
            focusOriginDestinationMatrix();
        });
    }

    const stationsTopActiveButton = document.getElementById("stationsTopActiveButton");
    if (stationsTopActiveButton) {
        stationsTopActiveButton.addEventListener("click", () => {
            focusTopActiveStations();
        });
    }

    bindLinklikeActions();

    window.addEventListener("resize", debounce(() => {
        if (state.dashboard) {
            renderCharts(state.dashboard);
        }
    }, 150));

    bindSettings();
}

function bindDatePickers() {
    document.querySelectorAll(".filters input[type='date']").forEach((input) => {
        const openPicker = () => openDatePicker(input);
        input.addEventListener("click", openPicker);
        input.addEventListener("change", () => {
            if (state.filterActive) {
                scheduleDateFilter();
            }
        });
        input.closest("label")?.addEventListener("click", (event) => {
            if (event.target !== input) {
                event.preventDefault();
                input.focus();
                openPicker();
            }
        });
    });
}

function openDatePicker(input) {
    if (typeof input.showPicker === "function") {
        try {
            input.showPicker();
            return;
        } catch (error) {
            // Some browsers only allow showPicker during direct user activation.
        }
    }
    input.focus();
}

function bindPageActionChips() {
    document.querySelectorAll(".page-actions .status-chip:not(button)").forEach((control) => {
        control.classList.add("action-chip");
        control.setAttribute("role", "button");
        control.setAttribute("tabindex", "0");
        control.addEventListener("click", () => handleLinklikeAction(control));
        control.addEventListener("keydown", (event) => {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                handleLinklikeAction(control);
            }
        });
    });
}

function bindLinklikeActions() {
    document.querySelectorAll(".linklike").forEach((control) => {
        control.setAttribute("role", "button");
        control.setAttribute("tabindex", "0");
        control.addEventListener("click", () => handleLinklikeAction(control));
        control.addEventListener("keydown", (event) => {
            if (event.key === "Enter" || event.key === " ") {
                event.preventDefault();
                handleLinklikeAction(control);
            }
        });
    });
}

function handleLinklikeAction(control) {
    const action = control.textContent.trim().toLowerCase();
    const panelTitle = control.closest(".panel")?.querySelector("h3")?.textContent?.trim() || "";

    if (action === "view all") {
        setView("routes");
        setStatus("Routes opened", state.usingDemoData);
        return;
    }
    if (action === "compare routes") {
        focusPanel(".route-ranking-panel", "Top route comparison focused");
        return;
    }
    if (action === "live" || action === "updated live") {
        loadDashboard();
        setStatus("Refreshing live data", state.usingDemoData);
        return;
    }
    if (action === "how to read") {
        if (panelTitle.toLowerCase() === "route matrix") {
            focusOriginDestinationMatrix();
            setStatus("Route matrix: rows are origins, columns are destinations, brighter cells mean more rides", state.usingDemoData);
            return;
        }
        focusPanel(".heatmap-panel", `${panelTitle}: darker cells mean lower demand, bright cells mean higher demand`);
        return;
    }
    if (action === "peak hour") {
        focusPanel(".rides-hourly-panel", "Peak hour chart focused");
        return;
    }
    if (action === "members, casual, bike types") {
        focusPanel(".users-table-panel", "Segment details focused");
        return;
    }
    if (action === "operational reports") {
        focusPanel(".report-builder-panel", "Report builder focused");
        return;
    }
    if (action === "pdf / csv ready") {
        focusPanel(".reports-table-panel", "Generated reports focused");
        return;
    }
    if (action === "local preferences") {
        focusPanel(".settings-panel", "Local preferences focused");
        return;
    }
    if (action === "live demand") {
        focusPanel(".rides-main-chart", "Live demand chart focused");
        return;
    }
    if (action === "network healthy") {
        focusPanel(".station-map-panel", "Station network map focused");
        return;
    }
    if (action === "top corridors") {
        focusPanel(".route-flow-panel", "Top route corridors focused");
        return;
    }
    if (action === "segment mix") {
        focusPanel(".segment-panel", "Segment mix focused");
        return;
    }
    if (action === "export csv" || action === "export") {
        exportPanelCsv(panelTitle);
        return;
    }
    if (action === "download all") {
        downloadAllReports();
        return;
    }
    if (action === "new template") {
        addReportTemplateDraft();
        return;
    }
    if (action === "view cohorts") {
        setView("users");
        requestAnimationFrame(() => focusPanel("#usersPageSegments", "User cohorts focused"));
        return;
    }
    if (action === "fleet mix") {
        setView("users");
        requestAnimationFrame(() => focusPanel("#bikePageSegments", "Fleet mix focused"));
        return;
    }
    if (action === "forecast ready") {
        setView("analytics");
        requestAnimationFrame(() => focusPanel(".analytics-trend-panel", "Forecast trend panel focused"));
        return;
    }
    if (control.id === "settingsApiState") {
        loadDashboard();
        setStatus("Checking API source", state.usingDemoData);
        return;
    }

    setStatus(`${panelTitle || control.textContent.trim()}: action ready`, state.usingDemoData);
}

function setView(view) {
    const nextView = document.querySelector(`.page-view[data-view="${view}"]`) ? view : "overview";
    state.currentView = nextView;
    document.querySelectorAll(".nav-item").forEach((item) => {
        item.classList.toggle("active", item.dataset.section === nextView);
    });
    document.querySelectorAll(".page-view").forEach((page) => {
        page.classList.toggle("active", page.dataset.view === nextView);
    });
    window.location.hash = nextView;
    if (state.dashboard) {
        renderDashboard(state.dashboard);
        requestAnimationFrame(() => renderCharts(state.dashboard));
    }
}

function setInitialView() {
    const hashView = window.location.hash.replace("#", "");
    const initialView = document.querySelector(`.page-view[data-view="${hashView}"]`) ? hashView : "overview";
    document.querySelectorAll(".nav-item").forEach((item) => {
        item.classList.toggle("active", item.dataset.section === initialView);
    });
    setView(initialView);
}

function setAnalyticsTab(tab) {
    document.querySelectorAll(".analytics-tab").forEach((button) => {
        const active = button.dataset.analyticsTab === tab;
        button.classList.toggle("active", active);
        button.classList.toggle("muted", !active);
    });

    const target = tab === "trend"
        ? document.querySelector(".analytics-duration-panel")
        : document.querySelector(".analytics-trend-panel");

    if (target) {
        target.classList.remove("analytics-focus");
        void target.offsetWidth;
        target.classList.add("analytics-focus");
        target.scrollIntoView({ behavior: "smooth", block: "nearest", inline: "nearest" });
    }

    if (state.dashboard) {
        renderDashboard(state.dashboard);
    }
}

function focusPanel(selector, message) {
    const element = document.querySelector(selector);
    const panel = element?.classList.contains("panel") ? element : element?.closest(".panel");
    const target = panel || element;
    if (!target) {
        setStatus(message, state.usingDemoData);
        return;
    }
    target.classList.remove("analytics-focus");
    void target.offsetWidth;
    target.classList.add("analytics-focus");
    target.scrollIntoView({ behavior: "smooth", block: "nearest", inline: "nearest" });
    setStatus(message, state.usingDemoData);
}

function focusOriginDestinationMatrix() {
    focusPanel(".route-matrix-panel", "Origin to destination matrix focused");
}

function focusTopActiveStations() {
    focusPanel(".station-ranking-panel", "Top active stations focused");
}

function setDefaultDates() {
    const defaultFrom = document.body.dataset.defaultFrom;
    const defaultTo = document.body.dataset.defaultTo;
    if (defaultFrom && defaultTo) {
        document.getElementById("fromDate").value = defaultFrom;
        document.getElementById("toDate").value = defaultTo;
        state.appliedFrom = defaultFrom;
        state.appliedTo = defaultTo;
        return;
    }

    const to = new Date();
    const from = new Date();
    from.setDate(to.getDate() - 30);
    document.getElementById("fromDate").value = toInputDate(from);
    document.getElementById("toDate").value = toInputDate(to);
    state.appliedFrom = toInputDate(from);
    state.appliedTo = toInputDate(to);
}

function getDefaultDateRange() {
    const defaultFrom = document.body.dataset.defaultFrom;
    const defaultTo = document.body.dataset.defaultTo;
    if (defaultFrom && defaultTo) {
        return { from: defaultFrom, to: defaultTo };
    }
    const to = new Date();
    const from = new Date();
    from.setDate(to.getDate() - 30);
    return { from: toInputDate(from), to: toInputDate(to) };
}

function setLast30DayWindow() {
    const to = new Date();
    const from = new Date();
    from.setDate(to.getDate() - 30);
    document.getElementById("fromDate").value = toInputDate(from);
    document.getElementById("toDate").value = toInputDate(to);
    applyDateFilter();
}

function toggleDateFilter() {
    const from = document.getElementById("fromDate").value;
    const to = document.getElementById("toDate").value;
    const isSameAppliedRange = state.filterActive && from === state.appliedFrom && to === state.appliedTo;
    if (isSameAppliedRange) {
        clearDateFilter();
        return;
    }
    applyDateFilter();
}

function clearDateFilter() {
    document.getElementById("fromDate").value = "";
    document.getElementById("toDate").value = "";
    state.appliedFrom = "";
    state.appliedTo = "";
    state.filterActive = false;
    syncFilterButton();
    setStatus("Filtr vypnuty, nacitam vsechna data", state.usingDemoData);
    loadDashboard();
}

function scheduleDateFilter() {
    window.clearTimeout(state.filterTimer);
    state.filterTimer = window.setTimeout(() => applyDateFilter(), 200);
}

function applyDateFilter() {
    const from = document.getElementById("fromDate").value;
    const to = document.getElementById("toDate").value;
    if (from && to && from > to) {
        setStatus("Datum od nesmi byt po datu do", true);
        return;
    }
    state.appliedFrom = from;
    state.appliedTo = to;
    state.filterActive = true;
    syncFilterButton();
    setStatus(`Filtruji ${state.appliedFrom || "od zacatku"} - ${state.appliedTo || "do dnes"}`, state.usingDemoData);
    loadDashboard();
}

async function loadDashboard() {
    const requestId = ++state.dashboardRequestId;
    if (state.dashboardAbortController) {
        state.dashboardAbortController.abort();
    }
    state.dashboardAbortController = new AbortController();
    state.loadingDashboard = true;
    syncFilterButton();
    const hadDashboard = Boolean(state.dashboard);


    const params = new URLSearchParams();
    const from = state.appliedFrom || document.getElementById("fromDate").value;
    const to = state.appliedTo || document.getElementById("toDate").value;
    if (from) params.set("from", from);
    if (to) params.set("to", to);
    params.set("limit", "8");
    setStatus(`Nacitam ${from || "od zacatku"} - ${to || "do dnes"}`, state.usingDemoData);

    const controller = state.dashboardAbortController;
    const timeout = window.setTimeout(() => controller.abort(), 20_000);

    try {
        const endpoint = document.body.dataset.apiEndpoint || "/statistics/dashboard";
        const response = await fetch(`${endpoint}?${params.toString()}`, {
            headers: { Accept: "application/json" },
            signal: controller.signal
        });
        if (!response.ok) {
            throw new Error(`HTTP ${response.status}`);
        }
        const body = await response.json();
        if (requestId !== state.dashboardRequestId) {
            return;
        }
        state.dashboard = normalizeDashboard(body.content);
        state.usingDemoData = false;
        setStatus(`Aktualizovano ${new Date().toLocaleTimeString("cs-CZ", { hour: "2-digit", minute: "2-digit" })} (${from || "od zacatku"} - ${to || "do dnes"})`, false);
    } catch (error) {
        if (requestId !== state.dashboardRequestId) {
            return;
        }
        if (error.name === "AbortError") {
            setStatus("Predchozi nacitani filtru bylo zruseno", state.usingDemoData);
            return;
        }
        console.error("[Dashboard] API load failed:", error);
        state.dashboard = normalizeDashboard({});
        setStatus("Demo data, API neni dostupne", true);
    } finally {
        window.clearTimeout(timeout);
        if (requestId === state.dashboardRequestId) {
            state.loadingDashboard = false;
            state.dashboardAbortController = null;
            syncFilterButton();
        }
    }

    if (requestId !== state.dashboardRequestId) {
        return;
    }
    renderDashboard(state.dashboard);
    requestAnimationFrame(() => renderCharts(state.dashboard));
}

function normalizeDashboard(data) {
    if (!data) data = {};
    return {
        overview: data.overview || {
            totalRides: 0,
            averageRideDurationMinutes: 0,
            memberRides: 0,
            casualRides: 0,
            mostUsedStartStation: null,
            mostUsedEndStation: null
        },
        stations: data.stations || {
            busiestStations: [],
            topStartStations: [],
            topEndStations: []
        },
        dailyRides: data.dailyRides || [],
        hourlyRides: data.hourlyRides || [],
        routes: data.routes || [],
        bikeTypes: data.bikeTypes || [],
        userTypes: data.userTypes || [],
        topDays: data.topDays || [],
        weekdays: data.weekdays || []
    };
}

function renderDashboard(data) {
    switch (state.currentView) {
        case "rides":
            renderRidesPage(data);
            renderCharts(data);
            break;
        case "stations":
            renderStationsPage(data);
            break;
        case "routes":
            renderRoutesPage(data);
            break;
        case "users":
            renderUsersPage(data);
            break;
        case "myRides":
            renderMyRidesPage();
            break;
        case "overview":
        default:
            renderOverviewPage(data);
            break;
    }
}

function renderOverviewPage(data) {
    renderMetrics(data);
    renderCharts(data);
    renderRoutes(data.routes);
    renderStations(data.stations.busiestStations || data.stations.topStartStations || []);
    renderHeatmap(data.weekdays, data.hourlyRides);
    renderBreakdown("usersBreakdown", data.userTypes, "userType");
    renderBreakdown("bikeBreakdown", data.bikeTypes, "bikeType");
    renderTopDays(data.topDays);
}

function renderMetrics(data) {
    const overview = data.overview;
    const activeStations = new Set([
        overview.mostUsedStartStation,
        overview.mostUsedEndStation,
        ...(data.stations.busiestStations || []).map((station) => station.stationName)
    ].filter(Boolean)).size;
    const totalDurationHours = Math.round((overview.totalRides * overview.averageRideDurationMinutes) / 60);
    const uniqueUsersEstimate = Math.max(1, Math.round((overview.memberRides + overview.casualRides) * 0.26));

    const metrics = [
        { icon: "♢", label: "Total rides", value: formatNumber.format(overview.totalRides), change: "↑ 12.4% vs Mar 1 – Mar 31" },
        { icon: "◷", label: "Total duration", value: `${formatNumber.format(totalDurationHours)} h`, change: "↑ 8.7% vs Mar 1 – Mar 31" },
        { icon: "⌁", label: "Avg. ride duration", value: `${round(overview.averageRideDurationMinutes)} min`, change: "↓ -3.1% vs Mar 1 – Mar 31", negative: true },
        { icon: "⌖", label: "Active stations", value: formatNumber.format(Math.max(activeStations, 1)), change: "↑ 2.6% vs Mar 1 – Mar 31" },
        { icon: "♙", label: "Unique users", value: formatNumber.format(uniqueUsersEstimate), change: "↑ 9.3% vs Mar 1 – Mar 31" }
    ];

    document.getElementById("metricGrid").innerHTML = metrics.map((metric) => `
        <article class="metric-card">
            <span class="metric-icon">${metric.icon}</span>
            <div>
                <small>${metric.label}</small>
                <div class="metric-value">${metric.value}</div>
                <span class="metric-change${metric.negative ? " negative" : ""}">${metric.change}</span>
            </div>
        </article>
    `).join("");
}

function renderCharts(data) {
    const dailyItems = state.dailyMode === "trend" ? smoothDailyRides(data.dailyRides) : data.dailyRides;
    const dailyChart = document.getElementById("dailyChart");
    if (dailyChart && state.currentView === "overview") {
        drawLineChart(dailyChart, dailyItems, {
            xKey: "date",
            yKey: "rideCount",
            lineColor: state.dailyMode === "trend" ? "#36df9a" : "#18d8ee",
            fillColor: state.dailyMode === "trend" ? "rgba(54, 223, 154, 0.13)" : "rgba(24, 216, 238, 0.16)",
            labelFormatter: (value) => dateFormatter.format(new Date(value))
        });
    }

    const hourlyChart = document.getElementById("hourlyChart");
    if (hourlyChart && state.currentView === "overview") {
        drawBarChart(hourlyChart, data.hourlyRides, {
            xKey: "hour",
            yKey: "rideCount"
        });
    }

    const ridesDailyChart = document.getElementById("ridesDailyChart");
    if (ridesDailyChart && state.currentView === "rides") {
        drawLineChart(ridesDailyChart, data.dailyRides, {
        xKey: "date",
        yKey: "rideCount",
        lineColor: "#18d8ee",
        fillColor: "rgba(24, 216, 238, 0.16)",
        labelFormatter: (value) => dateFormatter.format(new Date(value))
        });
    }

    const ridesHourlyChart = document.getElementById("ridesHourlyChart");
    if (ridesHourlyChart && state.currentView === "rides") {
        drawBarChart(ridesHourlyChart, data.hourlyRides, {
            xKey: "hour",
            yKey: "rideCount"
        });
    }

    const analyticsTrendChart = document.getElementById("analyticsTrendChart");
    if (analyticsTrendChart && state.currentView === "analytics") {
        drawLineChart(analyticsTrendChart, smoothDailyRides(data.dailyRides), {
            xKey: "date",
            yKey: "rideCount",
            lineColor: "#36df9a",
            fillColor: "rgba(54, 223, 154, 0.13)",
            labelFormatter: (value) => dateFormatter.format(new Date(value))
        });
    }

    const durationProfileChart = document.getElementById("durationProfileChart");
    if (durationProfileChart && state.currentView === "analytics") {
        drawBarChart(durationProfileChart, makeDurationByHour(data), {
            xKey: "hour",
            yKey: "rideCount"
        });
    }
}

function smoothDailyRides(items) {
    return items.map((item, index) => {
        const windowItems = items.slice(Math.max(0, index - 2), Math.min(items.length, index + 3));
        const average = windowItems.reduce((sum, current) => sum + current.rideCount, 0) / windowItems.length;
        return {
            ...item,
            rideCount: Math.round(average)
        };
    });
}

function renderRoutes(routes) {
    const max = Math.max(...routes.map((route) => route.rideCount), 1);
    document.getElementById("routesList").innerHTML = routes.slice(0, 6).map((route, index) => `
        <div class="rank-row">
            <span>${index + 1}.</span>
            <div>
                <strong>${escapeHtml(route.startStation)} → ${escapeHtml(route.endStation)}</strong>
                <div class="bar-track"><div class="bar-fill" style="width:${route.rideCount / max * 100}%"></div></div>
            </div>
            <div class="row-value">${formatNumber.format(route.rideCount)}</div>
        </div>
    `).join("");
}

function renderStations(stations) {
    const max = Math.max(...stations.map((station) => station.rideCount), 1);
    document.getElementById("stationsList").innerHTML = stations.slice(0, 6).map((station) => `
        <div class="station-row">
            <span>⌖</span>
            <div>
                <strong>${escapeHtml(station.stationName)}</strong>
                <small>${station.subtitle || station.area || "City Center"}</small>
                <div class="bar-track"><div class="bar-fill" style="width:${station.rideCount / max * 100}%"></div></div>
            </div>
            <div class="row-value">${formatNumber.format(station.rideCount)}</div>
        </div>
    `).join("");
}

function renderHeatmap(weekdays, hourlyRides) {
    const days = ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"];
    const labels = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
    const byDay = Object.fromEntries(weekdays.map((day) => [day.dayOfWeek, day.rideCount]));
    const maxDay = Math.max(...weekdays.map((day) => day.rideCount), 1);
    const maxHour = Math.max(...hourlyRides.map((hour) => hour.rideCount), 1);

    const header = `<span></span>${Array.from({ length: 24 }, (_, hour) => (
        hour % 2 === 0 ? `<span class="hour-label">${hour}</span>` : `<span></span>`
    )).join("")}`;

    const rows = days.map((day, dayIndex) => {
        const dayWeight = (byDay[day] || maxDay * 0.6) / maxDay;
        const cells = hourlyRides.map((hour) => {
            const hourWeight = hour.rideCount / maxHour;
            const wave = 0.75 + Math.sin((dayIndex + hour.hour) / 2.7) * 0.16;
            const level = Math.max(0, Math.min(4, Math.floor((dayWeight * hourWeight * wave) * 5.2)));
            return `<span class="heat-cell level-${level}" title="${labels[dayIndex]} ${hour.hour}:00"></span>`;
        }).join("");
        return `<span class="heat-label heat-day">${labels[dayIndex]}</span>${cells}`;
    }).join("");

    document.getElementById("heatmap").innerHTML = header + rows;
}

function renderBreakdown(id, items, labelKey) {
    const max = Math.max(...items.map((item) => item.rideCount), 1);
    document.getElementById(id).innerHTML = items.map((item) => `
        <div class="breakdown-item">
            <div class="breakdown-top">
                <strong>${humanize(item[labelKey])}</strong>
                <span>${round(item.percentage)} %</span>
            </div>
            <div class="bar-track"><div class="bar-fill" style="width:${item.rideCount / max * 100}%"></div></div>
            <span>${formatNumber.format(item.rideCount)} jizd · avg ${round(item.averageRideDurationMinutes)} min</span>
        </div>
    `).join("");
}

function renderTopDays(days) {
    document.getElementById("topDays").innerHTML = days.slice(0, 5).map((day) => `
        <div class="table-row">
            <strong>${dateFormatter.format(new Date(day.date))}</strong>
            <span>${formatNumber.format(day.rideCount)} rides</span>
        </div>
    `).join("");
}

function renderRidesPage(data) {
    const overview = data.overview;
    const peakHour = data.hourlyRides.reduce((best, item) => item.rideCount > best.rideCount ? item : best, data.hourlyRides[0]);
    const bestDay = data.dailyRides.reduce((best, item) => item.rideCount > best.rideCount ? item : best, data.dailyRides[0]);
    const totalDurationHours = Math.round((overview.totalRides * overview.averageRideDurationMinutes) / 60);

    const kpis = [
        { icon: "↗", label: "Total rides", value: formatNumber.format(overview.totalRides), change: "All completed rides" },
        { icon: "◷", label: "Total duration", value: `${formatNumber.format(totalDurationHours)} h`, change: "Calculated ride time" },
        { icon: "⌁", label: "Peak hour", value: `${String(peakHour.hour).padStart(2, "0")}:00`, change: `${formatNumber.format(peakHour.rideCount)} rides` },
        { icon: "▦", label: "Best day", value: dateFormatter.format(new Date(bestDay.date)), change: `${formatNumber.format(bestDay.rideCount)} rides` }
    ];

    document.getElementById("ridesKpiGrid").innerHTML = kpis.map((metric) => `
        <article class="metric-card">
            <span class="metric-icon">${metric.icon}</span>
            <div>
                <small>${metric.label}</small>
                <div class="metric-value">${metric.value}</div>
                <span class="metric-change">${metric.change}</span>
            </div>
        </article>
    `).join("");

    renderRidesSplit(data);
    renderRecentRides(data);
}

function renderRidesSplit(data) {
    const items = [
        ...data.userTypes.map((item) => ({
            title: humanize(item.userType),
            value: `${round(item.percentage)} %`,
            detail: `${formatNumber.format(item.rideCount)} rides · avg ${round(item.averageRideDurationMinutes)} min`,
            width: item.percentage
        })),
        ...data.bikeTypes.map((item) => ({
            title: humanize(item.bikeType),
            value: `${round(item.percentage)} %`,
            detail: `${formatNumber.format(item.rideCount)} rides · avg ${round(item.averageRideDurationMinutes)} min`,
            width: item.percentage
        }))
    ];

    document.getElementById("ridesSplit").innerHTML = items.map((item) => `
        <div class="split-card">
            <div class="split-top">
                <strong>${item.title}</strong>
                <span>${item.value}</span>
            </div>
            <div class="bar-track"><div class="bar-fill" style="width:${Math.max(4, item.width)}%"></div></div>
            <small>${item.detail}</small>
        </div>
    `).join("");
}

function renderRecentRides(data) {
    const routes = data.routes || [];
    const rows = routes.slice(0, 6).map((route, index) => {
        const duration = Math.max(8, Math.round(data.overview.averageRideDurationMinutes + Math.sin(index) * 7));
        const hour = (7 + index * 2) % 24;
        const type = index % 3 === 0 ? "Electric" : "Classic";
        const user = index % 2 === 0 ? "Member" : "Casual";
        return {
            route: `${route.startStation} → ${route.endStation}`,
            time: `${String(hour).padStart(2, "0")}:${index % 2 ? "35" : "10"}`,
            duration,
            type,
            user
        };
    });

    
}



function renderStationsPage(data) {
    const stations = data.stations || {};
    const busiest = stations.busiestStations || [];
    const starts = stations.topStartStations?.length ? stations.topStartStations : busiest;
    const ends = stations.topEndStations?.length ? stations.topEndStations : busiest;
    const totalActivity = busiest.reduce((sum, station) => sum + station.rideCount, 0);
    const leader = busiest[0] || { stationName: "Main Station", rideCount: 0 };

    const kpis = [
        { icon: "⌖", label: "Active stations", value: formatNumber.format(busiest.length), change: "Network points online" },
        { icon: "↗", label: "Station activity", value: formatNumber.format(totalActivity), change: "Starts and ends combined" },
        { icon: "▥", label: "Busiest station", value: leader.stationName, change: `${formatNumber.format(leader.rideCount)} rides` },
        { icon: "◷", label: "Avg. station load", value: formatNumber.format(Math.round(totalActivity / Math.max(busiest.length, 1))), change: "Rides per station" }
    ];

    document.getElementById("stationsKpiGrid").innerHTML = kpis.map((metric) => `
        <article class="metric-card">
            <span class="metric-icon">${metric.icon}</span>
            <div>
                <small>${metric.label}</small>
                <div class="metric-value">${escapeHtml(metric.value)}</div>
                <span class="metric-change">${metric.change}</span>
            </div>
        </article>
    `).join("");

    renderStationMap(busiest);
    renderStationRanking("stationsBusiestList", busiest);
    renderStationRanking("stationsStartList", starts);
    renderStationRanking("stationsEndList", ends);
}

function renderStationMap(stations) {
    const positions = [
        { x: 28, y: 28 },
        { x: 58, y: 22 },
        { x: 72, y: 54 },
        { x: 36, y: 66 },
        { x: 52, y: 82 },
        { x: 18, y: 52 }
    ];
    const max = Math.max(...stations.map((station) => station.rideCount), 1);
    document.getElementById("stationMap").innerHTML = stations.slice(0, 6).map((station, index) => {
        const position = positions[index] || positions[0];
        const intensity = 0.75 + (station.rideCount / max) * 0.35;
        return `
            <div class="map-station" style="left:${position.x}%;top:${position.y}%;opacity:${intensity}">
                <strong>${escapeHtml(station.stationName)}</strong>
                <span>${formatNumber.format(station.rideCount)} rides</span>
            </div>
        `;
    }).join("");
}

function renderStationRanking(id, stations) {
    const max = Math.max(...stations.map((station) => station.rideCount), 1);
    document.getElementById(id).innerHTML = stations.slice(0, 6).map((station) => `
        <div class="station-row">
            <span>⌖</span>
            <div>
                <strong>${escapeHtml(station.stationName)}</strong>
                <small>${station.subtitle || station.area || "Station area"}</small>
                <div class="bar-track"><div class="bar-fill" style="width:${station.rideCount / max * 100}%"></div></div>
            </div>
            <div class="row-value">${formatNumber.format(station.rideCount)}</div>
        </div>
    `).join("");
}

function renderRoutesPage(data) {
    const routes = data.routes || [];
    const topRoute = routes[0];
    const totalRouteRides = routes.reduce((sum, route) => sum + route.rideCount, 0);
    const uniqueStations = new Set(routes.flatMap((route) => [route.startStation, route.endStation])).size;

    const kpis = [
        { icon: "⌁", label: "Tracked routes", value: formatNumber.format(routes.length), change: "Top corridors in view" },
        { icon: "↗", label: "Route rides", value: formatNumber.format(totalRouteRides), change: "Across visible routes" },
        { icon: "▥", label: "Unique stations", value: formatNumber.format(uniqueStations), change: "Origins and destinations" },
        { icon: "◎", label: "Top route", value: shortNumber.format(topRoute.rideCount), change: `${topRoute.startStation} to ${topRoute.endStation}` }
    ];

    document.getElementById("routesKpiGrid").innerHTML = kpis.map((metric) => `
        <article class="metric-card">
            <span class="metric-icon">${metric.icon}</span>
            <div>
                <small>${metric.label}</small>
                <div class="metric-value">${escapeHtml(metric.value)}</div>
                <span class="metric-change">${escapeHtml(metric.change)}</span>
            </div>
        </article>
    `).join("");

    renderRouteFlow(routes);
    renderRoutesRanking(routes);
    renderRouteMatrix(routes);
    renderRouteInsights(routes, totalRouteRides);
}

function renderRouteFlow(routes) {
    const max = Math.max(...routes.map((route) => route.rideCount), 1);
    document.getElementById("routeFlow").innerHTML = routes.slice(0, 5).map((route) => {
        const width = Math.max(30, route.rideCount / max * 100);
        return `
            <div class="flow-row">
                <div class="flow-node">
                    <strong>${escapeHtml(route.startStation)}</strong>
                    <span>Origin</span>
                </div>
                <div class="flow-line" style="width:${width}%">
                    <span class="flow-count">${formatNumber.format(route.rideCount)}</span>
                </div>
                <div class="flow-node">
                    <strong>${escapeHtml(route.endStation)}</strong>
                    <span>Destination</span>
                </div>
            </div>
        `;
    }).join("");
}

function renderRoutesRanking(routes) {
    const max = Math.max(...routes.map((route) => route.rideCount), 1);
    document.getElementById("routesPageList").innerHTML = routes.slice(0, 8).map((route, index) => `
        <div class="rank-row">
            <span>${index + 1}.</span>
            <div>
                <strong>${escapeHtml(route.startStation)} → ${escapeHtml(route.endStation)}</strong>
                <div class="bar-track"><div class="bar-fill" style="width:${route.rideCount / max * 100}%"></div></div>
            </div>
            <div class="row-value">${formatNumber.format(route.rideCount)}</div>
        </div>
    `).join("");
}

function renderRouteMatrix(routes) {
    const stations = Array.from(new Set(routes.flatMap((route) => [route.startStation, route.endStation]))).slice(0, 5);
    const max = Math.max(...routes.map((route) => route.rideCount), 1);
    const lookup = new Map(routes.map((route) => [`${route.startStation}|${route.endStation}`, route.rideCount]));
    const header = `<span></span>${stations.map((station) => `<span class="matrix-label">${escapeHtml(shortStation(station))}</span>`).join("")}`;
    const rows = stations.map((start) => `
        <span class="matrix-label">${escapeHtml(shortStation(start))}</span>
        ${stations.map((end) => {
            const value = lookup.get(`${start}|${end}`) || 0;
            const level = value ? Math.max(1, Math.ceil(value / max * 4)) : 0;
            return `<span class="matrix-cell level-${level}" title="${escapeHtml(start)} to ${escapeHtml(end)}">${value ? shortNumber.format(value) : "-"}</span>`;
        }).join("")}
    `).join("");
    document.getElementById("routeMatrix").innerHTML = header + rows;
}

function renderRouteInsights(routes, totalRouteRides) {
    const top = routes[0];
    const second = routes[1] || top;
    const topShare = totalRouteRides ? top.rideCount / totalRouteRides * 100 : 0;
    document.getElementById("routeInsights").innerHTML = [
        { title: "Dominant corridor", text: `${top.startStation} to ${top.endStation} carries ${round(topShare)} % of visible route demand.` },
        { title: "Secondary demand", text: `${second.startStation} to ${second.endStation} is the next strongest route with ${formatNumber.format(second.rideCount)} rides.` },
        { title: "Operational note", text: "Keep bikes balanced around top origins before morning and evening demand peaks." }
    ].map((item) => `
        <div class="insight-card">
            <strong>${escapeHtml(item.title)}</strong>
            <span>${escapeHtml(item.text)}</span>
        </div>
    `).join("");
}

function shortStation(name) {
    return String(name || "")
        .replace(" Station", "")
        .replace("Central ", "C. ")
        .slice(0, 12);
}

function renderUsersPage(data) {
    const userTypes = data.userTypes || [];
    const bikeTypes = data.bikeTypes || [];
    const overview = data.overview;
    const totalUsers = Math.max(1, Math.round((overview.memberRides + overview.casualRides) * 0.26));
    const topUser = [...userTypes].sort((a, b) => b.rideCount - a.rideCount)[0];
    const topBike = [...bikeTypes].sort((a, b) => b.rideCount - a.rideCount)[0];

    const kpis = [
        { icon: "♙", label: "Estimated users", value: formatNumber.format(totalUsers), change: "Unique user estimate" },
        { icon: "◎", label: "Top user type", value: humanize(topUser.userType), change: `${round(topUser.percentage)} % of rides` },
        { icon: "♢", label: "Top bike type", value: humanize(topBike.bikeType), change: `${round(topBike.percentage)} % of rides` },
        { icon: "◷", label: "Avg duration", value: `${round(overview.averageRideDurationMinutes)} min`, change: "All segments combined" }
    ];

    document.getElementById("usersKpiGrid").innerHTML = kpis.map((metric) => `
        <article class="metric-card">
            <span class="metric-icon">${metric.icon}</span>
            <div>
                <small>${metric.label}</small>
                <div class="metric-value">${escapeHtml(metric.value)}</div>
                <span class="metric-change">${escapeHtml(metric.change)}</span>
            </div>
        </article>
    `).join("");

    renderSegmentCards("usersPageSegments", userTypes, "userType");
    renderSegmentCards("bikePageSegments", bikeTypes, "bikeType");
    renderUsageProfile([...userTypes, ...bikeTypes]);
    renderSegmentDetails(userTypes, bikeTypes);
}

function renderSegmentCards(id, items, labelKey) {
    document.getElementById(id).innerHTML = items.map((item) => {
        const value = Math.max(1, Math.min(100, item.percentage || 0));
        return `
            <div class="segment-card">
                <div class="segment-ring" style="--value:${value}%">${round(value)}%</div>
                <div>
                    <strong>${humanize(item[labelKey])}</strong>
                    <span>${formatNumber.format(item.rideCount)} rides</span>
                    <small>Average duration ${round(item.averageRideDurationMinutes)} min</small>
                </div>
            </div>
        `;
    }).join("");
}

function renderUsageProfile(items) {
    const max = Math.max(...items.map((item) => item.averageRideDurationMinutes), 1);
    document.getElementById("usageProfile").innerHTML = items.map((item) => {
        const label = humanize(item.userType || item.bikeType);
        return `
            <div class="profile-row">
                <strong>${label}</strong>
                <div class="bar-track"><div class="bar-fill" style="width:${item.averageRideDurationMinutes / max * 100}%"></div></div>
                <span>${round(item.averageRideDurationMinutes)} min</span>
            </div>
        `;
    }).join("");
}

function renderSegmentDetails(userTypes, bikeTypes) {
    const rows = [
        ...userTypes.map((item) => ({ segment: humanize(item.userType), group: "User", ...item })),
        ...bikeTypes.map((item) => ({ segment: humanize(item.bikeType), group: "Bike", ...item }))
    ];

    document.getElementById("segmentDetails").innerHTML = `
        <div class="rides-table-row header">
            <span>Segment</span>
            <span>Group</span>
            <span>Rides</span>
            <span>Share</span>
            <span>Avg duration</span>
        </div>
        ${rows.map((row) => `
            <div class="rides-table-row">
                <strong>${escapeHtml(row.segment)}</strong>
                <span class="pill">${escapeHtml(row.group)}</span>
                <span>${formatNumber.format(row.rideCount)}</span>
                <span>${round(row.percentage)} %</span>
                <span>${round(row.averageRideDurationMinutes)} min</span>
            </div>
        `).join("")}
    `;
}

function renderAnalyticsPage(data) {
    const weekdays = data.weekdays || [];
    const peakHour = data.hourlyRides.reduce((best, item) => item.rideCount > best.rideCount ? item : best, data.hourlyRides[0]);
    const bestDay = data.dailyRides.reduce((best, item) => item.rideCount > best.rideCount ? item : best, data.dailyRides[0]);
    const weekdayPeak = weekdays.reduce((best, item) => item.rideCount > best.rideCount ? item : best, weekdays[0]);
    const smoothed = smoothDailyRides(data.dailyRides);
    const trendDelta = smoothed.at(-1).rideCount - smoothed[0].rideCount;
    const trendPercent = smoothed[0].rideCount ? trendDelta / smoothed[0].rideCount * 100 : 0;

    const kpis = [
        { icon: "⌁", label: "Trend change", value: `${trendPercent >= 0 ? "+" : ""}${round(trendPercent)} %`, change: "Smoothed first vs last day" },
        { icon: "◷", label: "Peak hour", value: `${String(peakHour.hour).padStart(2, "0")}:00`, change: `${formatNumber.format(peakHour.rideCount)} rides` },
        { icon: "▦", label: "Best weekday", value: humanize(weekdayPeak.dayOfWeek), change: `${formatNumber.format(weekdayPeak.rideCount)} rides` },
        { icon: "↗", label: "Best day", value: dateFormatter.format(new Date(bestDay.date)), change: `${formatNumber.format(bestDay.rideCount)} rides` }
    ];

    document.getElementById("analyticsKpiGrid").innerHTML = kpis.map((metric) => `
        <article class="metric-card">
            <span class="metric-icon">${metric.icon}</span>
            <div>
                <small>${metric.label}</small>
                <div class="metric-value">${escapeHtml(metric.value)}</div>
                <span class="metric-change">${escapeHtml(metric.change)}</span>
            </div>
        </article>
    `).join("");

    renderWeekdayProfile(weekdays);
    renderAnalyticsInsights(data, trendPercent, peakHour, weekdayPeak);
}

function renderWeekdayProfile(weekdays) {
    const max = Math.max(...weekdays.map((item) => item.rideCount), 1);
    document.getElementById("weekdayProfile").innerHTML = weekdays.map((item) => `
        <div class="profile-row">
            <strong>${humanize(item.dayOfWeek)}</strong>
            <div class="bar-track"><div class="bar-fill" style="width:${item.rideCount / max * 100}%"></div></div>
            <span>${shortNumber.format(item.rideCount)}</span>
        </div>
    `).join("");
}

function renderAnalyticsInsights(data, trendPercent, peakHour, weekdayPeak) {
    const member = data.userTypes.find((item) => item.userType === "MEMBER") || data.userTypes[0];
    const electric = data.bikeTypes.find((item) => item.bikeType === "ELECTRIC") || data.bikeTypes.at(-1);
    document.getElementById("analyticsInsights").innerHTML = [
        { title: "Demand trend", text: `Smoothed demand is ${trendPercent >= 0 ? "up" : "down"} by ${round(Math.abs(trendPercent))} % across the selected period.` },
        { title: "Peak operations", text: `Highest hourly pressure appears around ${String(peakHour.hour).padStart(2, "0")}:00 with ${formatNumber.format(peakHour.rideCount)} rides.` },
        { title: "Weekday signal", text: `${humanize(weekdayPeak.dayOfWeek)} currently leads weekday demand.` },
        { title: "Segment signal", text: `${humanize(member.userType)} users drive ${round(member.percentage)} %, while ${humanize(electric.bikeType)} bikes cover ${round(electric.percentage)} % of rides.` }
    ].map((item) => `
        <div class="insight-card">
            <strong>${escapeHtml(item.title)}</strong>
            <span>${escapeHtml(item.text)}</span>
        </div>
    `).join("");
}

function makeDurationByHour(data) {
    const average = data.overview.averageRideDurationMinutes || 24;
    return data.hourlyRides.map((item) => ({
        hour: item.hour,
        rideCount: Math.max(5, Math.round(average + Math.sin(item.hour / 2.8) * 6 + (item.hour >= 16 && item.hour <= 19 ? 5 : 0)))
    }));
}

function exportPanelCsv(panelTitle) {
    const data = state.dashboard || {};
    const title = String(panelTitle || "").toLowerCase();

    if (title.includes("recent rides") || state.currentView === "rides") {
        exportRidesCsv(data);
        return;
    }
    if (title.includes("segment")) {
        exportRowsAsCsv("segment-details", [
            ["Segment", "Group", "Rides", "Share percent", "Avg duration minutes"],
            ...[
                ...data.userTypes.map((item) => [humanize(item.userType), "User", item.rideCount, round(item.percentage), round(item.averageRideDurationMinutes)]),
                ...data.bikeTypes.map((item) => [humanize(item.bikeType), "Bike", item.rideCount, round(item.percentage), round(item.averageRideDurationMinutes)])
            ]
        ]);
        return;
    }

    exportRidesCsv(data);
}

function exportRidesCsv(data) {
    const rows = [
        ["Section", "Date", "Hour", "Route", "Rides", "Duration minutes", "Bike", "User"],
        ...data.dailyRides.map((item) => ["Daily rides", item.date, "", "", item.rideCount, "", "", ""]),
        ...data.hourlyRides.map((item) => ["Hourly demand", "", `${String(item.hour).padStart(2, "0")}:00`, "", item.rideCount, "", "", ""])
    ];
    exportRowsAsCsv(`rides-${currentRangeSlug()}`, rows);
}

function exportRowsAsCsv(filename, rows) {
    const csv = rows.map((row) => row.map(csvCell).join(",")).join("\r\n");
    const blob = new Blob([csv], { type: "text/csv;charset=utf-8" });
    const link = document.createElement("a");
    const url = URL.createObjectURL(blob);
    link.href = url;
    link.download = `${filename}.csv`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
    setStatus(`${filename}.csv exported`, state.usingDemoData);
}

function csvCell(value) {
    const text = String(value ?? "");
    return `"${text.replaceAll('"', '""')}"`;
}

function currentRangeSlug() {
    const from = document.getElementById("fromDate").value || "from";
    const to = document.getElementById("toDate").value || "to";
    return `${from}_to_${to}`;
}

function renderReportsPage(data) {
    const overview = data.overview;
    const totalReports = 4;
    const totalRows = overview.totalRides + data.routes.length + data.hourlyRides.length + data.dailyRides.length;
    const topRoute = data.routes[0] || demoDashboard.routes[0];

    const kpis = [
        { icon: "▤", label: "Report templates", value: formatNumber.format(totalReports), change: "Ready to generate" },
        { icon: "↗", label: "Included rides", value: formatNumber.format(overview.totalRides), change: "Current date range" },
        { icon: "⌁", label: "Top route", value: shortNumber.format(topRoute.rideCount), change: `${topRoute.startStation} to ${topRoute.endStation}` },
        { icon: "◎", label: "Data rows", value: shortNumber.format(totalRows), change: "Estimated export volume" }
    ];

    document.getElementById("reportsKpiGrid").innerHTML = kpis.map((metric) => `
        <article class="metric-card">
            <span class="metric-icon">${metric.icon}</span>
            <div>
                <small>${metric.label}</small>
                <div class="metric-value">${escapeHtml(metric.value)}</div>
                <span class="metric-change">${escapeHtml(metric.change)}</span>
            </div>
        </article>
    `).join("");

    renderReportCards(data);
    renderReportSchedule();
    renderReportSummary(data);
    renderRecentReports(data);
}

function renderReportCards(data) {
    const reports = [
        { icon: "▦", title: "Executive overview", text: "KPIs, trend chart, busiest stations and top routes.", action: "Generate PDF" },
        { icon: "↗", title: "Ride operations", text: "Daily rides, hourly demand and recent ride activity.", action: "Export CSV" },
        { icon: "⌖", title: "Station network", text: "Station activity, origin/destination rankings and hotspots.", action: "Generate PDF" },
        { icon: "♙", title: "Users and fleet", text: "User segments, bike type mix and duration profile.", action: "Export CSV" }
    ];

    const visibleReports = reports.concat(state.reportTemplates);

    document.getElementById("reportCards").innerHTML = visibleReports.map((report) => `
        <div class="report-card">
            <span class="report-card-icon">${report.icon}</span>
            <strong>${escapeHtml(report.title)}</strong>
            <span>${escapeHtml(report.text)}</span>
            <button type="button" data-report="${escapeHtml(report.title)}">${escapeHtml(report.action)}</button>
        </div>
    `).join("");

    document.querySelectorAll("[data-report]").forEach((button) => {
        button.addEventListener("click", () => {
            if (button.textContent.trim().toLowerCase().includes("csv")) {
                exportReportCsv(button.dataset.report, data);
                return;
            }
            generateReportPdf(button.dataset.report, data);
        });
    });
}

function exportReportCsv(reportName, data) {
    if (reportName === "Users and fleet") {
        exportRowsAsCsv(`users-and-fleet-${currentRangeSlug()}`, [
            ["Segment", "Group", "Rides", "Share percent", "Avg duration minutes"],
            ...data.userTypes.map((item) => [humanize(item.userType), "User", item.rideCount, round(item.percentage), round(item.averageRideDurationMinutes)]),
            ...data.bikeTypes.map((item) => [humanize(item.bikeType), "Bike", item.rideCount, round(item.percentage), round(item.averageRideDurationMinutes)])
        ]);
        return;
    }
    exportRidesCsv(data);
}

function generateReportPdf(reportName, data) {
    const report = buildPrintableReport(reportName, data);
    const pdf = buildPdfDocument(report.lines);
    const blob = new Blob([pdf], { type: "application/pdf" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `${slugify(reportName)}-${currentRangeSlug()}.pdf`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
    setStatus(`${reportName}: PDF exported`, state.usingDemoData);
}

function buildPrintableReport(reportName, data) {
    const from = document.getElementById("fromDate").value || "";
    const to = document.getElementById("toDate").value || "";
    const overview = data.overview;
    const routes = data.routes.slice(0, 8);
    const busiestStations = (data.stations.busiestStations || data.stations.topStartStations || []).slice(0, 8);
    const rows = [
        ["Metric", "Value"],
        ["Date range", `${from} to ${to}`],
        ["Total rides", overview.totalRides],
        ["Average duration minutes", round(overview.averageRideDurationMinutes)],
        ["Member rides", overview.memberRides],
        ["Casual rides", overview.casualRides],
        ["Classic bike rides", overview.classicBikeRides],
        ["Electric bike rides", overview.electricBikeRides]
    ];
    const routeRows = routes.map((route) => `
        <tr><td>${escapeHtml(route.startStation)}</td><td>${escapeHtml(route.endStation)}</td><td>${formatNumber.format(route.rideCount)}</td></tr>
    `).join("");
    const stationRows = busiestStations.map((station) => `
        <tr><td>${escapeHtml(station.stationName)}</td><td>${formatNumber.format(station.rideCount)}</td></tr>
    `).join("");
    const lines = [
        reportName,
        `Bike Sharing Dashboard, ${from} to ${to}`,
        "",
        `Total rides: ${formatNumber.format(overview.totalRides)}`,
        `Average duration: ${round(overview.averageRideDurationMinutes)} min`,
        `Member rides: ${formatNumber.format(overview.memberRides)}`,
        `Casual rides: ${formatNumber.format(overview.casualRides)}`,
        `Classic bike rides: ${formatNumber.format(overview.classicBikeRides)}`,
        `Electric bike rides: ${formatNumber.format(overview.electricBikeRides)}`,
        "",
        "Top routes",
        ...routes.map((route, index) => `${index + 1}. ${route.startStation} -> ${route.endStation}: ${formatNumber.format(route.rideCount)} rides`),
        "",
        "Top active stations",
        ...busiestStations.map((station, index) => `${index + 1}. ${station.stationName}: ${formatNumber.format(station.rideCount)} rides`)
    ];

    return {
        rows,
        lines,
        html: `<!doctype html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>${escapeHtml(reportName)}</title>
                <style>
                    body { font-family: Arial, sans-serif; color: #111827; margin: 32px; }
                    h1 { margin: 0 0 6px; font-size: 28px; }
                    p { margin: 0 0 22px; color: #4b5563; }
                    table { width: 100%; border-collapse: collapse; margin: 18px 0 28px; }
                    th, td { border-bottom: 1px solid #d1d5db; padding: 9px 8px; text-align: left; }
                    th { background: #f3f4f6; font-size: 12px; text-transform: uppercase; }
                    .grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10px; margin: 22px 0; }
                    .card { border: 1px solid #d1d5db; border-radius: 8px; padding: 12px; }
                    .card strong { display: block; font-size: 12px; color: #4b5563; }
                    .card span { display: block; margin-top: 6px; font-size: 20px; font-weight: 700; }
                </style>
            </head>
            <body>
                <h1>${escapeHtml(reportName)}</h1>
                <p>Bike Sharing Dashboard, ${escapeHtml(from)} to ${escapeHtml(to)}</p>
                <div class="grid">
                    <div class="card"><strong>Total rides</strong><span>${formatNumber.format(overview.totalRides)}</span></div>
                    <div class="card"><strong>Avg duration</strong><span>${round(overview.averageRideDurationMinutes)} min</span></div>
                    <div class="card"><strong>Members</strong><span>${formatNumber.format(overview.memberRides)}</span></div>
                    <div class="card"><strong>Casual</strong><span>${formatNumber.format(overview.casualRides)}</span></div>
                </div>
                <h2>Top routes</h2>
                <table><thead><tr><th>Origin</th><th>Destination</th><th>Rides</th></tr></thead><tbody>${routeRows}</tbody></table>
                <h2>Top active stations</h2>
                <table><thead><tr><th>Station</th><th>Rides</th></tr></thead><tbody>${stationRows}</tbody></table>
            </body>
            </html>`
    };
}

function buildPdfDocument(lines) {
    const pageWidth = 595;
    const pageHeight = 842;
    const marginLeft = 48;
    const startY = 790;
    const lineHeight = 16;
    const wrappedLines = lines.flatMap((line) => wrapPdfLine(toPdfText(line), 78));
    const content = [
        "BT",
        "/F1 18 Tf",
        `${marginLeft} ${startY} Td`,
        `(${pdfEscape(wrappedLines[0] || "Report")}) Tj`,
        "/F1 11 Tf",
        ...wrappedLines.slice(1, 45).flatMap((line) => [
            `0 -${lineHeight} Td`,
            `(${pdfEscape(line)}) Tj`
        ]),
        "ET"
    ].join("\n");
    const stream = `${content}\n`;
    const objects = [
        "<< /Type /Catalog /Pages 2 0 R >>",
        "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
        `<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ${pageWidth} ${pageHeight}] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>`,
        "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
        `<< /Length ${stream.length} >>\nstream\n${stream}endstream`
    ];
    let pdf = "%PDF-1.4\n";
    const offsets = [0];
    objects.forEach((object, index) => {
        offsets.push(pdf.length);
        pdf += `${index + 1} 0 obj\n${object}\nendobj\n`;
    });
    const xrefOffset = pdf.length;
    pdf += `xref\n0 ${objects.length + 1}\n`;
    pdf += "0000000000 65535 f \n";
    offsets.slice(1).forEach((offset) => {
        pdf += `${String(offset).padStart(10, "0")} 00000 n \n`;
    });
    pdf += `trailer\n<< /Size ${objects.length + 1} /Root 1 0 R >>\nstartxref\n${xrefOffset}\n%%EOF`;
    return pdf;
}

function wrapPdfLine(line, maxLength) {
    if (!line) {
        return [""];
    }
    const words = line.split(" ");
    const rows = [];
    let current = "";
    words.forEach((word) => {
        const next = current ? `${current} ${word}` : word;
        if (next.length > maxLength && current) {
            rows.push(current);
            current = word;
        } else {
            current = next;
        }
    });
    rows.push(current);
    return rows;
}

function toPdfText(value) {
    return String(value || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .replace(/[^\x20-\x7E]/g, "");
}

function pdfEscape(value) {
    return String(value)
        .replaceAll("\\", "\\\\")
        .replaceAll("(", "\\(")
        .replaceAll(")", "\\)");
}

function addReportTemplateDraft() {
    const draftNumber = state.reportTemplates.length + 1;
    state.reportTemplates.push({
        icon: "â–¤",
        title: `Custom template ${draftNumber}`,
        text: "Current range KPIs, routes and station activity.",
        action: "Generate PDF"
    });
    renderReportsPage(state.dashboard || {});
    setStatus(`Custom template ${draftNumber} added`, state.usingDemoData);
}

function downloadAllReports() {
    const data = state.dashboard || {};
    exportRidesCsv(data);
    window.setTimeout(() => exportReportCsv("Users and fleet", data), 150);
    setStatus("CSV report downloads started", state.usingDemoData);
}

function slugify(value) {
    return String(value || "report")
        .toLowerCase()
        .replace(/[^a-z0-9]+/g, "-")
        .replace(/^-|-$/g, "") || "report";
}

function renderReportSchedule() {
    document.getElementById("reportSchedule").innerHTML = [
        { title: "Daily operations", text: "Every day at 06:00 for station balancing and demand review." },
        { title: "Weekly management", text: "Every Monday at 08:00 with KPIs, trends and route rankings." },
        { title: "Monthly archive", text: "First day of month with full CSV export and summary PDF." }
    ].map((item) => `
        <div class="insight-card">
            <strong>${escapeHtml(item.title)}</strong>
            <span>${escapeHtml(item.text)}</span>
        </div>
    `).join("");
}

function renderReportSummary(data) {
    const rows = [
        { label: "Daily ride records", value: data.dailyRides.length },
        { label: "Hourly demand buckets", value: data.hourlyRides.length },
        { label: "Route records", value: data.routes.length },
        { label: "Station records", value: (data.stations.busiestStations || []).length },
        { label: "Segment records", value: data.userTypes.length + data.bikeTypes.length }
    ];
    const max = Math.max(...rows.map((row) => row.value), 1);
    document.getElementById("reportSummary").innerHTML = rows.map((row) => `
        <div class="profile-row">
            <strong>${escapeHtml(row.label)}</strong>
            <div class="bar-track"><div class="bar-fill" style="width:${row.value / max * 100}%"></div></div>
            <span>${formatNumber.format(row.value)}</span>
        </div>
    `).join("");
}

function renderRecentReports(data) {
    const rows = [
        { name: "Executive overview", format: "PDF", range: "Current range", rows: data.dailyRides.length + data.routes.length, status: "Ready" },
        { name: "Ride operations", format: "CSV", range: "Current range", rows: data.dailyRides.length + data.hourlyRides.length, status: "Ready" },
        { name: "Station network", format: "PDF", range: "Current range", rows: (data.stations.busiestStations || []).length, status: "Ready" },
        { name: "Users and fleet", format: "CSV", range: "Current range", rows: data.userTypes.length + data.bikeTypes.length, status: "Ready" }
    ];

    document.getElementById("recentReports").innerHTML = `
        <div class="rides-table-row header">
            <span>Report</span>
            <span>Format</span>
            <span>Range</span>
            <span>Rows</span>
            <span>Status</span>
        </div>
        ${rows.map((row) => `
            <div class="rides-table-row">
                <strong>${escapeHtml(row.name)}</strong>
                <span class="pill">${escapeHtml(row.format)}</span>
                <span>${escapeHtml(row.range)}</span>
                <span>${formatNumber.format(row.rows)}</span>
                <span>${escapeHtml(row.status)}</span>
            </div>
        `).join("")}
    `;
}

function loadSettings() {
    const settings = getStoredSettings();
    state.compareEnabled = settings.compare;
    state.dailyMode = settings.trend ? "trend" : "daily";
    document.body.classList.toggle("compact-mode", settings.compact);
}

function bindSettings() {
    const compact = document.getElementById("compactSetting");
    const compare = document.getElementById("compareSetting");
    const trend = document.getElementById("trendSetting");
    const format = document.getElementById("formatSetting");
    const demo = document.getElementById("demoSetting");
    const peakAlert = document.getElementById("peakAlertSetting");
    const stationAlert = document.getElementById("stationAlertSetting");
    const resetButton = document.getElementById("resetSettingsButton");
    const savedInBrowserButton = document.getElementById("savedInBrowserButton");
    if (!compact || !compare || !trend || !format || !demo || !peakAlert || !stationAlert || !resetButton || !savedInBrowserButton) {
        return;
    }

    const settings = getStoredSettings();
    compact.checked = settings.compact;
    compare.checked = settings.compare;
    trend.checked = settings.trend;
    format.value = settings.format;
    demo.checked = settings.demo;
    peakAlert.checked = settings.peakAlert;
    stationAlert.checked = settings.stationAlert;
    syncCompareButton();
    syncSegmentedButtons();

    compact.addEventListener("change", () => {
        updateSetting("compact", compact.checked);
        document.body.classList.toggle("compact-mode", compact.checked);
        setStatus("Settings saved: compact panels", state.usingDemoData);
    });
    compare.addEventListener("change", () => {
        updateSetting("compare", compare.checked);
        state.compareEnabled = compare.checked;
        syncCompareButton();
        renderDashboard(state.dashboard || {});
        setStatus("Settings saved: compare default", state.usingDemoData);
    });
    trend.addEventListener("change", () => {
        updateSetting("trend", trend.checked);
        state.dailyMode = trend.checked ? "trend" : "daily";
        syncSegmentedButtons();
        renderDashboard(state.dashboard || {});
        setStatus("Settings saved: chart mode", state.usingDemoData);
    });
    format.addEventListener("change", () => {
        updateSetting("format", format.value);
        setStatus(`Settings saved: ${format.value.toUpperCase()} exports`, state.usingDemoData);
    });
    demo.addEventListener("change", () => {
        updateSetting("demo", demo.checked);
        setStatus("Settings saved: demo fallback", state.usingDemoData);
    });
    peakAlert.addEventListener("change", () => {
        updateSetting("peakAlert", peakAlert.checked);
        setStatus("Settings saved: peak demand alerts", state.usingDemoData);
    });
    stationAlert.addEventListener("change", () => {
        updateSetting("stationAlert", stationAlert.checked);
        setStatus("Settings saved: station alerts", state.usingDemoData);
    });
    savedInBrowserButton.addEventListener("click", () => {
        focusSavedBrowserSettings();
    });
    resetButton.addEventListener("click", () => {
        resetSettings();
        compact.checked = false;
        compare.checked = false;
        trend.checked = false;
        format.value = "pdf";
        demo.checked = true;
        peakAlert.checked = false;
        stationAlert.checked = false;
        renderDashboard(state.dashboard || {});
        setStatus("Settings reset to defaults", state.usingDemoData);
    });
}

function renderSettingsPage(data) {
    const settings = getStoredSettings();
    const apiState = document.getElementById("settingsApiState");
    if (apiState) {
        apiState.textContent = state.usingDemoData ? "Demo fallback" : "Connected";
    }

    const source = document.getElementById("settingsDataSource");
    if (source) {
        source.innerHTML = [
            { title: "Dashboard endpoint", text: "/statistics/dashboard?from=...&to=...&limit=8" },
            { title: "Current mode", text: state.usingDemoData ? "Using demo fallback because API is unavailable or slow." : "Using live backend data." },
            { title: "Timeout", text: "Frontend falls back after 10 seconds to keep UI responsive." }
        ].map((item) => settingInfo(item.title, item.text)).join("");
    }

    const system = document.getElementById("settingsSystemInfo");
    if (system) {
        system.innerHTML = [
            { title: "Current view", text: state.currentView },
            { title: "Applied date range", text: `${state.appliedFrom || document.getElementById("fromDate").value} to ${state.appliedTo || document.getElementById("toDate").value}` },
            { title: "Loaded records", text: `${data.dailyRides.length} daily, ${data.hourlyRides.length} hourly, ${data.routes.length} routes` },
            { title: "Browser storage", text: browserStorageSummary(settings) },
            { title: "Export format", text: settings.format.toUpperCase() },
            { title: "Alerts", text: `${settings.peakAlert ? "Peak demand on" : "Peak demand off"}, ${settings.stationAlert ? "station alerts on" : "station alerts off"}` }
        ].map((item) => settingInfo(item.title, item.text)).join("");
    }
}

function browserStorageSummary(settings) {
    return [
        settings.compact ? "compact panels" : "regular panels",
        settings.compare ? "compare on" : "compare off",
        settings.trend ? "trend chart" : "daily chart",
        settings.demo ? "demo fallback on" : "demo fallback off"
    ].join(", ");
}

function focusSavedBrowserSettings() {
    renderSettingsPage(state.dashboard || {});
    const systemInfo = document.getElementById("settingsSystemInfo");
    const systemPanel = systemInfo?.closest(".settings-panel");
    if (!systemPanel) {
        return;
    }
    systemPanel.classList.remove("analytics-focus");
    void systemPanel.offsetWidth;
    systemPanel.classList.add("analytics-focus");
    systemPanel.scrollIntoView({ behavior: "smooth", block: "nearest", inline: "nearest" });
    setStatus("Browser preferences shown in System info", state.usingDemoData);
}

function settingInfo(title, text) {
    return `
        <div class="setting-info">
            <strong>${escapeHtml(title)}</strong>
            <small>${escapeHtml(text)}</small>
        </div>
    `;
}

function getStoredSettings() {
    try {
        return {
            compact: localStorage.getItem("dashboard.compact") === "true",
            compare: localStorage.getItem("dashboard.compare") === "true",
            trend: localStorage.getItem("dashboard.trend") === "true",
            demo: localStorage.getItem("dashboard.demo") !== "false",
            format: localStorage.getItem("dashboard.format") || "pdf",
            peakAlert: localStorage.getItem("dashboard.peakAlert") === "true",
            stationAlert: localStorage.getItem("dashboard.stationAlert") === "true"
        };
    } catch (error) {
        return { compact: false, compare: false, trend: false, demo: true, format: "pdf", peakAlert: false, stationAlert: false };
    }
}

function updateSetting(key, value) {
    try {
        localStorage.setItem(`dashboard.${key}`, String(value));
    } catch (error) {
        // Local storage can be unavailable in strict browser modes.
    }
}

function resetSettings() {
    try {
        [
            "dashboard.compact",
            "dashboard.compare",
            "dashboard.trend",
            "dashboard.demo",
            "dashboard.format",
            "dashboard.peakAlert",
            "dashboard.stationAlert"
        ].forEach((key) => localStorage.removeItem(key));
    } catch (error) {
        // Local storage can be unavailable in strict browser modes.
    }
    state.compareEnabled = false;
    state.dailyMode = "daily";
    document.body.classList.remove("compact-mode");
    syncCompareButton();
    syncSegmentedButtons();
}

function syncFilterButton() {
    const button = document.getElementById("filterButton");
    if (!button) {
        return;
    }
    button.classList.toggle("active", state.filterActive);
    button.classList.toggle("loading", state.loadingDashboard);
    button.setAttribute("aria-pressed", String(state.filterActive));
    button.disabled = state.loadingDashboard;
    button.textContent = state.loadingDashboard ? "Nacitam..." : "Filtrovat";
}

function syncCompareButton() {
    const button = document.getElementById("compareButton");
    if (!button) {
        return;
    }
    button.classList.toggle("active", state.compareEnabled);
    button.setAttribute("aria-pressed", String(state.compareEnabled));
    const label = button.querySelector(".compare-label");
    if (label) {
        label.textContent = state.compareEnabled ? "Compare on" : "Compare";
    }
    const setting = document.getElementById("compareSetting");
    if (setting) {
        setting.checked = state.compareEnabled;
    }
}

function syncSegmentedButtons() {
    document.querySelectorAll(".segmented button").forEach((button) => {
        const isTrend = button.textContent.trim().toLowerCase() === "trend";
        button.classList.toggle("active", state.dailyMode === (isTrend ? "trend" : "daily"));
    });
    const setting = document.getElementById("trendSetting");
    if (setting) {
        setting.checked = state.dailyMode === "trend";
    }
}

function drawLineChart(canvas, items, options) {
    const context = setupCanvas(canvas);
    const { width, height } = canvas.getBoundingClientRect();
    const padding = { top: 18, right: 18, bottom: 34, left: 56 };
    const values = items.map((item) => item[options.yKey]);
    const max = Math.max(...values, 1);
    const min = Math.min(...values, 0);
    const range = max - min || 1;

    clearCanvas(context, width, height);
    drawGrid(context, width, height, padding, max);

    const points = items.map((item, index) => {
        const x = padding.left + (index / Math.max(items.length - 1, 1)) * (width - padding.left - padding.right);
        const y = padding.top + (1 - (item[options.yKey] - min) / range) * (height - padding.top - padding.bottom);
        return { x, y, item };
    });

    if (state.compareEnabled) {
        const comparisonPoints = points.map((point, index) => {
            const weight = 0.86 + Math.sin(index / 2.4) * 0.08;
            const previousValue = point.item[options.yKey] * weight;
            return {
                x: point.x,
                y: padding.top + (1 - (previousValue - min) / range) * (height - padding.top - padding.bottom)
            };
        });
        context.save();
        context.beginPath();
        comparisonPoints.forEach((point, index) => index ? context.lineTo(point.x, point.y) : context.moveTo(point.x, point.y));
        context.setLineDash([7, 7]);
        context.lineWidth = 2;
        context.strokeStyle = "rgba(151, 176, 187, 0.62)";
        context.stroke();
        context.restore();
    }

    context.beginPath();
    points.forEach((point, index) => index ? context.lineTo(point.x, point.y) : context.moveTo(point.x, point.y));
    context.lineTo(points.at(-1).x, height - padding.bottom);
    context.lineTo(points[0].x, height - padding.bottom);
    context.closePath();
    const gradient = context.createLinearGradient(0, padding.top, 0, height - padding.bottom);
    gradient.addColorStop(0, options.fillColor);
    gradient.addColorStop(1, "rgba(31, 159, 99, 0)");
    context.fillStyle = gradient;
    context.fill();

    context.beginPath();
    points.forEach((point, index) => index ? context.lineTo(point.x, point.y) : context.moveTo(point.x, point.y));
    context.lineWidth = 3;
    context.strokeStyle = options.lineColor;
    context.lineJoin = "round";
    context.lineCap = "round";
    context.stroke();

    const marker = points[Math.floor(points.length * 0.72)] || points.at(-1);
    context.fillStyle = "#ffffff";
    context.strokeStyle = options.lineColor;
    context.lineWidth = 3;
    context.beginPath();
    context.arc(marker.x, marker.y, 5, 0, Math.PI * 2);
    context.fill();
    context.stroke();

    drawXAxis(context, points, height, padding, (point) => options.labelFormatter(point.item[options.xKey]));
}

function drawBarChart(canvas, items, options) {
    const context = setupCanvas(canvas);
    const { width, height } = canvas.getBoundingClientRect();
    const padding = { top: 18, right: 18, bottom: 34, left: 56 };
    const max = Math.max(...items.map((item) => item[options.yKey]), 1);
    const chartWidth = width - padding.left - padding.right;
    const barGap = 5;
    const barWidth = Math.max(5, (chartWidth - barGap * (items.length - 1)) / items.length);
    const peak = items.reduce((best, item) => item[options.yKey] > best[options.yKey] ? item : best, items[0]);

    clearCanvas(context, width, height);
    drawGrid(context, width, height, padding, max);

    items.forEach((item, index) => {
        const barHeight = (item[options.yKey] / max) * (height - padding.top - padding.bottom);
        const x = padding.left + index * (barWidth + barGap);
        const y = height - padding.bottom - barHeight;
        const gradient = context.createLinearGradient(0, y, 0, height - padding.bottom);
        gradient.addColorStop(0, item === peak ? "#f8b727" : "#26d9e8");
        gradient.addColorStop(1, item === peak ? "#d89416" : "#14a8b9");
        roundRect(context, x, y, barWidth, barHeight, 5);
        context.fillStyle = gradient;
        context.fill();
    });

    drawXAxis(context, items.map((item, index) => ({
        x: padding.left + index * (barWidth + barGap) + barWidth / 2,
        item
    })), height, padding, (point) => point.item.hour % 4 === 0 || point.item.hour === 23 ? `${point.item.hour}:00` : "");
}

function setupCanvas(canvas) {
    const ratio = window.devicePixelRatio || 1;
    const rect = canvas.getBoundingClientRect();
    canvas.width = Math.max(1, Math.floor(rect.width * ratio));
    canvas.height = Math.max(1, Math.floor(rect.height * ratio));
    const context = canvas.getContext("2d");
    context.setTransform(ratio, 0, 0, ratio, 0, 0);
    return context;
}

function clearCanvas(context, width, height) {
    context.clearRect(0, 0, width, height);
}

function drawGrid(context, width, height, padding, max) {
    context.strokeStyle = "rgba(118, 147, 162, 0.16)";
    context.fillStyle = "#b6c5cc";
    context.lineWidth = 1;
    context.font = "12px Inter, system-ui, sans-serif";
    context.textAlign = "right";
    context.textBaseline = "middle";

    for (let index = 0; index <= 4; index += 1) {
        const y = padding.top + index / 4 * (height - padding.top - padding.bottom);
        const value = max - index / 4 * max;
        context.beginPath();
        context.moveTo(padding.left, y);
        context.lineTo(width - padding.right, y);
        context.stroke();
        context.fillText(shortNumber.format(value), padding.left - 10, y);
    }
}

function drawXAxis(context, points, height, padding, formatter) {
    context.fillStyle = "#b6c5cc";
    context.font = "12px Inter, system-ui, sans-serif";
    context.textAlign = "center";
    context.textBaseline = "top";

    const step = Math.max(1, Math.ceil(points.length / 6));
    points.forEach((point, index) => {
        if (index % step === 0 || index === points.length - 1) {
            const label = formatter(point);
            if (label) {
                context.fillText(label, point.x, height - padding.bottom + 13);
            }
        }
    });
}

function roundRect(context, x, y, width, height, radius) {
    const size = Math.min(radius, width / 2, height / 2);
    context.beginPath();
    context.moveTo(x + size, y);
    context.arcTo(x + width, y, x + width, y + height, size);
    context.arcTo(x + width, y + height, x, y + height, size);
    context.arcTo(x, y + height, x, y, size);
    context.arcTo(x, y, x + width, y, size);
    context.closePath();
}

function setStatus(message, isError) {
    document.getElementById("dataStatus").textContent = message;
    document.body.classList.toggle("error-state", isError);
}

function statusText() {
    if (state.usingDemoData) {
        return "Demo data, API neni dostupne";
    }
    return `Aktualizovano ${new Date().toLocaleTimeString("cs-CZ", { hour: "2-digit", minute: "2-digit" })}`;
}

function toInputDate(date) {
    return date.toISOString().slice(0, 10);
}

function round(value) {
    return Number(value || 0).toLocaleString("cs-CZ", { maximumFractionDigits: 1 });
}

function humanize(value) {
    return String(value || "")
        .toLowerCase()
        .replaceAll("_", " ")
        .replace(/^\w/, (char) => char.toUpperCase());
}

function escapeHtml(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function debounce(callback, delay) {
    let timer;
    return (...args) => {
        window.clearTimeout(timer);
        timer = window.setTimeout(() => callback(...args), delay);
    };
}

// My Rides Implementation
async function renderMyRidesPage() {
    const listElement = document.getElementById("myRidesList");
    if (!listElement) return;

    listElement.innerHTML = "<div class='loading'>Loading your rides...</div>";

    try {
        const response = await keycloak.authFetch("/rides/my", {
            headers: {
                "Accept": "application/json"
            }
        });
        if (!response.ok) throw new Error("Failed to fetch my rides");
        
        const data = await response.json();
        const rides = data.items || data.content || [];
        
        if (rides.length === 0) {
            listElement.innerHTML = "<div class='empty'>No rides found.</div>";
            return;
        }

        listElement.innerHTML = rides.map(ride => `
            <div class="ride-card">
                <div class="ride-header">
                    <strong>${new Date(ride.startedAt).toLocaleString()}</strong>
                    <span class="status-chip">${ride.bikeType}</span>
                </div>
                <div class="ride-body">
                    <div>From: ${ride.startStationName || 'Unknown'}</div>
                    <div>To: ${ride.endStationName || 'Unknown'}</div>
                </div>
                
                ${ride.evaluation ? `
                    <div class="evaluation-section">
                        <strong>My Rating:</strong> ${ride.evaluation.rating}/5
                        ${ride.evaluation.description ? `<i>(${ride.evaluation.description})</i>` : ''}
                        <button class="action-btn small" onclick="editEvaluation(${ride.evaluation.id}, ${ride.evaluation.rating}, '${ride.evaluation.description || ''}', ${ride.id})">Edit</button>
                        <button class="action-btn small remove" onclick="deleteEvaluation(${ride.evaluation.id})">Remove</button>
                    </div>
                ` : `
                    <div class="ride-actions">
                        <button class="action-btn" onclick="openRateModal(${ride.id})">Rate Ride</button>
                    </div>
                `}

                ${ride.defects && ride.defects.length > 0 ? `
                    <div class="defects-section">
                        <strong>Reported Issues:</strong>
                        <ul>
                        ${ride.defects.map(d => `
                            <li>
                                ${d.description} ${d.fixed ? '<span class="status-chip success">Fixed</span>' : '<span class="status-chip danger">Pending</span>'}
                                <button class="action-btn small" onclick="editDefect(${d.id}, '${d.description}', ${ride.id})">Edit</button>
                                <button class="action-btn small remove" onclick="deleteDefect(${d.id})">Remove</button>
                            </li>
                        `).join('')}
                        </ul>
                    </div>
                ` : ''}
                
                <div class="ride-actions" style="margin-top:0.5rem;">
                    <button class="action-btn" onclick="openDefectModal(${ride.id})">Report Issue</button>
                </div>
            </div>
        `).join("");
    } catch (e) {
        console.error(e);
        listElement.innerHTML = "<div class='error'>Could not load your rides.</div>";
    }
}

function openRateModal(rideId) {
    const scoreStr = prompt("Rate this ride (1-5):", "5");
    if (!scoreStr) return;
    
    const numScore = parseInt(scoreStr);
    if (isNaN(numScore) || numScore < 1 || numScore > 5) {
        alert("Invalid rating");
        return;
    }

    const desc = prompt("Optional comment:", "");
    
    keycloak.authFetch(`/evaluation`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            rideId: rideId,
            rating: numScore,
            description: desc || ""
        })
    }).then(res => {
        if (res.ok) renderMyRidesPage();
        else alert("Failed to submit rating.");
    }).catch(console.error);
}

function editEvaluation(evalId, oldRating, oldDesc, rideId) {
    const scoreStr = prompt("Update rating (1-5):", oldRating);
    if (!scoreStr) return;
    
    const numScore = parseInt(scoreStr);
    if (isNaN(numScore) || numScore < 1 || numScore > 5) {
        alert("Invalid rating");
        return;
    }

    const desc = prompt("Update comment:", oldDesc);
    
    keycloak.authFetch(`/evaluation/${evalId}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            rideId: rideId,
            rating: numScore,
            description: desc || ""
        })
    }).then(res => {
        if (res.ok) renderMyRidesPage();
        else alert("Failed to update rating.");
    }).catch(console.error);
}

function deleteEvaluation(evalId) {
    if (!confirm("Are you sure you want to remove your rating?")) return;
    keycloak.authFetch(`/evaluation/${evalId}`, {
        method: "DELETE",
        
    }).then(res => {
        if (res.ok || res.status === 204) renderMyRidesPage();
        else alert("Failed to delete rating.");
    });
}

function openDefectModal(rideId) {
    const description = prompt("Describe the issue:");
    if (!description) return;
    
    keycloak.authFetch(`/defects`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            rideId: rideId,
            description: description
        })
    }).then(res => {
        if (res.ok) renderMyRidesPage();
        else alert("Failed to report issue.");
    }).catch(console.error);
}

function editDefect(defectId, oldDesc, rideId) {
    const description = prompt("Update issue description:", oldDesc);
    if (!description) return;
    
    keycloak.authFetch(`/defects/${defectId}`, {
        method: "PATCH",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            rideId: rideId,
            description: description
        })
    }).then(res => {
        if (res.ok) renderMyRidesPage();
        else alert("Failed to update issue.");
    }).catch(console.error);
}

function deleteDefect(defectId) {
    if (!confirm("Are you sure you want to remove this reported issue?")) return;
    keycloak.authFetch(`/defects/${defectId}`, {
        method: "DELETE",
        
    }).then(res => {
        if (res.ok || res.status === 204) renderMyRidesPage();
        else alert("Failed to delete issue.");
    });
}

function openAddRideModal() {
    document.getElementById('addRideDialog').showModal();
}

window.submitAddRideForm = function() {
    const payload = {
        externalRideId: document.getElementById('rideExtId').value,
        bikeType: document.getElementById('rideBikeType').value,
        userType: "MEMBER",
        startedAt: new Date(document.getElementById('rideStart').value).toISOString(),
        endedAt: new Date(document.getElementById('rideEnd').value).toISOString(),
        startStationId: parseInt(document.getElementById('rideStartStation').value),
        endStationId: parseInt(document.getElementById('rideEndStation').value),
        startLat: 49.2, startLng: 16.6,
        endLat: 49.2, endLng: 16.6
    };
    
    keycloak.authFetch("/rides", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    }).then(res => {
        if(res.ok) {
            document.getElementById('addRideDialog').close();
            document.getElementById('addRideForm').reset();
            renderMyRidesPage();
        } else {
            alert("Failed to create ride. Make sure Station IDs exist.");
        }
    }).catch(console.error);
}
