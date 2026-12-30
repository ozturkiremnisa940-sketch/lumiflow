const ANIMALS = [
  { id: "FOX", name: "Tilki", emoji: "🦊" },
  { id: "MONKEY", name: "Maymun", emoji: "🐒" },
  { id: "BEAR", name: "Ayı", emoji: "🐻" },
  { id: "SQUIRREL", name: "Sincap", emoji: "🐿️" },
  { id: "PANDA", name: "Panda", emoji: "🐼" },
  { id: "RABBIT", name: "Tavşan", emoji: "🐰" },
];

const THEMES = [
  { id: "LAVENDER_ROOM", name: "Lavanta Oda", emoji: "🏡" },
  { id: "FOREST_CABIN", name: "Orman Kulübesi", emoji: "🌲" },
  { id: "CLOUD_TERRACE", name: "Bulut Terası", emoji: "☁️" },
  { id: "FLOWER_GARDEN", name: "Çiçek Bahçesi", emoji: "🌸" },
];

const DECORS = [
  { id: "LAMP", name: "Yıldız Lamba", emoji: "💡" },
  { id: "PLANT", name: "Bambu Saksı", emoji: "🪴" },
  { id: "CUSHION", name: "Pofuduk Minder", emoji: "🛋️" },
  { id: "BOOKSHELF", name: "Mini Kitaplık", emoji: "📚" },
  { id: "FAIRY_LIGHTS", name: "Peri Işıkları", emoji: "✨" },
];

const FOODS = {
  BAMBOO: { name: "Taze Bambu", emoji: "🎋", hunger: 20, happiness: 12, xp: 15 },
  APPLE: { name: "Kırmızı Elma", emoji: "🍎", hunger: 30, happiness: 20, xp: 25 },
  GOLDEN_STRAWBERRY: { name: "Altın Çilek", emoji: "🍓", hunger: 45, happiness: 30, xp: 45 },
};

const RHYTHM_MODES = {
  GENTLE: {
    title: "Yumuşak Mod · 15 / 5",
    minutes: 15,
    advice: "Bugün enerjin biraz düşük olabilir ve bu tamamen normal. Kendini zorlamadan 15 dakikalık nazik adımlarla ilerleyelim.",
  },
  BALANCED: {
    title: "Dengeli Ritim · 25 / 5",
    minutes: 25,
    advice: "Zihnin dengeli bir akışa hazır! 25 dakikalık sakin bir blok ve ardından 5 dakikalık tazeleyici mola harika gider.",
  },
  DEEP_FLOW: {
    title: "Derin Akış · 45 / 10",
    minutes: 45,
    advice: "Enerjin ve odağın ışıldıyor! 45 dakikalık derin akış bloğuna geçelim, arada 20-20-20 göz molalarını unutmayalım.",
  },
};

const MICRO_BREAKS = {
  BREATHING: {
    title: "4-7-8 Sakin Nefes",
    emoji: "🌬️",
    seconds: 45,
    sub: "4 sn burundan al · 7 sn tut · 8 sn yavaşça ver",
    steps: [
      "Burundan 4 saniye yumuşakça nefes al",
      "Nefesini 7 saniye rahatça tut",
      "Ağızdan 8 saniye yavaşça bırak",
    ],
  },
  STRETCH: {
    title: "Omuz & Boyun Gevşetme",
    emoji: "🧘",
    seconds: 60,
    sub: "Omuzları geriye yuvarla, boynu nazikçe esnet",
    steps: [
      "Başını sağ omzuna doğru nazikçe eğ ve nefes al",
      "Başını sol omzuna doğru yumuşakça esnet",
      "Omuzlarını geriye doğru yavaşça 5 kez yuvarla",
      "Kollarını yukarı uzatıp sırtını ferahlat",
    ],
  },
  EYE_REST: {
    title: "Uzak Nokta Göz Dinlendirme",
    emoji: "👀",
    seconds: 45,
    sub: "Ekrandan uzaklaş, en az 6 metre uzağa odaklan",
    steps: [
      "Ekrandan başını kaldır ve pencereye/uzağa bak",
      "Gözlerini birkaç kez yavaşça kırp ve nemlendir",
      "Uzak bir noktaya odaklanarak göz kaslarını gevşet",
    ],
  },
};

const BADGES = [
  { id: "first_focus", emoji: "🌱", title: "İlk Adım", desc: "İlk odak seansını tamamla", check: (s) => s.sessionsCompleted >= 1 },
  { id: "focus_60", emoji: "⏱️", title: "1 Saat Akış", desc: "Toplam 60 dakika odaklan", check: (s) => s.totalFocusMinutes >= 60 },
  { id: "break_keeper", emoji: "🌬️", title: "Mola Dostu", desc: "En az 3 mikro mola tamamla", check: (s) => s.breaksCompleted >= 3 },
  { id: "lumi_lv3", emoji: "✨", title: "Parlayan Lumi", desc: "Lumi'yi 3. seviyeye çıkar", check: (s) => Math.floor(s.xp / 100) + 1 >= 3 },
];

const STORAGE_KEY = "lumiflow_web_state_v1";

function loadState() {
  const defaults = {
    activeTab: "HOME",
    animal: "FOX",
    petName: "Lumi",
    homeTheme: "LAVENDER_ROOM",
    decorItems: ["LAMP", "PLANT"],
    hunger: 80,
    happiness: 85,
    xp: 0,
    streak: 1,
    totalFocusMinutes: 0,
    todayFocusMinutes: 0,
    dailyGoalHours: 2,
    sessionsCompleted: 0,
    breaksCompleted: 0,
    rhythmMode: "BALANCED",
    focusGoal: "",
    energyScore: 3,
    focusScore: 3,
    taskFilter: "ALL",
    tasks: [
      { id: 1, text: "Günün en önemli 1 işini belirle", done: false },
      { id: 2, text: "25 dakikalık ilk sakin odak bloğunu başlat", done: false },
    ],
  };

  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaults;
    return { ...defaults, ...JSON.parse(raw) };
  } catch {
    return defaults;
  }
}

let state = loadState();
let timerSeconds = RHYTHM_MODES[state.rhythmMode].minutes * 60;
let timerInterval = null;
let breakInterval = null;
let breakSecondsLeft = 0;

function saveState() {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
}

function showSnackbar(msg) {
  const el = document.getElementById("snackbar");
  el.textContent = msg;
  el.classList.remove("hidden");
  clearTimeout(showSnackbar._t);
  showSnackbar._t = setTimeout(() => el.classList.add("hidden"), 2800);
}

function updateGreeting() {
  const hour = new Date().getHours();
  let slot = "Gece";
  let greeting = "İyi geceler!";
  if (hour >= 5 && hour <= 11) { slot = "Sabah"; greeting = "Günaydın!"; }
  else if (hour >= 12 && hour <= 16) { slot = "Öğleden Sonra"; greeting = "İyi günler!"; }
  else if (hour >= 17 && hour <= 21) { slot = "Akşam"; greeting = "İyi akşamlar!"; }

  document.getElementById("greeting-title").textContent = `${greeting} ${state.petName} hazır.`;
  document.getElementById("time-slot-label").textContent = `${slot} ritmi · Sakin ve dengeli ilerleyelim.`;
}

function switchTab(tabId) {
  state.activeTab = tabId;
  saveState();
  document.querySelectorAll(".tab-panel").forEach((p) => p.classList.remove("active"));
  document.getElementById(`tab-${tabId}`).classList.add("active");
  document.querySelectorAll(".nav-btn").forEach((b) => {
    b.classList.toggle("active", b.dataset.tab === tabId);
  });
}

function renderPickers() {
  const animalPicker = document.getElementById("animal-picker");
  animalPicker.innerHTML = ANIMALS.map((a) => `
    <button class="chip-btn chip-btn-3d ${state.animal === a.id ? "active" : ""}" data-animal="${a.id}">
      <span class="mini-mascot-icon">${renderMascot3DSvg(a.id, "CALM", "pick")}</span>
      <span>${a.name}</span>
    </button>
  `).join("");

  const themePicker = document.getElementById("theme-picker");
  themePicker.innerHTML = THEMES.map((t) => `
    <button class="chip-btn ${state.homeTheme === t.id ? "active" : ""}" data-theme="${t.id}">
      ${t.emoji} ${t.name}
    </button>
  `).join("");

  const decorPicker = document.getElementById("decor-picker");
  decorPicker.innerHTML = DECORS.map((d) => `
    <button class="chip-btn ${state.decorItems.includes(d.id) ? "active" : ""}" data-decor="${d.id}">
      ${d.emoji} ${d.name}
    </button>
  `).join("");
}

function renderMascot() {
  const theme = THEMES.find((t) => t.id === state.homeTheme) || THEMES[0];
  const level = Math.floor(state.xp / 100) + 1;
  const xpInLevel = state.xp % 100;

  document.getElementById("mascot-3d-host").innerHTML = renderMascot3DSvg(
    state.animal,
    state.currentMood || "CALM",
    "stage"
  );
  document.getElementById("brand-badge").innerHTML = renderMascot3DSvg(
    state.animal,
    "HAPPY",
    "brand"
  );
  document.getElementById("mascot-name-display").textContent = state.petName;
  document.getElementById("mascot-level-tag").textContent = `Sv. ${level}`;
  document.getElementById("home-theme-badge").textContent = `${theme.emoji} ${theme.name}`;

  document.getElementById("decor-strip").innerHTML = state.decorItems
    .map((id) => DECORS.find((d) => d.id === id)?.emoji || "")
    .join(" ");

  document.getElementById("hunger-val").textContent = `${state.hunger}%`;
  document.getElementById("hunger-bar").style.width = `${state.hunger}%`;
  document.getElementById("happiness-val").textContent = `${state.happiness}%`;
  document.getElementById("happiness-bar").style.width = `${state.happiness}%`;
  document.getElementById("xp-val").textContent = `${xpInLevel} / 100`;
  document.getElementById("xp-bar").style.width = `${xpInLevel}%`;

  document.getElementById("rail-level").textContent = level;
  document.getElementById("rail-xp").textContent = `${state.xp} XP`;
  document.getElementById("top-streak").textContent = state.streak;
  document.getElementById("top-focus-mins").textContent = state.todayFocusMinutes;
  document.getElementById("pet-name-input").value = state.petName;
}

function renderTimer() {
  const mins = String(Math.floor(timerSeconds / 60)).padStart(2, "0");
  const secs = String(timerSeconds % 60).padStart(2, "0");
  document.getElementById("timer-display").textContent = `${mins}:${secs}`;
  document.getElementById("rhythm-badge").textContent = RHYTHM_MODES[state.rhythmMode].title;
  document.getElementById("focus-goal-input").value = state.focusGoal;
  document.getElementById("btn-timer-toggle").textContent = timerInterval ? "⏸ Duraklat" : "▶ Başlat";
  document.getElementById("timer-status-text").textContent = timerInterval
    ? "Odak akışı devam ediyor..."
    : "Hazır — Başlamak için dokun";

  document.querySelectorAll(".rhythm-btn").forEach((b) => {
    b.classList.toggle("active", b.dataset.mode === state.rhythmMode);
  });
}

function renderCheckIn() {
  document.getElementById("energy-val-label").textContent = `${state.energyScore} / 5`;
  document.getElementById("focus-val-label").textContent = `${state.focusScore} / 5`;
  document.getElementById("energy-scale").innerHTML = [1, 2, 3, 4, 5]
    .map((n) => `<button class="scale-btn ${state.energyScore === n ? "active" : ""}" data-energy="${n}">${n}</button>`)
    .join("");
  document.getElementById("focus-scale").innerHTML = [1, 2, 3, 4, 5]
    .map((n) => `<button class="scale-btn ${state.focusScore === n ? "active" : ""}" data-focus="${n}">${n}</button>`)
    .join("");
  document.getElementById("lumi-advice-box").textContent = RHYTHM_MODES[state.rhythmMode].advice;
}

function renderTasks() {
  const list = document.getElementById("task-list");
  const filtered = state.tasks.filter((t) => {
    if (state.taskFilter === "ACTIVE") return !t.done;
    if (state.taskFilter === "DONE") return t.done;
    return true;
  });

  if (filtered.length === 0) {
    list.innerHTML = `<li class="task-item"><span class="task-text" style="color: var(--muted-plum)">Bu filtrede görev yok.</span></li>`;
  } else {
    list.innerHTML = filtered.map((t) => `
      <li class="task-item ${t.done ? "done" : ""}">
        <input type="checkbox" data-toggle-task="${t.id}" ${t.done ? "checked" : ""} />
        <span class="task-text">${escapeHtml(t.text)}</span>
        <button class="btn-link" data-goal-task="${t.id}" title="Odak hedefi yap">🎯</button>
        <button class="btn-link" data-del-task="${t.id}" title="Sil">🗑️</button>
      </li>
    `).join("");
  }

  document.querySelectorAll("#task-filters .chip-btn").forEach((b) => {
    b.classList.toggle("active", b.dataset.filter === state.taskFilter);
  });

  const goalMins = state.dailyGoalHours * 60;
  const pct = Math.min(100, Math.round((state.todayFocusMinutes / goalMins) * 100));
  document.getElementById("daily-goal-text").textContent = `${state.todayFocusMinutes} / ${goalMins} dk`;
  document.getElementById("daily-goal-bar").style.width = `${pct}%`;

  document.querySelectorAll("#goal-hours-row .scale-btn").forEach((b) => {
    b.classList.toggle("active", Number(b.dataset.hours) === state.dailyGoalHours);
  });
}

function renderTrends() {
  const level = Math.floor(state.xp / 100) + 1;
  document.getElementById("trend-total-mins").textContent = `${state.totalFocusMinutes} dk`;
  document.getElementById("trend-sessions").textContent = state.sessionsCompleted;
  document.getElementById("trend-breaks").textContent = state.breaksCompleted;
  document.getElementById("trend-level").textContent = `Sv. ${level}`;

  document.getElementById("badges-grid").innerHTML = BADGES.map((b) => {
    const unlocked = b.check(state);
    return `
      <div class="badge-card ${unlocked ? "unlocked" : ""}">
        <div class="badge-emoji">${b.emoji}</div>
        <div class="badge-title">${b.title}</div>
        <div class="badge-desc">${b.desc}</div>
      </div>
    `;
  }).join("");
}

function renderAll() {
  updateGreeting();
  renderPickers();
  renderMascot();
  renderTimer();
  renderCheckIn();
  renderTasks();
  renderTrends();
}

function escapeHtml(str) {
  return str.replace(/[&<>"']/g, (m) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[m]));
}

function completeFocusSession(minutesAwarded) {
  clearInterval(timerInterval);
  timerInterval = null;
  const mins = Math.max(1, minutesAwarded);
  state.todayFocusMinutes += mins;
  state.totalFocusMinutes += mins;
  state.sessionsCompleted += 1;
  state.xp += mins * 2;
  state.happiness = Math.min(100, state.happiness + 8);
  timerSeconds = RHYTHM_MODES[state.rhythmMode].minutes * 60;
  saveState();
  renderAll();
  showSnackbar(`Harika! ${mins} dk odak tamamlandı (+${mins * 2} XP) 🎉`);
}

function openBreakOverlay(typeKey) {
  const br = MICRO_BREAKS[typeKey];
  if (!br) return;
  clearInterval(breakInterval);
  breakSecondsLeft = br.seconds;

  document.getElementById("overlay-break-emoji").textContent = br.emoji;
  document.getElementById("overlay-break-title").textContent = br.title;
  document.getElementById("overlay-break-sub").textContent = br.sub;
  document.getElementById("break-overlay").classList.remove("hidden");

  const updateBreakView = () => {
    const m = String(Math.floor(breakSecondsLeft / 60)).padStart(2, "0");
    const s = String(breakSecondsLeft % 60).padStart(2, "0");
    document.getElementById("overlay-break-timer").textContent = `${m}:${s}`;
    const stepIdx = Math.floor(((br.seconds - breakSecondsLeft) / 10)) % br.steps.length;
    document.getElementById("overlay-break-step").textContent = br.steps[stepIdx];
  };

  updateBreakView();
  breakInterval = setInterval(() => {
    breakSecondsLeft -= 1;
    if (breakSecondsLeft <= 0) {
      finishBreak();
    } else {
      updateBreakView();
    }
  }, 1000);
}

function finishBreak() {
  clearInterval(breakInterval);
  breakInterval = null;
  document.getElementById("break-overlay").classList.add("hidden");
  state.breaksCompleted += 1;
  state.xp += 10;
  state.happiness = Math.min(100, state.happiness + 5);
  saveState();
  renderAll();
  showSnackbar("Mola tamamlandı! Zihnin tazelendi (+10 XP) 🌬️");
}

// Event Listeners
document.querySelectorAll(".nav-btn").forEach((btn) => {
  btn.addEventListener("click", () => switchTab(btn.dataset.tab));
});

document.getElementById("btn-quick-focus").addEventListener("click", () => switchTab("FOCUS"));

const petHandler = () => {
  state.happiness = Math.min(100, state.happiness + 5);
  state.xp += 5;
  state.currentMood = "CELEBRATE";
  document.getElementById("mascot-bubble").textContent = `${state.petName} çok mutlu oldu! 💜 (+5 XP)`;
  const avatar = document.getElementById("mascot-avatar-btn");
  avatar.classList.remove("bounce");
  void avatar.offsetWidth;
  avatar.classList.add("bounce");
  saveState();
  renderMascot();
  renderTrends();
  clearTimeout(petHandler._t);
  petHandler._t = setTimeout(() => {
    state.currentMood = "CALM";
    renderMascot();
  }, 1800);
};

document.getElementById("mascot-avatar-btn").addEventListener("click", petHandler);
document.getElementById("btn-pet-lumi").addEventListener("click", petHandler);

document.getElementById("btn-spin-lumi").addEventListener("click", () => {
  const avatar = document.getElementById("mascot-avatar-btn");
  avatar.classList.add("spin");
  setTimeout(() => avatar.classList.remove("spin"), 500);
});

document.querySelectorAll(".food-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    const f = FOODS[btn.dataset.food];
    state.hunger = Math.min(100, state.hunger + f.hunger);
    state.happiness = Math.min(100, state.happiness + f.happiness);
    state.xp += f.xp;
    state.currentMood = "EATING";
    document.getElementById("mascot-bubble").textContent = `${f.emoji} ${f.name} nefis! (+${f.xp} XP)`;
    const avatar = document.getElementById("mascot-avatar-btn");
    avatar.classList.remove("bounce");
    void avatar.offsetWidth;
    avatar.classList.add("bounce");
    saveState();
    renderMascot();
    renderTrends();
    showSnackbar(`${state.petName} beslendi: ${f.name}`);
    clearTimeout(renderMascot._eatT);
    renderMascot._eatT = setTimeout(() => {
      state.currentMood = "CALM";
      renderMascot();
    }, 1800);
  });
});

document.getElementById("btn-save-name").addEventListener("click", () => {
  const val = document.getElementById("pet-name-input").value.trim();
  if (!val) return;
  state.petName = val;
  saveState();
  renderMascot();
  updateGreeting();
  showSnackbar(`Maskot adı "${val}" olarak güncellendi.`);
});

document.getElementById("animal-picker").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-animal]");
  if (!btn) return;
  state.animal = btn.dataset.animal;
  saveState();
  renderPickers();
  renderMascot();
});

document.getElementById("theme-picker").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-theme]");
  if (!btn) return;
  state.homeTheme = btn.dataset.theme;
  saveState();
  renderPickers();
  renderMascot();
});

document.getElementById("decor-picker").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-decor]");
  if (!btn) return;
  const id = btn.dataset.decor;
  if (state.decorItems.includes(id)) {
    state.decorItems = state.decorItems.filter((x) => x !== id);
  } else {
    state.decorItems.push(id);
  }
  saveState();
  renderPickers();
  renderMascot();
});

// Timer events
document.getElementById("btn-timer-toggle").addEventListener("click", () => {
  if (timerInterval) {
    clearInterval(timerInterval);
    timerInterval = null;
  } else {
    timerInterval = setInterval(() => {
      timerSeconds -= 1;
      if (timerSeconds <= 0) {
        completeFocusSession(RHYTHM_MODES[state.rhythmMode].minutes);
      } else {
        renderTimer();
      }
    }, 1000);
  }
  renderTimer();
});

document.getElementById("btn-timer-reset").addEventListener("click", () => {
  clearInterval(timerInterval);
  timerInterval = null;
  timerSeconds = RHYTHM_MODES[state.rhythmMode].minutes * 60;
  renderTimer();
});

document.getElementById("btn-timer-complete").addEventListener("click", () => {
  completeFocusSession(RHYTHM_MODES[state.rhythmMode].minutes);
});

document.getElementById("rhythm-modes").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-mode]");
  if (!btn) return;
  clearInterval(timerInterval);
  timerInterval = null;
  state.rhythmMode = btn.dataset.mode;
  timerSeconds = RHYTHM_MODES[state.rhythmMode].minutes * 60;
  document.getElementById("custom-mins-input").value = RHYTHM_MODES[state.rhythmMode].minutes;
  saveState();
  renderTimer();
  renderCheckIn();
});

document.getElementById("btn-apply-custom-mins").addEventListener("click", () => {
  const mins = Math.max(1, Math.min(120, Number(document.getElementById("custom-mins-input").value) || 25));
  clearInterval(timerInterval);
  timerInterval = null;
  timerSeconds = mins * 60;
  renderTimer();
  showSnackbar(`Süre ${mins} dakika olarak ayarlandı.`);
});

document.getElementById("focus-goal-input").addEventListener("input", (e) => {
  state.focusGoal = e.target.value;
  saveState();
});

document.getElementById("btn-eye-rest-2020").addEventListener("click", () => openBreakOverlay("EYE_REST"));

// Check-In events
document.getElementById("energy-scale").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-energy]");
  if (!btn) return;
  state.energyScore = Number(btn.dataset.energy);
  saveState();
  renderCheckIn();
});

document.getElementById("focus-scale").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-focus]");
  if (!btn) return;
  state.focusScore = Number(btn.dataset.focus);
  saveState();
  renderCheckIn();
});

document.getElementById("btn-submit-checkin").addEventListener("click", () => {
  let rec = "BALANCED";
  if (state.energyScore <= 2 || state.focusScore <= 2) rec = "GENTLE";
  else if (state.energyScore >= 4 && state.focusScore >= 4) rec = "DEEP_FLOW";

  state.rhythmMode = rec;
  clearInterval(timerInterval);
  timerInterval = null;
  timerSeconds = RHYTHM_MODES[rec].minutes * 60;
  saveState();
  renderTimer();
  renderCheckIn();
  showSnackbar(`Önerilen ritim uygulandı: ${RHYTHM_MODES[rec].title}`);
});

// Breaks events
document.querySelectorAll("[data-break]").forEach((btn) => {
  btn.addEventListener("click", () => openBreakOverlay(btn.dataset.break));
});
document.getElementById("btn-finish-break-early").addEventListener("click", finishBreak);
document.getElementById("btn-close-break").addEventListener("click", () => {
  clearInterval(breakInterval);
  breakInterval = null;
  document.getElementById("break-overlay").classList.add("hidden");
});

// Tasks events
document.getElementById("task-form").addEventListener("submit", (e) => {
  e.preventDefault();
  const input = document.getElementById("new-task-input");
  const text = input.value.trim();
  if (!text) return;
  state.tasks.unshift({ id: Date.now(), text, done: false });
  input.value = "";
  saveState();
  renderTasks();
});

document.getElementById("task-list").addEventListener("click", (e) => {
  const toggleEl = e.target.closest("[data-toggle-task]");
  if (toggleEl) {
    const id = Number(toggleEl.dataset.toggleTask);
    const task = state.tasks.find((t) => t.id === id);
    if (task) {
      task.done = !task.done;
      if (task.done) state.xp += 10;
      saveState();
      renderAll();
    }
    return;
  }

  const delEl = e.target.closest("[data-del-task]");
  if (delEl) {
    const id = Number(delEl.dataset.delTask);
    state.tasks = state.tasks.filter((t) => t.id !== id);
    saveState();
    renderTasks();
    return;
  }

  const goalEl = e.target.closest("[data-goal-task]");
  if (goalEl) {
    const id = Number(goalEl.dataset.goalTask);
    const task = state.tasks.find((t) => t.id === id);
    if (task) {
      state.focusGoal = task.text;
      saveState();
      switchTab("FOCUS");
      renderTimer();
      showSnackbar("Görev odak hedefi olarak seçildi 🎯");
    }
  }
});

document.getElementById("task-filters").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-filter]");
  if (!btn) return;
  state.taskFilter = btn.dataset.filter;
  saveState();
  renderTasks();
});

document.getElementById("btn-clear-done").addEventListener("click", () => {
  state.tasks = state.tasks.filter((t) => !t.done);
  saveState();
  renderTasks();
});

document.getElementById("goal-hours-row").addEventListener("click", (e) => {
  const btn = e.target.closest("[data-hours]");
  if (!btn) return;
  state.dailyGoalHours = Number(btn.dataset.hours);
  saveState();
  renderTasks();
});

// Initialize
switchTab(state.activeTab);
renderAll();
