const API = "http://localhost:8081";

// ─────────────── small helpers ───────────────

// Escapes user text before it goes into innerHTML (prevents script injection / XSS)
function esc(value) {
    return String(value ?? "")
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

// Reads the JSON body even for error responses, so we can show the server's message
function toResult(res) {
    return res.json().catch(() => ({})).then(body => ({ ok: res.ok, status: res.status, body }));
}

const MOODS = {
    1: { face: "😞", label: "Very low" },
    2: { face: "😕", label: "Low" },
    3: { face: "😐", label: "Okay" },
    4: { face: "🙂", label: "Good" },
    5: { face: "😄", label: "Great" }
};

// Date as YYYY-MM-DD in the user's own time zone
function localISO(d) {
    return d.getFullYear() + "-" + String(d.getMonth() + 1).padStart(2, "0") + "-" + String(d.getDate()).padStart(2, "0");
}

// "2026-11-16" -> "16 Nov" (built from parts so the time zone cannot shift the day)
function fmtDate(iso) {
    if (!iso) return "";
    const [y, m, d] = iso.split("-").map(Number);
    return new Date(y, m - 1, d).toLocaleDateString(undefined, { day: "numeric", month: "short" });
}

function fmtDateTime(iso) {
    // keep only "YYYY-MM-DDTHH:MM:SS" so every browser can parse it (the server also sends fractions of a second)
    return new Date(String(iso).slice(0, 19)).toLocaleString(undefined, {
        weekday: "short", day: "numeric", month: "short", hour: "2-digit", minute: "2-digit"
    });
}

function toast(text) {
    let t = document.getElementById("toast");
    if (!t) {
        t = document.createElement("div");
        t.id = "toast";
        t.className = "toast";
        document.body.appendChild(t);
    }
    t.textContent = text;
    t.classList.add("show");
    setTimeout(() => t.classList.remove("show"), 2400);
}

// ─────────────── session ───────────────

function saveSession(name, email, token) {
    sessionStorage.setItem("userName", name);
    sessionStorage.setItem("userEmail", email);
    sessionStorage.setItem("token", token);
}

function getSession() {
    return { name: sessionStorage.getItem("userName"), email: sessionStorage.getItem("userEmail") };
}

function logout() {
    sessionStorage.clear();
    window.location.href = "index.html";
}

function authGuard() {
    if (!sessionStorage.getItem("token")) {
        window.location.href = "login.html";
    }
}

// fetch() that adds the JWT. A 401 (missing or expired token) sends the user back to login.
function authFetch(url, options = {}) {
    const token = sessionStorage.getItem("token");
    const headers = Object.assign({}, options.headers, token ? { "Authorization": "Bearer " + token } : {});
    return fetch(url, Object.assign({}, options, { headers })).then(res => {
        if (res.status === 401) {
            sessionStorage.clear();
            window.location.href = "login.html";
        }
        return res;
    });
}

// ─────────────── helplines (the "Need help now?" button on every page) ───────────────

const FALLBACK_HELPLINES = [
    { name: "Tele-MANAS (Government of India)", number: "14416", description: "Free and confidential mental health support.", hours: "24 hours, every day" },
    { name: "Emergency services", number: "112", description: "If you or someone else is in immediate danger.", hours: "24 hours, every day" }
];

function loadHelplines() {
    return fetch(API + "/api/helplines")
        .then(res => res.ok ? res.json() : FALLBACK_HELPLINES)
        .catch(() => FALLBACK_HELPLINES);
}

function helplineHtml(list) {
    return list.map(h => `
        <div class="helpline">
            <div>
                <strong>${esc(h.name)}</strong>
                <span class="desc">${esc(h.description)}</span>
                <span class="hours">${esc(h.hours)}</span>
            </div>
            <a class="call-btn" href="tel:${esc(String(h.number).replace(/[^+\d]/g, ""))}">Call ${esc(h.number)}</a>
        </div>`).join("");
}

function setupHelpButton() {
    const fab = document.createElement("button");
    fab.className = "help-fab";
    fab.textContent = "Need help now?";

    const overlay = document.createElement("div");
    overlay.className = "overlay hidden";
    overlay.innerHTML = `
        <div class="modal" role="dialog" aria-label="Helplines">
            <h2>You are not alone</h2>
            <p class="sub">These helplines are free. If you are in immediate danger, call 112.</p>
            <div id="helpList">Loading...</div>
            <button class="btn ghost block" id="helpClose" style="margin-top:14px">Close</button>
        </div>`;

    document.body.appendChild(fab);
    document.body.appendChild(overlay);

    fab.onclick = () => {
        overlay.classList.remove("hidden");
        loadHelplines().then(list => { document.getElementById("helpList").innerHTML = helplineHtml(list); });
    };
    const close = () => overlay.classList.add("hidden");
    overlay.querySelector("#helpClose").onclick = close;
    overlay.addEventListener("click", e => { if (e.target === overlay) close(); });
}

// Light / dark switch. The choice is remembered in the browser (localStorage).
function setupTheme() {
    const btn = document.getElementById("themeBtn");
    if (!btn) return;
    const root = document.documentElement;
    const refresh = () => { btn.textContent = root.getAttribute("data-theme") === "light" ? "🌙" : "☀️"; };
    btn.onclick = () => {
        const next = root.getAttribute("data-theme") === "light" ? "dark" : "light";
        root.setAttribute("data-theme", next);
        try { localStorage.setItem("cc-theme", next); } catch (e) { /* private mode: just don't remember it */ }
        refresh();
    };
    refresh();
}

document.addEventListener("DOMContentLoaded", () => {
    setupTheme();
    setupHelpButton();

    const logoutBtn = document.getElementById("logoutBtn");
    if (logoutBtn) logoutBtn.onclick = logout;

    if (document.getElementById("registerForm")) initRegister();
    if (document.getElementById("loginForm")) initLogin();
    if (document.getElementById("moodForm")) initDashboard();
    if (document.getElementById("chatForm")) initChat();
    if (document.getElementById("resList")) initResources();
});

// ─────────────── register / login ───────────────

function initRegister() {
    document.getElementById("registerForm").addEventListener("submit", e => {
        e.preventDefault();
        const name = document.getElementById("name").value.trim();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const confirm = document.getElementById("confirm").value;
        const err = document.getElementById("error");
        const ok = document.getElementById("success");
        err.textContent = ""; ok.textContent = "";

        if (password !== confirm) { err.textContent = "Passwords do not match."; return; }

        fetch(API + "/register", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ name, email, password })
        })
        .then(toResult)
        .then(({ ok: success, body }) => {
            if (success) {
                ok.textContent = "Account created. Taking you to login...";
                setTimeout(() => window.location.href = "login.html", 1300);
            } else {
                err.textContent = body.message || "Could not create the account.";
            }
        })
        .catch(() => err.textContent = "Could not reach the server.");
    });
}

function initLogin() {
    document.getElementById("loginForm").addEventListener("submit", e => {
        e.preventDefault();
        const email = document.getElementById("email").value.trim();
        const password = document.getElementById("password").value;
        const err = document.getElementById("error");
        err.textContent = "";

        fetch(API + "/login", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ email, password })
        })
        .then(toResult)
        .then(({ ok, body }) => {
            if (ok) {
                saveSession(body.name, body.email, body.token);
                window.location.href = "dashboard.html";
            } else {
                err.textContent = body.message || "Could not log in.";
            }
        })
        .catch(() => err.textContent = "Could not reach the server.");
    });
}

// ─────────────── dashboard: mood, history, chart, summaries ───────────────

let selectedMood = null;

function initDashboard() {
    authGuard();
    document.getElementById("hello").textContent = getSession().name || "";
    const hour = new Date().getHours();
    document.getElementById("greet").textContent = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";

    // build the five mood buttons
    const box = document.getElementById("moods");
    Object.keys(MOODS).forEach(score => {
        const b = document.createElement("button");
        b.type = "button";
        b.className = "mood-btn";
        b.dataset.score = score;
        b.innerHTML = `<span class="face">${MOODS[score].face}</span><span class="lbl">${MOODS[score].label}</span>`;
        b.onclick = () => {
            selectedMood = Number(score);
            box.querySelectorAll(".mood-btn").forEach(x => x.classList.remove("selected"));
            b.classList.add("selected");
        };
        box.appendChild(b);
    });

    document.getElementById("moodForm").addEventListener("submit", saveMood);
    document.getElementById("genSummary").onclick = generateSummary;

    loadHistory();
    loadSummaries();
}

function saveMood(e) {
    e.preventDefault();
    const err = document.getElementById("moodError");
    err.textContent = "";
    if (!selectedMood) { err.textContent = "Please choose how you feel first."; return; }

    const note = document.getElementById("note").value.trim();
    authFetch(API + "/api/moods", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ moodScore: selectedMood, note })
    })
    .then(toResult)
    .then(({ ok, body }) => {
        if (ok) {
            toast("Mood saved");
            document.getElementById("note").value = "";
            document.querySelectorAll(".mood-btn").forEach(x => x.classList.remove("selected"));
            selectedMood = null;
            loadHistory();
        } else {
            err.textContent = body.message || "Could not save your mood.";
        }
    })
    .catch(() => err.textContent = "Could not reach the server.");
}

function loadHistory() {
    authFetch(API + "/api/moods")
        .then(res => res.json())
        .then(entries => {
            renderChart(entries);
            renderHistory(entries);
            renderStats(entries);
        })
        .catch(() => {
            document.getElementById("history").innerHTML = '<div class="empty">Could not load your history.</div>';
        });
}

function renderHistory(entries) {
    const box = document.getElementById("history");
    if (!entries.length) {
        box.innerHTML = '<div class="empty">No entries yet. Your moods will appear here.</div>';
        return;
    }
    box.innerHTML = entries.map(e => `
        <div class="entry">
            <div class="face">${MOODS[e.moodScore] ? MOODS[e.moodScore].face : ""}</div>
            <div>
                <div><b>${esc(e.label)}</b> <span class="when">${esc(fmtDateTime(e.loggedAt))}</span></div>
                ${e.note ? `<div class="note">${esc(e.note)}</div>` : ""}
            </div>
        </div>`).join("");
}

// Bar chart of the last 7 days (average mood per day), drawn with plain HTML and CSS
function renderChart(entries) {
    const sums = {};
    entries.forEach(e => {
        const day = String(e.loggedAt).slice(0, 10);
        sums[day] = sums[day] || { total: 0, count: 0 };
        sums[day].total += e.moodScore;
        sums[day].count += 1;
    });

    const cols = [];
    for (let i = 6; i >= 0; i--) {
        const d = new Date();
        d.setDate(d.getDate() - i);
        const key = localISO(d);
        const s = sums[key];
        const avg = s ? s.total / s.count : null;
        const cls = avg === null ? "" : avg >= 4 ? "high" : avg >= 2.5 ? "mid" : "low";
        cols.push(`
            <div class="bar-col">
                <div class="bar-val">${avg === null ? "" : avg.toFixed(1)}</div>
                <div class="bar-track"><div class="bar ${cls}" style="height:${avg === null ? 0 : (avg / 5) * 100}%"></div></div>
                <div class="bar-day">${esc(d.toLocaleDateString(undefined, { weekday: "short" }))}</div>
            </div>`);
    }
    document.getElementById("chart").innerHTML = cols.join("");
}

// The three tiles at the top: check-ins and average for the last 7 days, and the day streak
function renderStats(entries) {
    const days = {};                      // "YYYY-MM-DD" -> true when there is at least one entry
    entries.forEach(e => { days[String(e.loggedAt).slice(0, 10)] = true; });

    const weekAgo = new Date();
    weekAgo.setDate(weekAgo.getDate() - 6);
    const from = localISO(weekAgo);
    const recent = entries.filter(e => String(e.loggedAt).slice(0, 10) >= from);
    const avg = recent.length ? recent.reduce((sum, e) => sum + e.moodScore, 0) / recent.length : null;

    // Streak = consecutive days with an entry. If nothing is logged yet today, count from yesterday
    // so the streak does not drop to zero in the morning.
    const d = new Date();
    if (!days[localISO(d)]) d.setDate(d.getDate() - 1);
    let streak = 0;
    while (days[localISO(d)]) { streak++; d.setDate(d.getDate() - 1); }

    document.getElementById("statCount").textContent = recent.length;
    document.getElementById("statAvg").textContent = avg === null ? "–" : faceFor(avg) + " " + avg.toFixed(1);
    document.getElementById("statStreak").textContent = streak;
}

function loadSummaries() {
    authFetch(API + "/api/summaries")
        .then(res => res.json())
        .then(renderSummaries)
        .catch(() => {
            document.getElementById("summaryBox").innerHTML = '<div class="empty">Could not load summaries.</div>';
        });
}

function faceFor(avg) {
    return MOODS[Math.min(5, Math.max(1, Math.round(avg)))].face;
}

function renderSummaries(list) {
    const box = document.getElementById("summaryBox");
    if (!list.length) {
        box.innerHTML = '<div class="empty">No summary yet. Log a few moods and press the button below, or wait for the automatic summary on Monday.</div>';
        return;
    }
    const s = list[0];
    let html = `
        <div class="sub" style="margin-bottom:6px">Week of ${esc(fmtDate(s.weekStart))} to ${esc(fmtDate(s.weekEnd))}</div>
        <div class="stat-row">
            <div class="stat"><b>${esc(s.entryCount)}</b><span>Check-ins</span></div>
            <div class="stat"><b>${faceFor(s.averageMood)} ${esc(s.averageMood.toFixed(1))}</b><span>Average mood</span></div>
            ${s.bestDay ? `<div class="stat"><b>${esc(fmtDate(s.bestDay))}</b><span>Best day</span></div>` : ""}
            ${s.hardestDay ? `<div class="stat"><b>${esc(fmtDate(s.hardestDay))}</b><span>Hardest day</span></div>` : ""}
        </div>
        <div class="summary-msg">${esc(s.message)}</div>`;
    if (list.length > 1) {
        html += '<div class="sub" style="margin:10px 0 2px">Earlier weeks</div>';
        html += list.slice(1).map(o => `
            <div class="old-summary">${esc(fmtDate(o.weekStart))} to ${esc(fmtDate(o.weekEnd))}:
                ${faceFor(o.averageMood)} average ${esc(o.averageMood.toFixed(1))} from ${esc(o.entryCount)} check-ins</div>`).join("");
    }
    box.innerHTML = html;
}

function generateSummary() {
    const err = document.getElementById("summaryError");
    err.textContent = "";
    authFetch(API + "/api/summaries/generate-current-week", { method: "POST" })
        .then(toResult)
        .then(({ ok, body }) => {
            if (ok) { toast("Summary updated"); loadSummaries(); }
            else err.textContent = body.message || "Could not build the summary.";
        })
        .catch(() => err.textContent = "Could not reach the server.");
}

// ─────────────── chat ───────────────

function initChat() {
    authGuard();
    const form = document.getElementById("chatForm");
    const input = document.getElementById("chatInput");

    addBot({ reply: "Hi " + (getSession().name || "there") + ", I’m Calm Connect. I can listen, share simple wellness tips, and point you to help if you need it. How are you feeling today?", tips: [], crisis: false, helplines: [] });

    document.querySelectorAll(".chip").forEach(c => {
        c.onclick = () => send(c.dataset.text);
    });

    form.addEventListener("submit", e => {
        e.preventDefault();
        const text = input.value.trim();
        if (text) send(text);
    });
}

const sleep = ms => new Promise(r => setTimeout(r, ms));

function scrollChat() {
    const m = document.getElementById("messages");
    m.scrollTop = m.scrollHeight;
}

function addMe(text) {
    const div = document.createElement("div");
    div.className = "bubble me";
    div.textContent = text;          // textContent, so user text can never run as HTML
    document.getElementById("messages").appendChild(div);
    scrollChat();
}

function addBot(data) {
    const div = document.createElement("div");
    div.className = "bubble bot";
    let html = `<div>${esc(data.reply)}</div>`;
    if (data.crisis && data.helplines && data.helplines.length) {
        html += `<div class="crisis-card">${helplineHtml(data.helplines)}</div>`;
    }
    if (data.tips && data.tips.length) {
        html += `<div class="tips"><b>Try one of these</b><ul>${data.tips.map(t => `<li>${esc(t)}</li>`).join("")}</ul></div>`;
    }
    div.innerHTML = html;
    document.getElementById("messages").appendChild(div);
    scrollChat();
}

async function send(text) {
    const input = document.getElementById("chatInput");
    const sendBtn = document.getElementById("sendBtn");
    input.value = "";
    input.disabled = true; sendBtn.disabled = true;

    addMe(text);

    // typing indicator
    const typing = document.createElement("div");
    typing.className = "bubble bot typing";
    typing.innerHTML = "<span></span><span></span><span></span>";
    document.getElementById("messages").appendChild(typing);
    scrollChat();

    try {
        // wait for the answer AND at least 600 ms so the reply doesn't feel abrupt
        const [res] = await Promise.all([
            authFetch(API + "/api/chat", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ message: text })
            }),
            sleep(600)
        ]);
        const result = await toResult(res);
        typing.remove();
        if (result.ok) {
            addBot(result.body);
        } else {
            addBot({ reply: result.body.message || "Sorry, I couldn’t answer that. Please try again.", tips: [], crisis: false, helplines: [] });
        }
    } catch (e) {
        typing.remove();
        addBot({ reply: "I couldn’t reach the server. Please try again in a moment.", tips: [], crisis: false, helplines: [] });
    } finally {
        input.disabled = false; sendBtn.disabled = false;
        input.focus();
    }
}


// ─────────────── resources page ───────────────

// Only ever link to https:// addresses, so a typo or bad entry in resources-data.js cannot create a harmful link
function safeUrl(u) {
    return typeof u === "string" && /^https:\/\//i.test(u) ? u : null;
}

function initResources() {
    // The top bar depends on whether someone is logged in (the page is open to everyone)
    const auth = document.getElementById("navAuth");
    if (sessionStorage.getItem("token")) {
        auth.innerHTML = '<a href="dashboard.html">Dashboard</a><a href="chat.html">Chat</a>';
        const out = document.createElement("button");
        out.type = "button";
        out.textContent = "Log out";
        out.onclick = logout;
        auth.appendChild(out);
    } else {
        auth.innerHTML = '<a href="login.html">Log in</a>';
    }

    loadHelplines().then(list => { document.getElementById("urgentList").innerHTML = helplineHtml(list); });

    const CATEGORY = { breathing: "Breathing", calm: "Calm down", sleep: "Sleep" };
    const link = (href, text, ghost) =>
        `<a class="btn${ghost ? " ghost" : ""}" href="${esc(href)}" target="_blank" rel="noopener noreferrer">${esc(text)}</a>`;

    // videos
    document.getElementById("videoGrid").innerHTML = RESOURCES.videos.map(v => {
        const href = safeUrl(v.url) || (v.query ? "https://www.youtube.com/results?search_query=" + encodeURIComponent(v.query) : null);
        return `
        <div class="card res-card" data-cat="${esc(v.category)}">
            <span class="tag">${esc(CATEGORY[v.category] || "Video")} · ${esc(v.language || "English")}</span>
            <h2>${esc(v.title)}</h2>
            <p class="sub">${esc(v.about)}</p>
            <div class="actions">${href ? link(href, safeUrl(v.url) ? "▶ Watch on YouTube" : "▶ Find on YouTube") : ""}</div>
        </div>`;
    }).join("");

    // apps
    document.getElementById("appGrid").innerHTML = RESOURCES.apps.map(a => {
        const href = safeUrl(a.url);
        return `
        <div class="card res-card" data-cat="apps">
            <span class="tag">App · ${esc(a.cost)}</span>
            <h2>${esc(a.name)}</h2>
            <p class="sub">${esc(a.about)}</p>
            <div class="meta">${esc(a.platforms)}</div>
            <div class="actions">${href ? link(href, "Visit website", true) : ""}</div>
        </div>`;
    }).join("");

    // professionals and helplines
    document.getElementById("proGrid").innerHTML = RESOURCES.professionals.map(p => {
        const href = safeUrl(p.url);
        const phone = p.phone ? String(p.phone).replace(/[^+\d]/g, "") : "";
        return `
        <div class="card res-card" data-cat="professionals">
            <span class="tag">${esc(p.type)}</span>
            <h2>${esc(p.name)}</h2>
            <p class="sub">${esc(p.about)}</p>
            <div class="meta">Cost: ${esc(p.cost)}</div>
            <div class="actions">
                ${phone ? `<a class="btn" href="tel:${esc(phone)}">Call ${esc(p.phone)}</a>` : ""}
                ${href ? link(href, "Visit website", true) : ""}
            </div>
        </div>`;
    }).join("");

    document.getElementById("tipList").innerHTML = RESOURCES.tips.map(t => `<li>${esc(t)}</li>`).join("");
    document.getElementById("disclaimer").innerHTML =
        "These links open other websites. Calm Connect does not own, run or earn anything from them. " +
        "Prices and availability change, and this list was last checked in " + esc(RESOURCES.checked) + ". " +
        "None of this is medical advice or a replacement for a doctor or counsellor.";

    // filter buttons: show only the cards of the chosen kind, and hide a section that has nothing left
    const chips = document.querySelectorAll("#filters .chip");
    chips.forEach(chip => {
        chip.onclick = () => {
            chips.forEach(c => c.classList.remove("active"));
            chip.classList.add("active");
            const wanted = chip.dataset.filter;
            document.querySelectorAll("#resList .res-card").forEach(card => {
                card.classList.toggle("hidden-card", wanted !== "all" && card.dataset.cat !== wanted);
            });
            document.querySelectorAll("#resList section").forEach(sec => {
                const visible = sec.querySelectorAll(".res-card:not(.hidden-card)").length > 0;
                sec.style.display = visible ? "" : "none";
            });
        };
    });
}
