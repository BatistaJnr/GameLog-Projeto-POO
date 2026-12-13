const state = {
  games: [],
  backlog: [],
  reviews: [],
  lists: [],
  diary: [],
  backlogFilter: '',
  diaryFilter: ''
};

const STATUS_LABELS = {
  WANT_TO_PLAY: 'Quero Jogar',
  PLAYING: 'Jogando',
  ON_HOLD: 'Em Pausa',
  COMPLETED: 'Zerado',
  DROPPED: 'Abandonado'
};

const PRIORITY_LABELS = { LOW: 'Baixa', MEDIUM: 'Média', HIGH: 'Alta' };

const DIARY_LABELS = {
  ADDED_TO_BACKLOG: 'Adicionado ao Backlog',
  STATUS_CHANGED: 'Status Atualizado',
  REVIEWED: 'Análise Publicada',
  ADDED_TO_LIST: 'Adicionado à Lista',
  PLAY_SESSION: 'Sessão de Jogo'
};

async function api(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) throw new Error(data?.error || `Erro HTTP ${res.status}`);
  return data;
}

function showStatus(message, isError = false) {
  const banner = document.getElementById('status-banner');
  banner.textContent = message;
  banner.className = `toast ${isError ? 'is-error' : 'is-success'}`;
  banner.hidden = false;
  clearTimeout(showStatus._t);
  showStatus._t = setTimeout(() => { banner.hidden = true; }, 4000);
}

function el(tag, className, text) {
  const node = document.createElement(tag);
  if (className) node.className = className;
  if (text !== undefined && text !== null) node.textContent = text;
  return node;
}

function openDialog(id) { document.getElementById(id).showModal(); }
function closeDialog(id) { document.getElementById(id).close(); }

function setupDialogFallbacks() {
  if (!('closedBy' in HTMLDialogElement.prototype)) {
    for (const d of document.querySelectorAll('dialog[closedby="any"]')) {
      d.addEventListener('click', (e) => {
        if (e.target !== d) return;
        const r = d.getBoundingClientRect();
        if (e.clientY < r.top || e.clientY > r.bottom || e.clientX < r.left || e.clientX > r.right) d.close();
      });
    }
  }
  document.addEventListener('click', (e) => {
    const btn = e.target.closest('[data-close-dialog]');
    if (btn) closeDialog(btn.dataset.closeDialog);
  });
}

function setupThemeToggle() {
  const btn = document.getElementById('btn-theme-toggle');
  const apply = (t) => {
    document.documentElement.dataset.theme = t;
    localStorage.setItem('gamelog-theme', t);
    btn.textContent = t === 'dark' ? '☀️' : '🌙';
  };
  apply(localStorage.getItem('gamelog-theme') || 'dark');
  btn.addEventListener('click', () => apply(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark'));
}

function switchTab(target) {
  for (const b of document.querySelectorAll('.top-link, .sub-tab')) {
    const active = b.dataset.tab === target;
    b.classList.toggle('is-active', active);
  }
  for (const p of document.querySelectorAll('.tab-panel')) {
    p.hidden = p.id !== `tab-${target}`;
  }
}

function updateStats() {
  document.getElementById('stat-games').textContent = state.games.length;
  document.getElementById('stat-backlog').textContent = state.backlog.length;
  document.getElementById('stat-reviews').textContent = state.reviews.length;
  document.getElementById('stat-lists').textContent = state.lists.length;
}

function createPosterCard(game, options = {}) {
  const card = el('article', 'lb-poster-card');
  const frame = el('div', 'lb-poster-frame');
  frame.addEventListener('click', () => openGameDetail(game, Boolean(options.isExternal)));

  if (game.coverUrl) {
    const img = el('img');
    img.src = game.coverUrl;
    img.alt = game.title;
    img.loading = 'lazy';
    frame.appendChild(img);
  } else {
    frame.appendChild(el('div', 'lb-poster-placeholder', '🎮'));
  }

  if (options.isExternal) {
    const hover = el('div', 'lb-poster-hover');
    const btn = el('button', 'btn-lb-log', '+ Importar');
    btn.type = 'button';
    btn.addEventListener('click', async (e) => {
      e.stopPropagation();
      try {
        await api('/api/games/import', { method: 'POST', body: JSON.stringify(game) });
        showStatus(`"${game.title}" importado!`);
        await loadAll();
      } catch (err) {
        showStatus(err.message, true);
      }
    });
    hover.appendChild(btn);
    frame.appendChild(hover);
  }
  card.appendChild(frame);

  if (options.rating) {
    const meta = el('div', 'lb-poster-meta-line');
    meta.appendChild(el('span', 'lb-stars', '★'.repeat(options.rating)));
    if (options.recommended) meta.appendChild(el('span', 'lb-heart', '♥'));
    card.appendChild(meta);
  } else if (options.showTitle !== false) {
    const t = el('div', 'lb-poster-title', game.title);
    t.addEventListener('click', () => openGameDetail(game, Boolean(options.isExternal)));
    card.appendChild(t);
  }
  return card;
}

function renderProfile() {
  // Favoritos (4 primeiros jogos da primeira lista ou do catálogo)
  const favWrap = document.getElementById('profile-favorites');
  favWrap.replaceChildren();
  const favGames = (state.lists[0]?.games?.length ? state.lists[0].games : state.games).slice(0, 4);
  for (const g of favGames) {
    favWrap.appendChild(createPosterCard(g, { showTitle: false }));
  }

  // Atividade recente (4 últimas análises)
  const actWrap = document.getElementById('profile-recent-activity');
  actWrap.replaceChildren();
  for (const r of state.reviews.slice(0, 4)) {
    actWrap.appendChild(createPosterCard(r.game, { rating: r.rating, recommended: r.recommended, showTitle: false }));
  }

  // Análises recentes
  const revWrap = document.getElementById('profile-recent-reviews');
  revWrap.replaceChildren();
  for (const r of state.reviews.slice(0, 4)) {
    revWrap.appendChild(createReviewRow(r, false));
  }

  // Sidebar Backlog
  document.getElementById('side-backlog-count').textContent = state.backlog.length;
  const strip = document.getElementById('side-backlog-strip');
  strip.replaceChildren();
  for (const b of state.backlog.slice(0, 4)) {
    if (b.game.coverUrl) {
      const img = el('img');
      img.src = b.game.coverUrl;
      img.alt = b.game.title;
      strip.appendChild(img);
    }
  }

  // Sidebar Diário
  document.getElementById('side-diary-count').textContent = state.diary.length;
  const dList = document.getElementById('side-diary-list');
  dList.replaceChildren();
  for (const d of state.diary.slice(0, 7)) {
    const dt = new Date(d.occurredAt);
    const mon = dt.toLocaleString('pt-BR', { month: 'short' }).replace('.', '').toUpperCase();
    const row = el('div', 'lb-diary-row');
    row.appendChild(el('span', 'lb-cal-badge', mon));
    row.appendChild(el('span', 'lb-cal-day', String(dt.getDate())));
    row.appendChild(el('span', 'lb-diary-game', d.game.title));
    dList.appendChild(row);
  }

  // Sidebar Notas (histograma 1-5)
  document.getElementById('side-ratings-count').textContent = state.reviews.length;
  const hist = document.getElementById('side-ratings-hist');
  hist.replaceChildren();
  const counts = [1, 2, 3, 4, 5].map((star) => state.reviews.filter((r) => r.rating === star).length);
  const max = Math.max(1, ...counts);
  for (const c of counts) {
    const wrap = el('div', 'hist-bar-wrap');
    const bar = el('div', 'hist-bar');
    bar.style.height = `${Math.max(8, Math.round((c / max) * 100))}%`;
    bar.title = `${c} análise(s)`;
    wrap.appendChild(bar);
    hist.appendChild(wrap);
  }
}

function createReviewRow(r, withActions = true) {
  const row = el('article', 'lb-review-row');
  if (r.game.coverUrl) {
    const img = el('img', 'lb-review-thumb');
    img.src = r.game.coverUrl;
    img.alt = r.game.title;
    row.appendChild(img);
  }
  const body = el('div', 'lb-review-body');
  const head = el('div', 'lb-review-head');
  head.appendChild(el('h3', 'lb-review-title', r.game.title));
  if (r.game.releaseYear) head.appendChild(el('span', 'lb-review-year', String(r.game.releaseYear)));
  body.appendChild(head);

  const rLine = el('div', 'lb-review-rating-line');
  rLine.appendChild(el('span', 'lb-stars', '★'.repeat(r.rating)));
  if (r.recommended) rLine.appendChild(el('span', 'lb-heart', '♥'));
  if (r.playedPlatform) rLine.appendChild(el('span', '', `Jogado em ${r.playedPlatform}`));
  body.appendChild(rLine);

  if (r.headline) body.appendChild(el('p', 'lb-review-text', `"${r.headline}"`));
  if (r.content) body.appendChild(el('p', 'lb-review-text', r.content));

  if (withActions) {
    const acts = el('div', 'badge-row');
    const bEdit = el('button', 'btn btn-sm', 'Editar');
    bEdit.type = 'button';
    bEdit.addEventListener('click', () => openReviewDialogEdit(r));
    const bDel = el('button', 'btn btn-sm btn-danger', 'Excluir');
    bDel.type = 'button';
    bDel.addEventListener('click', async () => {
      await api(`/api/reviews/${r.id}`, { method: 'DELETE' });
      showStatus('Análise excluída.');
      await loadAll();
    });
    acts.append(bEdit, bDel);
    body.appendChild(acts);
  }

  row.appendChild(body);
  return row;
}

function openGameDetail(game, isExternal = false) {
  document.getElementById('detail-title').textContent = game.title;
  const cw = document.getElementById('detail-cover-wrap');
  cw.replaceChildren();
  if (game.coverUrl) {
    const img = el('img');
    img.src = game.coverUrl;
    img.alt = game.title;
    cw.appendChild(img);
  }
  const meta = document.getElementById('detail-meta');
  meta.replaceChildren();
  if (game.releaseYear) meta.appendChild(el('span', 'badge', String(game.releaseYear)));
  if (game.genres) meta.appendChild(el('span', 'badge', game.genres));
  document.getElementById('detail-platforms').textContent = game.platforms || '';
  document.getElementById('detail-summary').textContent = game.summary || 'Sem sinopse.';

  const acts = document.getElementById('detail-actions');
  acts.replaceChildren();
  if (isExternal) {
    const b = el('button', 'btn-lb-log', '+ Importar');
    b.type = 'button';
    b.addEventListener('click', async () => {
      await api('/api/games/import', { method: 'POST', body: JSON.stringify(game) });
      closeDialog('dialog-game-detail');
      showStatus(`"${game.title}" importado!`);
      await loadAll();
    });
    acts.appendChild(b);
  } else {
    const b1 = el('button', 'btn', '+ Backlog');
    b1.type = 'button';
    b1.addEventListener('click', () => { closeDialog('dialog-game-detail'); openBacklogDialogForGame(game.id); });
    const b2 = el('button', 'btn-lb-log', '★ Avaliar');
    b2.type = 'button';
    b2.addEventListener('click', () => { closeDialog('dialog-game-detail'); openReviewDialogForGame(game.id); });
    acts.append(b1, b2);
  }
  openDialog('dialog-game-detail');
}

function populateGameSelect(id) {
  const sel = document.getElementById(id);
  sel.replaceChildren();
  for (const g of state.games) {
    const opt = el('option', '', g.releaseYear ? `${g.title} (${g.releaseYear})` : g.title);
    opt.value = g.id;
    sel.appendChild(opt);
  }
}

function openBacklogDialogForGame(gameId) {
  document.getElementById('dialog-backlog-title').textContent = 'Adicionar ao Backlog';
  document.getElementById('backlog-item-id').value = '';
  document.getElementById('backlog-game-select-wrap').hidden = false;
  populateGameSelect('backlog-game-id');
  if (gameId) document.getElementById('backlog-game-id').value = gameId;
  openDialog('dialog-backlog');
}

function openBacklogDialogEdit(item) {
  document.getElementById('dialog-backlog-title').textContent = item.game.title;
  document.getElementById('backlog-item-id').value = item.id;
  document.getElementById('backlog-game-select-wrap').hidden = true;
  document.getElementById('backlog-status').value = item.status;
  document.getElementById('backlog-priority').value = item.priority;
  document.getElementById('backlog-notes').value = item.notes || '';
  openDialog('dialog-backlog');
}

function openReviewDialogForGame(gameId) {
  document.getElementById('dialog-review-title').textContent = 'Nova Análise';
  document.getElementById('review-id').value = '';
  document.getElementById('review-game-select-wrap').hidden = false;
  populateGameSelect('review-game-id');
  if (gameId) document.getElementById('review-game-id').value = gameId;
  document.getElementById('review-rating').value = '5';
  document.getElementById('review-platform').value = '';
  document.getElementById('review-headline').value = '';
  document.getElementById('review-content').value = '';
  document.getElementById('review-recommended').checked = true;
  openDialog('dialog-review');
}

function openReviewDialogEdit(r) {
  document.getElementById('dialog-review-title').textContent = r.game.title;
  document.getElementById('review-id').value = r.id;
  document.getElementById('review-game-select-wrap').hidden = true;
  document.getElementById('review-rating').value = String(r.rating);
  document.getElementById('review-platform').value = r.playedPlatform || '';
  document.getElementById('review-headline').value = r.headline || '';
  document.getElementById('review-content').value = r.content || '';
  document.getElementById('review-recommended').checked = r.recommended;
  openDialog('dialog-review');
}

function renderCatalog() {
  const grid = document.getElementById('local-games-grid');
  document.getElementById('local-games-count').textContent = state.games.length;
  grid.replaceChildren();
  for (const g of state.games) grid.appendChild(createPosterCard(g));
}

function renderBacklog() {
  const c = document.getElementById('backlog-list');
  c.replaceChildren();
  if (!state.backlog.length) { c.appendChild(el('div', 'empty-state', 'Nenhum item no backlog.')); return; }
  for (const item of state.backlog) {
    const card = el('article', 'list-card');
    const left = el('div', 'list-card-left');
    if (item.game.coverUrl) {
      const img = el('img', 'thumb-poster');
      img.src = item.game.coverUrl;
      img.alt = item.game.title;
      left.appendChild(img);
    }
    const info = el('div');
    info.appendChild(el('strong', '', item.game.title));
    const badges = el('div', 'badge-row');
    badges.appendChild(el('span', 'badge', STATUS_LABELS[item.status] || item.status));
    badges.appendChild(el('span', 'badge', PRIORITY_LABELS[item.priority] || item.priority));
    info.appendChild(badges);
    if (item.notes) info.appendChild(el('p', 'muted', item.notes));
    left.appendChild(info);

    const acts = el('div', 'badge-row');
    const b1 = el('button', 'btn btn-sm', 'Editar');
    b1.type = 'button';
    b1.addEventListener('click', () => openBacklogDialogEdit(item));
    const b2 = el('button', 'btn btn-sm btn-danger', 'Remover');
    b2.type = 'button';
    b2.addEventListener('click', async () => {
      await api(`/api/backlog/${item.id}`, { method: 'DELETE' });
      showStatus('Removido do backlog.');
      await loadAll();
    });
    acts.append(b1, b2);
    card.append(left, acts);
    c.appendChild(card);
  }
}

function renderReviews() {
  const c = document.getElementById('reviews-list');
  c.replaceChildren();
  if (!state.reviews.length) { c.appendChild(el('div', 'empty-state', 'Nenhuma análise ainda.')); return; }
  for (const r of state.reviews) c.appendChild(createReviewRow(r, true));
}

function renderLists() {
  const c = document.getElementById('lists-container');
  c.replaceChildren();
  if (!state.lists.length) { c.appendChild(el('div', 'empty-state', 'Nenhuma lista criada.')); return; }
  for (const list of state.lists) {
    const card = el('article', 'list-collection-card');
    card.appendChild(el('strong', '', `${list.name} (${list.games.length})`));
    if (list.description) card.appendChild(el('p', 'muted', list.description));
    if (list.games.some((g) => g.coverUrl)) {
      const strip = el('div', 'list-poster-strip');
      for (const g of list.games) {
        if (g.coverUrl) {
          const img = el('img');
          img.src = g.coverUrl;
          img.alt = g.title;
          strip.appendChild(img);
        }
      }
      card.appendChild(strip);
    }
    const ul = el('ul', 'list-games-ul');
    for (const g of list.games) {
      const li = el('li', 'list-games-li');
      li.appendChild(el('span', '', g.title));
      const b = el('button', 'btn btn-sm', 'Remover');
      b.type = 'button';
      b.addEventListener('click', async () => {
        await api(`/api/lists/${list.id}/games/${g.id}`, { method: 'DELETE' });
        await loadAll();
      });
      li.appendChild(b);
      ul.appendChild(li);
    }
    card.appendChild(ul);
    const acts = el('div', 'badge-row');
    const bAdd = el('button', 'btn btn-sm', '+ Jogo');
    bAdd.type = 'button';
    bAdd.addEventListener('click', () => {
      document.getElementById('add-to-list-id').value = list.id;
      populateGameSelect('add-to-list-game-id');
      openDialog('dialog-add-to-list');
    });
    const bDel = el('button', 'btn btn-sm btn-danger', 'Excluir');
    bDel.type = 'button';
    bDel.addEventListener('click', async () => {
      await api(`/api/lists/${list.id}`, { method: 'DELETE' });
      await loadAll();
    });
    acts.append(bAdd, bDel);
    card.appendChild(acts);
    c.appendChild(card);
  }
}

function renderDiary() {
  const c = document.getElementById('diary-timeline');
  c.replaceChildren();
  if (!state.diary.length) { c.appendChild(el('div', 'empty-state', 'Nenhum registro no diário.')); return; }
  for (const d of state.diary) {
    const card = el('article', 'list-card');
    const left = el('div', 'list-card-left');
    if (d.game.coverUrl) {
      const img = el('img', 'thumb-poster');
      img.src = d.game.coverUrl;
      img.alt = d.game.title;
      left.appendChild(img);
    }
    const info = el('div');
    info.appendChild(el('strong', '', d.game.title));
    const badges = el('div', 'badge-row');
    badges.appendChild(el('span', 'badge', DIARY_LABELS[d.eventType] || d.eventType));
    badges.appendChild(el('span', 'badge', new Date(d.occurredAt).toLocaleString('pt-BR')));
    if (d.hoursPlayed) badges.appendChild(el('span', 'badge', `${d.hoursPlayed}h`));
    info.appendChild(badges);
    info.appendChild(el('p', 'muted', d.description));
    left.appendChild(info);
    const bDel = el('button', 'btn btn-sm btn-danger', 'Apagar');
    bDel.type = 'button';
    bDel.addEventListener('click', async () => {
      await api(`/api/diary/${d.id}`, { method: 'DELETE' });
      await loadAll();
    });
    card.append(left, bDel);
    c.appendChild(card);
  }
}

async function loadAll() {
  const [games, backlog, reviews, lists, diary] = await Promise.all([
    api('/api/games'),
    api(state.backlogFilter ? `/api/backlog?status=${state.backlogFilter}` : '/api/backlog'),
    api('/api/reviews'),
    api('/api/lists'),
    api(state.diaryFilter ? `/api/diary?eventType=${state.diaryFilter}` : '/api/diary')
  ]);
  state.games = games;
  state.backlog = backlog;
  state.reviews = reviews;
  state.lists = lists;
  state.diary = diary;
  updateStats();
  renderProfile();
  renderCatalog();
  renderBacklog();
  renderReviews();
  renderLists();
  renderDiary();
}

function setupEvents() {
  for (const btn of document.querySelectorAll('[data-tab]')) {
    btn.addEventListener('click', () => switchTab(btn.dataset.tab));
  }
  for (const btn of document.querySelectorAll('[data-tab-jump]')) {
    btn.addEventListener('click', () => switchTab(btn.dataset.tabJump));
  }
  document.getElementById('btn-quick-log').addEventListener('click', () => {
    populateGameSelect('session-game-id');
    openDialog('dialog-session');
  });
  document.getElementById('btn-open-log-session').addEventListener('click', () => {
    populateGameSelect('session-game-id');
    openDialog('dialog-session');
  });
  document.getElementById('btn-open-manual-game').addEventListener('click', () => {
    document.getElementById('form-manual-game').reset();
    openDialog('dialog-manual-game');
  });
  document.getElementById('btn-open-add-backlog').addEventListener('click', () => openBacklogDialogForGame(null));
  document.getElementById('btn-open-new-review').addEventListener('click', () => openReviewDialogForGame(null));
  document.getElementById('btn-open-new-list').addEventListener('click', () => {
    document.getElementById('list-id').value = '';
    document.getElementById('form-list').reset();
    openDialog('dialog-list');
  });

  document.getElementById('form-search-games').addEventListener('submit', async (e) => {
    e.preventDefault();
    const q = document.getElementById('search-query').value;
    state.games = await api(q ? `/api/games?q=${encodeURIComponent(q)}` : '/api/games');
    renderCatalog();
  });

  document.getElementById('btn-search-igdb').addEventListener('click', async () => {
    const q = document.getElementById('search-query').value.trim();
    if (!q) return showStatus('Digite um termo para buscar na IGDB.', true);
    const results = await api(`/api/games/search?q=${encodeURIComponent(q)}`);
    const sec = document.getElementById('igdb-results-section');
    const grid = document.getElementById('igdb-results-grid');
    grid.replaceChildren();
    sec.hidden = false;
    for (const dto of results) grid.appendChild(createPosterCard(dto, { isExternal: true }));
  });

  document.getElementById('btn-close-igdb').addEventListener('click', () => {
    document.getElementById('igdb-results-section').hidden = true;
  });

  document.getElementById('form-manual-game').addEventListener('submit', async (e) => {
    e.preventDefault();
    const f = e.target;
    await api('/api/games', {
      method: 'POST',
      body: JSON.stringify({
        title: f.title.value,
        releaseYear: f.releaseYear.value ? Number(f.releaseYear.value) : null,
        coverUrl: f.coverUrl.value || null,
        genres: f.genres.value || null,
        platforms: f.platforms.value || null,
        summary: f.summary.value || null
      })
    });
    closeDialog('dialog-manual-game');
    showStatus('Jogo cadastrado!');
    await loadAll();
  });

  document.getElementById('form-backlog').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('backlog-item-id').value;
    const payload = {
      status: document.getElementById('backlog-status').value,
      priority: document.getElementById('backlog-priority').value,
      notes: document.getElementById('backlog-notes').value || null
    };
    if (id) {
      await api(`/api/backlog/${id}`, { method: 'PATCH', body: JSON.stringify(payload) });
    } else {
      payload.gameId = Number(document.getElementById('backlog-game-id').value);
      await api('/api/backlog', { method: 'POST', body: JSON.stringify(payload) });
    }
    closeDialog('dialog-backlog');
    showStatus('Backlog salvo!');
    await loadAll();
  });

  document.getElementById('form-review').addEventListener('submit', async (e) => {
    e.preventDefault();
    const id = document.getElementById('review-id').value;
    const payload = {
      rating: Number(document.getElementById('review-rating').value),
      playedPlatform: document.getElementById('review-platform').value || null,
      headline: document.getElementById('review-headline').value || null,
      content: document.getElementById('review-content').value || null,
      recommended: document.getElementById('review-recommended').checked
    };
    if (id) {
      await api(`/api/reviews/${id}`, { method: 'PUT', body: JSON.stringify(payload) });
    } else {
      payload.gameId = Number(document.getElementById('review-game-id').value);
      await api('/api/reviews', { method: 'POST', body: JSON.stringify(payload) });
    }
    closeDialog('dialog-review');
    showStatus('Análise salva!');
    await loadAll();
  });

  document.getElementById('form-list').addEventListener('submit', async (e) => {
    e.preventDefault();
    await api('/api/lists', {
      method: 'POST',
      body: JSON.stringify({
        name: document.getElementById('list-name').value,
        description: document.getElementById('list-description').value || null
      })
    });
    closeDialog('dialog-list');
    showStatus('Lista criada!');
    await loadAll();
  });

  document.getElementById('form-add-to-list').addEventListener('submit', async (e) => {
    e.preventDefault();
    const listId = document.getElementById('add-to-list-id').value;
    const gameId = document.getElementById('add-to-list-game-id').value;
    await api(`/api/lists/${listId}/games/${gameId}`, { method: 'POST' });
    closeDialog('dialog-add-to-list');
    showStatus('Jogo adicionado à lista!');
    await loadAll();
  });

  document.getElementById('form-session').addEventListener('submit', async (e) => {
    e.preventDefault();
    const h = document.getElementById('session-hours').value;
    const d = document.getElementById('session-date').value;
    await api('/api/diary/sessions', {
      method: 'POST',
      body: JSON.stringify({
        gameId: Number(document.getElementById('session-game-id').value),
        hoursPlayed: h ? Number(h) : null,
        occurredAt: d || null,
        description: document.getElementById('session-description').value || null
      })
    });
    closeDialog('dialog-session');
    showStatus('Sessão registrada!');
    await loadAll();
  });

  for (const p of document.querySelectorAll('[data-backlog-status]')) {
    p.addEventListener('click', async () => {
      for (const x of document.querySelectorAll('[data-backlog-status]')) x.classList.remove('is-active');
      p.classList.add('is-active');
      state.backlogFilter = p.dataset.backlogStatus;
      await loadAll();
    });
  }

  for (const p of document.querySelectorAll('[data-diary-type]')) {
    p.addEventListener('click', async () => {
      for (const x of document.querySelectorAll('[data-diary-type]')) x.classList.remove('is-active');
      p.classList.add('is-active');
      state.diaryFilter = p.dataset.diaryType;
      await loadAll();
    });
  }
}

async function init() {
  setupThemeToggle();
  setupDialogFallbacks();
  setupEvents();
  const status = await api('/api/games/provider-status').catch(() => ({ twitchConfigured: false }));
  const pill = document.getElementById('provider-badge');
  pill.textContent = status.twitchConfigured ? '● IGDB' : 'LOCAL';
  if (status.twitchConfigured) pill.classList.add('is-ok');
  await loadAll();
}

init();
