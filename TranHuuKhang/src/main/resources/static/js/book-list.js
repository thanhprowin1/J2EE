(() => {
  const API_BASE = "/api/v1/books";

  const shelf = document.getElementById("booksShelf");
  const statusEl = document.getElementById("booksStatus");
  const template = document.getElementById("bookCardTemplate");

  const shelfPrevBtn = document.getElementById("shelfPrevBtn");
  const shelfNextBtn = document.getElementById("shelfNextBtn");

  const searchForm = document.getElementById("bookSearchForm");
  const searchInput = document.getElementById("bookSearchInput");
  const sortBySelect = document.getElementById("sortBy");
  const pageSizeSelect = document.getElementById("pageSize");

  const prevBtn = document.getElementById("prevPageBtn");
  const nextBtn = document.getElementById("nextPageBtn");
  const pageLabel = document.getElementById("pageLabel");

  if (!shelf || !statusEl || !template) return;

  function getParams() {
    const sp = new URLSearchParams(window.location.search);
    return {
      pageNo: parseInt(sp.get("pageNo") || "0", 10) || 0,
      pageSize: parseInt(sp.get("pageSize") || "20", 10) || 20,
      sortBy: sp.get("sortBy") || "id",
      keyword: sp.get("keyword") || "",
    };
  }

  function setParams(next) {
    const sp = new URLSearchParams(window.location.search);
    Object.entries(next).forEach(([k, v]) => {
      if (v === undefined || v === null || v === "") sp.delete(k);
      else sp.set(k, String(v));
    });
    const newUrl = `${window.location.pathname}?${sp.toString()}`;
    window.history.replaceState(null, "", newUrl);
  }

  function fmtPrice(price) {
    if (price === null || price === undefined) return "-";
    if (typeof price === "number") return price.toFixed(2);
    return String(price);
  }

  function clearItems() {
    shelf.innerHTML = "";
  }

  function renderEmpty(message) {
    clearItems();
    const div = document.createElement("div");
    div.className = "w-100 text-center text-muted py-5";
    div.textContent = message;
    shelf.appendChild(div);
  }

  function coverFallbackDataUri(title) {
    const t = (title || "Book").replace(/</g, "&lt;").replace(/>/g, "&gt;");
    const svg =
      `<svg xmlns="http://www.w3.org/2000/svg" width="420" height="560">` +
      `<defs><linearGradient id="g" x1="0" x2="1" y1="0" y2="1">` +
      `<stop offset="0" stop-color="#0ea5b7"/><stop offset="1" stop-color="#22c55e"/>` +
      `</linearGradient></defs>` +
      `<rect width="100%" height="100%" rx="28" fill="url(#g)"/>` +
      `<rect x="28" y="28" width="364" height="504" rx="22" fill="rgba(255,255,255,.12)"/>` +
      `<text x="50%" y="52%" fill="rgba(255,255,255,.92)" font-family="Segoe UI, Arial" font-size="32" font-weight="700" text-anchor="middle">` +
      `${t.length > 18 ? t.slice(0, 18) + "…" : t}` +
      `</text>` +
      `</svg>`;
    return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`;
  }

  function buildCard(book) {
    const frag = template.content.cloneNode(true);
    const card = frag.querySelector(".book-card");

    const title = book.title ?? "";
    const author = book.author ?? "";
    const category = book.category ?? "";
    const imgUrl = book.imageUrl ?? "";

    card.querySelector(".book-title").textContent = title;
    card.querySelector(".book-author").textContent = author;
    card.querySelector(".book-price").textContent = `${fmtPrice(book.price)} đ`;

    const badge = card.querySelector(".book-badge");
    if (badge) {
      badge.textContent = category || "Uncategorized";
      if (!category) badge.classList.add("is-muted");
    }

    const img = card.querySelector(".book-cover");
    if (img) {
      img.src = imgUrl || coverFallbackDataUri(title);
      img.loading = "lazy";
      img.addEventListener("error", () => {
        img.src = coverFallbackDataUri(title);
      }, { once: true });
    }

    const id = book.id;
    const edit = card.querySelector(".btn-edit");
    const del = card.querySelector(".btn-delete");
    const add = card.querySelector(".btn-add-to-cart");

    if (edit && id) edit.setAttribute("href", `/books/edit/${encodeURIComponent(id)}`);
    if (del && id) del.setAttribute("href", `/books/delete/${encodeURIComponent(id)}`);
    if (add && id) add.setAttribute("href", `/books/addToCart/${encodeURIComponent(id)}`);

    return frag;
  }

  async function load() {
    const { pageNo, pageSize, sortBy, keyword } = getParams();

    // hydrate controls
    if (searchInput) searchInput.value = keyword;
    if (sortBySelect) sortBySelect.value = sortBy;
    if (pageSizeSelect) pageSizeSelect.value = String(pageSize);

    statusEl.textContent = "Loading...";
    pageLabel.textContent = `Page ${pageNo}`;
    prevBtn.disabled = pageNo <= 0;
    nextBtn.disabled = true;

    const url = new URL(keyword ? `${API_BASE}/search` : API_BASE, window.location.origin);
    if (keyword) {
      url.searchParams.set("keyword", keyword);
    } else {
      url.searchParams.set("pageNo", String(pageNo));
      url.searchParams.set("pageSize", String(pageSize));
      url.searchParams.set("sortBy", sortBy);
    }

    try {
      const res = await fetch(url.toString(), {
        method: "GET",
        headers: { Accept: "application/json" },
        credentials: "same-origin",
      });

      if (!res.ok) {
        renderEmpty(`Failed to load books (HTTP ${res.status}).`);
        statusEl.textContent = "";
        return;
      }

      const books = await res.json();
      clearItems();

      if (!Array.isArray(books) || books.length === 0) {
        renderEmpty("No books found.");
        statusEl.textContent = "";
        return;
      }

      books.forEach((b) => shelf.appendChild(buildCard(b)));
      statusEl.textContent = `${books.length} item(s)`;

      // enable Next when we likely have more pages
      if (!keyword && books.length === pageSize) nextBtn.disabled = false;
    } catch (e) {
      renderEmpty("Failed to load books (network error).");
      statusEl.textContent = "";
    }
  }

  // Events
  if (searchForm) {
    searchForm.addEventListener("submit", (e) => {
      e.preventDefault();
      const keyword = (searchInput?.value || "").trim();
      setParams({ keyword, pageNo: 0 });
      load();
    });
  }

  if (sortBySelect) {
    sortBySelect.addEventListener("change", () => {
      setParams({ sortBy: sortBySelect.value, pageNo: 0, keyword: "" });
      load();
    });
  }

  if (pageSizeSelect) {
    pageSizeSelect.addEventListener("change", () => {
      setParams({ pageSize: pageSizeSelect.value, pageNo: 0, keyword: "" });
      load();
    });
  }

  prevBtn?.addEventListener("click", () => {
    const { pageNo } = getParams();
    setParams({ pageNo: Math.max(0, pageNo - 1), keyword: "" });
    load();
  });

  nextBtn?.addEventListener("click", () => {
    const { pageNo } = getParams();
    setParams({ pageNo: pageNo + 1, keyword: "" });
    load();
  });

  // initial load
  load();

  // Shelf scroll controls (like storefront)
  function scrollShelfBy(delta) {
    shelf.scrollBy({ left: delta, behavior: "smooth" });
  }
  shelfPrevBtn?.addEventListener("click", () => scrollShelfBy(-Math.max(260, shelf.clientWidth * 0.85)));
  shelfNextBtn?.addEventListener("click", () => scrollShelfBy(Math.max(260, shelf.clientWidth * 0.85)));
})();

