const state = {
  profile: {
    displayName: 'FabinhoGamer',
    tag: 'POO • 2026',
    bio: 'Catálogo pessoal, backlog e listas gamer',
    avatar: '🎮'
  },
  games: [],
  backlog: [],
  allBacklog: [],
  reviews: [],
  lists: [],
  diary: [],
  backlogFilter: '',
  backlogView: localStorage.getItem('gamelog-backlog-view') || 'list',
  activeBacklogId: null,
  activeReviewId: null
};

const STATUS_LABELS = {
  WANT_TO_PLAY: 'Quero Jogar',
  PLAYING: 'Jogando',
  ON_HOLD: 'Em Pausa',
  COMPLETED: 'Zerado',
  DROPPED: 'Abandonado'
};

const PRIORITY_LABELS = { LOW: 'Baixa', MEDIUM: 'Média', HIGH: 'Alta' };

async function api(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => null);
  if (!res.ok) throw new Error(data?.message || data?.error || `Erro HTTP ${res.status}`);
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
  for (const b of document.querySelectorAll('.top-link')) {
    b.classList.toggle('is-active', b.dataset.tab === target);
  }
  for (const p of document.querySelectorAll('.tab-panel')) {
    p.hidden = p.id !== `tab-${target}`;
  }
}

/* =========================================================
   FAVORITOS (Lista dedicada "Favoritos")
   ========================================================= */
function getFavoritesList() {
  return state.lists.find((l) => l.name.trim().toLowerCase() === 'favoritos') || null;
}

function isGameFavorited(gameId) {
  const favList = getFavoritesList();
  if (!favList) return false;
  return favList.games.some((g) => g.id === Number(gameId));
}

async function toggleFavoriteGame(game) {
  let favList = getFavoritesList();

  if (!favList) {
    favList = await api('/api/lists', {
      method: 'POST',
      body: JSON.stringify({
        name: 'Favoritos',
        description: 'Jogos favoritos exibidos na vitrine do perfil'
      })
    });
  }

  const alreadyFav = favList.games?.some((g) => g.id === Number(game.id));

  if (alreadyFav) {
    await api(`/api/lists/${favList.id}/games/${game.id}`, { method: 'DELETE' });
    showStatus(`"${game.title}" removido dos Favoritos.`);
  } else {
    if ((favList.games?.length || 0) >= 4) {
      showStatus('Você já tem 4 favoritos no perfil. Remova um antes de adicionar outro.', true);
      return false;
    }
    await api(`/api/lists/${favList.id}/games/${game.id}`, { method: 'POST' });
    showStatus(`"${game.title}" adicionado aos Favoritos!`);
  }

  await loadAll();
  return true;
}

function getGameSummaryStats(gameId) {
  const numericId = Number(gameId);
  const backlogItem = state.allBacklog.find((b) => b.game.id === numericId) || null;
  const review = state.reviews.find((r) => r.game.id === numericId) || null;
  const entries = state.diary.filter((d) => d.game.id === numericId);
  const sessions = entries.filter((d) => d.eventType === 'PLAY_SESSION' || d.hoursPlayed);
  const totalHours = entries.reduce((sum, d) => sum + (Number(d.hoursPlayed) || 0), 0);

  return {
    backlogItem,
    review,
    sessions,
    totalHours: Math.round(totalHours * 10) / 10
  };
}

function applyAvatarToElement(container, avatarValue) {
  container.replaceChildren();
  const av = (avatarValue || '🎮').trim();
  if (/^(https?:\/\/|\/|data:image\/)/i.test(av)) {
    const img = el('img');
    img.src = av;
    img.alt = 'Avatar';
    container.appendChild(img);
  } else {
    container.textContent = av;
  }
}

function renderProfileHeader() {
  const p = state.profile;
  document.getElementById('profile-name-display').textContent = p.displayName || 'FabinhoGamer';

  const tagEl = document.getElementById('profile-tag-display');
  tagEl.textContent = p.tag || '';
  tagEl.hidden = !p.tag;

  const bioEl = document.getElementById('profile-bio-display');
  bioEl.textContent = p.bio || '';
  bioEl.hidden = !p.bio;

  applyAvatarToElement(document.getElementById('profile-avatar-display'), p.avatar);
}

function updateStats() {
  document.getElementById('stat-games').textContent = state.games.length;
  document.getElementById('stat-backlog').textContent = state.allBacklog.length;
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
  renderProfileHeader();

  // Favoritos (prioriza a lista "Favoritos")
  const favWrap = document.getElementById('profile-favorites');
  favWrap.replaceChildren();
  const favList = getFavoritesList();
  const favGames = favList ? favList.games.slice(0, 4) : [];

  if (!favGames.length) {
    const emptyFav = el('div', 'empty-state', 'Nenhum favorito selecionado. Clique em qualquer jogo e toque em ☆ Favoritar.');
    emptyFav.style.gridColumn = '1 / -1';
    favWrap.appendChild(emptyFav);
  } else {
    for (const g of favGames) {
      favWrap.appendChild(createPosterCard(g, { showTitle: false }));
    }
  }

  // Atividade recente
  const actWrap = document.getElementById('profile-recent-activity');
  actWrap.replaceChildren();
  for (const r of state.reviews.slice(0, 4)) {
    actWrap.appendChild(createPosterCard(r.game, { rating: r.rating, recommended: r.recommended, showTitle: false }));
  }

  // Análises recentes
  const revWrap = document.getElementById('profile-recent-reviews');
  revWrap.replaceChildren();
  if (!state.reviews.length) {
    revWrap.appendChild(el('div', 'empty-state', 'Nenhuma análise ainda.'));
  } else {
    for (const r of state.reviews) {
      revWrap.appendChild(createReviewRow(r));
    }
  }

  // Sidebar Backlog
  document.getElementById('side-backlog-count').textContent = state.allBacklog.length;
  const strip = document.getElementById('side-backlog-strip');
  strip.replaceChildren();
  for (const b of state.allBacklog.slice(0, 4)) {
    if (b.game.coverUrl) {
      const img = el('img');
      img.src = b.game.coverUrl;
      img.alt = b.game.title;
      img.style.cursor = 'pointer';
      img.addEventListener('click', () => openGameDetail(b.game, false));
      strip.appendChild(img);
    }
  }

  // Sidebar Histórico
  document.getElementById('side-diary-count').textContent = state.diary.length;
  const dList = document.getElementById('side-diary-list');
  dList.replaceChildren();
  for (const d of state.diary.slice(0, 7)) {
    const dt = new Date(d.occurredAt);
    const mon = dt.toLocaleString('pt-BR', { month: 'short' }).replace('.', '').toUpperCase();
    const row = el('div', 'lb-diary-row');
    row.style.cursor = 'pointer';
    row.addEventListener('click', () => openGameDetail(d.game, false));
    row.appendChild(el('span', 'lb-cal-badge', mon));
    row.appendChild(el('span', 'lb-cal-day', String(dt.getDate())));
    const label = d.hoursPlayed ? `${d.game.title} (${d.hoursPlayed}h)` : d.game.title;
    row.appendChild(el('span', 'lb-diary-game', label));
    dList.appendChild(row);
  }

  // Sidebar Notas (histograma 1-5 com média e rótulos)
  const hist = document.getElementById('side-ratings-hist');
  hist.replaceChildren();

  const totalReviews = state.reviews.length;
  const avg = totalReviews
    ? (state.reviews.reduce((sum, r) => sum + r.rating, 0) / totalReviews).toFixed(1)
    : '0.0';
  document.getElementById('side-ratings-count').textContent = totalReviews
    ? `★ ${avg} • ${totalReviews}`
    : '0';

  const counts = [1, 2, 3, 4, 5].map((star) => ({
    star,
    count: state.reviews.filter((r) => r.rating === star).length
  }));
  const max = Math.max(1, ...counts.map((x) => x.count));

  for (const item of counts) {
    const col = el('div', 'hist-col');
    col.title = `${item.star} estrela(s): ${item.count} análise(s)`;

    const num = el('span', 'hist-num', item.count > 0 ? String(item.count) : '');
    const track = el('div', 'hist-bar-wrap');
    const bar = el('div', item.count > 0 ? 'hist-bar has-value' : 'hist-bar');
    bar.style.height = item.count > 0 ? `${Math.max(14, Math.round((item.count / max) * 100))}%` : '4px';
    track.appendChild(bar);

    const lbl = el('span', 'hist-lbl', `${item.star}★`);
    col.append(num, track, lbl);
    hist.appendChild(col);
  }
}

function createReviewRow(r) {
  const row = el('article', 'lb-review-row');
  if (r.game.coverUrl) {
    const img = el('img', 'lb-review-thumb');
    img.src = r.game.coverUrl;
    img.alt = r.game.title;
    img.style.cursor = 'pointer';
    img.addEventListener('click', () => openGameDetail(r.game, false));
    row.appendChild(img);
  }
  const body = el('div', 'lb-review-body');
  const head = el('div', 'lb-review-head');
  const titleEl = el('h3', 'lb-review-title', r.game.title);
  titleEl.style.cursor = 'pointer';
  titleEl.addEventListener('click', () => openGameDetail(r.game, false));
  head.appendChild(titleEl);
  if (r.game.releaseYear) head.appendChild(el('span', 'lb-review-year', String(r.game.releaseYear)));
  body.appendChild(head);

  const rLine = el('div', 'lb-review-rating-line');
  rLine.appendChild(el('span', 'lb-stars', '★'.repeat(r.rating)));
  if (r.recommended) rLine.appendChild(el('span', 'lb-heart', '♥'));
  if (r.playedPlatform) rLine.appendChild(el('span', '', `Jogado em ${r.playedPlatform}`));
  body.appendChild(rLine);

  if (r.headline) body.appendChild(el('p', 'lb-review-text', `"${r.headline}"`));
  if (r.content) body.appendChild(el('p', 'lb-review-text', r.content));

  const acts = el('div', 'badge-row');
  const bEdit = el('button', 'btn btn-sm', 'Editar');
  bEdit.type = 'button';
  bEdit.addEventListener('click', () => openUnifiedLog({ gameId: r.game.id, focus: 'review' }));
  const bDel = el('button', 'btn btn-sm btn-danger', 'Excluir');
  bDel.type = 'button';
  bDel.addEventListener('click', async () => {
    await api(`/api/reviews/${r.id}`, { method: 'DELETE' });
    showStatus('Análise excluída.');
    await loadAll();
  });
  acts.append(bEdit, bDel);
  body.appendChild(acts);

  row.appendChild(body);
  return row;
}

/* =========================================================
   MODAL UNIFICADO (+ LOG / BACKLOG / ANÁLISE / SESSÃO)
   ========================================================= */
function syncUnifiedSectionsVisibility() {
  document.getElementById('ulog-backlog-fields').hidden = !document.getElementById('ulog-enable-backlog').checked;
  document.getElementById('ulog-review-fields').hidden = !document.getElementById('ulog-enable-review').checked;
  document.getElementById('ulog-session-fields').hidden = !document.getElementById('ulog-enable-session').checked;
}

function hydrateUnifiedFormForGame(gameId, focus = 'all') {
  const numericId = Number(gameId);
  const existingBacklog = state.allBacklog.find((b) => b.game.id === numericId) || null;
  const existingReview = state.reviews.find((r) => r.game.id === numericId) || null;

  state.activeBacklogId = existingBacklog ? existingBacklog.id : null;
  state.activeReviewId = existingReview ? existingReview.id : null;

  const chkBacklog = document.getElementById('ulog-enable-backlog');
  chkBacklog.checked = Boolean(existingBacklog) || focus === 'backlog' || focus === 'all';
  document.getElementById('ulog-status').value = existingBacklog ? existingBacklog.status : 'WANT_TO_PLAY';
  document.getElementById('ulog-priority').value = existingBacklog ? existingBacklog.priority : 'MEDIUM';
  document.getElementById('ulog-backlog-notes').value = existingBacklog?.notes || '';

  const chkReview = document.getElementById('ulog-enable-review');
  chkReview.checked = Boolean(existingReview) || focus === 'review';
  document.getElementById('ulog-rating').value = existingReview ? String(existingReview.rating) : '5';
  document.getElementById('ulog-platform').value = existingReview?.playedPlatform || '';
  document.getElementById('ulog-headline').value = existingReview?.headline || '';
  document.getElementById('ulog-content').value = existingReview?.content || '';
  document.getElementById('ulog-recommended').checked = existingReview ? existingReview.recommended : true;

  const chkSession = document.getElementById('ulog-enable-session');
  chkSession.checked = focus === 'session';
  document.getElementById('ulog-hours').value = '';
  document.getElementById('ulog-date').value = '';
  document.getElementById('ulog-session-notes').value = '';

  syncUnifiedSectionsVisibility();
}

function openUnifiedLog({ gameId = null, focus = 'all' } = {}) {
  if (!state.games.length) {
    showStatus('Cadastre ou importe um jogo primeiro.', true);
    return;
  }

  populateGameSelect('ulog-game-id');
  const sel = document.getElementById('ulog-game-id');

  if (gameId) {
    sel.value = String(gameId);
    sel.disabled = true;
    const gameObj = state.games.find((g) => g.id === Number(gameId));
    document.getElementById('unified-log-title').textContent = gameObj ? gameObj.title : 'Registrar Jogo';
  } else {
    sel.disabled = false;
    document.getElementById('unified-log-title').textContent = 'Registrar Jogo (+ LOG)';
  }

  hydrateUnifiedFormForGame(sel.value, focus);
  openDialog('dialog-unified-log');
}

/* =========================================================
   MODAL COMPLETO DE DETALHES DO JOGO + BOTÃO FAVORITAR
   ========================================================= */
function openGameDetail(game, isExternal = false) {
  document.getElementById('detail-title').textContent = game.title;
  const cw = document.getElementById('detail-cover-wrap');
  cw.replaceChildren();
  if (game.coverUrl) {
    const img = el('img');
    img.src = game.coverUrl;
    img.alt = game.title;
    cw.appendChild(img);
  } else {
    cw.appendChild(el('div', 'lb-poster-placeholder', '🎮'));
  }

  const meta = document.getElementById('detail-meta');
  meta.replaceChildren();
  if (game.releaseYear) meta.appendChild(el('span', 'badge', String(game.releaseYear)));
  if (game.genres) meta.appendChild(el('span', 'badge', game.genres));

  document.getElementById('detail-platforms').textContent = game.platforms || '';
  document.getElementById('detail-summary').textContent = game.summary || 'Sem sinopse cadastrada.';

  const infoBox = document.querySelector('#dialog-game-detail .detail-info');
  const oldExtras = infoBox.querySelector('.detail-personal-stats');
  if (oldExtras) oldExtras.remove();

  const acts = document.getElementById('detail-actions');
  acts.replaceChildren();

  if (isExternal) {
    const b = el('button', 'btn-lb-log', '+ Importar para Biblioteca');
    b.type = 'button';
    b.addEventListener('click', async () => {
      await api('/api/games/import', { method: 'POST', body: JSON.stringify(game) });
      closeDialog('dialog-game-detail');
      showStatus(`"${game.title}" importado!`);
      await loadAll();
    });
    acts.appendChild(b);
  } else {
    const stats = getGameSummaryStats(game.id);
    const personal = el('div', 'detail-personal-stats');

    // Bloco 1: Backlog + Tempo Total
    const statusBox = el('div', 'detail-stat-card');
    statusBox.appendChild(el('strong', 'detail-sec-label', 'PROGRESSO & TEMPO DE JOGO'));
    const statusBadges = el('div', 'badge-row');
    statusBadges.appendChild(el('span', 'badge badge-accent', stats.backlogItem ? (STATUS_LABELS[stats.backlogItem.status] || stats.backlogItem.status) : 'Fora do Backlog'));
    if (stats.backlogItem) {
      statusBadges.appendChild(el('span', 'badge', `Prioridade ${PRIORITY_LABELS[stats.backlogItem.priority] || stats.backlogItem.priority}`));
    }
    statusBadges.appendChild(el('span', 'badge', `⏱ ${stats.totalHours}h jogadas`));
    statusBox.appendChild(statusBadges);
    if (stats.backlogItem?.notes) {
      statusBox.appendChild(el('p', 'muted', `Nota do backlog: ${stats.backlogItem.notes}`));
    }
    personal.appendChild(statusBox);

    // Bloco 2: Nota & Análise
    const reviewBox = el('div', 'detail-stat-card');
    reviewBox.appendChild(el('strong', 'detail-sec-label', 'MINHA ANÁLISE'));
    if (stats.review) {
      const rLine = el('div', 'lb-review-rating-line');
      rLine.appendChild(el('span', 'lb-stars', '★'.repeat(stats.review.rating) + '☆'.repeat(5 - stats.review.rating)));
      if (stats.review.recommended) rLine.appendChild(el('span', 'lb-heart', '♥ Recomendado'));
      if (stats.review.playedPlatform) rLine.appendChild(el('span', 'badge', stats.review.playedPlatform));
      reviewBox.appendChild(rLine);

      if (stats.review.headline) {
        reviewBox.appendChild(el('p', 'detail-review-headline', `"${stats.review.headline}"`));
      }
      if (stats.review.content) {
        reviewBox.appendChild(el('p', 'detail-review-content', stats.review.content));
      }
    } else {
      reviewBox.appendChild(el('p', 'muted', 'Você ainda não avaliou este jogo.'));
    }
    personal.appendChild(reviewBox);

    // Bloco 3: Histórico de Sessões
    if (stats.sessions.length) {
      const sessBox = el('div', 'detail-stat-card');
      sessBox.appendChild(el('strong', 'detail-sec-label', `SESSÕES REGISTRADAS (${stats.sessions.length})`));
      const ul = el('ul', 'detail-session-list');
      for (const s of stats.sessions) {
        const li = el('li');
        const dt = new Date(s.occurredAt).toLocaleDateString('pt-BR');
        const hrs = s.hoursPlayed ? `${s.hoursPlayed}h` : 'Sessão';
        const desc = s.description ? ` — ${s.description}` : '';
        li.textContent = `${dt} • ${hrs}${desc}`;
        ul.appendChild(li);
      }
      sessBox.appendChild(ul);
      personal.appendChild(sessBox);
    }

    infoBox.insertBefore(personal, acts);

    // Botão Estrela (Favoritar / Desfavoritar)
    const bFav = el('button', 'btn btn-favorite');
    bFav.type = 'button';
    const syncFavBtn = () => {
      const fav = isGameFavorited(game.id);
      bFav.textContent = fav ? '★ Favoritado' : '☆ Favoritar';
      bFav.classList.toggle('is-favorited', fav);
    };
    syncFavBtn();
    bFav.addEventListener('click', async () => {
      bFav.disabled = true;
      try {
        await toggleFavoriteGame(game);
        syncFavBtn();
      } catch (err) {
        showStatus(err.message, true);
      } finally {
        bFav.disabled = false;
      }
    });

    // Botão Editar Status / Nota / Horas
    const bLog = el('button', 'btn-lb-log', '✎ Editar Status / Nota / Horas');
    bLog.type = 'button';
    bLog.addEventListener('click', () => {
      closeDialog('dialog-game-detail');
      openUnifiedLog({ gameId: game.id, focus: 'all' });
    });

    acts.append(bFav, bLog);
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

function renderCatalog() {
  const grid = document.getElementById('local-games-grid');
  document.getElementById('local-games-count').textContent = state.games.length;
  grid.replaceChildren();
  for (const g of state.games) grid.appendChild(createPosterCard(g));
}

function syncBacklogViewButtons() {
  for (const btn of document.querySelectorAll('[data-backlog-view]')) {
    btn.classList.toggle('is-active', btn.dataset.backlogView === state.backlogView);
  }
}

function renderBacklog() {
  syncBacklogViewButtons();
  const c = document.getElementById('backlog-list');
  c.replaceChildren();

  if (!state.backlog.length) {
    c.className = 'stack-list';
    c.appendChild(el('div', 'empty-state', 'Nenhum item no backlog.'));
    return;
  }

  // Modo Grade (Capas Grandes) com informações completas
  if (state.backlogView === 'grid') {
    c.className = 'backlog-poster-grid';
    for (const item of state.backlog) {
      const stats = getGameSummaryStats(item.game.id);
      const card = el('article', 'backlog-grid-card');

      const frame = el('div', 'lb-poster-frame');
      frame.addEventListener('click', () => openGameDetail(item.game, false));

      if (item.game.coverUrl) {
        const img = el('img');
        img.src = item.game.coverUrl;
        img.alt = item.game.title;
        img.loading = 'lazy';
        frame.appendChild(img);
      } else {
        frame.appendChild(el('div', 'lb-poster-placeholder', '🎮'));
      }

      const hover = el('div', 'lb-poster-hover');
      const bEdit = el('button', 'btn btn-sm', 'Editar');
      bEdit.type = 'button';
      bEdit.addEventListener('click', (e) => {
        e.stopPropagation();
        openUnifiedLog({ gameId: item.game.id, focus: 'all' });
      });
      const bDel = el('button', 'btn btn-sm btn-danger', '✕');
      bDel.type = 'button';
      bDel.title = 'Remover do backlog';
      bDel.addEventListener('click', async (e) => {
        e.stopPropagation();
        await api(`/api/backlog/${item.id}`, { method: 'DELETE' });
        showStatus('Removido do backlog.');
        await loadAll();
      });
      hover.append(bEdit, bDel);
      frame.appendChild(hover);

      const title = el('div', 'lb-poster-title', item.game.title);
      title.addEventListener('click', () => openGameDetail(item.game, false));

      const badges = el('div', 'badge-row');
      badges.appendChild(el('span', 'badge badge-accent', STATUS_LABELS[item.status] || item.status));
      badges.appendChild(el('span', 'badge', PRIORITY_LABELS[item.priority] || item.priority));
      if (stats.totalHours > 0) {
        badges.appendChild(el('span', 'badge', `⏱ ${stats.totalHours}h`));
      }

      card.append(frame, title, badges);

      if (stats.review) {
        const rLine = el('div', 'lb-poster-meta-line');
        rLine.appendChild(el('span', 'lb-stars', '★'.repeat(stats.review.rating)));
        if (stats.review.recommended) rLine.appendChild(el('span', 'lb-heart', '♥'));
        if (stats.review.playedPlatform) rLine.appendChild(el('span', 'muted', `• ${stats.review.playedPlatform}`));
        card.appendChild(rLine);
      }

      if (item.notes) {
        card.appendChild(el('p', 'backlog-card-note', item.notes));
      } else if (stats.review?.headline) {
        card.appendChild(el('p', 'backlog-card-note', `"${stats.review.headline}"`));
      }

      c.appendChild(card);
    }
    return;
  }

  // Modo Lista Padrão com todas as informações expostas
  c.className = 'stack-list';
  for (const item of state.backlog) {
    const stats = getGameSummaryStats(item.game.id);
    const card = el('article', 'list-card backlog-rich-card');
    card.addEventListener('click', (e) => {
      if (e.target.closest('button')) return;
      openGameDetail(item.game, false);
    });

    const left = el('div', 'list-card-left');
    if (item.game.coverUrl) {
      const img = el('img', 'thumb-poster');
      img.src = item.game.coverUrl;
      img.alt = item.game.title;
      left.appendChild(img);
    }

    const info = el('div', 'backlog-rich-info');
    const titleRow = el('div', 'lb-review-head');
    titleRow.appendChild(el('strong', '', item.game.title));
    if (item.game.releaseYear) titleRow.appendChild(el('span', 'lb-review-year', String(item.game.releaseYear)));
    if (item.game.genres) titleRow.appendChild(el('span', 'muted', `• ${item.game.genres}`));
    info.appendChild(titleRow);

    const badges = el('div', 'badge-row');
    badges.appendChild(el('span', 'badge badge-accent', STATUS_LABELS[item.status] || item.status));
    badges.appendChild(el('span', 'badge', PRIORITY_LABELS[item.priority] || item.priority));
    badges.appendChild(el('span', 'badge', `⏱ ${stats.totalHours}h jogadas`));
    if (stats.review?.playedPlatform) {
      badges.appendChild(el('span', 'badge', stats.review.playedPlatform));
    } else if (item.game.platforms) {
      badges.appendChild(el('span', 'badge', item.game.platforms));
    }
    info.appendChild(badges);

    if (stats.review) {
      const rLine = el('div', 'lb-review-rating-line');
      rLine.appendChild(el('span', 'lb-stars', '★'.repeat(stats.review.rating) + '☆'.repeat(5 - stats.review.rating)));
      if (stats.review.recommended) rLine.appendChild(el('span', 'lb-heart', '♥'));
      if (stats.review.headline) rLine.appendChild(el('strong', '', `"${stats.review.headline}"`));
      info.appendChild(rLine);

      if (stats.review.content) {
        info.appendChild(el('p', 'muted', stats.review.content));
      }
    }

    if (item.notes) {
      info.appendChild(el('p', 'backlog-note-highlight', `📝 ${item.notes}`));
    }

    left.appendChild(info);

    const acts = el('div', 'badge-row');
    const bView = el('button', 'btn btn-sm', 'Detalhes');
    bView.type = 'button';
    bView.addEventListener('click', () => openGameDetail(item.game, false));

    const b1 = el('button', 'btn btn-sm', 'Editar');
    b1.type = 'button';
    b1.addEventListener('click', () => openUnifiedLog({ gameId: item.game.id, focus: 'all' }));

    const b2 = el('button', 'btn btn-sm btn-danger', 'Remover');
    b2.type = 'button';
    b2.addEventListener('click', async () => {
      await api(`/api/backlog/${item.id}`, { method: 'DELETE' });
      showStatus('Removido do backlog.');
      await loadAll();
    });
    acts.append(bView, b1, b2);
    card.append(left, acts);
    c.appendChild(card);
  }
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
          img.style.cursor = 'pointer';
          img.addEventListener('click', () => openGameDetail(g, false));
          strip.appendChild(img);
        }
      }
      card.appendChild(strip);
    }
    const ul = el('ul', 'list-games-ul');
    for (const g of list.games) {
      const li = el('li', 'list-games-li');
      const titleSpan = el('span', '', g.title);
      titleSpan.style.cursor = 'pointer';
      titleSpan.addEventListener('click', () => openGameDetail(g, false));
      li.appendChild(titleSpan);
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

async function loadAll() {
  const [profile, games, allBacklog, filteredBacklog, reviews, lists, diary] = await Promise.all([
    api('/api/profile').catch(() => state.profile),
    api('/api/games'),
    api('/api/backlog'),
    api(state.backlogFilter ? `/api/backlog?status=${state.backlogFilter}` : '/api/backlog'),
    api('/api/reviews'),
    api('/api/lists'),
    api('/api/diary')
  ]);
  state.profile = profile;
  state.games = games;
  state.allBacklog = allBacklog;
  state.backlog = filteredBacklog;
  state.reviews = reviews;
  state.lists = lists;
  state.diary = diary;
  updateStats();
  renderProfile();
  renderCatalog();
  renderBacklog();
  renderLists();
}

function setupEvents() {
  for (const btn of document.querySelectorAll('[data-tab]')) {
    btn.addEventListener('click', (e) => {
      e.preventDefault();
      switchTab(btn.dataset.tab);
    });
  }
  for (const btn of document.querySelectorAll('[data-tab-jump]')) {
    btn.addEventListener('click', () => switchTab(btn.dataset.tabJump));
  }

  document.getElementById('btn-quick-log').addEventListener('click', () => openUnifiedLog({ focus: 'all' }));
  document.getElementById('btn-open-new-review-profile').addEventListener('click', () => openUnifiedLog({ focus: 'review' }));
  document.getElementById('btn-open-add-backlog').addEventListener('click', () => openUnifiedLog({ focus: 'backlog' }));

  document.getElementById('ulog-game-id').addEventListener('change', (e) => {
    hydrateUnifiedFormForGame(e.target.value, 'all');
  });

  for (const chkId of ['ulog-enable-backlog', 'ulog-enable-review', 'ulog-enable-session']) {
    document.getElementById(chkId).addEventListener('change', syncUnifiedSectionsVisibility);
  }

  document.getElementById('form-unified-log').addEventListener('submit', async (e) => {
    e.preventDefault();
    const gameId = Number(document.getElementById('ulog-game-id').value);
    const saveBacklog = document.getElementById('ulog-enable-backlog').checked;
    const saveReview = document.getElementById('ulog-enable-review').checked;
    const saveSession = document.getElementById('ulog-enable-session').checked;

    if (!saveBacklog && !saveReview && !saveSession) {
      showStatus('Marque pelo menos uma seção para salvar.', true);
      return;
    }

    try {
      const requests = [];

      if (saveBacklog) {
        const backlogPayload = {
          status: document.getElementById('ulog-status').value,
          priority: document.getElementById('ulog-priority').value,
          notes: document.getElementById('ulog-backlog-notes').value || null
        };
        if (state.activeBacklogId) {
          requests.push(api(`/api/backlog/${state.activeBacklogId}`, { method: 'PATCH', body: JSON.stringify(backlogPayload) }));
        } else {
          requests.push(api('/api/backlog', { method: 'POST', body: JSON.stringify({ ...backlogPayload, gameId }) }));
        }
      }

      if (saveReview) {
        const reviewPayload = {
          rating: Number(document.getElementById('ulog-rating').value),
          playedPlatform: document.getElementById('ulog-platform').value || null,
          headline: document.getElementById('ulog-headline').value || null,
          content: document.getElementById('ulog-content').value || null,
          recommended: document.getElementById('ulog-recommended').checked
        };
        if (state.activeReviewId) {
          requests.push(api(`/api/reviews/${state.activeReviewId}`, { method: 'PUT', body: JSON.stringify(reviewPayload) }));
        } else {
          requests.push(api('/api/reviews', { method: 'POST', body: JSON.stringify({ ...reviewPayload, gameId }) }));
        }
      }

      if (saveSession) {
        const h = document.getElementById('ulog-hours').value;
        const d = document.getElementById('ulog-date').value;
        requests.push(api('/api/diary/sessions', {
          method: 'POST',
          body: JSON.stringify({
            gameId,
            hoursPlayed: h ? Number(h) : null,
            occurredAt: d || null,
            description: document.getElementById('ulog-session-notes').value || null
          })
        }));
      }

      await Promise.all(requests);
      closeDialog('dialog-unified-log');
      showStatus('Registro salvo com sucesso!');
      await loadAll();
    } catch (err) {
      showStatus(err.message, true);
    }
  });

  // Editar Perfil + Upload de Foto
  const fileInput = document.getElementById('profile-input-file');
  const avatarTextInput = document.getElementById('profile-input-avatar');
  const avatarPreview = document.getElementById('profile-avatar-preview');

  document.getElementById('btn-edit-profile').addEventListener('click', () => {
    fileInput.value = '';
    document.getElementById('profile-input-name').value = state.profile.displayName || '';
    document.getElementById('profile-input-tag').value = state.profile.tag || '';
    avatarTextInput.value = state.profile.avatar || '';
    document.getElementById('profile-input-bio').value = state.profile.bio || '';
    applyAvatarToElement(avatarPreview, state.profile.avatar);
    openDialog('dialog-profile');
  });

  fileInput.addEventListener('change', () => {
    const file = fileInput.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (ev) => applyAvatarToElement(avatarPreview, ev.target.result);
    reader.readAsDataURL(file);
  });

  avatarTextInput.addEventListener('input', () => {
    if (!fileInput.files?.length) {
      applyAvatarToElement(avatarPreview, avatarTextInput.value || '🎮');
    }
  });

  document.getElementById('btn-reset-avatar').addEventListener('click', () => {
    fileInput.value = '';
    avatarTextInput.value = '🎮';
    applyAvatarToElement(avatarPreview, '🎮');
  });

  document.getElementById('form-profile').addEventListener('submit', async (e) => {
    e.preventDefault();
    try {
      let updated = await api('/api/profile', {
        method: 'PUT',
        body: JSON.stringify({
          displayName: document.getElementById('profile-input-name').value,
          tag: document.getElementById('profile-input-tag').value,
          avatar: avatarTextInput.value,
          bio: document.getElementById('profile-input-bio').value
        })
      });

      const selectedFile = fileInput.files?.[0];
      if (selectedFile) {
        const formData = new FormData();
        formData.append('file', selectedFile);
        const res = await fetch('/api/profile/avatar', { method: 'POST', body: formData });
        const data = await res.json().catch(() => null);
        if (!res.ok) throw new Error(data?.message || data?.error || 'Erro ao enviar foto.');
        updated = data;
      }

      state.profile = updated;
      renderProfileHeader();
      closeDialog('dialog-profile');
      showStatus('Perfil atualizado!');
    } catch (err) {
      showStatus(err.message, true);
    }
  });

  document.getElementById('btn-open-manual-game').addEventListener('click', () => {
    document.getElementById('form-manual-game').reset();
    openDialog('dialog-manual-game');
  });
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

  for (const p of document.querySelectorAll('[data-backlog-status]')) {
    p.addEventListener('click', async () => {
      for (const x of document.querySelectorAll('[data-backlog-status]')) x.classList.remove('is-active');
      p.classList.add('is-active');
      state.backlogFilter = p.dataset.backlogStatus;
      await loadAll();
    });
  }

  for (const btn of document.querySelectorAll('[data-backlog-view]')) {
    btn.addEventListener('click', () => {
      state.backlogView = btn.dataset.backlogView;
      localStorage.setItem('gamelog-backlog-view', state.backlogView);
      renderBacklog();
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