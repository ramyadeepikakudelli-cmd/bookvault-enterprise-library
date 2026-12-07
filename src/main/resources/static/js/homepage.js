(function(){
  const STORAGE_KEY = 'bookvault-corp-v1';
  const BASE_URL = (window.location.origin && window.location.origin !== "null" && window.location.protocol.startsWith("http"))
      ? window.location.origin
      : "http://localhost:8080";
  const API_BASE = `${BASE_URL}/books`;

  function cid(){ return 'b' + Math.random().toString(36).slice(2,10); }
  function todayISO(){ return new Date().toISOString().slice(0,10); }
  function daysFromToday(days){
    const d = new Date(); d.setDate(d.getDate() + days); return d.toISOString().slice(0,10);
  }
  function daysSince(dateStr){
    const then = new Date(dateStr); const now = new Date();
    return Math.max(0, Math.floor((now-then)/(1000*60*60*24)));
  }

  // Convert Backend Book to Frontend Model
  function mapFromBackend(b){
    return {
      id: b.bookId,
      title: b.title,
      author: b.author || '',
      genre: b.genre || 'Technology & Cloud',
      isbn: b.isbn || 'ISBN-N/A',
      quantity: b.quantity || 1,
      status: b.status || (b.borrowed ? 'Issued' : 'Available'),
      rating: b.rating || 5,
      notes: b.notes || '',
      lentTo: b.borrowedTo || null,
      department: b.department || null,
      lentDate: b.issueDate || null,
      dueDate: b.dueDate || null
    };
  }

  // Convert Frontend Model to Backend Book
  function mapToBackend(b){
    return {
      title: b.title,
      author: b.author,
      genre: b.genre,
      isbn: b.isbn,
      quantity: b.quantity,
      status: b.status,
      rating: b.rating,
      notes: b.notes,
      borrowed: Boolean(b.lentTo),
      borrowedTo: b.lentTo || null,
      department: b.department || null,
      issueDate: b.lentDate || null,
      dueDate: b.dueDate || null
    };
  }

  const seedCorporateData = [
    {id: cid(), title:"Designing Data-Intensive Applications", author:"Martin Kleppmann", genre:"Technology & Cloud", isbn:"978-1449373320", quantity:3, status:"Available", rating:5, notes:"Distributed systems reference.", lentTo:null, department:null, lentDate:null, dueDate:null},
    {id: cid(), title:"Clean Architecture", author:"Robert C. Martin", genre:"Software Engineering", isbn:"978-0134494164", quantity:2, status:"Issued", rating:5, notes:"Software structure and craftsmanship.", lentTo:"EMP-1024 - Sarah Chen", department:"Engineering", lentDate:todayISO(), dueDate:daysFromToday(21)},
    {id: cid(), title:"The Lean Startup", author:"Eric Ries", genre:"Business Strategy", isbn:"978-0307887894", quantity:4, status:"Available", rating:4, notes:"Agile product development.", lentTo:null, department:null, lentDate:null, dueDate:null},
    {id: cid(), title:"Artificial Intelligence: A Modern Approach", author:"Stuart Russell", genre:"AI & Machine Learning", isbn:"978-0134610993", quantity:2, status:"Issued", rating:5, notes:"Core AI textbook.", lentTo:"EMP-2089 - David Patel", department:"R&D", lentDate:todayISO(), dueDate:daysFromToday(21)},
    {id: cid(), title:"Building Microservices", author:"Sam Newman", genre:"Technology & Cloud", isbn:"978-1492034025", quantity:2, status:"Available", rating:5, notes:"Microservice design patterns.", lentTo:null, department:null, lentDate:null, dueDate:null}
  ];

  function loadBooksLocal(){
    try{
      const raw = localStorage.getItem(STORAGE_KEY);
      if(raw){ return JSON.parse(raw); }
    }catch(e){ console.error('Could not read saved corporate library, starting fresh.', e); }
    saveBooksLocal(seedCorporateData);
    return seedCorporateData;
  }

  function saveBooksLocal(data){
    try{ localStorage.setItem(STORAGE_KEY, JSON.stringify(data)); }
    catch(e){ console.error('Could not save to localStorage.', e); }
  }

  let books = loadBooksLocal();
  let currentStatusFilter = 'all';
  let currentGenreFilter = 'all';
  let currentSearch = '';
  let editingId = null;
  let lendingId = null;

  async function syncWithBackend(){
    try{
      const res = await fetch(API_BASE);
      if(res.ok){
        const backendBooks = await res.json();
        if(Array.isArray(backendBooks) && backendBooks.length > 0){
          books = backendBooks.map(mapFromBackend);
          saveBooksLocal(books);
          render();
        } else if(Array.isArray(backendBooks) && backendBooks.length === 0 && books.length > 0){
          for(const b of books){
            await fetch(API_BASE, {
              method: 'POST',
              headers: {'Content-Type': 'application/json'},
              body: JSON.stringify(mapToBackend(b))
            }).catch(()=>{});
          }
          const refreshed = await fetch(API_BASE).then(r => r.json()).catch(()=>[]);
          if(refreshed.length > 0){
            books = refreshed.map(mapFromBackend);
            saveBooksLocal(books);
            render();
          }
        }
      }
    }catch(err){
      console.warn("Backend not reached, working with local cache:", err.message);
    }
  }

  const statusLabels = {
    'Available': 'Available for Checkout',
    'Issued': 'Issued / On Loan',
    'Reserved': 'Reserved'
  };
  const statusColors = {
    'Available': '#16A34A',
    'Issued': '#EA580C',
    'Reserved': '#2563EB'
  };

  const genreClass = g => {
    const k = (g||'').toLowerCase();
    if(k.includes('tech') || k.includes('cloud')) return 'science';
    if(k.includes('software') || k.includes('ai')) return 'fiction';
    if(k.includes('business') || k.includes('manage')) return 'history';
    if(k.includes('leader')) return 'philosophy';
    return 'other';
  };

  function render(){
    renderStats();
    renderLoanPanel();
    renderGenreFilterOptions();
    renderTabs();
    renderGrid();
  }

  function renderStats(){
    const total = books.length;
    const available = books.filter(b=>b.status==='Available' && !b.lentTo).length;
    const onLoan = books.filter(b=>b.lentTo || b.status==='Issued').length;
    const reserved = books.filter(b=>b.status==='Reserved').length;

    const chips = [
      {key:'all', num: total, lbl:'Total Catalog'},
      {key:'Available', num: available, lbl:'Available'},
      {key:'Issued', num: onLoan, lbl:'On Loan / Issued'},
      {key:'Reserved', num: reserved, lbl:'Reserved'}
    ];
    const el = document.getElementById('statChips');
    if(!el) return;
    el.innerHTML = chips.map(c => `
      <button class="stat-chip ${currentStatusFilter===c.key?'active':''}" data-status="${c.key}">
        <div class="num">${c.num}</div>
        <div class="lbl">${c.lbl}</div>
      </button>
    `).join('');
    el.querySelectorAll('.stat-chip').forEach(btn=>{
      btn.addEventListener('click', ()=>{ currentStatusFilter = btn.dataset.status; render(); });
    });
  }

  function renderLoanPanel(){
    const lent = books.filter(b=>b.lentTo || b.status==='Issued');
    const el = document.getElementById('loanPanel');
    if(!el) return;
    if(lent.length === 0){ el.innerHTML = ''; return; }
    el.innerHTML = `
      <div class="loan-panel">
        <h3>🏢 Corporate Books Currently On Loan (${lent.length})</h3>
        <div class="loan-list">
          ${lent.map(b => `
            <div class="loan-row">
              <div class="who">"${escapeHtml(b.title)}" → <b>${escapeHtml(b.lentTo || 'Staff')}</b>
                <span class="since">${b.department ? '(' + escapeHtml(b.department) + ')' : ''} · Due: ${b.dueDate || 'In 21 days'}</span>
              </div>
              <div class="actions">
                <button class="mini-btn primary" data-return="${b.id}">Record Return & Restock</button>
              </div>
            </div>
          `).join('')}
        </div>
      </div>
    `;
    el.querySelectorAll('[data-return]').forEach(btn=>{
      btn.addEventListener('click', async ()=>{
        await handleReturnBook(btn.dataset.return);
      });
    });
  }

  function renderGenreFilterOptions(){
    const sel = document.getElementById('genreFilter');
    if(!sel) return;
    const current = currentGenreFilter;
    const genres = Array.from(new Set(books.map(b=>b.genre))).sort();
    sel.innerHTML = `<option value="all">All Domains</option>` + genres.map(g=>`<option value="${escapeHtml(g)}">${escapeHtml(g)}</option>`).join('');
    sel.value = genres.includes(current) ? current : 'all';
    currentGenreFilter = sel.value;
  }

  function renderTabs(){
    const tabs = [
      {key:'all', label:'All Domains'},
      {key:'Available', label:'Available'},
      {key:'Issued', label:'On Loan'},
      {key:'Reserved', label:'Reserved'}
    ];
    const el = document.getElementById('statusTabs');
    if(!el) return;
    el.innerHTML = tabs.map(t=>`<button class="tab ${currentStatusFilter===t.key?'active':''}" data-status="${t.key}">${t.label}</button>`).join('');
    el.querySelectorAll('.tab').forEach(btn=>{
      btn.addEventListener('click', ()=>{ currentStatusFilter = btn.dataset.status; render(); });
    });
  }

  function passesFilter(b){
    if(currentStatusFilter !== 'all'){
      if(currentStatusFilter === 'Issued' && !b.lentTo && b.status !== 'Issued') return false;
      if(currentStatusFilter === 'Available' && (b.lentTo || b.status !== 'Available')) return false;
      if(currentStatusFilter === 'Reserved' && b.status !== 'Reserved') return false;
    }
    if(currentGenreFilter !== 'all' && b.genre !== currentGenreFilter) return false;
    if(currentSearch){
      const q = currentSearch.toLowerCase();
      const matchTitle = b.title && b.title.toLowerCase().includes(q);
      const matchAuthor = b.author && b.author.toLowerCase().includes(q);
      const matchIsbn = b.isbn && b.isbn.toLowerCase().includes(q);
      if(!matchTitle && !matchAuthor && !matchIsbn) return false;
    }
    return true;
  }

  function renderGrid(){
    const list = books.filter(passesFilter);
    const grid = document.getElementById('bookGrid');
    const empty = document.getElementById('emptyState');
    if(!grid) return;
    if(list.length === 0){
      grid.innerHTML = ''; if(empty) empty.style.display = 'block'; return;
    }
    if(empty) empty.style.display = 'none';
    grid.innerHTML = list.map(b => `
      <article class="book ${genreClass(b.genre)}" data-id="${b.id}">
        <div class="spine-rule"></div>
        <div class="top-row">
          <span class="genre-mark">${escapeHtml(b.genre)}</span>
          <span class="status-dot" style="background:${statusColors[b.status] || '#16A34A'}" title="${statusLabels[b.status] || b.status}"></span>
        </div>
        <div>
          <h3>${escapeHtml(b.title)}</h3>
          <p class="author">${escapeHtml(b.author || 'Corporate Reference')}</p>
          <div class="badge-row">
            <span class="badge">${b.status === 'Issued' ? 'On Loan' : (b.status || 'Available')}</span>
            <span class="badge">ISBN: ${escapeHtml(b.isbn || 'N/A')}</span>
            <span class="badge">Copies: ${b.quantity || 1}</span>
            ${b.lentTo ? `<span class="badge lent">With ${escapeHtml(b.lentTo)}</span>` : ''}
          </div>
        </div>
        <div class="card-actions">
          <button data-edit="${b.id}">Edit</button>
          ${b.lentTo || b.status === 'Issued'
            ? `<button data-return="${b.id}">Restock</button>`
            : `<button data-lend="${b.id}">Checkout</button>`}
        </div>
      </article>
    `).join('');

    grid.querySelectorAll('[data-edit]').forEach(btn=>btn.addEventListener('click', e=>{ e.stopPropagation(); openEditModal(btn.dataset.edit); }));
    grid.querySelectorAll('[data-lend]').forEach(btn=>btn.addEventListener('click', e=>{ e.stopPropagation(); openLendModal(btn.dataset.lend); }));
    grid.querySelectorAll('[data-return]').forEach(btn=>btn.addEventListener('click', async e=>{
      e.stopPropagation();
      await handleReturnBook(btn.dataset.return);
    }));
  }

  function escapeHtml(s){
    return String(s ?? '').replace(/[&<>"']/g, m => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[m]));
  }

  const bookModalOverlay = document.getElementById('bookModalOverlay');
  const modalTitle = document.getElementById('modalTitle');
  const fTitle = document.getElementById('f-title');
  const fAuthor = document.getElementById('f-author');
  const fGenre = document.getElementById('f-genre');
  const fGenreCustom = document.getElementById('f-genre-custom');
  const customGenreField = document.getElementById('customGenreField');
  const fIsbn = document.getElementById('f-isbn');
  const fQty = document.getElementById('f-qty');
  const fStatus = document.getElementById('f-status');
  const fNotes = document.getElementById('f-notes');
  const deleteBookBtn = document.getElementById('deleteBookBtn');

  if(document.getElementById('openAddBtn')) document.getElementById('openAddBtn').addEventListener('click', ()=>openAddModal());
  if(document.getElementById('cancelBookBtn')) document.getElementById('cancelBookBtn').addEventListener('click', closeBookModal);
  if(bookModalOverlay) bookModalOverlay.addEventListener('click', e=>{ if(e.target === bookModalOverlay) closeBookModal(); });

  if(fGenre) fGenre.addEventListener('change', ()=>{
    if(customGenreField) customGenreField.style.display = fGenre.value === 'Other' ? 'block' : 'none';
  });

  function openAddModal(){
    editingId = null;
    modalTitle.textContent = 'Add Book to Corporate Catalog';
    fTitle.value=''; fAuthor.value=''; fGenre.value='Technology & Cloud';
    if(fGenreCustom) fGenreCustom.value='';
    if(customGenreField) customGenreField.style.display='none';
    if(fIsbn) fIsbn.value='978-';
    if(fQty) fQty.value='1';
    if(fStatus) fStatus.value='Available';
    if(fNotes) fNotes.value='';
    if(deleteBookBtn) deleteBookBtn.style.display='none';
    bookModalOverlay.classList.add('open');
    fTitle.focus();
  }

  function openEditModal(id){
    const b = books.find(x=>String(x.id)===String(id)); if(!b) return;
    editingId = b.id;
    modalTitle.textContent = 'Edit Corporate Book Info';
    fTitle.value = b.title;
    fAuthor.value = b.author;
    if(fGenre) fGenre.value = b.genre || 'Technology & Cloud';
    if(fIsbn) fIsbn.value = b.isbn || '978-';
    if(fQty) fQty.value = b.quantity || 1;
    if(fStatus) fStatus.value = b.status || 'Available';
    if(fNotes) fNotes.value = b.notes || '';
    if(deleteBookBtn) deleteBookBtn.style.display='inline-block';
    bookModalOverlay.classList.add('open');
  }

  function closeBookModal(){ if(bookModalOverlay) bookModalOverlay.classList.remove('open'); }

  // SAVE BOOK (POST / PUT)
  if(document.getElementById('saveBookBtn')) document.getElementById('saveBookBtn').addEventListener('click', async ()=>{
    const title = fTitle.value.trim();
    if(!title){ fTitle.focus(); return; }
    const author = fAuthor.value.trim();
    const genre = fGenre.value === 'Other' ? ((fGenreCustom && fGenreCustom.value.trim()) || 'Other') : fGenre.value;
    const isbn = fIsbn ? fIsbn.value.trim() : '978-';
    const quantity = fQty ? (parseInt(fQty.value.trim(), 10) || 1) : 1;
    const status = fStatus ? fStatus.value : 'Available';
    const notes = fNotes ? fNotes.value.trim() : '';

    const payload = { title, author, genre, isbn, quantity, status, rating: 5, notes };

    if(editingId){
      const b = books.find(x=>String(x.id)===String(editingId));
      if(b){
        Object.assign(b, { title, author, genre, isbn, quantity, status, notes });
        if(!isNaN(Number(editingId))){
          try{
            await fetch(`${API_BASE}/${editingId}`, {
              method: 'PUT',
              headers: {'Content-Type': 'application/json'},
              body: JSON.stringify(mapToBackend(b))
            });
          }catch(err){ console.warn("Backend update failed:", err); }
        }
      }
    } else {
      let createdBook = {
        id: cid(), title, author, genre, isbn, quantity, status, rating: 5,
        notes, lentTo: null, department: null, lentDate: null, dueDate: null
      };

      try{
        const res = await fetch(API_BASE, {
          method: 'POST',
          headers: {'Content-Type': 'application/json'},
          body: JSON.stringify(payload)
        });
        if(res.ok){
          const savedBackend = await res.json();
          createdBook = mapFromBackend(savedBackend);
        }
      }catch(err){ console.warn("Backend save failed:", err); }
      books.push(createdBook);
    }

    saveBooksLocal(books);
    closeBookModal();
    render();
  });

  // DELETE BOOK
  if(deleteBookBtn) deleteBookBtn.addEventListener('click', async ()=>{
    if(!editingId) return;
    if(confirm('Remove this title from corporate catalog?')){
      if(!isNaN(Number(editingId))){
        try{
          await fetch(`${API_BASE}/${editingId}`, { method: 'DELETE' });
        }catch(err){ console.warn("Backend delete failed:", err); }
      }
      books = books.filter(b=>String(b.id)!==String(editingId));
      saveBooksLocal(books);
      closeBookModal();
      render();
    }
  });

  // LEND / CHECKOUT MODAL
  const lendModalOverlay = document.getElementById('lendModalOverlay');
  const lendBookTitle = document.getElementById('lendBookTitle');
  const fBorrower = document.getElementById('f-borrower');
  const fDept = document.getElementById('f-dept');
  const fLendDate = document.getElementById('f-lend-date');
  const fDueDate = document.getElementById('f-due-date');

  function openLendModal(id){
    lendingId = id;
    const b = books.find(x=>String(x.id)===String(id)); if(!b) return;
    lendBookTitle.textContent = `"${b.title}"`;
    fBorrower.value='';
    if(fLendDate) fLendDate.value = todayISO();
    if(fDueDate) fDueDate.value = daysFromToday(21);
    lendModalOverlay.classList.add('open');
    fBorrower.focus();
  }

  if(document.getElementById('cancelLendBtn')) document.getElementById('cancelLendBtn').addEventListener('click', ()=>lendModalOverlay.classList.remove('open'));
  if(lendModalOverlay) lendModalOverlay.addEventListener('click', e=>{ if(e.target===lendModalOverlay) lendModalOverlay.classList.remove('open'); });

  if(document.getElementById('saveLendBtn')) document.getElementById('saveLendBtn').addEventListener('click', async ()=>{
    const emp = fBorrower.value.trim();
    if(!emp){ fBorrower.focus(); return; }
    const dept = fDept ? fDept.value : 'Engineering';
    const issueDate = (fLendDate && fLendDate.value) || todayISO();
    const dueDate = (fDueDate && fDueDate.value) || daysFromToday(21);

    const b = books.find(x=>String(x.id)===String(lendingId));
    if(b){
      b.lentTo = emp;
      b.department = dept;
      b.lentDate = issueDate;
      b.dueDate = dueDate;
      b.status = 'Issued';

      if(!isNaN(Number(lendingId))){
        try{
          await fetch(`${API_BASE}/${lendingId}/issue?employeeName=${encodeURIComponent(emp)}&department=${encodeURIComponent(dept)}&dueDate=${encodeURIComponent(dueDate)}`, {
            method: 'POST'
          });
        }catch(err){ console.warn("Backend issue failed:", err); }
      }
      saveBooksLocal(books);
    }
    lendModalOverlay.classList.remove('open');
    render();
  });

  // RETURN BOOK
  async function handleReturnBook(bookId){
    const b = books.find(x=>String(x.id)===String(bookId));
    if(b){
      b.lentTo = null;
      b.department = null;
      b.lentDate = null;
      b.dueDate = null;
      b.status = 'Available';

      if(!isNaN(Number(bookId))){
        try{
          await fetch(`${API_BASE}/${bookId}/return`, { method: 'POST' });
        }catch(err){ console.warn("Backend return failed:", err); }
      }
      saveBooksLocal(books);
      render();
    }
  }

  if(document.getElementById('searchInput')) document.getElementById('searchInput').addEventListener('input', e=>{
    currentSearch = e.target.value; renderGrid();
  });
  if(document.getElementById('genreFilter')) document.getElementById('genreFilter').addEventListener('change', e=>{
    currentGenreFilter = e.target.value; renderGrid();
  });

  // LOGOUT
  const logoutBtn = document.getElementById('logoutBtn');
  if(logoutBtn){
    logoutBtn.addEventListener('click', ()=>{
      if(confirm('Are you sure you want to log out from the Corporate Library Portal?')){
        localStorage.removeItem('token');
        alert('You have successfully logged out.');
        window.location.href = 'login.html';
      }
    });
  }

  render();
  syncWithBackend();
})();
