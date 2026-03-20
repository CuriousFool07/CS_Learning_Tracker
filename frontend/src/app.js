// ═══════════════════════════════════════════════════════════
//  app.js  —  CS Learning Tracker  (Plain JS, ES Modules)
// ═══════════════════════════════════════════════════════════

const BASE = 'https://cs-learning-tracker.onrender.com/api';

// ── API helpers ───────────────────────────────────────────

async function api(url, options = {}) {
  try {
    const res = await fetch(BASE + url, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    });
    if (!res.ok) {
      const msg = await res.text().catch(() => `HTTP ${res.status}`);
      throw new Error(msg || `HTTP ${res.status}`);
    }
    if (res.status === 204) return null;
    return res.json();
  } catch (err) {
    if (err.message.includes('Failed to fetch')) {
      throw new Error('Cannot reach the server. Is Spring Boot running on port 8080?');
    }
    throw err;
  }
}

const API = {
  getAllWeeks:      ()           => api('/weeks'),
  getCurrentWeek:  ()           => api('/weeks/current'),
  getWeek:         (id)         => api(`/weeks/${id}`),
  createWeek:      (body)       => api('/weeks',  { method:'POST', body: JSON.stringify(body) }),
  deleteWeek:      (id)         => api(`/weeks/${id}`, { method:'DELETE' }),
  createTask:      (body)       => api('/tasks',  { method:'POST', body: JSON.stringify(body) }),
  updateStatus:    (id, status) => api(`/tasks/${id}/status`, { method:'PATCH', body: JSON.stringify({ status }) }),
  deleteTask:      (id)         => api(`/tasks/${id}`, { method:'DELETE' }),
  weeklyProgress:  (weekId)     => api(`/weeks/${weekId}/progress`),
  monthlyProgress: (m, y)       => api(`/weeks/progress/monthly?month=${m}&year=${y}`),
};

// ── State ─────────────────────────────────────────────────

let state = {
  currentWeek: null,   // full week object with tasks
  allWeeks: [],
  currentPage: 'dashboard',
};

const DAYS = ['MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'];
const DAY_LABELS = ['Mon','Tue','Wed','Thu','Fri','Sat','Sun'];
const MONTHS = ['January','February','March','April','May','June',
                'July','August','September','October','November','December'];

// ── Toast ─────────────────────────────────────────────────

let toastTimer;
function toast(msg, type = 'info') {
  const el = document.getElementById('toast');
  el.textContent = msg;
  el.className = `toast show ${type}`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove('show'), 3000);
}

// ── Navigation ────────────────────────────────────────────

function showPage(pageId) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-link').forEach(l => l.classList.remove('active'));
  document.getElementById(`page-${pageId}`).classList.add('active');
  document.querySelector(`[data-page="${pageId}"]`)?.classList.add('active');
  state.currentPage = pageId;

  if (pageId === 'dashboard')  loadDashboard();
  if (pageId === 'weeks')      loadWeeksPage();
  if (pageId === 'history')    loadHistoryPage();
  if (pageId === 'monthly')    setupMonthlyDefaults();
}

// ── Date helpers ──────────────────────────────────────────

function todayDayName() {
  return new Date()
    .toLocaleDateString('en-US', { weekday: 'long' })
    .toUpperCase();
}

function formatDate(dateStr) {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  return d.toLocaleDateString('en-IN', { day:'numeric', month:'short', year:'numeric' });
}

// ── DASHBOARD ─────────────────────────────────────────────

async function loadDashboard() {
  try {
    const week = await API.getCurrentWeek();
    state.currentWeek = week;
    const streak = await api('/weeks/streak');

    // Stats
    const progress = await API.weeklyProgress(week.id);
  function setStat(id, value) {
    const el = document.getElementById(id);
    if (el) {
      const num = el.querySelector('.stat-num');
      if (num) num.textContent = value;
    }
  }

  setStat('stat-total', progress.totalTasks);
  setStat('stat-done', progress.completed);
  setStat('stat-partial', progress.partiallyDone);
  setStat('stat-missed', progress.notDone);
  setStat('stat-streak', streak + " 🔥");

    // Progress bar
    const pct = progress.completionPercentage;
    document.getElementById('week-progress-fill').style.width  = pct + '%';
    document.getElementById('week-progress-label').textContent = pct + '%';
    document.getElementById('dash-week-label').textContent     = week.label;

    // Donut chart
    drawDonut(progress.completed, progress.partiallyDone, progress.notDone);

    // Today's tasks
    const today = todayDayName();
    console.log("Today:", today);
    console.log("Week tasks:", week.tasks);
    console.log("Task day values:", week.tasks.map(t => t.day));

    document.getElementById('today-day-label').textContent = `Today (${today.charAt(0)+today.slice(1).toLowerCase()}) Tasks`;
    const todayTasks = (week.tasks || []).filter(
      t => String(t.day).toUpperCase() === today
    );
    const list = document.getElementById('today-tasks-list');
    list.innerHTML = '';
    if (todayTasks.length === 0) {
      list.innerHTML = '<div class="empty-msg">No tasks planned for today.</div>';
    } else {
      todayTasks.forEach(t => {
        const div = document.createElement('div');
        div.className = `task-mini-item ${t.status.toLowerCase()}`;
        div.innerHTML = `
          <span class="task-mini-title">${escHtml(t.title)}</span>
          <span class="task-mini-badge badge-${t.category.toLowerCase()}">${categoryLabel(t.category)}</span>
          <span class="status-pill pill-${t.status}">${statusLabel(t.status)}</span>`;
        list.appendChild(div);
      });
    }
  } catch (e) {
  console.error("Dashboard error:", e);

  document.getElementById('today-tasks-list').innerHTML =
    `<div class="empty-msg">Error loading dashboard.</div>`;
}
}

// ── DONUT CHART ───────────────────────────────────────────

function drawDonut(done, partial, notDone) {
  const canvas = document.getElementById('donut-chart');
  const ctx = canvas.getContext('2d');
  const total = done + partial + notDone;
  const cx = 100, cy = 100, r = 75, thick = 22;

  ctx.clearRect(0, 0, 200, 200);

  const slices = [
    { val: done,    color: '#06d6a0', label: 'Done' },
    { val: partial, color: '#ffd166', label: 'Partial' },
    { val: notDone, color: '#ef476f', label: 'Missed' },
  ];

  if (total === 0) {
    ctx.beginPath();
    ctx.arc(cx, cy, r, 0, Math.PI * 2);
    ctx.strokeStyle = '#2a3047';
    ctx.lineWidth = thick;
    ctx.stroke();
  } else {
    let startAngle = -Math.PI / 2;
    slices.forEach(s => {
      const sweep = (s.val / total) * Math.PI * 2;
      if (sweep <= 0) return;
      ctx.beginPath();
      ctx.arc(cx, cy, r, startAngle, startAngle + sweep);
      ctx.strokeStyle = s.color;
      ctx.lineWidth = thick;
      ctx.lineCap = 'butt';
      ctx.stroke();
      startAngle += sweep;
    });
  }

  // Center text
  ctx.fillStyle = '#e2e8f0';
  ctx.font = 'bold 22px Space Mono, monospace';
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  const pct = total === 0 ? 0 : Math.round((done / total) * 100);
  ctx.fillText(pct + '%', cx, cy);

  // Legend
  const legend = document.getElementById('chart-legend');
  legend.innerHTML = slices.map(s =>
    `<span><span class="legend-dot" style="background:${s.color}"></span>${s.label}: ${s.val}</span>`
  ).join('');
}

// ── WEEKS PAGE ────────────────────────────────────────────

async function loadWeeksPage() {
  const weeks = await API.getAllWeeks().catch(() => []);
  state.allWeeks = weeks;
  const sel = document.getElementById('week-select');
  sel.innerHTML = '<option value="">— Select a week —</option>';
  weeks.forEach(w => {
    const opt = document.createElement('option');
    opt.value = w.id;
    opt.textContent = w.label;
    sel.appendChild(opt);
  });
}

document.getElementById('week-select').addEventListener('change', async function() {
  const id = this.value;
  if (!id) {
    document.getElementById('weekly-view').style.display = 'none';
    return;
  }
  try {
    const week = await API.getWeek(id);
    state.currentWeek = week;
    renderWeeklyView(week);
  } catch(e) { toast(e.message, 'error'); }
});

async function renderWeeklyView(week) {
  document.getElementById('weekly-view').style.display = 'block';
  document.getElementById('active-week-label').textContent = week.label;

  try {
    const prog = await API.weeklyProgress(week.id);
    document.getElementById('week-mini-fill').style.width = prog.completionPercentage + '%';
    document.getElementById('week-mini-pct').textContent  = prog.completionPercentage + '%';
  } catch(e) { /* ignore */ }

  const grid = document.getElementById('days-grid');
  grid.innerHTML = '';
  const today = todayDayName();

  DAYS.forEach((day, i) => {
    const tasks = week.tasks.filter(t => t.day === day);
    const col = document.createElement('div');
    col.className = `day-column${day === today ? ' today-col' : ''}`;
    col.dataset.day = day;

    const labelEl = document.createElement('div');
    labelEl.className = `day-label${day === today ? ' today-label' : ''}`;
    labelEl.innerHTML = `<span>${DAY_LABELS[i]}</span><span>${day === today ? '● today' : ''}</span>`;
    col.appendChild(labelEl);

    tasks.forEach(t => col.appendChild(buildTaskEl(t)));

    const addBtn = document.createElement('button');
    addBtn.className = 'add-task-btn';
    addBtn.textContent = '+ add task';
    addBtn.addEventListener('click', () => openTaskModal(week.id, day));
    col.appendChild(addBtn);

    grid.appendChild(col);
  });
}

function buildTaskEl(task) {
  const div = document.createElement('div');
  div.className = `task-item status-${task.status}`;
  div.dataset.taskId = task.id;

  div.innerHTML = `
    <div class="task-item-title">${escHtml(task.title)}</div>
    ${task.description ? `<div class="task-item-desc">${escHtml(task.description)}</div>` : ''}
    <div class="task-item-footer">
      <button class="status-btn done   ${task.status==='COMPLETED'?'active':''}"    data-s="COMPLETED">✓ Done</button>
      <button class="status-btn partial ${task.status==='PARTIALLY_DONE'?'active':''}" data-s="PARTIALLY_DONE">~ Partial</button>
      <button class="status-btn miss   ${task.status==='NOT_DONE'?'active':''}"     data-s="NOT_DONE">✗ Miss</button>
      <span class="task-mini-badge badge-${task.category.toLowerCase()}">${categoryLabel(task.category)}</span>
      <button class="task-delete-btn" title="Delete task">🗑</button>
    </div>`;

  // Status buttons
  div.querySelectorAll('.status-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
      const newStatus = btn.dataset.s;
      try {
        const updated = await API.updateStatus(task.id, newStatus);
        task.status = updated.status;
        if (state.currentPage === 'dashboard') {
          loadDashboard();
        }
        // Rebuild this task element
        const newEl = buildTaskEl(updated);
        div.replaceWith(newEl);
        // Refresh progress bar
        if (state.currentWeek) {
          const prog = await API.weeklyProgress(state.currentWeek.id);
          document.getElementById('week-mini-fill').style.width = prog.completionPercentage + '%';
          document.getElementById('week-mini-pct').textContent  = prog.completionPercentage + '%';
        }
        toast('Status updated!', 'success');
      } catch(e) { toast(e.message, 'error'); }
    });
  });

  // Delete
  div.querySelector('.task-delete-btn').addEventListener('click', async () => {
    if (!confirm(`Delete task "${task.title}"?`)) return;
    try {
      await API.deleteTask(task.id);
      div.remove();
      if (state.currentWeek) state.currentWeek.tasks = state.currentWeek.tasks.filter(t => t.id !== task.id);
      toast('Task deleted.', 'info');
    } catch(e) { toast(e.message, 'error'); }
  });

  return div;
}

// ── New week form ─────────────────────────────────────────

document.getElementById('btn-new-week').addEventListener('click', () => {
  document.getElementById('new-week-form').style.display = 'block';
  document.getElementById('btn-new-week').style.display  = 'none';
  // Auto-fill this week's Monday/Sunday
  const today = new Date();
  const dow = today.getDay();
  const monday = new Date(today);
  monday.setDate(today.getDate() - ((dow + 6) % 7));
  const sunday = new Date(monday);
  sunday.setDate(monday.getDate() + 6);
  document.getElementById('week-start').value = toInputDate(monday);
  document.getElementById('week-end').value   = toInputDate(sunday);
  const mn = MONTHS[monday.getMonth()];
  document.getElementById('week-label').value = `Week — ${mn} ${monday.getFullYear()}`;
});

document.getElementById('btn-cancel-week').addEventListener('click', () => {
  document.getElementById('new-week-form').style.display = 'none';
  document.getElementById('btn-new-week').style.display  = '';
});

document.getElementById('btn-save-week').addEventListener('click', async () => {
  const label     = document.getElementById('week-label').value.trim();
  const startDate = document.getElementById('week-start').value;
  const endDate   = document.getElementById('week-end').value;
  if (!label || !startDate || !endDate) { toast('Fill all fields.', 'error'); return; }
  const d = new Date(startDate);
  try {
    const week = await API.createWeek({
      label, startDate, endDate,
      month: d.getMonth() + 1,
      year:  d.getFullYear(),
    });
    toast(`Week "${week.label}" created!`, 'success');
    document.getElementById('new-week-form').style.display = 'none';
    document.getElementById('btn-new-week').style.display  = '';
    await loadWeeksPage();
    document.getElementById('week-select').value = week.id;
    state.currentWeek = week;
    renderWeeklyView(week);
  } catch(e) { toast(e.message, 'error'); }
});

document.getElementById('btn-delete-week').addEventListener('click', async () => {
  if (!state.currentWeek) return;
  if (!confirm(`Delete week "${state.currentWeek.label}" and ALL its tasks?`)) return;
  try {
    await API.deleteWeek(state.currentWeek.id);
    state.currentWeek = null;
    document.getElementById('weekly-view').style.display = 'none';
    toast('Week deleted.', 'info');
    await loadWeeksPage();
  } catch(e) { toast(e.message, 'error'); }
});

// ── Task modal ────────────────────────────────────────────

let modalContext = { weekId: null, day: null };

function openTaskModal(weekId, day) {
  modalContext = { weekId, day };
  document.getElementById('modal-day-title').textContent =
    `Add Task — ${day.charAt(0)+day.slice(1).toLowerCase()}`;
  document.getElementById('task-title').value    = '';
  document.getElementById('task-desc').value     = '';
  document.getElementById('task-category').value = 'DSA';
  document.getElementById('task-modal').style.display = 'flex';
  setTimeout(() => document.getElementById('task-title').focus(), 100);
}

function closeModal() {
  document.getElementById('task-modal').style.display = 'none';
}

document.getElementById('modal-close').addEventListener('click', closeModal);
document.getElementById('btn-cancel-task').addEventListener('click', closeModal);
document.getElementById('task-modal').addEventListener('click', e => {
  if (e.target === e.currentTarget) closeModal();
});

document.getElementById('btn-save-task').addEventListener('click', async () => {
  const title    = document.getElementById('task-title').value.trim();
  const desc     = document.getElementById('task-desc').value.trim();
  const category = document.getElementById('task-category').value;
  if (!title) { toast('Task title is required.', 'error'); return; }

  try {
    const task = await API.createTask({
      weekId: modalContext.weekId,
      day:    modalContext.day,
      title, description: desc || null,
      category,
    });
    closeModal();
    toast('Task added!', 'success');

    // Append task to the right column
    const col = document.querySelector(`.day-column[data-day="${task.day}"]`);
    if (col) {
      const addBtn = col.querySelector('.add-task-btn');
      col.insertBefore(buildTaskEl(task), addBtn);
    }
    if (state.currentWeek) state.currentWeek.tasks.push(task);
    if (state.currentPage === 'dashboard') {loadDashboard();}
  } catch(e) { toast(e.message, 'error'); }
});

// Enter key in task title
document.getElementById('task-title').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('btn-save-task').click();
});

// ── HISTORY PAGE ──────────────────────────────────────────

async function loadHistoryPage() {
  const weeks = await API.getAllWeeks().catch(() => []);
  const sel = document.getElementById('history-week-select');
  sel.innerHTML = '<option value="">— Choose a week —</option>';
  weeks.forEach(w => {
    const opt = document.createElement('option');
    opt.value = w.id;
    opt.textContent = `${w.label}  (${formatDate(w.startDate)} → ${formatDate(w.endDate)})`;
    sel.appendChild(opt);
  });
  document.getElementById('history-view').innerHTML = '';
}

document.getElementById('history-week-select').addEventListener('change', async function() {
  const id = this.value;
  if (!id) { document.getElementById('history-view').innerHTML = ''; return; }
  try {
    const week = await API.getWeek(id);
    renderHistoryView(week);
  } catch(e) { toast(e.message, 'error'); }
});

function renderHistoryView(week) {
  const view = document.getElementById('history-view');
  view.innerHTML = '';

  // Summary bar
  const done    = week.tasks.filter(t => t.status === 'COMPLETED').length;
  const partial = week.tasks.filter(t => t.status === 'PARTIALLY_DONE').length;
  const missed  = week.tasks.filter(t => t.status === 'NOT_DONE').length;
  const total   = week.tasks.length;
  const pct     = total === 0 ? 0 : Math.round((done / total) * 100);

  const summary = document.createElement('div');
  summary.className = 'card';
  summary.innerHTML = `
    <div class="card-title">${escHtml(week.label)} — Summary</div>
    <div class="big-progress-wrap">
      <div class="big-progress-bar"><div class="big-progress-fill" style="width:${pct}%"></div></div>
      <div class="big-progress-label">${pct}%</div>
    </div>
    <div style="display:flex;gap:20px;font-size:13px;color:var(--text-muted);margin-top:8px">
      <span>✅ Done: <b style="color:var(--green)">${done}</b></span>
      <span>🔶 Partial: <b style="color:var(--yellow)">${partial}</b></span>
      <span>❌ Missed: <b style="color:var(--red)">${missed}</b></span>
      <span>📋 Total: <b>${total}</b></span>
    </div>`;
  view.appendChild(summary);

  // By day
  DAYS.forEach((day, i) => {
    const tasks = week.tasks.filter(t => t.day === day);
    if (tasks.length === 0) return;

    const block = document.createElement('div');
    block.className = 'history-day-block';

    const header = document.createElement('div');
    header.className = 'history-day-header';
    header.textContent = `${DAY_LABELS[i]} — ${day}`;
    block.appendChild(header);

    tasks.forEach(t => {
      const row = document.createElement('div');
      row.className = 'history-task-row';
      row.innerHTML = `
        <span class="task-mini-badge badge-${t.category.toLowerCase()}">${categoryLabel(t.category)}</span>
        <span style="flex:1">${escHtml(t.title)}</span>
        ${t.description ? `<span style="font-size:12px;color:var(--text-muted)">${escHtml(t.description)}</span>` : ''}
        <span class="status-pill pill-${t.status}">${statusLabel(t.status)}</span>`;
      block.appendChild(row);
    });

    view.appendChild(block);
  });
}

// ── MONTHLY STATS ─────────────────────────────────────────

function setupMonthlyDefaults() {
  const now = new Date();
  document.getElementById('month-select').value = now.getMonth() + 1;
  document.getElementById('year-input').value   = now.getFullYear();
}

document.getElementById('btn-load-monthly').addEventListener('click', async () => {
  const month = parseInt(document.getElementById('month-select').value);
  const year  = parseInt(document.getElementById('year-input').value);

  try {
    const prog = await API.monthlyProgress(month, year);
    document.getElementById('monthly-stats').style.display         = 'grid';
    document.getElementById('monthly-progress-card').style.display = 'block';

    document.getElementById('m-stat-total').querySelector('.stat-num').textContent   = prog.totalTasks;
    document.getElementById('m-stat-done').querySelector('.stat-num').textContent    = prog.completed;
    document.getElementById('m-stat-partial').querySelector('.stat-num').textContent = prog.partiallyDone;
    document.getElementById('m-stat-missed').querySelector('.stat-num').textContent  = prog.notDone;

    const pct = prog.completionPercentage;
    document.getElementById('month-progress-fill').style.width  = pct + '%';
    document.getElementById('month-progress-label').textContent = pct + '%';

    drawMonthlyBar(prog);
  } catch(e) { toast('Could not load monthly data: ' + e.message, 'error'); }
});

function drawMonthlyBar(prog) {
  const canvas = document.getElementById('monthly-bar-chart');
  const ctx    = canvas.getContext('2d');
  canvas.width = canvas.offsetWidth || 600;
  const W = canvas.width, H = 120;
  canvas.height = H;
  ctx.clearRect(0, 0, W, H);

  const data   = [prog.completed, prog.partiallyDone, prog.notDone];
  const colors = ['#06d6a0', '#ffd166', '#ef476f'];
  const labels = ['Completed', 'Partial', 'Not Done'];
  const maxV   = Math.max(...data, 1);
  const bw     = 60, gap = 40;
  const startX = (W - (data.length * (bw + gap) - gap)) / 2;

  data.forEach((v, i) => {
    const x = startX + i * (bw + gap);
    const h = (v / maxV) * (H - 30);
    const y = H - h - 20;
    ctx.fillStyle = colors[i];
    ctx.beginPath();
    ctx.roundRect(x, y, bw, h, [4, 4, 0, 0]);
    ctx.fill();
    ctx.fillStyle = '#e2e8f0';
    ctx.font      = 'bold 13px Space Mono, monospace';
    ctx.textAlign = 'center';
    ctx.fillText(v, x + bw / 2, y - 6);
    ctx.fillStyle = '#7a8499';
    ctx.font      = '11px DM Sans, sans-serif';
    ctx.fillText(labels[i], x + bw / 2, H - 4);
  });
}

// ── Misc helpers ──────────────────────────────────────────

function escHtml(str) {
  if (!str) return '';
  return str.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
}

function categoryLabel(cat) {
  const map = { DSA:'DSA', BACKEND:'Backend', CS_FUNDAMENTALS:'CS Fund.', PROJECT:'Project', OTHER:'Other' };
  return map[cat] || cat;
}

function statusLabel(s) {
  const map = { COMPLETED:'Done', PARTIALLY_DONE:'Partial', NOT_DONE:'Missed' };
  return map[s] || s;
}

function toInputDate(date) {
  return date.toISOString().split('T')[0];
}

// ── Sidebar nav ───────────────────────────────────────────

document.querySelectorAll('.nav-link').forEach(link => {
  link.addEventListener('click', e => {
    e.preventDefault();
    showPage(link.dataset.page);
    document.getElementById('sidebar').classList.remove('open');
  });
});

document.getElementById('hamburger').addEventListener('click', () => {
  document.getElementById('sidebar').classList.toggle('open');
});

// ── Date in sidebar ───────────────────────────────────────

const now = new Date();
document.getElementById('current-date-display').textContent =
  now.toLocaleDateString('en-IN', { weekday:'short', day:'numeric', month:'short', year:'numeric' });

// ── Boot ──────────────────────────────────────────────────

showPage('dashboard');
