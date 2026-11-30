/* YouRent — Frontend Engine
   Combines:
   - ref1: 3-slide full-bleed hero, misty wipe, concentric thumbnail rail, floating search popovers, shared-element flight to detail page
   - ref2: Calm analytical dashboard with interactive SVG stacked, bezier line, donut charts, operations lanes & CSV export
   - ref3: Collapsible obsidian sidebar with burnt-orange active indicator & mobile drawer
   - Coursework domain: Client, Employee, Admin workflows, booking + demo payment + issue + return + penalty calculation */

const LOGO_SVG = `<svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
  <path d="M4 4l5.5 8.2V20M15 4l-5.5 8.2" stroke="#FFFFFF" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>
  <path d="M13.5 11.5h3.2a3.3 3.3 0 0 1 0 6.6h-3.2M16.5 18.1L20 20" stroke="#E0651F" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>
</svg>`;

const HERO_SLIDES = [
    {
        id: 0,
        photo: "assets/images/hero-winter.jpg",
        lines: ["ВЫХОД", "В ГОРЫ"],
        title: "Зимнее снаряжение",
        desc: "Карвинговые лыжи и сноуборды с подготовкой канта и креплений под ваш рост.",
        thumb: "assets/images/gear-skis.jpg",
        pos: "center 58%"
    },
    {
        id: 1,
        photo: "assets/images/hero-bike.jpg",
        lines: ["ДРАЙВ", "НА ТРАССЕ"],
        title: "Велосипеды и защита",
        desc: "Горные и гравийные модели для лесных троп и городских набережных без очередей.",
        thumb: "assets/images/gear-bike.jpg",
        pos: "center 55%"
    },
    {
        id: 2,
        photo: "assets/images/hero-water.jpg",
        lines: ["НА ВОДУ", "НА ЗАКАТЕ"],
        title: "Сапборды и туризм",
        desc: "Туринговые SUP-доски, карбоновые вёсла и ультралёгкие палатки для выходных на природе.",
        thumb: "assets/images/gear-sup.jpg",
        pos: "center 52%"
    }
];

const STORAGE_KEY = "yourent_pipeline_state_v2";

function createInitialState() {
    const now = Date.now();
    const h = 3600000;
    return {
        currentUser: null,
        sidebarCollapsed: false,
        period: "30",
        nextId: 300,
        favorites: [1, 4],
        search: {
            categoryId: "",
            query: "",
            startDate: new Date(now + 24 * h).toISOString().slice(0, 10),
            hours: 3,
            onlyAvail: false
        },
        users: [
            { id: 1, username: "admin", password: "Admin123!", fullName: "Администратор пункта", email: "admin@yourent.local", role: "ADMIN", enabled: true },
            { id: 2, username: "employee", password: "Employee123!", fullName: "Марина Соколова", email: "employee@yourent.local", role: "EMPLOYEE", enabled: true },
            { id: 3, username: "client", password: "Client123!", fullName: "Иван Петров", email: "client@example.ru", role: "CLIENT", enabled: true }
        ],
        clients: [
            { id: 1, userId: 3, fullName: "Иван Петров", phone: "+7 (916) 555-01-20", email: "client@example.ru", documentNumber: "45 12 345678" },
            { id: 2, userId: null, fullName: "Анна Смирнова", phone: "+7 (916) 555-01-21", email: "anna@example.ru", documentNumber: "45 13 456789" },
            { id: 3, userId: null, fullName: "Дмитрий Волков", phone: "+7 (916) 555-01-34", email: "dmitry@example.ru", documentNumber: "45 18 901234" }
        ],
        categories: [
            { id: 1, name: "Зимний спорт", description: "Лыжи, сноуборды и крепления для горных трасс" },
            { id: 2, name: "Велоспорт", description: "Горные и гравийные велосипеды, шлемы и оптика" },
            { id: 3, name: "Водный спорт", description: "SUP-доски, карбоновые вёсла и спасательные жилеты" },
            { id: 4, name: "Туризм", description: "Ультралёгкие палатки и снаряжение для походов" }
        ],
        items: [
            { id: 1, inventoryNumber: "SKI-001", name: "Лыжи Fischer RC4", categoryId: 1, hourlyRate: 350, deposit: 5000, status: "RENTED", conditionNote: "Канты заточены, скользяк обработан", photo: "assets/images/gear-skis.jpg" },
            { id: 2, inventoryNumber: "SKI-002", name: "Лыжи Atomic Redster", categoryId: 1, hourlyRate: 380, deposit: 5000, status: "AVAILABLE", conditionNote: "Исправно, проверено перед выдачей", photo: "assets/images/gear-skis.jpg" },
            { id: 3, inventoryNumber: "SNB-001", name: "Сноуборд Burton Custom", categoryId: 1, hourlyRate: 450, deposit: 7000, status: "AVAILABLE", conditionNote: "Установлены крепления M/L, без царапин", photo: "assets/images/gear-snowboard.jpg" },
            { id: 4, inventoryNumber: "BKE-001", name: "Велосипед Trek Marlin 7", categoryId: 2, hourlyRate: 300, deposit: 6000, status: "AVAILABLE", conditionNote: "Гидравлика прокачана, резина 29 дюймов", photo: "assets/images/gear-bike.jpg" },
            { id: 5, inventoryNumber: "BKE-002", name: "Велосипед Cube Aim Pro", categoryId: 2, hourlyRate: 280, deposit: 5500, status: "AVAILABLE", conditionNote: "Исправно, проверено перед выдачей", photo: "assets/images/gear-bike.jpg" },
            { id: 6, inventoryNumber: "BKE-003", name: "Велосипед Stels Navigator", categoryId: 2, hourlyRate: 220, deposit: 4000, status: "MAINTENANCE", conditionNote: "Регулировка заднего переключателя", photo: "assets/images/gear-bike.jpg" },
            { id: 7, inventoryNumber: "SUP-001", name: "SUP-доска Gladiator Pro", categoryId: 3, hourlyRate: 400, deposit: 6000, status: "AVAILABLE", conditionNote: "Комплект: весло, лиш, плавник", photo: "assets/images/gear-sup.jpg" },
            { id: 8, inventoryNumber: "TNT-001", name: "Палатка Naturehike Cloud Up", categoryId: 4, hourlyRate: 200, deposit: 3000, status: "AVAILABLE", conditionNote: "Двухместная, дуги 7001, колышки в чехле", photo: "assets/images/gear-tent.jpg" }
        ],
        bookings: [
            { id: 101, clientId: 1, itemId: 3, desiredStartAt: new Date(now + 18 * h).toISOString().slice(0, 16), durationHours: 4, comment: "Крепления под 42 размер", status: "APPROVED", issuedAt: null },
            { id: 102, clientId: 2, itemId: 7, desiredStartAt: new Date(now + 26 * h).toISOString().slice(0, 16), durationHours: 3, comment: "Нужен спасжилет М", status: "PENDING", issuedAt: null }
        ],
        payments: [
            { id: 201, bookingId: 101, amount: 1800, status: "SUCCEEDED" },
            { id: 202, bookingId: 102, amount: 1200, status: "PENDING" }
        ],
        rentals: [
            { id: 1, clientId: 1, itemId: 1, employeeId: 2, startAt: new Date(now - 3 * h).toISOString().slice(0, 16), dueAt: new Date(now + 3 * h).toISOString().slice(0, 16), returnedAt: null, hourlyRateSnapshot: 350, depositSnapshot: 5000, rentalAmount: 0, penaltyAmount: 0, status: "OPEN" },
            { id: 2, clientId: 1, itemId: 4, employeeId: 2, startAt: new Date(now - 120 * h).toISOString().slice(0, 16), dueAt: new Date(now - 118 * h).toISOString().slice(0, 16), returnedAt: new Date(now - 116.75 * h).toISOString().slice(0, 16), hourlyRateSnapshot: 300, depositSnapshot: 6000, rentalAmount: 1200, penaltyAmount: 300, status: "RETURNED" },
            { id: 3, clientId: 3, itemId: 7, employeeId: 2, startAt: new Date(now - 72 * h).toISOString().slice(0, 16), dueAt: new Date(now - 68 * h).toISOString().slice(0, 16), returnedAt: new Date(now - 68 * h).toISOString().slice(0, 16), hourlyRateSnapshot: 400, depositSnapshot: 6000, rentalAmount: 1600, penaltyAmount: 0, status: "RETURNED" }
        ]
    };
}

let state = loadState();
let flash = null;
let activeSlide = 0;
let slideTimer = null;
let activePopover = null;
let heroAnimated = false;

function loadState() {
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        if (raw) return JSON.parse(raw);
    } catch (_) {}
    const init = createInitialState();
    saveState(init);
    return init;
}
function saveState(s = state) {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(s)); } catch (_) {}
}

function esc(s) {
    return String(s ?? "").replace(/[&<>"']/g, m => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "\"": "&quot;", "'": "&#39;" }[m]));
}
function fmtMoney(n) { return Number(n || 0).toLocaleString("ru-RU", { minimumFractionDigits: 0, maximumFractionDigits: 2 }); }
function fmtDate(iso) {
    if (!iso) return "";
    const d = new Date(iso);
    return isNaN(d) ? iso : d.toLocaleString("ru-RU", { day: "2-digit", month: "2-digit", year: "numeric", hour: "2-digit", minute: "2-digit" });
}
function fmtShortDate(ymd) {
    if (!ymd) return "Выбрать дату";
    const d = new Date(ymd + "T12:00:00");
    return isNaN(d) ? ymd : d.toLocaleDateString("ru-RU", { day: "numeric", month: "short" });
}
function toLocalInputIso(d) {
    const pad = n => String(n).padStart(2, "0");
    return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}
function calcBookingEnd(startIso, hours) {
    if (!startIso) return "";
    const t = new Date(startIso).getTime();
    if (isNaN(t)) return "";
    return toLocalInputIso(new Date(t + Number(hours || 0) * 3600000));
}

const STATUS_META = {
    AVAILABLE: ["Доступен", "st-avail"],
    RENTED: ["Выдан", "st-warn"],
    MAINTENANCE: ["Обслуживание", "st-slate"],
    RETIRED: ["Списан", "st-bad"],
    PENDING: ["Ожидает оплаты", "st-warn"],
    APPROVED: ["Оплачена · ждёт выдачи", "st-avail"],
    CANCELLED: ["Отменена", "st-bad"],
    NO_SHOW: ["Неявка", "st-slate"],
    OPEN: ["Активна", "st-warn"],
    RETURNED: ["Завершена", "st-avail"],
    SUCCEEDED: ["Оплачено", "st-avail"],
    REFUNDED: ["Возврат", "st-slate"]
};

function badge(status) {
    const [label, cls] = STATUS_META[status] || [status, "st-slate"];
    return `<span class="badge ${cls}">${esc(label)}</span>`;
}

function getUser() { return state.users.find(u => u.username === state.currentUser) || null; }
function isStaff(u) { return u && (u.role === "ADMIN" || u.role === "EMPLOYEE"); }
function isAdmin(u) { return u && u.role === "ADMIN"; }
function isClient(u) { return u && u.role === "CLIENT"; }

function parseRoute() {
    const raw = (location.hash || "#/").slice(1);
    const [path, qs] = raw.split("?");
    return { path: path || "/", params: new URLSearchParams(qs || "") };
}
function navigate(to, msg = null) {
    if (msg) flash = msg;
    if (location.hash === "#" + to) render();
    else location.hash = "#" + to;
}
function showAlert() {
    if (!flash) return "";
    const cls = flash.type === "err" ? "alert-err" : "alert-ok";
    const html = `<div class="alert ${cls}" role="status" aria-live="polite">${esc(flash.text)}</div>`;
    flash = null;
    return html;
}

/* =========================================================
   LANDING NAVBAR + HERO (реф1)
   ========================================================= */
function renderLandingNav(solid, user) {
    return `
    <a class="skip-link" href="#main-content">Перейти к содержимому</a>
    <nav class="kr-nav ${solid ? "is-solid" : ""}" id="kr-nav" aria-label="Основная навигация">
        <div class="kr-nav-left">
            <a class="kr-logo" href="#/" translate="no"><span class="yr-mark">${LOGO_SVG}</span><span>YouRent</span></a>
            <span class="kr-divider" aria-hidden="true"></span>
            <span class="kr-nav-tag">Пункт проката</span>
        </div>
        <div class="kr-nav-center">
            <a class="kr-nav-link" href="#/" data-scroll="catalog-sec">Каталог</a>
            <a class="kr-nav-link" href="#/" data-scroll="conditions-sec">Условия</a>
            <a class="kr-nav-link" href="#/about">О проекте</a>
            <a class="kr-nav-link" href="#/author">Об авторе</a>
        </div>
        <div class="kr-nav-right">
            ${user
                ? `<a class="kr-nav-pill" href="#/dashboard"><span class="kr-nav-user-icon" aria-hidden="true"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-3.5 3.6-6 8-6s8 2.5 8 6"/></svg></span><span>Кабинет (${esc(user.username)})</span></a>`
                : `<a class="kr-nav-pill" href="#/login"><span class="kr-nav-user-icon" aria-hidden="true"><svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8" r="4"/><path d="M4 20c0-3.5 3.6-6 8-6s8 2.5 8 6"/></svg></span><span>Войти</span></a>`}
            <button type="button" class="kr-mobile-btn" id="kr-mobile-open" aria-label="Открыть меню навигации">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M4 6h16M4 12h16M4 18h16"/></svg>
            </button>
        </div>
    </nav>`;
}

function renderCalendarPopover() {
    const selected = state.search.startDate;
    const now = new Date();
    const year = now.getFullYear();
    const month = now.getMonth();
    const monthName = new Date(year, month, 1).toLocaleDateString("ru-RU", { month: "long", year: "numeric" });
    const firstDow = (new Date(year, month, 1).getDay() + 6) % 7;
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const todayStr = now.toISOString().slice(0, 10);

    let cells = ["Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"].map(d => `<div class="kr-cal-dow">${d}</div>`).join("");
    for (let i = 0; i < firstDow; i++) cells += `<div></div>`;
    for (let day = 1; day <= daysInMonth; day++) {
        const ymd = `${year}-${String(month + 1).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
        const disabled = ymd < todayStr ? "disabled" : "";
        const sel = ymd === selected ? "is-selected" : "";
        cells += `<button type="button" class="kr-cal-day ${sel}" data-pick-date="${ymd}" ${disabled} aria-label="${day} ${esc(monthName)}">${day}</button>`;
    }

    return `<div class="kr-popover" role="dialog" aria-label="Выбор даты старта" style="left:24%;--pop-origin:bottom center">
        <div class="kr-cal-head"><span>${esc(monthName)}</span></div>
        <div class="kr-cal-grid">${cells}</div>
    </div>`;
}

function renderSearchPopover() {
    if (activePopover === "cat") {
        return `<div class="kr-popover" role="dialog" aria-label="Фильтр снаряжения" style="left:8px;min-width:300px;--pop-origin:bottom left">
            <label class="form-label" for="pop-q">Поиск по названию</label>
            <input class="form-control" id="pop-q" autocomplete="off" value="${esc(state.search.query)}" placeholder="Лыжи, Trek, SUP…">
            <div class="kr-popover-list">
                <button type="button" class="kr-popover-opt ${state.search.categoryId === "" ? "is-selected" : ""}" data-pick-cat="">Все категории</button>
                ${state.categories.map(c => `<button type="button" class="kr-popover-opt ${String(state.search.categoryId) === String(c.id) ? "is-selected" : ""}" data-pick-cat="${c.id}"><span>${esc(c.name)}</span></button>`).join("")}
            </div>
        </div>`;
    }
    if (activePopover === "date") return renderCalendarPopover();
    if (activePopover === "hours") {
        return `<div class="kr-popover" role="dialog" aria-label="Выбор длительности" style="left:50%;--pop-origin:bottom center">
            <div class="kr-stepper-row">
                <div><strong>Длительность</strong><div style="font-size:13px;color:var(--ink-muted)">Почасовой тариф</div></div>
                <div class="kr-step-btns">
                    <button type="button" class="kr-round-btn" data-step-hours="-1" aria-label="Уменьшить на 1 час">−</button>
                    <strong>${state.search.hours} ч.</strong>
                    <button type="button" class="kr-round-btn" data-step-hours="1" aria-label="Увеличить на 1 час">+</button>
                </div>
            </div>
        </div>`;
    }
    if (activePopover === "status") {
        return `<div class="kr-popover" role="dialog" aria-label="Фильтр наличия" style="right:64px;left:auto;min-width:220px;--pop-origin:bottom right">
            <div class="kr-popover-list">
                <button type="button" class="kr-popover-opt ${!state.search.onlyAvail ? "is-selected" : ""}" data-pick-avail="0">Все позиции парка</button>
                <button type="button" class="kr-popover-opt ${state.search.onlyAvail ? "is-selected" : ""}" data-pick-avail="1">Только доступные сейчас</button>
            </div>
        </div>`;
    }
    return "";
}

function renderLanding(user) {
    const catName = state.search.categoryId
        ? (state.categories.find(c => String(c.id) === String(state.search.categoryId))?.name || "Выбрано")
        : (state.search.query || "Все направления");

    const filteredItems = state.items.filter(item =>
        (!state.search.categoryId || String(item.categoryId) === String(state.search.categoryId)) &&
        (!state.search.query || item.name.toLowerCase().includes(state.search.query.toLowerCase()) || item.inventoryNumber.toLowerCase().includes(state.search.query.toLowerCase())) &&
        (!state.search.onlyAvail || item.status === "AVAILABLE")
    );

    const catOf = id => state.categories.find(c => c.id === id)?.name || "";

    return `
    ${renderLandingNav(false, user)}
    <main id="main-content">
        <section class="kr-hero" id="kr-hero">
            <div class="kr-slides" id="kr-slides">
                ${HERO_SLIDES.map((s, idx) => `
                <div class="kr-slide ${idx === activeSlide ? "is-active" : ""}" data-slide="${idx}">
                    <div class="kr-slide-photo" style="background-image:url('${s.photo}');background-position:${s.pos}"></div>
                    <div class="kr-slide-tint"></div>
                    <h1 class="kr-hero-title">
                        ${s.lines.map(l => `<span class="kr-title-line"><span class="kr-title-word">${esc(l)}</span></span>`).join("")}
                    </h1>
                </div>`).join("")}
            </div>
            <div class="kr-mist-band" id="kr-mist-band"></div>
            <div class="kr-hero-bottom-fade"></div>

            <div class="kr-rail" id="kr-rail" aria-label="Слайдер направлений">
                <div class="kr-ring" id="kr-ring-in"></div>
                <div class="kr-ring" id="kr-ring-out"></div>
                <div class="kr-connector" id="kr-connector"></div>
                <div class="kr-caption" id="kr-caption">
                    <div class="kr-caption-copy">
                        <h2 id="kr-cap-title">${esc(HERO_SLIDES[activeSlide].title)}</h2>
                        <p id="kr-cap-desc">${esc(HERO_SLIDES[activeSlide].desc)}</p>
                    </div>
                    <div class="kr-caption-bar"></div>
                </div>
                ${HERO_SLIDES.map((s, idx) => `
                <button type="button" class="kr-thumb ${idx === activeSlide ? "is-active" : ""}" data-goto-slide="${idx}"
                        style="background-image:url('${s.thumb}')" aria-label="${esc(s.title)}"></button>`).join("")}
            </div>

            <div class="kr-search-wrap">
                <div class="kr-search-bar" id="kr-search-bar">
                    <button type="button" class="kr-field ${activePopover === "cat" ? "is-active" : ""}" data-popover="cat" aria-expanded="${activePopover === "cat"}">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/></svg>
                        <span><span class="kr-field-title">Снаряжение</span><span class="kr-field-sub">${esc(catName)}</span></span>
                    </button>
                    <button type="button" class="kr-field ${activePopover === "date" ? "is-active" : ""}" data-popover="date" aria-expanded="${activePopover === "date"}">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><rect x="3" y="4" width="18" height="17" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></svg>
                        <span><span class="kr-field-title">Дата старта</span><span class="kr-field-sub">${esc(fmtShortDate(state.search.startDate))}</span></span>
                    </button>
                    <button type="button" class="kr-field ${activePopover === "hours" ? "is-active" : ""}" data-popover="hours" aria-expanded="${activePopover === "hours"}">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>
                        <span><span class="kr-field-title">Период</span><span class="kr-field-sub">${state.search.hours} ч.</span></span>
                    </button>
                    <button type="button" class="kr-field ${activePopover === "status" ? "is-active" : ""}" data-popover="status" aria-expanded="${activePopover === "status"}">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M4 6h16M7 12h10M10 18h4"/></svg>
                        <span><span class="kr-field-title">Наличие</span><span class="kr-field-sub">${state.search.onlyAvail ? "Доступные" : "Весь парк"}</span></span>
                    </button>
                    <button type="button" class="kr-search-submit" id="kr-go-catalog" aria-label="Показать подходящее снаряжение">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true"><path d="M5 12h14M13 5l7 7-7 7"/></svg>
                    </button>
                    ${renderSearchPopover()}
                </div>
            </div>
        </section>

        <section class="kr-catalog-section" id="catalog-sec">
            ${showAlert()}
            <div class="kr-section-head">
                <h2>Подбор инвентаря для маршрута</h2>
                <div class="kr-tabs" role="tablist" aria-label="Категории снаряжения">
                    <button type="button" class="kr-tab ${state.search.categoryId === "" ? "is-active" : ""}" data-pick-cat="">Все (${state.items.length})</button>
                    ${state.categories.map(c => `<button type="button" class="kr-tab ${String(state.search.categoryId) === String(c.id) ? "is-active" : ""}" data-pick-cat="${c.id}">${esc(c.name)}</button>`).join("")}
                </div>
            </div>

            <div class="kr-cards-grid">
                ${filteredItems.map(item => {
                    const liked = state.favorites.includes(item.id);
                    const avail = item.status === "AVAILABLE";
                    return `
                    <article class="kr-card">
                        <img class="kr-card-photo" src="${esc(item.photo)}" alt="${esc(item.name)}" width="600" height="800" loading="lazy">
                        <div class="kr-card-scrim"></div>
                        <button type="button" class="kr-card-trigger" data-open-item="${item.id}" aria-label="Открыть ${esc(item.name)}"></button>
                        <div class="kr-price-pill" style="pointer-events:none">${fmtMoney(item.hourlyRate)} ₽<span> / час</span></div>
                        <button type="button" class="kr-heart-btn ${liked ? "is-liked" : ""}" data-like-item="${item.id}" aria-label="${liked ? "Убрать из избранного" : "Добавить в избранное"}" aria-pressed="${liked}">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="${liked ? "currentColor" : "none"}" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.6l-1-1a5.5 5.5 0 0 0-7.8 7.8l1 1L12 21l7.8-7.6 1-1a5.5 5.5 0 0 0 0-7.8Z"/></svg>
                        </button>
                        <div class="kr-card-foot" style="pointer-events:none">
                            <h3 class="kr-card-name">${esc(item.name)}</h3>
                            <div class="kr-card-meta">
                                <span>${esc(catOf(item.categoryId))} · ${esc(item.inventoryNumber)}</span>
                                <span class="kr-card-status ${avail ? "is-avail" : ""}">${esc((STATUS_META[item.status] || [item.status])[0])}</span>
                            </div>
                        </div>
                    </article>`;
                }).join("")}
            </div>
            ${filteredItems.length === 0 ? `<div class="alert alert-ok" style="margin-top:20px">По выбранному фильтру позиций не найдено. Сбросьте фильтр категории.</div>` : ""}
        </section>

        <section class="kr-conditions" id="conditions-sec">
            <div class="kr-conditions-box">
                <div>
                    <h2>Прозрачные условия аренды</h2>
                    <p style="color:var(--ink-muted);margin:0">Бронь фиксируется в системе сразу после оплаты, а почасовая ставка и размер залога записываются в карточку выдачи.</p>
                </div>
                <div class="kr-rules-grid">
                    <div class="kr-rule-item">
                        <h3>Оплата и резерв</h3>
                        <p>Успешный платёж переводит заявку в статус «Оплачена» и закрепляет инвентарь на выбранное время.</p>
                    </div>
                    <div class="kr-rule-item">
                        <h3>Точный расчёт</h3>
                        <p>Начатый час округляется вверх. При задержке возврата пеня составляет 50% часовой ставки за каждый час.</p>
                    </div>
                    <div class="kr-rule-item">
                        <h3>Возврат без потерь</h3>
                        <p>Отмена оплаченной брони до момента выдачи возвращает 100% суммы через платёжный шлюз.</p>
                    </div>
                </div>
            </div>
        </section>
    </main>
    ${renderFooter(user)}`;
}

/* =========================================================
   DETAIL PAGE (Shared-Element Flight Target — реф1 Section 7)
   ========================================================= */
function renderItemDetail(params, user) {
    const id = Number(params.get("id"));
    const item = state.items.find(i => i.id === id) || state.items[0];
    const cat = state.categories.find(c => c.id === item.categoryId)?.name || "";
    const related = state.items.filter(i => i.id !== item.id).slice(0, 4);
    const total = item.hourlyRate * state.search.hours;

    return `
    ${renderLandingNav(true, user)}
    <main class="kr-detail-page" id="main-content">
        <nav class="kr-breadcrumb" aria-label="Хлебные крошки">
            <a href="#/">Главная</a>
            <span aria-hidden="true">›</span>
            <a href="#/">Каталог</a>
            <span aria-hidden="true">›</span>
            <span>${esc(cat)}</span>
            <span aria-hidden="true">›</span>
            <span aria-current="page">${esc(item.name)}</span>
        </nav>

        <div class="kr-detail-grid">
            <div>
                <img class="kr-detail-photo" id="kr-detail-hero-img" src="${esc(item.photo)}" alt="${esc(item.name)}">
                <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:14px;margin-top:16px">
                    <div class="ws-panel" style="padding:12px">
                        <div style="font-size:12px;color:var(--ink-muted)">Инвентарный №</div>
                        <strong style="font-size:15px">${esc(item.inventoryNumber)}</strong>
                    </div>
                    <div class="ws-panel" style="padding:12px">
                        <div style="font-size:12px;color:var(--ink-muted)">Залог при выдаче</div>
                        <strong style="font-size:15px">${fmtMoney(item.deposit)} ₽</strong>
                    </div>
                    <div class="ws-panel" style="padding:12px">
                        <div style="font-size:12px;color:var(--ink-muted)">Статус</div>
                        <div style="margin-top:3px">${badge(item.status)}</div>
                    </div>
                </div>
            </div>

            <div>
                <h1 class="kr-detail-title">${esc(item.name)}</h1>
                <p style="color:var(--ink-muted);margin:0 0 14px">${esc(cat)} · ${esc(item.conditionNote)}</p>

                <div class="kr-book-box">
                    <div class="kr-book-price">${fmtMoney(item.hourlyRate)} ₽ <span>/ час проката</span></div>
                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:14px">
                        <div>
                            <label class="form-label" for="det-date">Дата и время старта</label>
                            <input class="form-control" id="det-date" type="datetime-local" value="${esc(state.search.startDate)}T11:00">
                        </div>
                        <div>
                            <label class="form-label" for="det-hours">Длительность, ч.</label>
                            <input class="form-control" id="det-hours" type="number" min="1" max="720" value="${state.search.hours}">
                        </div>
                    </div>
                    <div style="display:flex;justify-content:space-between;align-items:center;padding:12px 0;border-top:1px solid var(--surface-border);border-bottom:1px solid var(--surface-border);margin-bottom:14px">
                        <span style="color:var(--ink-muted)">Итого к оплате</span>
                        <strong id="det-total" style="font-size:20px;color:var(--accent-deep)">${fmtMoney(total)} ₽</strong>
                    </div>
                    ${item.status === "AVAILABLE" || item.status === "RENTED"
                        ? `<button type="button" class="btn btn-accent w-100" id="det-book-btn" data-book-item="${item.id}">${user ? "Оформить и перейти к оплате" : "Войти и забронировать"}</button>`
                        : `<button type="button" class="btn btn-outline w-100" disabled>Временно на обслуживании</button>`}
                </div>
            </div>
        </div>

        <div style="margin-top:56px">
            <h2 style="font-family:'Tenor Sans',sans-serif;font-weight:400;margin:0 0 20px">Похожее снаряжение</h2>
            <div class="kr-cards-grid">
                ${related.map(r => `
                <article class="kr-card">
                    <img class="kr-card-photo" src="${esc(r.photo)}" alt="${esc(r.name)}" width="600" height="800" loading="lazy">
                    <div class="kr-card-scrim"></div>
                    <button type="button" class="kr-card-trigger" data-open-item="${r.id}" aria-label="Открыть ${esc(r.name)}"></button>
                    <div class="kr-price-pill" style="pointer-events:none">${fmtMoney(r.hourlyRate)} ₽<span> / час</span></div>
                    <div class="kr-card-foot" style="pointer-events:none">
                        <h3 class="kr-card-name">${esc(r.name)}</h3>
                        <div class="kr-card-meta"><span>${esc(r.inventoryNumber)}</span><span class="kr-card-status ${r.status === "AVAILABLE" ? "is-avail" : ""}">${esc((STATUS_META[r.status] || [r.status])[0])}</span></div>
                    </div>
                </article>`).join("")}
            </div>
        </div>
    </main>
    ${renderFooter(user)}`;
}

/* =========================================================
   AUTH & ABOUT
   ========================================================= */
function renderAuth(mode, user) {
    const isReg = mode === "register";
    return `
    ${renderLandingNav(true, user)}
    <main class="auth-shell" id="main-content">
        <div class="auth-card">
            <div class="auth-pane">
                ${showAlert()}
                <h1 style="margin:0 0 6px;font-family:'Tenor Sans',sans-serif;font-weight:400;font-size:32px">${isReg ? "Создать аккаунт" : "Вход в YouRent"}</h1>
                <p style="margin:0 0 22px;color:var(--ink-muted);font-size:14px">${isReg ? "Оформляйте заявки и оплачивайте прокат онлайн." : "Управляйте бронями, выдачами и статистикой пункта проката."}</p>
                ${isReg ? `
                <form id="reg-form">
                    <div style="margin-bottom:12px"><label class="form-label" for="rf-fn">ФИО</label><input class="form-control" id="rf-fn" name="fullName" autocomplete="name" placeholder="Иванов Иван Иванович…" required></div>
                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px">
                        <div><label class="form-label" for="rf-u">Логин</label><input class="form-control" id="rf-u" name="username" autocomplete="username" spellcheck="false" placeholder="ivanov…" required></div>
                        <div><label class="form-label" for="rf-p">Телефон</label><input class="form-control" id="rf-p" name="phone" type="tel" autocomplete="tel" placeholder="+7 (916) 555-01-20…" required></div>
                    </div>
                    <div style="margin-bottom:12px"><label class="form-label" for="rf-e">Email</label><input class="form-control" id="rf-e" name="email" type="email" autocomplete="email" spellcheck="false" placeholder="name@example.ru…" required></div>
                    <div style="margin-bottom:16px"><label class="form-label" for="rf-pw">Пароль (от 10 симв.)</label><input class="form-control" id="rf-pw" name="password" type="password" autocomplete="new-password" minlength="10" required></div>
                    <button class="btn btn-accent w-100" type="submit">Зарегистрироваться</button>
                </form>
                <p style="margin:16px 0 0;font-size:13.5px;color:var(--ink-muted)">Уже есть аккаунт? <a href="#/login" style="font-weight:600">Войти</a></p>`
                : `
                <form id="login-form">
                    <div style="margin-bottom:12px"><label class="form-label" for="lf-u">Логин</label><input class="form-control" id="lf-u" name="username" autocomplete="username" spellcheck="false" placeholder="client…" required></div>
                    <div style="margin-bottom:16px"><label class="form-label" for="lf-p">Пароль</label><input class="form-control" id="lf-p" name="password" type="password" autocomplete="current-password" required></div>
                    <button class="btn btn-primary w-100" type="submit">Войти в кабинет</button>
                </form>
                <div style="margin-top:18px;padding-top:16px;border-top:1px solid var(--surface-border)">
                    <div style="font-size:12.5px;color:var(--ink-muted);margin-bottom:8px">Быстрый вход для проверки ролей:</div>
                    <div style="display:flex;gap:8px;flex-wrap:wrap">
                        <button type="button" class="btn btn-outline btn-sm" data-demo-login="client">Клиент</button>
                        <button type="button" class="btn btn-outline btn-sm" data-demo-login="employee">Сотрудник</button>
                        <button type="button" class="btn btn-outline btn-sm" data-demo-login="admin">Администратор</button>
                    </div>
                </div>
                <p style="margin:16px 0 0;font-size:13.5px;color:var(--ink-muted)">Нет аккаунта? <a href="#/register" style="font-weight:600">Регистрация клиента</a></p>`}
            </div>
            <div class="auth-media">
                <img src="assets/images/auth-hub.jpg" alt="Современный пункт проката YouRent">
                <div class="auth-caption">
                    <strong>Пункт проката YouRent</strong>
                    <p>Светлый зал выдачи без очередей, проверенный инвентарь и прозрачный почасовой тариф.</p>
                </div>
            </div>
        </div>
    </main>
    ${renderFooter(user)}`;
}

function renderAbout(user) {
    return `
    ${renderLandingNav(true, user)}
    <main id="main-content" style="padding:110px clamp(20px,7.5vw,130px) 72px">
        <div class="ws-panel" style="max-width:780px;margin:0 auto;padding:32px">
            <h1 style="margin:0 0 8px;font-family:'Tenor Sans',sans-serif;font-weight:400">О проекте YouRent</h1>
            <p style="color:var(--ink-muted);margin:0 0 20px">Информационно-справочная система пункта проката спортивного инвентаря.</p>
            <p><strong>Автор:</strong> Николаев Тимофей Сергеевич, группа ТРПО24-2, Факультет ИТиАБД, Финансовый университет при Правительстве РФ.</p>
            <p><strong>Серверный стек (папка program/):</strong> Java 21, Spring Boot 4.1, Spring Data JPA, Spring Security, Flyway, PostgreSQL 18, H2, JUnit 5 (23 интеграционных и модульных теста).</p>
            <p style="margin-bottom:0"><strong>Контакт:</strong> <a href="mailto:timonniko@yandex.ru">timonniko@yandex.ru</a> · <a href="https://github.com/one4kaya/sport-rental-system" target="_blank" rel="noopener noreferrer">GitHub</a></p>
        </div>
    </main>
    ${renderFooter(user)}`;
}

function renderAuthor(user) {
    return `
    ${renderLandingNav(true, user)}
    <main id="main-content" style="padding:110px clamp(20px,7.5vw,130px) 72px">
        <div class="ws-panel" style="max-width:780px;margin:0 auto;padding:32px">
            <h1 style="margin:0 0 8px;font-family:'Tenor Sans',sans-serif;font-weight:400">Об авторе</h1>
            <p style="color:var(--ink-muted);margin:0 0 20px">Сведения о разработчике системы YouRent.</p>
            <p><strong>ФИО:</strong> Николаев Тимофей Сергеевич.</p>
            <p><strong>Учебное заведение:</strong> ФГОБУ ВО «Финансовый университет при Правительстве Российской Федерации», Факультет информационных технологий и анализа больших данных, направленность (профиль) «Технологии разработки программного обеспечения», группа ТРПО24-2, 3 курс.</p>
            <p><strong>Контактные данные:</strong> <a href="mailto:timonniko@yandex.ru">timonniko@yandex.ru</a> · <a href="https://github.com/one4kaya/sport-rental-system" target="_blank" rel="noopener noreferrer">github.com/one4kaya</a></p>
            <p><strong>Опыт работы с технологиями проекта:</strong> Java и экосистема Spring (Spring Boot, Spring MVC, Spring Data JPA, Spring Security) применялись в учебных проектах по программной инженерии; SQL и PostgreSQL использовались в лабораторных работах по базам данных; HTML, CSS и JavaScript осваивались в рамках дисциплины по веб-технологиям. Навыки сборки Maven и модульного тестирования JUnit получены в процессе выполнения курсовых работ.</p>
            <p style="margin-bottom:0"><strong>Сроки работы над проектом:</strong> начало — 26.10.2026, завершение — 30.11.2026.</p>
        </div>
    </main>
    ${renderFooter(user)}`;
}

/* =========================================================
   WORKSPACE: SIDEBAR (реф3) + ANALYTICS & CRUD (реф2)
   ========================================================= */
function renderWorkspace(activeTab, user, innerHtml) {
    const staff = isStaff(user);
    const admin = isAdmin(user);
    const navItems = staff ? [
        { id: "dashboard", label: "Обзор и графики", icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></svg>` },
        { id: "rentals", label: "Выдача и возврат", icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M7 17L17 7M17 7H8M17 7v9"/></svg>` },
        { id: "bookings", label: "Заявки клиентов", icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="17" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/></svg>` },
        { id: "equipment", label: "Инвентарь", icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 6h16M4 12h16M4 18h10"/></svg>` },
        { id: "clients", label: "Клиенты", icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="9" cy="7" r="4"/><path d="M3 21v-2a4 4 0 0 1 4-4h4a4 4 0 0 1 4 4v2"/></svg>` },
        ...(admin ? [{ id: "users", label: "Пользователи", icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2l7 4v6c0 5-3.5 9-7 10-3.5-1-7-5-7-10V6l7-4z"/></svg>` }] : [])
    ] : [
        { id: "dashboard", label: "Мои аренды", icon: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="9" rx="1.5"/><rect x="14" y="3" width="7" height="5" rx="1.5"/><rect x="14" y="12" width="7" height="9" rx="1.5"/><rect x="3" y="16" width="7" height="5" rx="1.5"/></svg>` }
    ];

    return `
    <a class="skip-link" href="#main-content">Перейти к содержимому</a>
    <div class="ws-layout">
        <div class="ws-backdrop" id="ws-backdrop" aria-hidden="true"></div>
        <aside class="ws-sidebar ${state.sidebarCollapsed ? "is-collapsed" : ""}" id="ws-sidebar" aria-label="Боковая панель кабинета">
            <div class="ws-sb-head">
                <a class="ws-sb-brand" href="#/" translate="no">
                    <span class="ws-sb-logo">${LOGO_SVG}</span>
                    <span class="ws-sb-text">YouRent</span>
                </a>
                <button type="button" class="ws-collapse-btn" id="ws-collapse-btn" aria-label="Свернуть боковую панель" aria-expanded="${!state.sidebarCollapsed}">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="m15 18-6-6 6-6"/></svg>
                </button>
            </div>
            <nav class="ws-sb-nav" aria-label="Разделы кабинета">
                ${navItems.map(n => `
                <a class="ws-sb-item ${activeTab === n.id ? "is-active" : ""}" href="#/${n.id}" ${activeTab === n.id ? `aria-current="page"` : ""}>
                    ${n.icon}
                    <span class="ws-sb-text">${esc(n.label)}</span>
                    ${activeTab === n.id ? `<span class="ws-sb-dot ws-sb-text" aria-hidden="true"></span>` : ""}
                </a>`).join("")}
                <a class="ws-sb-item" href="#/">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M3 12l9-9 9 9"/><path d="M9 21V9h6v12"/></svg>
                    <span class="ws-sb-text">На витрину</span>
                </a>
            </nav>
            <div class="ws-sb-foot">
                <div class="ws-sb-profile">
                    <div class="ws-sb-avatar" aria-hidden="true">${esc(user.username[0].toUpperCase())}</div>
                    <div class="ws-sb-text" style="min-width:0">
                        <div style="font-size:13.5px;font-weight:700;color:#fff;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(user.fullName)}</div>
                        <div style="font-size:12px;color:rgba(244,239,234,.72)">${admin ? "Администратор" : staff ? "Сотрудник" : "Клиент"}</div>
                    </div>
                </div>
                <button type="button" class="ws-sb-item" data-action="logout" style="color:#FCA5A5">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/></svg>
                    <span class="ws-sb-text">Выйти</span>
                </button>
            </div>
        </aside>

        <main class="ws-main" id="main-content">
            <div class="ws-mobile-bar">
                <button type="button" class="btn btn-primary btn-sm" id="ws-mobile-open">Меню кабинета</button>
                <button type="button" class="btn btn-outline btn-sm" data-action="logout">Выйти</button>
            </div>
            ${showAlert()}
            ${innerHtml}
        </main>
    </div>`;
}

function renderStaffDashboard(user) {
    const avail = state.items.filter(i => i.status === "AVAILABLE").length;
    const rented = state.items.filter(i => i.status === "RENTED").length;
    const maint = state.items.filter(i => i.status === "MAINTENANCE").length;
    const totalItems = state.items.length || 1;
    const activeRentals = state.rentals.filter(r => r.status === "OPEN").length;
    const returned = state.rentals.filter(r => r.status === "RETURNED");
    const rentSum = returned.reduce((s, r) => s + r.rentalAmount, 0);
    const penSum = returned.reduce((s, r) => s + r.penaltyAmount, 0);
    const prepaySum = state.payments.filter(p => p.status === "SUCCEEDED").reduce((s, p) => s + p.amount, 0);
    const totalRev = rentSum + penSum;

    const days = ["Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс"];
    const baseMult = state.period === "7" ? 1 : state.period === "30" ? 2.4 : 4.2;
    const barSeries = days.map((d, idx) => ({
        label: d,
        lower: Math.round((4 + idx * 1.4) * baseMult),
        upper: Math.round((1 + (idx % 3)) * baseMult)
    }));
    const maxStack = Math.max(...barSeries.map(b => b.lower + b.upper), 1);

    const lineValues = [1.8, 2.4, 2.1, 3.1, 2.8, 3.6, 4.2].map(v => Math.round(v * baseMult * 1000));
    const maxLine = Math.max(...lineValues, 1) * 1.1;
    const pts = lineValues.map((v, i) => [i * (600 / 6), 170 - (v / maxLine) * 150]);
    const pathD = pts.reduce((acc, [x, y], i) => {
        if (i === 0) return `M ${x} ${y}`;
        const [px, py] = pts[i - 1];
        const mx = (x + px) / 2;
        return `${acc} C ${mx} ${py}, ${mx} ${y}, ${x} ${y}`;
    }, "");

    const mix = [
        { label: "Доступно", count: avail, pct: Math.round((avail / totalItems) * 100), color: "#1D1A1C" },
        { label: "Выдано", count: rented, pct: Math.round((rented / totalItems) * 100), color: "#E0651F" },
        { label: "Сервис", count: maint, pct: Math.round((maint / totalItems) * 100), color: "#64748B" }
    ];

    const lanes = [
        { title: "Ожидают оплаты", items: state.bookings.filter(b => b.status === "PENDING").map(b => ({ id: "B-" + b.id, title: state.items.find(i => i.id === b.itemId)?.name || "", sub: state.clients.find(c => c.id === b.clientId)?.fullName || "", meta: `${b.durationHours} ч.`, type: "booking", refId: b.id })) },
        { title: "Готовы к выдаче", items: state.bookings.filter(b => b.status === "APPROVED" && !b.issuedAt).map(b => ({ id: "B-" + b.id, title: state.items.find(i => i.id === b.itemId)?.name || "", sub: state.clients.find(c => c.id === b.clientId)?.fullName || "", meta: fmtDate(b.desiredStartAt), type: "booking", refId: b.id })) },
        { title: "В прокате сейчас", items: state.rentals.filter(r => r.status === "OPEN").map(r => ({ id: "R-" + r.id, title: state.items.find(i => i.id === r.itemId)?.name || "", sub: state.clients.find(c => c.id === r.clientId)?.fullName || "", meta: "до " + fmtDate(r.dueAt), type: "rental", refId: r.id })) },
        { title: "Завершено", items: state.rentals.filter(r => r.status === "RETURNED").slice(-3).map(r => ({ id: "R-" + r.id, title: state.items.find(i => i.id === r.itemId)?.name || "", sub: fmtMoney(r.rentalAmount + r.penaltyAmount) + " ₽", meta: "Возврат", type: "rental", refId: r.id })) }
    ];

    return renderWorkspace("dashboard", user, `
        <div class="ws-head">
            <div>
                <h1>Центр управления прокатом</h1>
                <p>Выручка, загрузка инвентаря и текущие операции смены</p>
            </div>
            <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap">
                <div class="ws-period" role="group" aria-label="Период статистики">
                    ${["7", "30", "90"].map(p => `<button type="button" aria-pressed="${state.period === p}" data-set-period="${p}">${p} дней</button>`).join("")}
                </div>
                <button type="button" class="btn btn-primary btn-sm" id="ws-export-csv">Экспорт CSV</button>
            </div>
        </div>

        <div class="ws-cmd-grid">
            <section class="ws-panel">
                <div class="ws-panel-head">
                    <div><h2>Выручка за операции</h2><p>Завершённые аренды и предоплаты</p></div>
                    <span class="badge st-slate">RUB</span>
                </div>
                <div class="ws-big-num">${fmtMoney(totalRev)} ₽</div>
                <div class="ws-streams">
                    <div><span>Аренда</span><strong>${fmtMoney(rentSum)} ₽</strong></div>
                    <div><span>Пени</span><strong>${fmtMoney(penSum)} ₽</strong></div>
                    <div><span>Предоплата</span><strong>${fmtMoney(prepaySum)} ₽</strong></div>
                </div>
                <div style="display:flex;gap:8px;margin-top:14px">
                    <a class="btn btn-accent btn-sm" href="#/rentals" style="flex:1">Выдать инвентарь</a>
                    <a class="btn btn-outline btn-sm" href="#/bookings" style="flex:1">Все заявки</a>
                </div>
            </section>

            <div class="ws-summary-grid">
                <article class="ws-metric is-accent">
                    <div style="font-size:12.5px;font-weight:700">Активные аренды</div>
                    <div class="ws-metric-val">${activeRentals}</div>
                    <div class="ws-metric-sub">Сейчас у клиентов</div>
                </article>
                <article class="ws-metric">
                    <div style="font-size:12.5px;font-weight:700">Доступно к выдаче</div>
                    <div class="ws-metric-val">${avail}</div>
                    <div class="ws-metric-sub">из ${state.items.length} единиц фонда</div>
                </article>
                <article class="ws-metric">
                    <div style="font-size:12.5px;font-weight:700">Брони к выдаче</div>
                    <div class="ws-metric-val">${state.bookings.filter(b => b.status === "APPROVED" && !b.issuedAt).length}</div>
                    <div class="ws-metric-sub">Оплачены онлайн</div>
                </article>
                <article class="ws-metric">
                    <div style="font-size:12.5px;font-weight:700">Клиентов в базе</div>
                    <div class="ws-metric-val">${state.clients.length}</div>
                    <div class="ws-metric-sub">Активные профили</div>
                </article>
            </div>

            <section class="ws-panel">
                <div class="ws-panel-head">
                    <div><h2>Активность выдач</h2><p>Выдачи и возвраты по дням</p></div>
                    <span class="badge st-warn">Динамика</span>
                </div>
                <div class="ws-stack-plot">
                    ${barSeries.map(b => `
                    <div class="ws-stack-col">
                        <div class="ws-stack-bar" style="height:${Math.round(((b.lower + b.upper) / maxStack) * 140)}px">
                            <div class="ws-stack-upper" style="flex:${b.upper}"></div>
                            <div class="ws-stack-lower" style="flex:${b.lower}"></div>
                        </div>
                        <span class="ws-stack-lbl">${b.label}</span>
                    </div>`).join("")}
                </div>
            </section>
        </div>

        <div style="display:grid;grid-template-columns:1.7fr 1fr;gap:16px;margin-bottom:18px" class="ws-analytics-row">
            <section class="ws-panel">
                <div class="ws-panel-head">
                    <div><h2>Тренд выручки за ${state.period} дней</h2><p>Наведите на точку для просмотра показателя дня</p></div>
                </div>
                <div class="ws-line-wrap" id="ws-line-wrap">
                    <div class="ws-line-tooltip" id="ws-line-tip" aria-live="polite"></div>
                    <svg viewBox="0 0 600 180" preserveAspectRatio="none" aria-label="График выручки за ${state.period} дней">
                        <defs>
                            <linearGradient id="yr-line-fill" x1="0" y1="0" x2="0" y2="1">
                                <stop offset="0%" stop-color="#E0651F" stop-opacity="0.24"/>
                                <stop offset="100%" stop-color="#E0651F" stop-opacity="0"/>
                            </linearGradient>
                        </defs>
                        <line x1="0" y1="40" x2="600" y2="40" stroke="rgba(29,26,28,.08)" stroke-dasharray="4 4"/>
                        <line x1="0" y1="100" x2="600" y2="100" stroke="rgba(29,26,28,.08)" stroke-dasharray="4 4"/>
                        <line x1="0" y1="160" x2="600" y2="160" stroke="rgba(29,26,28,.12)"/>
                        <line id="ws-line-cursor" x1="-20" y1="12" x2="-20" y2="170" stroke="rgba(224,101,31,.45)" stroke-width="1.5" stroke-dasharray="3 3" style="opacity:0"/>
                        <path d="${pathD} L 600 170 L 0 170 Z" fill="url(#yr-line-fill)"/>
                        <path d="${pathD}" fill="none" stroke="#E0651F" stroke-width="3" stroke-linecap="round"/>
                        ${pts.map(([x, y], idx) => `
                        <circle cx="${x}" cy="${y}" r="4.5" fill="#1D1A1C" stroke="#fff" stroke-width="2"/>
                        <circle class="ws-line-pt" cx="${x}" cy="${y}" r="18" fill="transparent" tabindex="0" role="img"
                                aria-label="${esc(days[idx])}: ${fmtMoney(lineValues[idx])} ₽"
                                data-pt-x="${x}" data-pt-day="${esc(days[idx])}" data-pt-val="${fmtMoney(lineValues[idx])}"></circle>`).join("")}
                    </svg>
                </div>
                <div class="ws-axis-x">${days.map(d => `<span>${d}</span>`).join("")}</div>
            </section>

            <section class="ws-panel">
                <div class="ws-panel-head"><div><h2>Состояние фонда</h2><p>Доли по текущим статусам</p></div></div>
                <div class="ws-donut-wrap">
                    <div class="ws-donut-ring">
                        <svg viewBox="0 0 124 124" aria-hidden="true" style="width:100%;height:100%">
                            <circle cx="62" cy="62" r="46" fill="none" stroke="rgba(29,26,28,.08)" stroke-width="15"/>
                            <g transform="rotate(-90 62 62)">
                                ${mix.map((m, idx) => {
                                    const offset = -mix.slice(0, idx).reduce((s, x) => s + x.pct, 0);
                                    return `<circle cx="62" cy="62" r="46" fill="none" stroke="${m.color}" stroke-width="15" pathLength="100" stroke-dasharray="${Math.max(0, m.pct - 1.5)} 100" stroke-dashoffset="${offset}"/>`;
                                }).join("")}
                            </g>
                        </svg>
                        <div class="ws-donut-center"><strong>${state.items.length}</strong><span>единиц</span></div>
                    </div>
                    <div class="ws-donut-list">
                        ${mix.map(m => `
                        <div class="ws-donut-row">
                            <span>${esc(m.label)}</span>
                            <span class="ws-track"><span class="ws-fill" style="width:${m.pct}%;background:${m.color}"></span></span>
                            <strong style="text-align:right">${m.pct}%</strong>
                        </div>`).join("")}
                    </div>
                </div>
            </section>
        </div>

        <section class="ws-panel">
            <div class="ws-panel-head">
                <div><h2>Операционная лента смены</h2><p>Нажмите на карточку, чтобы перейти к оформлению</p></div>
            </div>
            <div class="ws-lanes">
                ${lanes.map(l => `
                <div class="ws-lane">
                    <div class="ws-lane-head"><span>${esc(l.title)}</span><span>${l.items.length}</span></div>
                    ${l.items.map(card => `
                    <button type="button" class="ws-work-card" data-inspect-type="${card.type}" data-inspect-id="${card.refId}">
                        <strong>${esc(card.title)}</strong>
                        <span>${esc(card.sub)}</span>
                        <span style="color:var(--accent-deep);font-weight:600">${esc(card.meta)}</span>
                    </button>`).join("")}
                    ${l.items.length === 0 ? `<div style="font-size:12.5px;color:var(--ink-muted);padding:6px">Очередь пуста</div>` : ""}
                </div>`).join("")}
            </div>
        </section>
    `);
}

function renderClientDashboard(user) {
    const cl = state.clients.find(c => c.userId === user.id);
    const myRentals = cl ? state.rentals.filter(r => r.clientId === cl.id) : [];
    const myBookings = cl ? state.bookings.filter(b => b.clientId === cl.id) : [];
    const itemOf = id => state.items.find(i => i.id === id) || { name: "", inventoryNumber: "" };

    return renderWorkspace("dashboard", user, `
        <div class="ws-head">
            <div><h1>Личный кабинет</h1><p>История аренд и активные бронирования</p></div>
            <a class="btn btn-accent" href="#/">Подобрать снаряжение</a>
        </div>
        <div class="ws-panel" style="margin-bottom:18px">
            <div class="ws-panel-head"><div><h2>Мои аренды</h2></div></div>
            <div class="table-scroll"><table class="ws-table">
                <thead><tr><th>Инвентарь</th><th>Начало</th><th>Вернуть до</th><th>Статус</th><th>Сумма, ₽</th></tr></thead>
                <tbody>
                    ${myRentals.map(r => { const it = itemOf(r.itemId); return `<tr><td><strong>${esc(it.name)}</strong><div style="font-size:12px;color:var(--ink-muted)">${esc(it.inventoryNumber)}</div></td><td>${fmtDate(r.startAt)}</td><td>${fmtDate(r.dueAt)}</td><td>${badge(r.status)}</td><td>${r.status === "RETURNED" ? fmtMoney(r.rentalAmount + r.penaltyAmount) + " ₽" : "В процессе"}</td></tr>`; }).join("")}
                </tbody>
            </table></div>
            ${myRentals.length === 0 ? `<p style="color:var(--ink-muted)">У вас пока нет аренд.</p>` : ""}
        </div>
        <div class="ws-panel">
            <div class="ws-panel-head"><div><h2>Мои заявки</h2><p>После оплаты через ЮKassa бронь переходит в статус «Оплачена · ждёт выдачи», а после выдачи сотрудником на стойке попадает в таблицу аренд.</p></div></div>
            <div class="table-scroll"><table class="ws-table">
                <thead><tr><th>№</th><th>Инвентарь</th><th>Начало</th><th>Окончание</th><th>Часов</th><th>Статус</th><th>Действия</th></tr></thead>
                <tbody>
                    ${myBookings.map(b => {
                        const it = itemOf(b.itemId);
                        const endIso = calcBookingEnd(b.desiredStartAt, b.durationHours);
                        return `<tr><td>${b.id}</td><td>${esc(it.name)}</td><td>${fmtDate(b.desiredStartAt)}</td><td>${fmtDate(endIso)}</td><td>${b.durationHours}</td><td>${badge(b.status)}</td><td style="display:flex;gap:6px;flex-wrap:wrap">
                            ${b.status === "PENDING" ? `<button type="button" class="btn btn-accent btn-sm" data-pay-booking="${b.id}">Оплатить</button>` : ""}
                            ${(b.status === "PENDING" || b.status === "APPROVED") && !b.issuedAt ? `<button type="button" class="btn btn-danger-outline btn-sm" data-cancel-booking="${b.id}">Отменить</button>` : ""}
                        </td></tr>`;
                    }).join("")}
                </tbody>
            </table></div>
            ${myBookings.length === 0 ? `<p style="color:var(--ink-muted)">Заявок пока нет.</p>` : ""}
        </div>`);
}

function renderRentalsTab(user) {
    const itemOf = id => state.items.find(i => i.id === id) || { name: "", inventoryNumber: "" };
    const clientName = id => state.clients.find(c => c.id === id)?.fullName || "";
    const avail = state.items.filter(i => i.status === "AVAILABLE");
    const approved = state.bookings.filter(b => b.status === "APPROVED" && !b.issuedAt);
    const nowIso = new Date().toISOString().slice(0, 16);
    const dueIso = new Date(Date.now() + 3 * 3600000).toISOString().slice(0, 16);

    return renderWorkspace("rentals", user, `
        <div class="ws-head">
            <div><h1>Выдача и возврат</h1><p>Регистрация выдачи со снимком тарифа и расчёт пени при возврате</p></div>
        </div>
        <div style="display:grid;grid-template-columns:1fr 1.6fr;gap:16px" class="ws-analytics-row">
            <section class="ws-panel">
                <div class="ws-panel-head"><div><h2>Оформить выдачу</h2><p>По брони или на стойке</p></div></div>
                <form id="ws-issue-form">
                    <div style="margin-bottom:10px"><label class="form-label" for="is-bk">Оплаченная бронь</label><select class="form-select" id="is-bk" name="bookingId"><option value="">Без брони</option>${approved.map(b => `<option value="${b.id}">Бронь №${b.id}</option>`).join("")}</select></div>
                    <div style="margin-bottom:10px"><label class="form-label" for="is-cl">Клиент</label><select class="form-select" id="is-cl" name="clientId" required>${state.clients.map(c => `<option value="${c.id}">${esc(c.fullName)}</option>`).join("")}</select></div>
                    <div style="margin-bottom:10px"><label class="form-label" for="is-it">Доступный инвентарь</label><select class="form-select" id="is-it" name="itemId" required>${avail.map(i => `<option value="${i.id}">${esc(i.inventoryNumber)} · ${esc(i.name)} (${fmtMoney(i.hourlyRate)} ₽/ч)</option>`).join("")}</select></div>
                    <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:14px">
                        <div><label class="form-label" for="is-st">Начало</label><input class="form-control" id="is-st" name="startAt" type="datetime-local" value="${nowIso}" required></div>
                        <div><label class="form-label" for="is-du">Срок</label><input class="form-control" id="is-du" name="dueAt" type="datetime-local" value="${dueIso}" required></div>
                    </div>
                    <button class="btn btn-accent w-100" type="submit">Зарегистрировать выдачу</button>
                </form>
            </section>
            <section class="ws-panel">
                <div class="ws-panel-head"><div><h2>Журнал аренд</h2></div></div>
                <div class="table-scroll"><table class="ws-table">
                    <thead><tr><th>№</th><th>Клиент</th><th>Инвентарь</th><th>Срок</th><th>Статус</th><th>Итог, ₽</th><th>Действие</th></tr></thead>
                    <tbody>
                        ${[...state.rentals].reverse().map(r => { const it = itemOf(r.itemId); return `<tr><td>${r.id}</td><td>${esc(clientName(r.clientId))}</td><td><strong>${esc(it.name)}</strong><div style="font-size:12px;color:var(--ink-muted)">${esc(it.inventoryNumber)}</div></td><td>${fmtDate(r.dueAt)}</td><td>${badge(r.status)}</td><td>${fmtMoney(r.rentalAmount + r.penaltyAmount)}</td><td>${r.status === "OPEN" ? `<button type="button" class="btn btn-primary btn-sm" data-open-return="${r.id}">Принять возврат</button>` : `<span style="color:var(--ink-muted)">Завершено</span>`}</td></tr>`; }).join("")}
                    </tbody>
                </table></div>
            </section>
        </div>`);
}

function renderBookingsTab(user) {
    if (isClient(user)) return renderClientDashboard(user);
    const itemOf = id => state.items.find(i => i.id === id) || { name: "", inventoryNumber: "" };
    const clientName = id => state.clients.find(c => c.id === id)?.fullName || "";
    const payOf = bid => state.payments.find(p => p.bookingId === bid);

    return renderWorkspace("bookings", user, `
        <div class="ws-head"><div><h1>Заявки клиентов</h1><p>Контроль оплат и отметка неявок</p></div></div>
        <div class="ws-panel"><div class="table-scroll"><table class="table ws-table">
            <thead><tr><th>№</th><th>Клиент</th><th>Инвентарь</th><th>Начало</th><th>Окончание</th><th>Часов</th><th>Оплата</th><th>Статус</th><th>Действия</th></tr></thead>
            <tbody>
                ${state.bookings.map(b => {
                    const p = payOf(b.id);
                    const it = itemOf(b.itemId);
                    const endIso = calcBookingEnd(b.desiredStartAt, b.durationHours);
                    return `<tr><td>${b.id}</td><td>${esc(clientName(b.clientId))}</td><td><strong>${esc(it.name)}</strong><div style="font-size:12px;color:var(--ink-muted)">${esc(it.inventoryNumber)}</div></td><td>${fmtDate(b.desiredStartAt)}</td><td>${fmtDate(endIso)}</td><td>${b.durationHours}</td><td>${p ? badge(p.status) : `<span style="color:var(--ink-muted)">Нет</span>`}</td><td>${badge(b.status)}</td><td>${b.status === "APPROVED" && !b.issuedAt ? `<button type="button" class="btn btn-outline btn-sm" data-noshow-booking="${b.id}">Неявка</button>` : ""}</td></tr>`;
                }).join("")}
            </tbody>
        </table></div></div>`);
}

function renderEquipmentTab(user) {
    const catName = id => state.categories.find(c => c.id === id)?.name || "";
    return renderWorkspace("equipment", user, `
        <div class="ws-head"><div><h1>Справочник инвентаря</h1><p>Управление парком, тарифами и техническим состоянием</p></div>${isAdmin(user) ? `<button type="button" class="btn btn-accent" id="ws-add-eq-btn">Добавить единицу</button>` : ""}</div>
        <div class="ws-panel"><div class="table-scroll"><table class="ws-table">
            <thead><tr><th>Номер</th><th>Наименование</th><th>Категория</th><th>Тариф</th><th>Залог</th><th>Статус</th>${isAdmin(user) ? "<th>Действия</th>" : ""}</tr></thead>
            <tbody>
                ${state.items.map(i => `<tr><td><strong>${esc(i.inventoryNumber)}</strong></td><td>${esc(i.name)}<div style="font-size:12px;color:var(--ink-muted)">${esc(i.conditionNote)}</div></td><td>${esc(catName(i.categoryId))}</td><td>${fmtMoney(i.hourlyRate)} ₽/ч</td><td>${fmtMoney(i.deposit)} ₽</td><td>${badge(i.status)}</td>${isAdmin(user) ? `<td><button type="button" class="btn btn-danger-outline btn-sm" data-del-item="${i.id}">Удалить</button></td>` : ""}</tr>`).join("")}
            </tbody>
        </table></div></div>`);
}

function renderClientsTab(user) {
    return renderWorkspace("clients", user, `
        <div class="ws-head"><div><h1>Клиенты</h1><p>База клиентов пункта проката</p></div><button type="button" class="btn btn-accent" id="ws-add-cl-btn">Новый клиент</button></div>
        <div class="ws-panel"><div class="table-scroll"><table class="ws-table">
            <thead><tr><th>ФИО</th><th>Телефон</th><th>Почта</th><th>Документ</th>${isAdmin(user) ? "<th>Действие</th>" : ""}</tr></thead>
            <tbody>
                ${state.clients.map(c => `<tr><td><strong>${esc(c.fullName)}</strong></td><td>${esc(c.phone)}</td><td>${esc(c.email)}</td><td>${esc(c.documentNumber || "Не указан")}</td>${isAdmin(user) ? `<td><button type="button" class="btn btn-danger-outline btn-sm" data-del-client="${c.id}">Удалить</button></td>` : ""}</tr>`).join("")}
            </tbody>
        </table></div></div>`);
}

function renderUsersTab(user) {
    return renderWorkspace("users", user, `
        <div class="ws-head"><div><h1>Пользователи и роли</h1><p>Назначение прав доступа</p></div></div>
        <div class="ws-panel"><div class="table-scroll"><table class="ws-table">
            <thead><tr><th>ФИО</th><th>Логин</th><th>Почта</th><th>Роль</th><th>Доступ</th></tr></thead>
            <tbody>
                ${state.users.map(u => `<tr><td><strong>${esc(u.fullName)}</strong></td><td>${esc(u.username)}</td><td>${esc(u.email)}</td><td><select class="form-select" style="width:auto;min-height:36px" aria-label="Роль пользователя ${esc(u.username)}" data-u-role="${u.id}">${["ADMIN", "EMPLOYEE", "CLIENT"].map(r => `<option value="${r}" ${u.role === r ? "selected" : ""}>${r}</option>`).join("")}</select></td><td><label style="display:inline-flex;align-items:center;gap:6px"><input type="checkbox" data-u-en="${u.id}" ${u.enabled ? "checked" : ""}> Активен</label></td></tr>`).join("")}
            </tbody>
        </table></div></div>`);
}

function renderFooter(user) {
    return `
    <footer class="kr-footer">
        <span>YouRent · пункт проката спортивного инвентаря</span>
        <div class="kr-footer-links">
            <a href="#/">Главная</a>
            <a href="#/about">О проекте</a>
            <a href="#/author">Об авторе</a>
            ${user ? `<a href="#/dashboard">Кабинет</a>` : `<a href="#/login">Вход</a>`}
        </div>
    </footer>`;
}

/* =========================================================
   HERO CHOREOGRAPHY: MISTY WIPE + RAIL + PARALLAX (реф1)
   ========================================================= */
function layoutHeroRail() {
    const hero = document.getElementById("kr-hero");
    const ringIn = document.getElementById("kr-ring-in");
    const ringOut = document.getElementById("kr-ring-out");
    const conn = document.getElementById("kr-connector");
    const cap = document.getElementById("kr-caption");
    const thumbs = Array.from(document.querySelectorAll(".kr-thumb"));
    if (!hero || !thumbs.length) return;

    const vw = window.innerWidth;
    const vh = hero.clientHeight;
    const x = vw * 0.855;
    const activeSize = Math.max(88, Math.min(180, vw * 0.11));
    const smallSize = Math.max(46, Math.min(86, vw * 0.052));
    const gap = Math.max(10, vw * 0.01);

    // Order top-to-bottom: 2 (water), 1 (bike), 0 (winter) like ref1
    const order = [2, 1, 0];
    let yCursor = 74 + vh * 0.085;
    let activeY = yCursor;

    order.forEach(slideIdx => {
        const btn = thumbs[slideIdx];
        const isAct = slideIdx === activeSlide;
        const size = isAct ? activeSize : smallSize;
        const cy = yCursor + size / 2;
        btn.style.width = size + "px";
        btn.style.height = size + "px";
        btn.style.left = x + "px";
        btn.style.top = cy + "px";
        btn.classList.toggle("is-active", isAct);
        if (isAct) activeY = cy;
        yCursor += size + gap;
    });

    const rIn = activeSize + vw * 0.032;
    const rOut = activeSize + vw * 0.072;
    if (ringIn) { ringIn.style.left = x + "px"; ringIn.style.top = activeY + "px"; ringIn.style.width = rIn + "px"; ringIn.style.height = rIn + "px"; }
    if (ringOut) { ringOut.style.left = x + "px"; ringOut.style.top = activeY + "px"; ringOut.style.width = rOut + "px"; ringOut.style.height = rOut + "px"; }

    const connW = Math.max(36, vw * 0.044);
    const connLeft = x - activeSize / 2 - vw * 0.01 - connW;
    if (conn) { conn.style.width = connW + "px"; conn.style.left = connLeft + "px"; conn.style.top = activeY + "px"; }
    if (cap) { cap.style.left = (connLeft - 16) + "px"; cap.style.top = activeY + "px"; }
}

function resetSlideTimer() {
    if (slideTimer) { clearInterval(slideTimer); slideTimer = null; }
    slideTimer = setInterval(() => {
        if (!activePopover) switchHeroSlide((activeSlide + 1) % HERO_SLIDES.length, false);
    }, 5400);
}

function switchHeroSlide(nextIdx, isManual = false) {
    if (isManual) resetSlideTimer();
    if (nextIdx === activeSlide) return;
    const slides = Array.from(document.querySelectorAll(".kr-slide"));
    const mist = document.getElementById("kr-mist-band");
    const conn = document.getElementById("kr-connector");
    const cap = document.getElementById("kr-caption");
    const capTitle = document.getElementById("kr-cap-title");
    const capDesc = document.getElementById("kr-cap-desc");
    if (!slides.length) return;

    const prevSlide = slides[activeSlide];
    const nextSlide = slides[nextIdx];
    activeSlide = nextIdx;
    layoutHeroRail();

    if (conn) conn.classList.add("is-hidden");
    if (cap) cap.classList.add("is-hidden");

    nextSlide.classList.add("is-entering");
    const start = performance.now();
    const dur = 1150;

    function tick(now) {
        const t = Math.min(1, (now - start) / dur);
        const p = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
        const edge = p * 135;
        const mask = `linear-gradient(to left, #000 ${edge - 35}%, rgba(0,0,0,.6) ${edge - 17}%, transparent ${edge}%)`;
        nextSlide.style.webkitMaskImage = mask;
        nextSlide.style.maskImage = mask;

        if (mist) {
            mist.style.opacity = String(Math.sin(Math.PI * t) * 0.9);
            mist.style.transform = `translateX(${(1 - p) * 100 - 15}vw)`;
        }

        if (t < 1) {
            requestAnimationFrame(tick);
        } else {
            slides.forEach(s => {
                s.classList.remove("is-active", "is-entering");
                s.style.webkitMaskImage = "";
                s.style.maskImage = "";
            });
            nextSlide.classList.add("is-active");
            if (mist) mist.style.opacity = "0";
            if (capTitle) capTitle.textContent = HERO_SLIDES[nextIdx].title;
            if (capDesc) capDesc.textContent = HERO_SLIDES[nextIdx].desc;
            if (conn) conn.classList.remove("is-hidden");
            if (cap) cap.classList.remove("is-hidden");
        }
    }
    requestAnimationFrame(tick);
}

/* =========================================================
   ROUTER & EVENTS
   ========================================================= */
const ROUTE_TITLES = {
    "/": "YouRent · Прокат спортивного инвентаря",
    "/item": "YouRent · Карточка снаряжения",
    "/login": "YouRent · Вход в систему",
    "/register": "YouRent · Регистрация клиента",
    "/about": "YouRent · О проекте",
    "/dashboard": "YouRent · Личный кабинет",
    "/rentals": "YouRent · Выдача и возврат",
    "/bookings": "YouRent · Заявки клиентов",
    "/equipment": "YouRent · Справочник инвентаря",
    "/clients": "YouRent · База клиентов",
    "/users": "YouRent · Пользователи и роли",
    "/about": "YouRent · О проекте",
    "/author": "YouRent · Об авторе"
};

function render() {
    if (slideTimer) { clearInterval(slideTimer); slideTimer = null; }
    const { path, params } = parseRoute();
    const user = getUser();

    document.title = ROUTE_TITLES[path] || "YouRent · Пункт проката";
    document.body.className = "";
    if (path === "/" || path === "") document.body.className = "landing-body";
    else if (path === "/login" || path === "/register") document.body.className = "auth-body";
    else if (user && path !== "/item" && path !== "/about" && path !== "/author") document.body.className = "workspace-body";

    let html = "";
    if (path === "/" || path === "") html = renderLanding(user);
    else if (path === "/item") html = renderItemDetail(params, user);
    else if (path === "/login") html = renderAuth("login", user);
    else if (path === "/register") html = renderAuth("register", user);
    else if (path === "/about") html = renderAbout(user);
    else if (path === "/author") html = renderAuthor(user);
    else if (!user) { flash = { type: "err", text: "Войдите в аккаунт для доступа к разделу." }; html = renderAuth("login", null); }
    else if (path === "/dashboard") html = isStaff(user) ? renderStaffDashboard(user) : renderClientDashboard(user);
    else if (path === "/rentals" && isStaff(user)) html = renderRentalsTab(user);
    else if (path === "/bookings") html = renderBookingsTab(user);
    else if (path === "/equipment" && isStaff(user)) html = renderEquipmentTab(user);
    else if (path === "/clients" && isStaff(user)) html = renderClientsTab(user);
    else if (path === "/users" && isAdmin(user)) html = renderUsersTab(user);
    else html = renderLanding(user);

    document.getElementById("app").innerHTML = html;
    bindPageEvents(path, user);

    if (path === "/" || path === "") {
        layoutHeroRail();
        resetSlideTimer();
        if (!heroAnimated) {
            heroAnimated = true;
            document.querySelectorAll(".kr-slide.is-active .kr-title-word").forEach((w, i) => {
                w.style.transform = "translateY(105%)";
                setTimeout(() => { w.style.transform = "translateY(0)"; }, 180 + i * 95);
            });
        }
    }
    if (path !== "/" && path !== "") window.scrollTo({ top: 0, behavior: "instant" });
}

document.addEventListener("scroll", () => {
    const nav = document.getElementById("kr-nav");
    const { path } = parseRoute();
    if (nav && (path === "/" || path === "")) {
        nav.classList.toggle("is-solid", window.scrollY > window.innerHeight * 0.3);
    }
}, { passive: true });

window.addEventListener("resize", () => {
    if ((parseRoute().path === "/" || parseRoute().path === "")) layoutHeroRail();
});

function openItemWithFlight(openTrigger) {
    const id = Number(openTrigger.dataset.openItem);
    navigate("/item?id=" + id);
    window.scrollTo({ top: 0, behavior: "instant" });
}

document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
        if (activePopover) {
            const prevKey = activePopover;
            activePopover = null;
            render();
            document.querySelector(`[data-popover="${prevKey}"]`)?.focus();
            return;
        }
        const sb = document.getElementById("ws-sidebar");
        if (sb && sb.classList.contains("is-mobile-open")) {
            sb.classList.remove("is-mobile-open");
            document.getElementById("ws-backdrop")?.classList.remove("is-open");
            document.getElementById("ws-mobile-open")?.focus();
        }
        return;
    }
    if ((e.key === "Enter" || e.key === " ") && !e.target.closest("button, a, input, select, textarea")) {
        const card = e.target.closest(".kr-card[data-open-item]");
        if (card) {
            e.preventDefault();
            openItemWithFlight(card);
        }
    }
});
document.addEventListener("click", (e) => {
    const logoutBtn = e.target.closest("[data-action='logout']");
    if (logoutBtn) {
        e.preventDefault();
        state.currentUser = null;
        saveState();
        navigate("/", { type: "ok", text: "Вы вышли из системы." });
        return;
    }

    const scrollBtn = e.target.closest("[data-scroll]");
    if (scrollBtn) {
        e.preventDefault();
        const target = document.getElementById(scrollBtn.dataset.scroll);
        if (target) { target.scrollIntoView({ behavior: "smooth" }); return; }
        const dest = scrollBtn.getAttribute("href") || "#/";
        const scrollAfterRender = () => setTimeout(() => {
            document.getElementById(scrollBtn.dataset.scroll)?.scrollIntoView({ behavior: "smooth" });
        }, 300);
        if (location.hash === dest) { render(); scrollAfterRender(); }
        else { location.hash = dest; scrollAfterRender(); }
        return;
    }

    const navBtn = e.target.closest("[data-nav]");
    if (navBtn) { navigate(navBtn.dataset.nav); return; }

    const slideBtn = e.target.closest("[data-goto-slide]");
    if (slideBtn) { switchHeroSlide(Number(slideBtn.dataset.gotoSlide), true); return; }

    const popBtn = e.target.closest("[data-popover]");
    if (popBtn) {
        e.stopPropagation();
        activePopover = activePopover === popBtn.dataset.popover ? null : popBtn.dataset.popover;
        render();
        return;
    }

    const pickCat = e.target.closest("[data-pick-cat]");
    if (pickCat) {
        state.search.categoryId = pickCat.dataset.pickCat;
        activePopover = null;
        saveState();
        render();
        if (pickCat.classList.contains("kr-tab")) {
            document.getElementById("catalog-sec")?.scrollIntoView({ behavior: "smooth" });
        }
        return;
    }

    const pickDate = e.target.closest("[data-pick-date]");
    if (pickDate) {
        state.search.startDate = pickDate.dataset.pickDate;
        activePopover = "hours";
        saveState();
        render();
        return;
    }

    const stepH = e.target.closest("[data-step-hours]");
    if (stepH) {
        state.search.hours = Math.max(1, Math.min(720, state.search.hours + Number(stepH.dataset.stepHours)));
        saveState();
        render();
        return;
    }

    const pickAvail = e.target.closest("[data-pick-avail]");
    if (pickAvail) {
        state.search.onlyAvail = pickAvail.dataset.pickAvail === "1";
        activePopover = null;
        saveState();
        render();
        return;
    }

    const likeBtn = e.target.closest("[data-like-item]");
    if (likeBtn) {
        e.stopPropagation();
        const id = Number(likeBtn.dataset.likeItem);
        const nowLiked = !state.favorites.includes(id);
        state.favorites = nowLiked ? [...state.favorites, id] : state.favorites.filter(x => x !== id);
        saveState();
        likeBtn.classList.toggle("is-liked", nowLiked);
        likeBtn.setAttribute("aria-pressed", String(nowLiked));
        likeBtn.setAttribute("aria-label", nowLiked ? "Убрать из избранного" : "Добавить в избранное");
        const pathEl = likeBtn.querySelector("svg path");
        if (pathEl) pathEl.setAttribute("fill", nowLiked ? "currentColor" : "none");
        return;
    }

    const openCard = e.target.closest("[data-open-item]");
    if (openCard) {
        openItemWithFlight(openCard);
        return;
    }

    const payBtn = e.target.closest("[data-pay-booking]");
    if (payBtn) {
        e.preventDefault();
        const bid = Number(payBtn.dataset.payBooking);
        openYookassaModal(bid, () => {
            flash = { type: "ok", text: "Оплата через ЮKassa получена, бронь №" + bid + " подтверждена." };
            render();
        });
        return;
    }

    const cancelBtn = e.target.closest("[data-cancel-booking]");
    if (cancelBtn) {
        e.preventDefault();
        const bid = Number(cancelBtn.dataset.cancelBooking);
        const b = state.bookings.find(x => x.id === bid);
        const p = state.payments.find(x => x.bookingId === bid);
        if (!b) return;
        const wasPaid = p && p.status === "SUCCEEDED";
        openModalDialog("Отмена брони №" + bid, `
            <p>Вы точно хотите отменить бронь №${bid}?</p>
            <p style="font-size:13.5px;color:var(--ink-muted)">${wasPaid ? "Оплаченные средства (" + fmtMoney(p.amount) + " ₽) будут автоматически возвращены через ЮKassa." : "Заявка будет переведена в статус «Отменена»."}</p>
            <div style="display:flex;gap:10px;justify-content:flex-end;margin-top:16px">
                <button type="button" class="btn btn-outline" id="dlg-keep-bk">Нет, оставить</button>
                <button type="button" class="btn btn-danger-outline" id="dlg-confirm-cancel-bk">Да, отменить</button>
            </div>`, (dlg) => {
            dlg.querySelector("#dlg-keep-bk").addEventListener("click", () => dlg.close());
            dlg.querySelector("#dlg-confirm-cancel-bk").addEventListener("click", () => {
                b.status = "CANCELLED";
                if (p) p.status = wasPaid ? "REFUNDED" : "CANCELLED";
                saveState();
                dlg.close();
                flash = { type: "ok", text: wasPaid ? "Бронь №" + bid + " отменена, средства возвращены." : "Бронь №" + bid + " отменена." };
                render();
            });
        });
        return;
    }

    // Close popover when clicking outside search bar
    if (activePopover && !e.target.closest(".kr-search-bar")) {
        activePopover = null;
        render();
    }
});

function openModalDialog(title, bodyHtml, onSubmit) {
    const prevFocus = document.activeElement;
    const dlg = document.createElement("dialog");
    dlg.className = "yr-dialog";
    dlg.innerHTML = `<div class="yr-dialog-body">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:14px">
            <h2 style="margin:0;font-size:20px">${esc(title)}</h2>
            <button type="button" class="btn btn-outline btn-sm" id="dlg-x" aria-label="Закрыть окно">✕</button>
        </div>
        ${bodyHtml}
    </div>`;
    document.body.appendChild(dlg);
    dlg.showModal();
    dlg.querySelector("#dlg-x").addEventListener("click", () => dlg.close());
    dlg.addEventListener("click", ev => { if (ev.target === dlg) dlg.close(); });
    dlg.addEventListener("close", () => {
        dlg.remove();
        if (prevFocus && typeof prevFocus.focus === "function" && document.contains(prevFocus)) prevFocus.focus();
    });
    if (onSubmit) onSubmit(dlg);
}

function openYookassaModal(bid, onDone) {
    const b = state.bookings.find(x => x.id === bid);
    const p = state.payments.find(x => x.bookingId === bid);
    const it = b ? state.items.find(i => i.id === b.itemId) : null;
    if (!b || !p || !it) return;
    const idempKey = "yk-" + bid + "-" + String(p.id).padStart(4, "0");

    openModalDialog("ЮKassa · Оплата брони №" + bid, `
        <form id="dlg-yk-form">
            <div style="padding:12px 14px;border-radius:12px;background:var(--surface-warm);margin-bottom:14px">
                <div style="font-size:13.5px;color:var(--ink-muted)">${esc(it.name)} · ${b.durationHours} ч. (${fmtDate(b.desiredStartAt)} — ${fmtDate(calcBookingEnd(b.desiredStartAt, b.durationHours))})</div>
                <div style="font-size:22px;font-weight:800;color:var(--accent-deep);margin-top:4px">${fmtMoney(p.amount)} ₽</div>
            </div>
            <div style="margin-bottom:12px">
                <label class="form-label" for="yk-method">Способ оплаты</label>
                <select class="form-select" id="yk-method" name="method">
                    <option value="card">Банковская карта (Visa / Mastercard / Мир)</option>
                    <option value="sbp">СБП (Система быстрых платежей)</option>
                </select>
            </div>
            <div id="yk-card-fields">
                <div style="margin-bottom:10px"><label class="form-label" for="yk-pan">Номер карты</label><input class="form-control" id="yk-pan" value="4276 5500 1234 9876" autocomplete="cc-number" required></div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:12px">
                    <div><label class="form-label" for="yk-exp">Срок действия</label><input class="form-control" id="yk-exp" value="12/28" autocomplete="cc-exp" required></div>
                    <div><label class="form-label" for="yk-cvc">CVC / CVV</label><input class="form-control" id="yk-cvc" value="123" autocomplete="cc-csc" required></div>
                </div>
            </div>
            <div style="font-size:12px;color:var(--ink-muted);margin-bottom:14px">Шлюз ЮKassa · ключ идемпотентности <code>${esc(idempKey)}</code></div>
            <button type="submit" class="btn btn-accent w-100">Оплатить ${fmtMoney(p.amount)} ₽</button>
        </form>`, (dlg) => {
        const methodSel = dlg.querySelector("#yk-method");
        const cardFields = dlg.querySelector("#yk-card-fields");
        methodSel.addEventListener("change", () => {
            const isCard = methodSel.value === "card";
            cardFields.style.display = isCard ? "" : "none";
            cardFields.querySelectorAll("input").forEach(inp => { inp.required = isCard; });
        });
        dlg.querySelector("#dlg-yk-form").addEventListener("submit", ev => {
            ev.preventDefault();
            b.status = "APPROVED";
            p.status = "SUCCEEDED";
            saveState();
            dlg.close();
            if (onDone) onDone();
        });
    });
}

function bindPageEvents(path, user) {
    const goCat = document.getElementById("kr-go-catalog");
    if (goCat) goCat.addEventListener("click", () => {
        activePopover = null;
        render();
        document.getElementById("catalog-sec")?.scrollIntoView({ behavior: "smooth" });
    });

    const popQ = document.getElementById("pop-q");
    if (popQ) popQ.addEventListener("input", () => { state.search.query = popQ.value; saveState(); });

    const mobileOpen = document.getElementById("kr-mobile-open");
    if (mobileOpen) mobileOpen.addEventListener("click", () => {
        openModalDialog("Навигация YouRent", `
            <div style="display:grid;gap:8px">
                <a class="btn btn-outline" href="#/" onclick="this.closest('dialog').close()">Главная</a>
                <a class="btn btn-outline" href="#/about" onclick="this.closest('dialog').close()">О проекте</a>
                <a class="btn btn-outline" href="#/author" onclick="this.closest('dialog').close()">Об авторе</a>
                ${user ? `<a class="btn btn-primary" href="#/dashboard" onclick="this.closest('dialog').close()">Личный кабинет</a><button type="button" class="btn btn-danger-outline" data-action="logout" onclick="this.closest('dialog').close()">Выйти</button>`
                    : `<a class="btn btn-primary" href="#/login" onclick="this.closest('dialog').close()">Войти</a>`}
            </div>`);
    });

    // Detail page booking calculator & submit
    const detHours = document.getElementById("det-hours");
    const detTotal = document.getElementById("det-total");
    const detBtn = document.getElementById("det-book-btn");
    if (detHours && detTotal && detBtn) {
        const item = state.items.find(i => i.id === Number(detBtn.dataset.bookItem));
        detHours.addEventListener("input", () => {
            const hrs = Math.max(1, Number(detHours.value) || 1);
            state.search.hours = hrs;
            detTotal.textContent = fmtMoney(item.hourlyRate * hrs) + " ₽";
        });
        detBtn.addEventListener("click", () => {
            if (!user) { navigate("/login", { type: "err", text: "Войдите или зарегистрируйтесь как клиент для бронирования." }); return; }
            if (!isClient(user)) { navigate("/dashboard", { type: "err", text: "Бронирование через витрину доступно для роли Клиент." }); return; }
            const cl = state.clients.find(c => c.userId === user.id);
            const hrs = Math.max(1, Number(detHours.value) || 1);
            const bid = ++state.nextId;
            state.bookings.push({ id: bid, clientId: cl.id, itemId: item.id, desiredStartAt: document.getElementById("det-date").value, durationHours: hrs, comment: "Оформлено через витрину", status: "PENDING", issuedAt: null });
            state.payments.push({ id: ++state.nextId, bookingId: bid, amount: item.hourlyRate * hrs, status: "PENDING" });
            saveState();
            openYookassaModal(bid, () => {
                navigate("/dashboard", { type: "ok", text: "Оплата через ЮKassa получена, бронь №" + bid + " подтверждена." });
            });
        });
    }

    // Auth handlers
    document.querySelectorAll("[data-demo-login]").forEach(btn => btn.addEventListener("click", () => {
        const u = state.users.find(x => x.username === btn.dataset.demoLogin);
        if (u) { state.currentUser = u.username; saveState(); navigate("/dashboard"); }
    }));

    const loginForm = document.getElementById("login-form");
    if (loginForm) loginForm.addEventListener("submit", e => {
        e.preventDefault();
        const fd = new FormData(loginForm);
        const u = state.users.find(x => x.username.toLowerCase() === String(fd.get("username")).trim().toLowerCase() && x.password === fd.get("password") && x.enabled);
        if (!u) { flash = { type: "err", text: "Неверный логин или пароль, либо аккаунт заблокирован." }; render(); return; }
        state.currentUser = u.username; saveState(); navigate("/dashboard");
    });

    const regForm = document.getElementById("reg-form");
    if (regForm) regForm.addEventListener("submit", e => {
        e.preventDefault();
        const fd = new FormData(regForm);
        const uname = String(fd.get("username")).trim();
        if (state.users.some(u => u.username.toLowerCase() === uname.toLowerCase())) { flash = { type: "err", text: "Логин уже занят." }; render(); return; }
        const uid = ++state.nextId;
        state.users.push({ id: uid, username: uname, password: String(fd.get("password")), fullName: String(fd.get("fullName")), email: String(fd.get("email")), role: "CLIENT", enabled: true });
        state.clients.push({ id: ++state.nextId, userId: uid, fullName: String(fd.get("fullName")), phone: String(fd.get("phone")), email: String(fd.get("email")), documentNumber: "" });
        saveState();
        navigate("/login", { type: "ok", text: "Аккаунт создан. Войдите в систему." });
    });

    // Workspace sidebar, interactive chart & controls
    const heroEl = document.getElementById("kr-hero");
    if (heroEl && window.matchMedia("(hover: hover) and (pointer: fine)").matches && !window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
        heroEl.addEventListener("pointermove", (ev) => {
            const activePhoto = heroEl.querySelector(".kr-slide.is-active .kr-slide-photo");
            if (!activePhoto) return;
            const r = heroEl.getBoundingClientRect();
            const nx = ((ev.clientX - r.left) / r.width - 0.5) * -14;
            const ny = ((ev.clientY - r.top) / r.height - 0.5) * -10;
            activePhoto.style.setProperty("--px", nx.toFixed(1) + "px");
            activePhoto.style.setProperty("--py", ny.toFixed(1) + "px");
        });
    }

    const lineWrap = document.getElementById("ws-line-wrap");
    if (lineWrap) {
        const tip = document.getElementById("ws-line-tip");
        const cursor = document.getElementById("ws-line-cursor");
        const showPt = (pt) => {
            if (!tip || !cursor) return;
            cursor.setAttribute("x1", pt.dataset.ptX);
            cursor.setAttribute("x2", pt.dataset.ptX);
            cursor.style.opacity = "1";
            tip.textContent = `${pt.dataset.ptDay}: ${pt.dataset.ptVal} ₽`;
            tip.classList.add("is-visible");
        };
        lineWrap.querySelectorAll(".ws-line-pt").forEach(pt => {
            pt.addEventListener("pointerenter", () => showPt(pt));
            pt.addEventListener("focus", () => showPt(pt));
        });
        lineWrap.addEventListener("pointerleave", () => {
            if (tip) tip.classList.remove("is-visible");
            if (cursor) cursor.style.opacity = "0";
        });
    }

    const colBtn = document.getElementById("ws-collapse-btn");
    if (colBtn) colBtn.addEventListener("click", () => {
        state.sidebarCollapsed = !state.sidebarCollapsed;
        saveState();
        document.getElementById("ws-sidebar")?.classList.toggle("is-collapsed", state.sidebarCollapsed);
        colBtn.setAttribute("aria-expanded", String(!state.sidebarCollapsed));
    });
    const mobWs = document.getElementById("ws-mobile-open");
    const wsBackdrop = document.getElementById("ws-backdrop");
    const toggleMobDrawer = (open) => {
        const sb = document.getElementById("ws-sidebar");
        const isOpen = typeof open === "boolean" ? open : !sb?.classList.contains("is-mobile-open");
        sb?.classList.toggle("is-mobile-open", isOpen);
        wsBackdrop?.classList.toggle("is-open", isOpen);
    };
    if (mobWs) mobWs.addEventListener("click", () => toggleMobDrawer());
    if (wsBackdrop) wsBackdrop.addEventListener("click", () => toggleMobDrawer(false));

    document.querySelectorAll("[data-set-period]").forEach(btn => btn.addEventListener("click", () => {
        state.period = btn.dataset.setPeriod; saveState(); render();
    }));

    const expCsv = document.getElementById("ws-export-csv");
    if (expCsv) expCsv.addEventListener("click", () => {
        const rows = [["ID", "Клиент", "Инвентарь", "Статус", "Аренда", "Пеня"], ...state.rentals.map(r => [r.id, state.clients.find(c => c.id === r.clientId)?.fullName || "", state.items.find(i => i.id === r.itemId)?.name || "", r.status, r.rentalAmount, r.penaltyAmount])];
        const csv = rows.map(r => r.map(c => `"${String(c).replaceAll('"', '""')}"`).join(",")).join("\r\n");
        const a = document.createElement("a");
        a.href = URL.createObjectURL(new Blob([csv], { type: "text/csv;charset=utf-8" }));
        a.download = "yourent-report.csv";
        a.click();
    });

    document.querySelectorAll("[data-inspect-type]").forEach(btn => btn.addEventListener("click", () => {
        navigate(btn.dataset.inspectType === "booking" ? "/bookings" : "/rentals");
    }));

    // Staff Issue & Return
    const issueBkSel = document.getElementById("is-bk");
    if (issueBkSel) issueBkSel.addEventListener("change", () => {
        const b = state.bookings.find(x => x.id === Number(issueBkSel.value));
        if (!b) return;
        const clSel = document.getElementById("is-cl");
        const itSel = document.getElementById("is-it");
        const stInp = document.getElementById("is-st");
        const duInp = document.getElementById("is-du");
        if (clSel) clSel.value = String(b.clientId);
        if (itSel && Array.from(itSel.options).some(o => Number(o.value) === b.itemId)) itSel.value = String(b.itemId);
        if (stInp && b.desiredStartAt) stInp.value = b.desiredStartAt.slice(0, 16);
        const endIso = calcBookingEnd(b.desiredStartAt, b.durationHours);
        if (duInp && endIso) duInp.value = endIso;
    });

    document.querySelectorAll("[data-noshow-booking]").forEach(btn => btn.addEventListener("click", () => {
        const b = state.bookings.find(x => x.id === Number(btn.dataset.noshowBooking));
        if (b) { b.status = "NO_SHOW"; saveState(); }
        flash = { type: "ok", text: "Отмечена неявка клиента." }; render();
    }));

    // Staff Issue & Return
    const issueForm = document.getElementById("ws-issue-form");
    if (issueForm) issueForm.addEventListener("submit", e => {
        e.preventDefault();
        const fd = new FormData(issueForm);
        const it = state.items.find(i => i.id === Number(fd.get("itemId")));
        if (!it || it.status !== "AVAILABLE") { flash = { type: "err", text: "Инвентарь недоступен для выдачи." }; render(); return; }
        it.status = "RENTED";
        const rid = ++state.nextId;
        state.rentals.push({ id: rid, clientId: Number(fd.get("clientId")), itemId: it.id, employeeId: user.id, startAt: String(fd.get("startAt")), dueAt: String(fd.get("dueAt")), returnedAt: null, hourlyRateSnapshot: it.hourlyRate, depositSnapshot: it.deposit, rentalAmount: 0, penaltyAmount: 0, status: "OPEN" });
        const bid = fd.get("bookingId") ? Number(fd.get("bookingId")) : null;
        if (bid) { const b = state.bookings.find(x => x.id === bid); if (b) b.issuedAt = new Date().toISOString(); }
        saveState(); flash = { type: "ok", text: "Выдача №" + rid + " зарегистрирована." }; render();
    });

    document.querySelectorAll("[data-open-return]").forEach(btn => btn.addEventListener("click", () => {
        const r = state.rentals.find(x => x.id === Number(btn.dataset.openReturn));
        if (!r) return;
        const nowIso = new Date().toISOString().slice(0, 16);
        openModalDialog("Приёмка возврата №" + r.id, `
            <form id="dlg-ret-form">
                <div style="margin-bottom:10px"><label class="form-label" for="dr-at">Время возврата</label><input class="form-control" id="dr-at" name="returnedAt" type="datetime-local" value="${nowIso}" required></div>
                <div style="margin-bottom:10px"><label class="form-label" for="dr-st">Состояние после осмотра</label><select class="form-select" id="dr-st" name="equipmentStatus"><option value="AVAILABLE">Доступен</option><option value="MAINTENANCE">Обслуживание</option></select></div>
                <div style="margin-bottom:14px"><label class="form-label" for="dr-nt">Замечания</label><textarea class="form-control" id="dr-nt" name="note" rows="2">Осмотрено, повреждений нет</textarea></div>
                <button class="btn btn-accent w-100" type="submit">Рассчитать и завершить</button>
            </form>`, (dlg) => {
            dlg.querySelector("#dlg-ret-form").addEventListener("submit", ev => {
                ev.preventDefault();
                const fd = new FormData(ev.target);
                const start = new Date(r.startAt).getTime(), due = new Date(r.dueAt).getTime(), ret = new Date(fd.get("returnedAt")).getTime();
                const baseHours = Math.max(1, Math.ceil((due - start) / 3600000));
                const lateHours = ret > due ? Math.ceil((ret - due) / 3600000) : 0;
                r.rentalAmount = baseHours * r.hourlyRateSnapshot;
                r.penaltyAmount = lateHours * r.hourlyRateSnapshot * 0.5;
                r.returnedAt = String(fd.get("returnedAt"));
                r.status = "RETURNED";
                const it = state.items.find(i => i.id === r.itemId);
                if (it) { it.status = String(fd.get("equipmentStatus")); it.conditionNote = String(fd.get("note")); }
                saveState(); dlg.close();
                flash = { type: "ok", text: "Возврат принят. Итог: " + fmtMoney(r.rentalAmount + r.penaltyAmount) + " ₽" };
                render();
            });
        });
    }));

    // Admin Equipment & Clients CRUD
    const addEqBtn = document.getElementById("ws-add-eq-btn");
    if (addEqBtn) addEqBtn.addEventListener("click", () => {
        openModalDialog("Новый инвентарь", `
            <form id="dlg-eq-form">
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:10px">
                    <div><label class="form-label" for="deq-num">Номер</label><input class="form-control" id="deq-num" name="num" placeholder="SKI-003…" spellcheck="false" required></div>
                    <div><label class="form-label" for="deq-cat">Категория</label><select class="form-select" id="deq-cat" name="cat">${state.categories.map(c => `<option value="${c.id}">${esc(c.name)}</option>`).join("")}</select></div>
                </div>
                <div style="margin-bottom:10px"><label class="form-label" for="deq-name">Наименование</label><input class="form-control" id="deq-name" name="name" placeholder="Горные лыжи…" required></div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-bottom:14px">
                    <div><label class="form-label" for="deq-rate">Тариф, ₽/ч</label><input class="form-control" id="deq-rate" name="rate" type="number" min="50" value="350" required></div>
                    <div><label class="form-label" for="deq-dep">Залог, ₽</label><input class="form-control" id="deq-dep" name="dep" type="number" min="0" value="5000" required></div>
                </div>
                <button class="btn btn-accent w-100" type="submit">Сохранить</button>
            </form>`, (dlg) => {
            dlg.querySelector("#dlg-eq-form").addEventListener("submit", ev => {
                ev.preventDefault();
                const fd = new FormData(ev.target);
                state.items.push({ id: ++state.nextId, inventoryNumber: String(fd.get("num")).trim().toUpperCase(), name: String(fd.get("name")).trim(), categoryId: Number(fd.get("cat")), hourlyRate: Number(fd.get("rate")), deposit: Number(fd.get("dep")), status: "AVAILABLE", conditionNote: "Новое поступление", photo: "assets/images/gear-skis.jpg" });
                saveState(); dlg.close(); flash = { type: "ok", text: "Единица добавлена." }; render();
            });
        });
    });

    const addClBtn = document.getElementById("ws-add-cl-btn");
    if (addClBtn) addClBtn.addEventListener("click", () => {
        openModalDialog("Новый клиент", `
            <form id="dlg-cl-form">
                <div style="margin-bottom:10px"><label class="form-label" for="dcl-fn">ФИО</label><input class="form-control" id="dcl-fn" name="fn" autocomplete="name" placeholder="Иванов Иван…" required></div>
                <div style="margin-bottom:10px"><label class="form-label" for="dcl-ph">Телефон</label><input class="form-control" id="dcl-ph" name="ph" type="tel" autocomplete="tel" placeholder="+7 (916) 555-01-20…" required></div>
                <div style="margin-bottom:10px"><label class="form-label" for="dcl-em">Email</label><input class="form-control" id="dcl-em" name="em" type="email" autocomplete="email" spellcheck="false" placeholder="client@example.ru…" required></div>
                <div style="margin-bottom:14px"><label class="form-label" for="dcl-doc">Документ</label><input class="form-control" id="dcl-doc" name="doc" placeholder="45 12 345678…"></div>
                <button class="btn btn-accent w-100" type="submit">Добавить</button>
            </form>`, (dlg) => {
            dlg.querySelector("#dlg-cl-form").addEventListener("submit", ev => {
                ev.preventDefault();
                const fd = new FormData(ev.target);
                state.clients.push({ id: ++state.nextId, userId: null, fullName: String(fd.get("fn")).trim(), phone: String(fd.get("ph")).trim(), email: String(fd.get("em")).trim(), documentNumber: String(fd.get("doc")).trim() });
                saveState(); dlg.close(); flash = { type: "ok", text: "Клиент добавлен." }; render();
            });
        });
    });

    document.querySelectorAll("[data-del-item]").forEach(b => b.addEventListener("click", () => {
        const it = state.items.find(x => x.id === Number(b.dataset.delItem));
        if (!it) return;
        openModalDialog("Удаление позиции", `<p>Удалить «${esc(it.name)}» (${esc(it.inventoryNumber)}) из справочника инвентаря?</p><div style="display:flex;gap:10px;justify-content:flex-end;margin-top:16px"><button type="button" class="btn btn-outline" id="dlg-cancel">Отмена</button><button type="button" class="btn btn-danger-outline" id="dlg-confirm-del">Удалить</button></div>`, (dlg) => {
            dlg.querySelector("#dlg-cancel").addEventListener("click", () => dlg.close());
            dlg.querySelector("#dlg-confirm-del").addEventListener("click", () => {
                state.items = state.items.filter(x => x.id !== it.id);
                saveState(); dlg.close(); flash = { type: "ok", text: "Единица удалена." }; render();
            });
        });
    }));
    document.querySelectorAll("[data-del-client]").forEach(b => b.addEventListener("click", () => {
        const cl = state.clients.find(x => x.id === Number(b.dataset.delClient));
        if (!cl) return;
        openModalDialog("Удаление клиента", `<p>Удалить карточку клиента «${esc(cl.fullName)}»?</p><div style="display:flex;gap:10px;justify-content:flex-end;margin-top:16px"><button type="button" class="btn btn-outline" id="dlg-cancel">Отмена</button><button type="button" class="btn btn-danger-outline" id="dlg-confirm-del">Удалить</button></div>`, (dlg) => {
            dlg.querySelector("#dlg-cancel").addEventListener("click", () => dlg.close());
            dlg.querySelector("#dlg-confirm-del").addEventListener("click", () => {
                state.clients = state.clients.filter(x => x.id !== cl.id);
                saveState(); dlg.close(); flash = { type: "ok", text: "Клиент удалён." }; render();
            });
        });
    }));
    document.querySelectorAll("[data-u-role]").forEach(s => s.addEventListener("change", () => { const u = state.users.find(x => x.id === Number(s.dataset.uRole)); if (u) { u.role = s.value; saveState(); render(); } }));
    document.querySelectorAll("[data-u-en]").forEach(c => c.addEventListener("change", () => { const u = state.users.find(x => x.id === Number(c.dataset.uEn)); if (u) { u.enabled = c.checked; saveState(); render(); } }));
}

window.addEventListener("hashchange", render);
window.addEventListener("DOMContentLoaded", render);
