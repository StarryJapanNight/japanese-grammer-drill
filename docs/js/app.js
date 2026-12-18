import {
  FORM_BY_ID,
  GRAMMAR_FORMS,
  JLPT_LEVELS,
  JLPT_LEVEL_INFO,
  VOCAB_WORDS,
  WORD_TYPE_LABELS,
  WORD_TYPES,
} from "./catalog.js";
import {
  canConjugate,
  conjugate,
  evaluateAnswer,
  generateDrill,
  sentencePrefix,
} from "./conjugation-engine.js";

const STORAGE_THEME = "bunpou_drill_theme_v1";
const STORAGE_STATS = "bunpou_drill_stats_v1";
const STORAGE_SETTINGS = "bunpou_drill_settings_v1";

function esc(str) {
  return String(str ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

function defaultStats() {
  return {
    totalAttempts: 0,
    totalCorrect: 0,
    currentStreak: 0,
    bestStreak: 0,
    formProgress: {},
  };
}

function loadStats() {
  try {
    const raw = localStorage.getItem(STORAGE_STATS);
    if (!raw) return defaultStats();
    const parsed = JSON.parse(raw);
    return {
      totalAttempts: Number(parsed.totalAttempts) || 0,
      totalCorrect: Number(parsed.totalCorrect) || 0,
      currentStreak: Number(parsed.currentStreak) || 0,
      bestStreak: Number(parsed.bestStreak) || 0,
      formProgress: parsed.formProgress && typeof parsed.formProgress === "object" ? parsed.formProgress : {},
    };
  } catch {
    return defaultStats();
  }
}

function saveStats(stats) {
  try {
    localStorage.setItem(STORAGE_STATS, JSON.stringify(stats));
  } catch {
    // Ignore quota errors in private browsing
  }
}

function defaultSettings() {
  return {
    selectedLevels: new Set(JLPT_LEVELS.map((l) => l.id)),
    selectedWordTypes: new Set(WORD_TYPES.map((w) => w.id)),
    selectedFormIds: new Set(),
    questionCount: 15,
    showKanji: true,
    showFurigana: true,
    weakSpotsOnly: false,
  };
}

function loadSettings() {
  const base = defaultSettings();
  try {
    const raw = localStorage.getItem(STORAGE_SETTINGS);
    if (!raw) return base;
    const p = JSON.parse(raw);
    if (Array.isArray(p.selectedLevels) && p.selectedLevels.length > 0) base.selectedLevels = new Set(p.selectedLevels);
    if (Array.isArray(p.selectedWordTypes) && p.selectedWordTypes.length > 0) base.selectedWordTypes = new Set(p.selectedWordTypes);
    if (Array.isArray(p.selectedFormIds)) base.selectedFormIds = new Set(p.selectedFormIds);
    if (typeof p.questionCount === "number") base.questionCount = p.questionCount;
    if (typeof p.showKanji === "boolean") base.showKanji = p.showKanji;
    if (typeof p.showFurigana === "boolean") base.showFurigana = p.showFurigana;
  } catch {
    // Keep defaults
  }
  return base;
}

function saveSettings(settings) {
  try {
    localStorage.setItem(
      STORAGE_SETTINGS,
      JSON.stringify({
        selectedLevels: [...settings.selectedLevels],
        selectedWordTypes: [...settings.selectedWordTypes],
        selectedFormIds: [...settings.selectedFormIds],
        questionCount: settings.questionCount,
        showKanji: settings.showKanji,
        showFurigana: settings.showFurigana,
      }),
    );
  } catch {
    // Ignore
  }
}

function getWeakForms(stats, limit = 8) {
  return Object.entries(stats.formProgress)
    .map(([formId, fp]) => ({
      formId,
      attempts: fp.attempts || 0,
      correct: fp.correct || 0,
      accuracyPercent: fp.attempts > 0 ? Math.floor((fp.correct * 100) / fp.attempts) : 0,
    }))
    .filter((fp) => fp.attempts > 0 && fp.accuracyPercent < 85)
    .sort((a, b) => a.accuracyPercent - b.accuracyPercent || b.attempts - a.attempts)
    .slice(0, limit);
}

const state = {
  tab: "home", // "home" | "reference" | "stats"
  theme: localStorage.getItem(STORAGE_THEME) || "light",
  isOnline: navigator.onLine,
  settings: loadSettings(),
  stats: loadStats(),
  reference: {
    subTab: 0, // 0 = Grammar, 1 = Word Charts
    query: "",
    level: null,
  },
  quiz: null, // null or { settings, items, index, userInput, showHint, evaluation, correctCount, attemptedCount, streak, bestStreak, missed, isFinished }
  modal: null,
};

function applyTheme() {
  document.documentElement.setAttribute("data-theme", state.theme === "dark" ? "dark" : "light");
  const meta = document.getElementById("meta-theme-color");
  if (meta) meta.setAttribute("content", state.theme === "dark" ? "#12151A" : "#1D436B");
}

function toggleTheme() {
  state.theme = state.theme === "dark" ? "light" : "dark";
  try {
    localStorage.setItem(STORAGE_THEME, state.theme);
  } catch {
    // Ignore
  }
  applyTheme();
  render();
}

function startQuiz(overrideSettings) {
  const drillSettings = {
    selectedLevels: new Set(overrideSettings.selectedLevels),
    selectedWordTypes: new Set(overrideSettings.selectedWordTypes),
    selectedFormIds: new Set(overrideSettings.selectedFormIds),
    questionCount: overrideSettings.questionCount,
    showKanji: overrideSettings.showKanji,
    showFurigana: overrideSettings.showFurigana,
    weakSpotsOnly: Boolean(overrideSettings.weakSpotsOnly),
  };
  const weakIds = new Set(getWeakForms(state.stats).map((w) => w.formId));
  const items = generateDrill(drillSettings, weakIds);
  const firstPrefill = items[0] ? sentencePrefix(items[0].word, drillSettings.showKanji) : "";
  state.quiz = {
    settings: drillSettings,
    items,
    index: 0,
    userInput: firstPrefill,
    showHint: false,
    evaluation: null,
    correctCount: 0,
    attemptedCount: 0,
    streak: 0,
    bestStreak: 0,
    missed: [],
    isFinished: false,
  };
  render();
  focusQuizInput();
}

function focusQuizInput() {
  requestAnimationFrame(() => {
    const input = document.getElementById("quiz-input");
    if (input) {
      input.focus();
      const len = input.value.length;
      input.setSelectionRange(len, len);
    }
  });
}

function recordAttempt(formId, isCorrect) {
  const cur = state.stats;
  const nextStreak = isCorrect ? cur.currentStreak + 1 : 0;
  const prev = cur.formProgress[formId] || { attempts: 0, correct: 0 };
  cur.totalAttempts += 1;
  if (isCorrect) cur.totalCorrect += 1;
  cur.currentStreak = nextStreak;
  cur.bestStreak = Math.max(cur.bestStreak, nextStreak);
  cur.formProgress[formId] = {
    attempts: prev.attempts + 1,
    correct: prev.correct + (isCorrect ? 1 : 0),
  };
  saveStats(cur);
}

function submitQuizAnswer() {
  const q = state.quiz;
  if (!q || q.evaluation || q.isFinished) return;
  const item = q.items[q.index];
  if (!item) return;
  const prefill = sentencePrefix(item.word, q.settings.showKanji);
  if (!q.userInput.trim() || q.userInput.trim() === prefill.trim()) return;

  const evalResult = evaluateAnswer(item, q.userInput);
  recordAttempt(item.form.id, evalResult.isCorrect);

  q.evaluation = evalResult;
  q.attemptedCount += 1;
  if (evalResult.isCorrect) {
    q.correctCount += 1;
    q.streak += 1;
    q.bestStreak = Math.max(q.bestStreak, q.streak);
  } else {
    q.streak = 0;
    q.missed.push({ item, evaluation: evalResult });
  }
  render();
}

function nextQuizQuestion() {
  const q = state.quiz;
  if (!q) return;
  const nextIdx = q.index + 1;
  if (nextIdx >= q.items.length) {
    q.isFinished = true;
    q.evaluation = null;
    q.userInput = "";
    q.showHint = false;
    render();
    return;
  }
  q.index = nextIdx;
  q.evaluation = null;
  q.showHint = false;
  q.userInput = sentencePrefix(q.items[nextIdx].word, q.settings.showKanji);
  render();
  focusQuizInput();
}

function retryMissedItems() {
  const q = state.quiz;
  if (!q || q.missed.length === 0) return;
  const seen = new Set();
  const retryItems = [];
  for (const m of q.missed) {
    const key = `${m.item.word.id}_${m.item.form.id}`;
    if (!seen.has(key)) {
      seen.add(key);
      retryItems.push(m.item);
    }
  }
  const prefill = retryItems[0] ? sentencePrefix(retryItems[0].word, q.settings.showKanji) : "";
  state.quiz = {
    settings: q.settings,
    items: retryItems,
    index: 0,
    userInput: prefill,
    showHint: false,
    evaluation: null,
    correctCount: 0,
    attemptedCount: 0,
    streak: 0,
    bestStreak: 0,
    missed: [],
    isFinished: false,
  };
  render();
  focusQuizInput();
}

function renderTopBar() {
  const bar = document.getElementById("top-bar");
  if (state.quiz) {
    const q = state.quiz;
    const title = q.isFinished
      ? "Session Summary"
      : `Question ${Math.min(q.index + 1, q.items.length)} / ${q.items.length}`;
    const streakHtml = !q.isFinished && q.streak > 0
      ? `<span class="streak-pill">🔥 ${q.streak}</span>`
      : "";
    bar.innerHTML = `
      <div class="top-bar-left">
        <button class="icon-btn" id="quiz-back-btn" aria-label="Back">←</button>
        <h1 class="top-bar-title">${esc(title)}</h1>
      </div>
      <div class="top-bar-right">
        ${streakHtml}
        <button class="icon-btn" id="quiz-options-btn" aria-label="Display options">⚙️</button>
      </div>
    `;
    document.getElementById("quiz-back-btn").onclick = () => {
      state.quiz = null;
      render();
    };
    document.getElementById("quiz-options-btn").onclick = () => {
      openDisplayOptionsModal();
    };
    return;
  }

  const titleByTab = {
    home: "Japanese Grammer Drill",
    reference: "Grammar & Charts",
    stats: "Your Progress",
  };
  const themeIcon = state.theme === "dark" ? "☀️" : "🌙";
  const themeLabel = state.theme === "dark" ? "Switch to Light Mode" : "Switch to Dark Mode";
  const offlineChip = !state.isOnline ? `<span class="offline-badge">Offline</span>` : "";

  bar.innerHTML = `
    <div class="top-bar-left">
      <h1 class="top-bar-title">${esc(titleByTab[state.tab])}</h1>
    </div>
    <div class="top-bar-right">
      ${offlineChip}
      <button class="icon-btn" id="theme-toggle-btn" aria-label="${esc(themeLabel)}" title="${esc(themeLabel)}">${themeIcon}</button>
    </div>
  `;
  document.getElementById("theme-toggle-btn").onclick = toggleTheme;
}

function renderBottomNav() {
  const nav = document.getElementById("bottom-nav");
  if (state.quiz) {
    nav.classList.add("hidden");
    nav.innerHTML = "";
    return;
  }
  nav.classList.remove("hidden");
  const items = [
    { id: "home", icon: "⚡", label: "Drill" },
    { id: "reference", icon: "📖", label: "Reference" },
    { id: "stats", icon: "📊", label: "Progress" },
  ];
  nav.innerHTML = items
    .map(
      (it) => `
      <button class="nav-item ${state.tab === it.id ? "active" : ""}" data-tab="${it.id}">
        <span class="nav-icon">${it.icon}</span>
        <span>${it.label}</span>
      </button>
    `,
    )
    .join("");
  nav.querySelectorAll(".nav-item").forEach((btn) => {
    btn.onclick = () => {
      state.tab = btn.dataset.tab;
      render();
      window.scrollTo({ top: 0 });
    };
  });
}

function renderHome(main) {
  const weakForms = getWeakForms(state.stats);
  const s = state.settings;
  const matchingFormsCount = GRAMMAR_FORMS.filter(
    (f) => s.selectedLevels.has(f.jlptLevel) && (s.selectedFormIds.size === 0 || s.selectedFormIds.has(f.id)),
  ).length;
  const formsLabel = s.selectedFormIds.size === 0
    ? `Grammar Forms: All ${matchingFormsCount} matching selected levels`
    : `Grammar Forms: ${s.selectedFormIds.size} selected`;

  const presets = [];
  if (weakForms.length > 0) {
    presets.push({
      id: "weak",
      badge: "FOCUS",
      title: "Weak Spots",
      subtitle: `${weakForms.length} ${weakForms.length === 1 ? "form" : "forms"} to review`,
      accent: true,
      onClick: () =>
        startQuiz({ ...s, selectedLevels: new Set(JLPT_LEVELS.map((l) => l.id)), selectedFormIds: new Set(), weakSpotsOnly: true, questionCount: 15 }),
    });
  }
  presets.push(
    {
      id: "n5", badge: "N5", title: "JLPT N5 Core", subtitle: "16 foundational forms",
      onClick: () => startQuiz({ ...s, selectedLevels: new Set(["N5"]), selectedFormIds: new Set(), weakSpotsOnly: false, questionCount: 15 }),
    },
    {
      id: "n4", badge: "N4", title: "JLPT N4 Verbs+", subtitle: "20 intermediate forms",
      onClick: () => startQuiz({ ...s, selectedLevels: new Set(["N4"]), selectedFormIds: new Set(), weakSpotsOnly: false, questionCount: 15 }),
    },
    {
      id: "n3", badge: "N3", title: "JLPT N3 Grammar", subtitle: "18 upper-int forms",
      onClick: () => startQuiz({ ...s, selectedLevels: new Set(["N3"]), selectedFormIds: new Set(), weakSpotsOnly: false, questionCount: 15 }),
    },
    {
      id: "n2", badge: "N2", title: "JLPT N2 Advanced", subtitle: "18 advanced forms",
      onClick: () => startQuiz({ ...s, selectedLevels: new Set(["N2"]), selectedFormIds: new Set(), weakSpotsOnly: false, questionCount: 15 }),
    },
    {
      id: "n1", badge: "N1", title: "JLPT N1 Mastery", subtitle: "18 literary & formal forms",
      onClick: () => startQuiz({ ...s, selectedLevels: new Set(["N1"]), selectedFormIds: new Set(), weakSpotsOnly: false, questionCount: 15 }),
    },
    {
      id: "all", badge: "ALL", title: "N5 – N1 All-In", subtitle: `All ${GRAMMAR_FORMS.length} grammar forms`,
      onClick: () => startQuiz({ ...s, selectedLevels: new Set(JLPT_LEVELS.map((l) => l.id)), selectedFormIds: new Set(), weakSpotsOnly: false, questionCount: 20 }),
    },
  );

  main.innerHTML = `
    <section class="hero-card">
      <div class="hero-title-row">🎓 <span>JLPT N5 – N1 Conjugation &amp; Grammar</span></div>
      <p class="hero-subtitle">Type full Japanese sentences across ${GRAMMAR_FORMS.length} grammar forms and ${VOCAB_WORDS.length} words with instant rule-by-rule explanations.</p>
    </section>

    <h2 class="section-title">Quick Start Drills</h2>
    <div class="preset-row">
      ${presets
        .map(
          (p) => `
          <button class="preset-card ${p.accent ? "accent" : ""}" data-preset="${p.id}">
            <span class="preset-badge">${esc(p.badge)}</span>
            <span class="preset-title">${esc(p.title)}</span>
            <span class="preset-subtitle">${esc(p.subtitle)}</span>
          </button>
        `,
        )
        .join("")}
    </div>

    <hr class="divider" />
    <h2 class="section-title">Custom Drill Builder</h2>

    <div>
      <p class="section-label">JLPT Levels</p>
      <div class="chip-group">
        ${JLPT_LEVELS.map(
          (lvl) => `
          <button class="chip ${s.selectedLevels.has(lvl.id) ? "selected" : ""}" data-level="${lvl.id}">
            JLPT ${esc(lvl.label)} (${esc(lvl.description)})
          </button>
        `,
        ).join("")}
      </div>
    </div>

    <div>
      <p class="section-label">Word Types</p>
      <div class="chip-group">
        ${WORD_TYPES.map(
          (wt) => `
          <button class="chip ${s.selectedWordTypes.has(wt.id) ? "selected" : ""}" data-wtype="${wt.id}">
            ${esc(wt.label)}
          </button>
        `,
        ).join("")}
      </div>
    </div>

    <button class="btn btn-outline btn-full" id="pick-forms-btn">🎛️ ${esc(formsLabel)}</button>

    <div>
      <p class="section-label">Questions per Session</p>
      <div class="chip-group">
        ${[10, 15, 25, 40]
          .map(
            (cnt) => `
          <button class="chip ${s.questionCount === cnt ? "selected" : ""}" data-qcount="${cnt}">${cnt}</button>
        `,
          )
          .join("")}
      </div>
    </div>

    <div class="card">
      <p class="section-label" style="margin-bottom:8px;">Display Preferences</p>
      <div class="switch-row">
        <label for="opt-show-kanji">Show Kanji</label>
        <input class="toggle" type="checkbox" id="opt-show-kanji" ${s.showKanji ? "checked" : ""} />
      </div>
      <div class="switch-row">
        <label for="opt-show-furigana">Show Furigana (Kana)</label>
        <input class="toggle" type="checkbox" id="opt-show-furigana" ${s.showFurigana ? "checked" : ""} />
      </div>
    </div>

    <button class="btn btn-primary btn-full" id="start-drill-btn" style="padding:14px 18px;font-size:1.02rem;">
      ▶ Start Typing Drill
    </button>
  `;

  presets.forEach((p) => {
    const el = main.querySelector(`[data-preset="${p.id}"]`);
    if (el) el.onclick = p.onClick;
  });

  main.querySelectorAll("[data-level]").forEach((btn) => {
    btn.onclick = () => {
      const id = btn.dataset.level;
      if (s.selectedLevels.has(id) && s.selectedLevels.size > 1) s.selectedLevels.delete(id);
      else s.selectedLevels.add(id);
      saveSettings(s);
      render();
    };
  });

  main.querySelectorAll("[data-wtype]").forEach((btn) => {
    btn.onclick = () => {
      const id = btn.dataset.wtype;
      if (s.selectedWordTypes.has(id) && s.selectedWordTypes.size > 1) s.selectedWordTypes.delete(id);
      else s.selectedWordTypes.add(id);
      saveSettings(s);
      render();
    };
  });

  main.querySelectorAll("[data-qcount]").forEach((btn) => {
    btn.onclick = () => {
      s.questionCount = Number(btn.dataset.qcount);
      saveSettings(s);
      render();
    };
  });

  document.getElementById("opt-show-kanji").onchange = (e) => {
    s.showKanji = e.target.checked;
    saveSettings(s);
  };
  document.getElementById("opt-show-furigana").onchange = (e) => {
    s.showFurigana = e.target.checked;
    saveSettings(s);
  };
  document.getElementById("pick-forms-btn").onclick = openFormPickerModal;
  document.getElementById("start-drill-btn").onclick = () => {
    startQuiz({ ...s, weakSpotsOnly: false });
  };
}

function renderQuiz(main) {
  const q = state.quiz;
  if (q.isFinished) {
    const pct = q.attemptedCount === 0 ? 0 : Math.floor((q.correctCount * 100) / q.attemptedCount);
    main.innerHTML = `
      <div class="card summary-box">
        <div style="font-size:2.4rem;">🏆</div>
        <h2 style="margin:0;font-size:1.35rem;">Drill Complete!</h2>
        <div style="font-size:2.4rem;font-weight:800;color:var(--primary);">${pct}%</div>
        <div class="muted">${q.correctCount} / ${q.attemptedCount} correct  •  Best streak: ${q.bestStreak}</div>
      </div>

      ${q.missed.length > 0 ? `<h3 class="section-title">Missed Items (${q.missed.length})</h3>` : ""}
      <div class="list-stack">
        ${q.missed
          .map(
            (m) => `
          <div class="card" style="display:flex;flex-direction:column;gap:4px;">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
              <strong>${esc(m.item.word.kanji)} → ${esc(m.item.form.title)}</strong>
              <span class="jlpt-badge jlpt-${esc(m.item.form.jlptLevel)}">${esc(m.item.form.jlptLevel)}</span>
            </div>
            <span style="color:var(--wrong);font-size:0.88rem;">Your answer: ${esc(m.evaluation.userRawInput)}</span>
            <span style="color:var(--correct);font-weight:700;">Expected: ${esc(m.evaluation.expectedPrimary)}</span>
            <span class="muted" style="font-size:0.86rem;">${esc(m.evaluation.expectedKana)}</span>
          </div>
        `,
          )
          .join("")}
      </div>

      ${
        q.missed.length > 0
          ? `<button class="btn btn-primary btn-full" id="retry-missed-btn">↻ Retry ${q.missed.length} Missed Items</button>`
          : ""
      }
      <button class="btn btn-tonal btn-full" id="new-session-btn">▶ Start New Session</button>
      <button class="btn btn-outline btn-full" id="back-setup-btn">Back to Setup</button>
    `;
    const retryBtn = document.getElementById("retry-missed-btn");
    if (retryBtn) retryBtn.onclick = retryMissedItems;
    document.getElementById("new-session-btn").onclick = () => startQuiz(q.settings);
    document.getElementById("back-setup-btn").onclick = () => {
      state.quiz = null;
      render();
    };
    return;
  }

  const item = q.items[q.index];
  if (!item) return;
  const evalRes = q.evaluation;
  const progressPct = Math.round(((q.index + (evalRes ? 1 : 0)) * 100) / Math.max(1, q.items.length));
  const displayWord = q.settings.showKanji ? item.word.kanji : item.word.reading;
  const showReading = q.settings.showFurigana && q.settings.showKanji && item.word.kanji !== item.word.reading;
  const prefill = sentencePrefix(item.word, q.settings.showKanji);
  const canSubmit = !evalRes && q.userInput.trim().length > 0 && q.userInput.trim() !== prefill.trim();
  const endsWithMaru = item.word.sentenceTemplateKanji.endsWith("。") && !q.userInput.endsWith("。");
  const showReadingSupport =
    !evalRes &&
    q.settings.showFurigana &&
    q.settings.showKanji &&
    item.word.sentenceTemplateKanji !== item.word.sentenceTemplateKana;

  main.innerHTML = `
    <div class="progress-track"><div class="progress-fill" style="width:${progressPct}%;"></div></div>

    <div class="card" style="display:flex;flex-direction:column;gap:12px;">
      <div class="quiz-card-top">
        <div style="display:flex;gap:6px;align-items:center;">
          <span class="jlpt-badge jlpt-${esc(item.form.jlptLevel)}">JLPT ${esc(item.form.jlptLevel)}</span>
          <span class="info-pill">${esc(WORD_TYPE_LABELS[item.word.wordType])}</span>
        </div>
        <span class="muted" style="font-size:0.84rem;font-weight:600;">Score ${q.correctCount}/${q.attemptedCount}</span>
      </div>

      <div class="quiz-word-box">
        <div class="quiz-word-main">${esc(displayWord)}</div>
        ${showReading ? `<div class="quiz-word-reading">${esc(item.word.reading)}</div>` : ""}
        <div class="quiz-word-eng">${esc(item.word.english)}</div>
      </div>

      <hr class="divider" />

      <div class="quiz-target-box">
        <span class="quiz-target-eyebrow">CONJUGATE TO</span>
        <div class="quiz-target-title">${esc(item.form.title)}</div>
        <div class="quiz-target-pattern">${esc(item.form.pattern)}  •  ${esc(item.form.englishMeaning)}</div>
      </div>
    </div>

    <div class="sentence-input-wrap">
      <div class="input-field-box">
        <input
          id="quiz-input"
          type="text"
          lang="ja"
          autocomplete="off"
          autocorrect="off"
          autocapitalize="off"
          spellcheck="false"
          placeholder="Complete sentence"
          value="${esc(q.userInput)}"
          ${evalRes ? "disabled" : ""}
        />
        ${endsWithMaru ? `<span class="input-suffix">。</span>` : ""}
        <button
          class="icon-btn"
          id="reset-prefix-btn"
          type="button"
          aria-label="Reset sentence"
          title="Reset sentence"
          style="${!evalRes && q.userInput !== prefill ? "" : "display:none;"}"
        >↺</button>
      </div>
      ${showReadingSupport ? `<div class="supporting-text">Sentence reading: ${esc(item.word.sentenceTemplateKana)}</div>` : ""}
    </div>

    ${
      q.showHint && !evalRes
        ? `<div class="hint-box">💡 ${esc(item.result.hint)}</div>`
        : ""
    }

    ${
      !evalRes
        ? `
      <div class="quiz-actions">
        <button class="btn btn-outline" id="hint-btn" type="button">💡 Hint</button>
        <button class="btn btn-primary" id="check-btn" type="button" ${canSubmit ? "" : "disabled"}>Check Answer</button>
      </div>
    `
        : `
      <div class="eval-card ${evalRes.isCorrect ? "correct" : "wrong"}">
        <div class="eval-header">${evalRes.isCorrect ? "✅ Correct!" : "❌ Not quite — review the rule"}</div>
        ${
          !evalRes.isCorrect && evalRes.userRawInput.trim()
            ? `<div style="font-size:0.94rem;">Your answer: <strong>${esc(evalRes.userRawInput)}</strong></div>`
            : ""
        }
        <div class="eval-expected">
          <span class="muted" style="font-size:0.78rem;font-weight:700;">Expected Sentence</span>
          <div class="eval-expected-primary">${esc(evalRes.expectedPrimary)}</div>
          ${
            evalRes.expectedPrimary !== evalRes.expectedKana
              ? `<div class="eval-expected-kana">${esc(evalRes.expectedKana)}</div>`
              : ""
          }
          ${
            evalRes.exampleSentenceEnglish
              ? `<div class="muted" style="font-size:0.86rem;">${esc(evalRes.exampleSentenceEnglish)}</div>`
              : ""
          }
        </div>
        ${
          evalRes.ruleBreakdown
            ? `<div style="font-size:0.9rem;"><strong>Rule:</strong> ${esc(evalRes.ruleBreakdown)}</div>`
            : ""
        }
        <div class="muted" style="font-size:0.86rem;">${esc(evalRes.formExplanation)}</div>
        <button class="btn btn-primary btn-full" id="next-btn" type="button">
          ${q.index + 1 >= q.items.length ? "See Results →" : "Next Question →"}
        </button>
      </div>
    `
    }
  `;

  const inputEl = document.getElementById("quiz-input");
  const resetBtn = document.getElementById("reset-prefix-btn");
  const checkBtn = document.getElementById("check-btn");

  if (inputEl && !evalRes) {
    inputEl.oninput = () => {
      q.userInput = inputEl.value;
      if (resetBtn) resetBtn.style.display = q.userInput !== prefill ? "" : "none";
      if (checkBtn) {
        checkBtn.disabled = !(q.userInput.trim().length > 0 && q.userInput.trim() !== prefill.trim());
      }
    };
    inputEl.onkeydown = (e) => {
      if (e.key === "Enter" && !e.isComposing) {
        e.preventDefault();
        submitQuizAnswer();
      }
    };
  }

  if (resetBtn) {
    resetBtn.onclick = () => {
      q.userInput = prefill;
      if (inputEl) {
        inputEl.value = prefill;
        focusQuizInput();
      }
      resetBtn.style.display = "none";
      if (checkBtn) checkBtn.disabled = true;
    };
  }

  const hintBtn = document.getElementById("hint-btn");
  if (hintBtn) {
    hintBtn.onclick = () => {
      q.showHint = !q.showHint;
      render();
    };
  }
  if (checkBtn) checkBtn.onclick = submitQuizAnswer;
  const nextBtn = document.getElementById("next-btn");
  if (nextBtn) nextBtn.onclick = nextQuizQuestion;
}

function renderReference(main) {
  const ref = state.reference;
  const qLower = ref.query.trim().toLowerCase();

  const filteredForms = GRAMMAR_FORMS.filter((f) => {
    const levelOk = !ref.level || f.jlptLevel === ref.level;
    const queryOk =
      !qLower ||
      f.title.toLowerCase().includes(qLower) ||
      f.pattern.toLowerCase().includes(qLower) ||
      f.englishMeaning.toLowerCase().includes(qLower);
    return levelOk && queryOk;
  });

  const filteredWords = VOCAB_WORDS.filter((w) => {
    const levelOk = !ref.level || w.jlptLevel === ref.level;
    const queryOk =
      !qLower ||
      w.kanji.toLowerCase().includes(qLower) ||
      w.reading.toLowerCase().includes(qLower) ||
      w.english.toLowerCase().includes(qLower);
    return levelOk && queryOk;
  });

  main.innerHTML = `
    <div class="segmented">
      <button class="${ref.subTab === 0 ? "active" : ""}" data-subtab="0">Grammar (${GRAMMAR_FORMS.length})</button>
      <button class="${ref.subTab === 1 ? "active" : ""}" data-subtab="1">Word Charts (${VOCAB_WORDS.length})</button>
    </div>

    <div class="search-box">
      <span>🔍</span>
      <input
        id="ref-search-input"
        type="text"
        placeholder="${ref.subTab === 0 ? "Search grammar, pattern, or meaning..." : "Search kanji, kana, or English..."}"
        value="${esc(ref.query)}"
      />
      ${ref.query ? `<button class="icon-btn" id="ref-clear-btn" aria-label="Clear search">✕</button>` : ""}
    </div>

    <div class="chip-group">
      <button class="chip ${ref.level === null ? "selected" : ""}" data-ref-lvl="">All</button>
      ${JLPT_LEVELS.map(
        (l) => `<button class="chip ${ref.level === l.id ? "selected" : ""}" data-ref-lvl="${l.id}">${l.label}</button>`,
      ).join("")}
    </div>

    <div class="list-stack" id="ref-list"></div>
  `;

  function renderRefList() {
    const listEl = document.getElementById("ref-list");
    const curQ = ref.query.trim().toLowerCase();
    if (ref.subTab === 0) {
      const rows = GRAMMAR_FORMS.filter(
        (f) =>
          (!ref.level || f.jlptLevel === ref.level) &&
          (!curQ || f.title.toLowerCase().includes(curQ) || f.pattern.toLowerCase().includes(curQ) || f.englishMeaning.toLowerCase().includes(curQ)),
      );
      listEl.innerHTML = rows.length
        ? rows
            .map(
              (f) => `
          <button class="ref-card" data-form-id="${esc(f.id)}">
            <div class="ref-card-row">
              <strong>${esc(f.title)}</strong>
              <span class="jlpt-badge jlpt-${esc(f.jlptLevel)}">JLPT ${esc(f.jlptLevel)}</span>
            </div>
            <div style="color:var(--primary);font-weight:700;">${esc(f.pattern)}</div>
            <div class="muted" style="font-size:0.86rem;">${esc(f.englishMeaning)}</div>
          </button>
        `,
            )
            .join("")
        : `<div class="card muted">No grammar forms match "${esc(ref.query)}".</div>`;
      listEl.querySelectorAll("[data-form-id]").forEach((btn) => {
        btn.onclick = () => openGrammarLessonModal(FORM_BY_ID.get(btn.dataset.formId));
      });
    } else {
      const rows = VOCAB_WORDS.filter(
        (w) =>
          (!ref.level || w.jlptLevel === ref.level) &&
          (!curQ || w.kanji.toLowerCase().includes(curQ) || w.reading.toLowerCase().includes(curQ) || w.english.toLowerCase().includes(curQ)),
      );
      listEl.innerHTML = rows.length
        ? rows
            .map(
              (w) => `
          <button class="ref-card" data-word-id="${esc(w.id)}">
            <div class="ref-card-row">
              <div>
                <div style="font-weight:700;font-size:1.05rem;">${w.kanji !== w.reading ? `${esc(w.kanji)}（${esc(w.reading)}）` : esc(w.kanji)}</div>
                <div class="muted" style="font-size:0.86rem;">${esc(w.english)}</div>
              </div>
              <div style="display:flex;flex-direction:column;align-items:flex-end;gap:4px;">
                <span class="jlpt-badge jlpt-${esc(w.jlptLevel)}">JLPT ${esc(w.jlptLevel)}</span>
                <span class="info-pill">${esc(WORD_TYPE_LABELS[w.wordType])}</span>
              </div>
            </div>
          </button>
        `,
            )
            .join("")
        : `<div class="card muted">No vocabulary words match "${esc(ref.query)}".</div>`;
      listEl.querySelectorAll("[data-word-id]").forEach((btn) => {
        btn.onclick = () => {
          const w = VOCAB_WORDS.find((x) => x.id === btn.dataset.wordId);
          if (w) openWordChartModal(w);
        };
      });
    }
  }

  renderRefList();

  main.querySelectorAll("[data-subtab]").forEach((btn) => {
    btn.onclick = () => {
      ref.subTab = Number(btn.dataset.subtab);
      render();
    };
  });
  main.querySelectorAll("[data-ref-lvl]").forEach((btn) => {
    btn.onclick = () => {
      ref.level = btn.dataset.refLvl || null;
      render();
    };
  });
  const searchEl = document.getElementById("ref-search-input");
  searchEl.oninput = () => {
    ref.query = searchEl.value;
    renderRefList();
  };
  const clearBtn = document.getElementById("ref-clear-btn");
  if (clearBtn) {
    clearBtn.onclick = () => {
      ref.query = "";
      render();
    };
  }
}

function renderStats(main) {
  const st = state.stats;
  const overallPct = st.totalAttempts === 0 ? 0 : Math.floor((st.totalCorrect * 100) / st.totalAttempts);
  const weakForms = getWeakForms(st);

  main.innerHTML = `
    <div class="metrics-grid">
      <div class="card">
        <div class="muted" style="font-size:0.85rem;font-weight:700;">Accuracy</div>
        <div class="metric-value">${overallPct}%</div>
        <div class="muted" style="font-size:0.82rem;">${st.totalCorrect}/${st.totalAttempts} right</div>
      </div>
      <div class="card">
        <div class="muted" style="font-size:0.85rem;font-weight:700;">Best Streak</div>
        <div class="metric-value">${st.bestStreak}</div>
        <div class="muted" style="font-size:0.82rem;">${st.currentStreak > 0 ? "🔥 " : ""}Current: ${st.currentStreak}</div>
      </div>
    </div>

    <h2 class="section-title">JLPT Mastery Breakdown</h2>
    <div class="card" style="display:flex;flex-direction:column;gap:14px;">
      ${JLPT_LEVELS.map((lvl) => {
        const ids = GRAMMAR_FORMS.filter((f) => f.jlptLevel === lvl.id).map((f) => f.id);
        let attempts = 0;
        let correct = 0;
        for (const id of ids) {
          const fp = st.formProgress[id];
          if (fp) {
            attempts += fp.attempts || 0;
            correct += fp.correct || 0;
          }
        }
        const pct = attempts === 0 ? 0 : Math.floor((correct * 100) / attempts);
        const colorVar = `var(--jlpt-${lvl.id.toLowerCase()})`;
        return `
          <div style="display:flex;flex-direction:column;gap:6px;">
            <div style="display:flex;justify-content:space-between;align-items:center;">
              <div style="display:flex;align-items:center;gap:8px;">
                <span class="jlpt-badge jlpt-${lvl.id}">JLPT ${lvl.label}</span>
                <strong>${esc(lvl.description)}</strong>
              </div>
              <span class="muted" style="font-size:0.82rem;">${attempts === 0 ? "Not started" : `${pct}% (${correct}/${attempts})`}</span>
            </div>
            <div class="progress-track">
              <div class="progress-fill" style="width:${pct}%;background:${colorVar};"></div>
            </div>
          </div>
        `;
      }).join("")}
    </div>

    <h2 class="section-title">Forms Needing Practice</h2>
    ${
      weakForms.length === 0
        ? `<div class="card muted" style="background:var(--surface-variant);">
            ${
              st.totalAttempts === 0
                ? "Complete your first typing drill to see per-form accuracy and weak spots here."
                : "Great job! All practiced forms are currently at 85%+ accuracy."
            }
          </div>`
        : `
      <button class="btn btn-primary btn-full" id="drill-weak-btn">⚡ Drill Weak Forms Now</button>
      <div class="list-stack">
        ${weakForms
          .map((fp) => {
            const form = FORM_BY_ID.get(fp.formId);
            if (!form) return "";
            return `
            <div class="card" style="display:flex;justify-content:space-between;align-items:center;gap:10px;">
              <div>
                <strong>${esc(form.title)}</strong>
                <div class="muted" style="font-size:0.84rem;">${esc(form.pattern)}  •  ${fp.correct}/${fp.attempts} correct</div>
              </div>
              <div style="display:flex;align-items:center;gap:8px;">
                <strong style="color:var(--secondary);">${fp.accuracyPercent}%</strong>
                <span class="jlpt-badge jlpt-${form.jlptLevel}">${form.jlptLevel}</span>
              </div>
            </div>
          `;
          })
          .join("")}
      </div>
    `
    }

    <button class="btn btn-danger btn-full" id="reset-stats-btn" style="margin-top:6px;">🗑 Reset All Progress</button>
  `;

  const weakBtn = document.getElementById("drill-weak-btn");
  if (weakBtn) {
    weakBtn.onclick = () => {
      startQuiz({
        ...state.settings,
        selectedLevels: new Set(JLPT_LEVELS.map((l) => l.id)),
        selectedFormIds: new Set(),
        weakSpotsOnly: true,
        questionCount: 15,
      });
    };
  }
  document.getElementById("reset-stats-btn").onclick = openResetConfirmModal;
}

function closeModal() {
  state.modal = null;
  const backdrop = document.getElementById("modal-backdrop");
  backdrop.classList.add("hidden");
  backdrop.innerHTML = "";
}

function openModal(html, onMount) {
  const backdrop = document.getElementById("modal-backdrop");
  backdrop.innerHTML = `<div class="modal-panel">${html}</div>`;
  backdrop.classList.remove("hidden");
  backdrop.onclick = (e) => {
    if (e.target === backdrop) closeModal();
  };
  if (onMount) onMount(backdrop);
}

function openDisplayOptionsModal() {
  const q = state.quiz;
  if (!q) return;
  let dark = state.theme === "dark";
  let showKanji = q.settings.showKanji;
  let showFurigana = q.settings.showFurigana;

  openModal(
    `
    <div class="modal-header"><h2 style="margin:0;font-size:1.15rem;">Display Options</h2></div>
    <div class="modal-body">
      <div class="switch-row">
        <label for="m-dark">Dark Mode</label>
        <input class="toggle" type="checkbox" id="m-dark" ${dark ? "checked" : ""} />
      </div>
      <div class="switch-row">
        <label for="m-kanji">Show Kanji</label>
        <input class="toggle" type="checkbox" id="m-kanji" ${showKanji ? "checked" : ""} />
      </div>
      <div class="switch-row">
        <label for="m-furigana">Show Furigana / Kana</label>
        <input class="toggle" type="checkbox" id="m-furigana" ${showFurigana ? "checked" : ""} />
      </div>
    </div>
    <div class="modal-footer">
      <button class="btn btn-text" id="m-cancel">Cancel</button>
      <button class="btn btn-primary" id="m-apply">Apply</button>
    </div>
  `,
    () => {
      document.getElementById("m-dark").onchange = (e) => {
        dark = e.target.checked;
        state.theme = dark ? "dark" : "light";
        try { localStorage.setItem(STORAGE_THEME, state.theme); } catch {}
        applyTheme();
      };
      document.getElementById("m-kanji").onchange = (e) => { showKanji = e.target.checked; };
      document.getElementById("m-furigana").onchange = (e) => { showFurigana = e.target.checked; };
      document.getElementById("m-cancel").onclick = () => {
        closeModal();
        render();
      };
      document.getElementById("m-apply").onclick = () => {
        const curItem = q.items[q.index];
        const oldPrefill = curItem ? sentencePrefix(curItem.word, q.settings.showKanji) : "";
        q.settings.showKanji = showKanji;
        q.settings.showFurigana = showFurigana;
        state.settings.showKanji = showKanji;
        state.settings.showFurigana = showFurigana;
        saveSettings(state.settings);
        if (curItem && !q.evaluation && q.userInput === oldPrefill) {
          q.userInput = sentencePrefix(curItem.word, showKanji);
        }
        closeModal();
        render();
      };
    },
  );
}

function openFormPickerModal() {
  const s = state.settings;
  let activeLevel = [...s.selectedLevels][0] || "N5";
  const draftIds = new Set(s.selectedFormIds.size === 0 ? GRAMMAR_FORMS.map((f) => f.id) : s.selectedFormIds);

  function renderPicker() {
    const forms = GRAMMAR_FORMS.filter((f) => f.jlptLevel === activeLevel);
    const allInLevelSelected = forms.every((f) => draftIds.has(f.id));
    openModal(
      `
      <div class="modal-header" style="flex-direction:column;gap:8px;">
        <h2 style="margin:0;font-size:1.15rem;">Select Grammar Forms</h2>
        <div class="chip-group">
          ${JLPT_LEVELS.map(
            (l) => `<button class="chip ${activeLevel === l.id ? "selected" : ""}" data-pick-lvl="${l.id}">${l.label}</button>`,
          ).join("")}
        </div>
      </div>
      <div class="modal-body">
        ${forms
          .map((f) => {
            const checked = draftIds.has(f.id);
            return `
            <label style="display:flex;align-items:flex-start;gap:10px;cursor:pointer;">
              <input type="checkbox" data-pick-id="${esc(f.id)}" ${checked ? "checked" : ""} style="margin-top:4px;width:18px;height:18px;" />
              <div>
                <div style="font-weight:700;">${esc(f.title)}</div>
                <div class="muted" style="font-size:0.84rem;">${esc(f.pattern)} — ${esc(f.englishMeaning)}</div>
              </div>
            </label>
          `;
          })
          .join("")}
      </div>
      <div class="modal-footer" style="justify-content:space-between;">
        <button class="btn btn-text" id="pick-all-btn">${allInLevelSelected ? "Clear Level" : "Select Level"}</button>
        <div style="display:flex;gap:8px;">
          <button class="btn btn-text" id="pick-cancel-btn">Cancel</button>
          <button class="btn btn-primary" id="pick-done-btn">Done</button>
        </div>
      </div>
    `,
      () => {
        document.querySelectorAll("[data-pick-lvl]").forEach((btn) => {
          btn.onclick = () => {
            activeLevel = btn.dataset.pickLvl;
            renderPicker();
          };
        });
        document.querySelectorAll("[data-pick-id]").forEach((cb) => {
          cb.onchange = () => {
            const id = cb.dataset.pickId;
            if (cb.checked) draftIds.add(id);
            else draftIds.delete(id);
            renderPicker();
          };
        });
        document.getElementById("pick-all-btn").onclick = () => {
          if (allInLevelSelected) {
            for (const f of forms) draftIds.delete(f.id);
          } else {
            for (const f of forms) draftIds.add(f.id);
          }
          renderPicker();
        };
        document.getElementById("pick-cancel-btn").onclick = closeModal;
        document.getElementById("pick-done-btn").onclick = () => {
          s.selectedFormIds = (draftIds.size === 0 || draftIds.size === GRAMMAR_FORMS.length) ? new Set() : draftIds;
          saveSettings(s);
          closeModal();
          render();
        };
      },
    );
  }

  renderPicker();
}

function openGrammarLessonModal(form) {
  if (!form) return;
  openModal(
    `
    <div class="modal-header">
      <div>
        <div style="display:flex;gap:8px;align-items:center;margin-bottom:4px;">
          <span class="jlpt-badge jlpt-${esc(form.jlptLevel)}">JLPT ${esc(form.jlptLevel)}</span>
          <strong style="color:var(--primary);">${esc(form.pattern)}</strong>
        </div>
        <h2 style="margin:0;font-size:1.15rem;">${esc(form.title)}</h2>
      </div>
    </div>
    <div class="modal-body">
      <p style="margin:0;">${esc(form.explanation)}</p>
      <hr class="divider" />
      <h3 style="margin:0;font-size:0.95rem;">How It Conjugates</h3>
      ${Object.entries(form.rulesByType)
        .map(
          ([wt, rule]) => `
        <div class="rule-box">
          <div style="font-size:0.78rem;font-weight:700;color:var(--primary);margin-bottom:2px;">${esc(WORD_TYPE_LABELS[wt] || wt)}</div>
          <div>${esc(rule)}</div>
        </div>
      `,
        )
        .join("")}
      ${
        form.examples.length > 0
          ? `
        <hr class="divider" />
        <h3 style="margin:0;font-size:0.95rem;">Examples</h3>
        ${form.examples
          .map(
            (ex) => `
          <div style="display:flex;flex-direction:column;gap:2px;">
            <strong>${esc(ex.japanese)}</strong>
            <span class="muted" style="font-size:0.85rem;">${esc(ex.reading)}</span>
            <span style="font-size:0.88rem;">${esc(ex.english)}</span>
          </div>
        `,
          )
          .join("")}
      `
          : ""
      }
    </div>
    <div class="modal-footer">
      <button class="btn btn-text" id="lesson-close">Close</button>
      <button class="btn btn-primary" id="lesson-drill">▶ Drill This Form</button>
    </div>
  `,
    () => {
      document.getElementById("lesson-close").onclick = closeModal;
      document.getElementById("lesson-drill").onclick = () => {
        closeModal();
        startQuiz({
          ...state.settings,
          selectedLevels: new Set([form.jlptLevel]),
          selectedFormIds: new Set([form.id]),
          selectedWordTypes: new Set(form.supportedWordTypes),
          questionCount: 10,
          weakSpotsOnly: false,
        });
      };
    },
  );
}

function openWordChartModal(word) {
  const rows = GRAMMAR_FORMS.filter((f) => canConjugate(word, f)).map((f) => ({
    form: f,
    res: conjugate(word, f),
  }));
  const heading = word.kanji !== word.reading ? `${word.kanji}（${word.reading}）` : word.kanji;
  openModal(
    `
    <div class="modal-header">
      <div>
        <h2 style="margin:0;font-size:1.2rem;">${esc(heading)}</h2>
        <div class="muted" style="font-size:0.86rem;">${esc(word.english)}  •  ${esc(WORD_TYPE_LABELS[word.wordType])}</div>
      </div>
    </div>
    <div class="modal-body">
      ${rows
        .map(
          ({ form, res }) => `
        <div class="rule-box">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:4px;">
            <span class="muted" style="font-size:0.8rem;font-weight:700;">${esc(form.title)}</span>
            <span class="jlpt-badge jlpt-${esc(form.jlptLevel)}">JLPT ${esc(form.jlptLevel)}</span>
          </div>
          <div style="font-weight:700;font-size:1.05rem;">${esc(res.kanjiForm)}</div>
          ${
            res.kanjiForm !== res.kanaForm
              ? `<div style="color:var(--primary);font-size:0.88rem;">${esc(res.kanaForm)}</div>`
              : ""
          }
        </div>
      `,
        )
        .join("")}
    </div>
    <div class="modal-footer">
      <button class="btn btn-text" id="word-close">Close</button>
    </div>
  `,
    () => {
      document.getElementById("word-close").onclick = closeModal;
    },
  );
}

function openResetConfirmModal() {
  openModal(
    `
    <div class="modal-header"><h2 style="margin:0;font-size:1.15rem;">Reset All Progress?</h2></div>
    <div class="modal-body">
      <p style="margin:0;">This will clear your accuracy history, streaks, and weak-form tracking.</p>
    </div>
    <div class="modal-footer">
      <button class="btn btn-text" id="reset-cancel">Cancel</button>
      <button class="btn btn-text" id="reset-confirm" style="color:var(--wrong);">Reset</button>
    </div>
  `,
    () => {
      document.getElementById("reset-cancel").onclick = closeModal;
      document.getElementById("reset-confirm").onclick = () => {
        state.stats = defaultStats();
        saveStats(state.stats);
        closeModal();
        render();
      };
    },
  );
}

function render() {
  const main = document.getElementById("main-content");
  main.classList.toggle("quiz-active", Boolean(state.quiz));
  renderTopBar();
  renderBottomNav();

  if (state.quiz) {
    renderQuiz(main);
    return;
  }
  if (state.tab === "home") renderHome(main);
  else if (state.tab === "reference") renderReference(main);
  else renderStats(main);
}

window.addEventListener("online", () => {
  state.isOnline = true;
  renderTopBar();
});
window.addEventListener("offline", () => {
  state.isOnline = false;
  renderTopBar();
});

if ("serviceWorker" in navigator) {
  window.addEventListener("load", () => {
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  });
}

applyTheme();
render();
