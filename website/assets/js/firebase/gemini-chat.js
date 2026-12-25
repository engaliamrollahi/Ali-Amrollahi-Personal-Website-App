/* دستیار Gemini و تاریخچه یکپارچه (همگام با اپلیکیشن اندروید و Firestore) */
import { onAuthStateChanged } from "https://www.gstatic.com/firebasejs/12.6.0/firebase-auth.js";
import { collection, addDoc, doc, getDocs, setDoc, query, orderBy, limit, serverTimestamp } from "https://www.gstatic.com/firebasejs/12.6.0/firebase-firestore.js";
import { auth, db, getPortfolioGemini, isFirebaseConfigured, appCheckSiteKey } from "./firebase-core.js";
import "./app-check.js";

const $ = id => document.getElementById(id);
const panel = $("aiChatPanel"),
  launcher = $("aiChatLauncher"),
  messagesEl = $("aiChatMessages"),
  form = $("aiChatForm"),
  input = $("aiChatInput"),
  send = $("aiChatSend"),
  status = $("aiChatStatus"),
  footnote = $("aiChatFootnote"),
  conversationSelect = $("aiConversationSelect");

const SHARED_HISTORY_KEY = "ali-shared-gemini-history";
let currentUser = null,
  conversationId = null,
  model = null,
  busy = false,
  sharedMessages = [];

if (launcher) launcher.hidden = !isFirebaseConfigured || !appCheckSiteKey;

function setStatus(text) { if (status) status.textContent = text; }
function escapeText(text) {
  return String(text).replace(/[&<>"']/g, ch => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[ch]));
}

function normalizeSharedHistory(list) {
  if (!Array.isArray(list)) return [];
  return list
    .filter(m => m && (m.role === "user" || m.role === "model") && typeof m.text === "string" && m.text.trim())
    .slice(-100)
    .map((m, idx) => ({
      id: typeof m.id === "string" && m.id ? m.id : `web_${Date.now()}_${idx}`,
      role: m.role,
      text: m.text.trim()
    }));
}

function readSharedHistory() {
  try {
    if (window.AliAppBridge && typeof window.AliAppBridge.getSharedChatHistory === "function") {
      const fromApp = JSON.parse(window.AliAppBridge.getSharedChatHistory() || "[]");
      if (Array.isArray(fromApp) && fromApp.length) return normalizeSharedHistory(fromApp);
    }
  } catch (_) {}
  try {
    return normalizeSharedHistory(JSON.parse(localStorage.getItem(SHARED_HISTORY_KEY) || "[]"));
  } catch (_) {
    return [];
  }
}

function persistSharedHistory(list, notifyApp = true) {
  sharedMessages = normalizeSharedHistory(list);
  const json = JSON.stringify(sharedMessages);
  try { localStorage.setItem(SHARED_HISTORY_KEY, json); } catch (_) {}
  if (notifyApp && window.AliAppBridge && typeof window.AliAppBridge.saveSharedChatHistory === "function") {
    try { window.AliAppBridge.saveSharedChatHistory(json); } catch (_) {}
  }
}

function addBubble(role, text, pending = false) {
  if (!messagesEl) return null;
  const empty = messagesEl.querySelector(".ai-chat-welcome");
  if (empty) empty.remove();
  const bubble = document.createElement("article");
  bubble.className = `ai-message ${role === "user" ? "from-user" : "from-ai"}`;
  bubble.innerHTML = `<span class="ai-message-role">${role === "user" ? "شما" : "Gemini"}</span><p>${escapeText(text).replace(/\n/g, "<br>")}</p>`;
  if (pending) bubble.classList.add("is-pending");
  messagesEl.appendChild(bubble);
  messagesEl.scrollTop = messagesEl.scrollHeight;
  return bubble;
}

function showWelcome() {
  if (!messagesEl) return;
  messagesEl.innerHTML = '<div class="ai-chat-welcome"><span>✦</span><strong>سلام! چطور می‌توانم کمک کنم؟</strong><p>درباره رزومه، مهندسی برق، انرژی خورشیدی یا پروژه‌ها سؤال بپرس. تاریخچه این گفت‌وگو با اپلیکیشن یکپارچه است.</p></div>';
}

function renderSharedMessages(list) {
  if (!messagesEl) return;
  messagesEl.innerHTML = "";
  const normalized = normalizeSharedHistory(list);
  if (!normalized.length) {
    showWelcome();
    return;
  }
  normalized.forEach(m => addBubble(m.role, m.text));
}

function setBusy(value) {
  busy = value;
  if (send) { send.disabled = value; send.textContent = value ? "…" : "➤"; }
  if (input) input.disabled = value;
}

// Live sync hook invoked from Android WebView whenever app chat history changes
window.__appSyncChatHistory = function(messages) {
  sharedMessages = normalizeSharedHistory(messages);
  try { localStorage.setItem(SHARED_HISTORY_KEY, JSON.stringify(sharedMessages)); } catch (_) {}
  renderSharedMessages(sharedMessages);
};

// Initial load from shared history (works even without Firebase login)
sharedMessages = readSharedHistory();
renderSharedMessages(sharedMessages);

function conversationRef(id = conversationId) {
  if (!currentUser || !db || !id) throw new Error("برای ذخیره ابری گفت‌وگو باید وارد حساب کاربری شوید.");
  return doc(db, "users", currentUser.uid, "chats", id);
}

async function createConversation(title = "گفت‌وگوی جدید") {
  if (!currentUser || !db) return null;
  const ref = await addDoc(collection(db, "users", currentUser.uid, "chats"), {
    title: title.slice(0, 90),
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
    platform: "web"
  });
  conversationId = ref.id;
  if (conversationSelect) {
    const opt = document.createElement("option");
    opt.value = ref.id;
    opt.textContent = title.slice(0, 70);
    conversationSelect.insertBefore(opt, conversationSelect.options[1] || null);
    conversationSelect.value = ref.id;
  }
  return ref.id;
}

async function loadConversations() {
  if (!conversationSelect) return;
  conversationSelect.innerHTML = '<option value="">تاریخچه مشترک با برنامه</option>';
  if (!currentUser || !db) return;
  const snap = await getDocs(query(collection(db, "users", currentUser.uid, "chats"), orderBy("updatedAt", "desc"), limit(30)));
  snap.forEach(item => {
    const opt = document.createElement("option");
    opt.value = item.id;
    opt.textContent = item.data().title || "گفت‌وگو";
    conversationSelect.appendChild(opt);
  });
}

async function loadConversation(id) {
  if (!id) {
    conversationId = null;
    renderSharedMessages(sharedMessages);
    return;
  }
  if (!currentUser || !db) {
    conversationId = null;
    renderSharedMessages(readSharedHistory());
    return;
  }
  conversationId = id;
  const snap = await getDocs(query(collection(conversationRef(id), "messages"), orderBy("createdAt", "asc"), limit(100)));
  const cloudMessages = [];
  snap.forEach(item => {
    const m = item.data();
    cloudMessages.push({
      id: item.id,
      role: m.role === "user" ? "user" : "model",
      text: m.text || ""
    });
  });
  persistSharedHistory(cloudMessages, true);
  renderSharedMessages(sharedMessages);
}

async function sendMessage(text) {
  if (!isFirebaseConfigured || !model || !appCheckSiteKey) {
    if (footnote) footnote.textContent = "برای ارسال مستقیم از وب، تنظیمات Firebase AI Logic و App Check را بررسی کنید؛ تاریخچه فعلی با برنامه همگام است.";
    return;
  }
  if (!currentUser) {
    if (footnote) footnote.textContent = "برای ذخیره ابری در حساب، وارد سایت شوید. چت‌های اپلیکیشن در همین پنجره همگام هستند.";
    return;
  }
  if (busy) return;
  setBusy(true);
  try {
    if (!conversationId) await createConversation(text.slice(0, 58) || "گفت‌وگوی جدید");
    const ref = conversationRef();
    const userMsg = { id: `u_${Date.now()}`, role: "user", text };
    const nextUserList = [...sharedMessages, userMsg];
    persistSharedHistory(nextUserList, true);
    addBubble("user", text);
    if (input) input.value = "";

    await addDoc(collection(ref, "messages"), { role: "user", text, createdAt: serverTimestamp(), platform: "web" });
    await setDoc(ref, { title: text.slice(0, 58) || "گفت‌وگوی جدید", updatedAt: serverTimestamp(), platform: "web" }, { merge: true });

    const history = nextUserList.slice(-30, -1).map(m => ({ role: m.role, parts: [{ text: m.text }] }));
    const waiting = addBubble("model", "در حال فکر کردن…", true);
    const chat = model.startChat({ history });
    const result = await chat.sendMessage(text);
    const answer = result.response.text()?.trim() || "پاسخی دریافت نشد؛ لطفاً دوباره تلاش کن.";
    if (waiting) waiting.remove();
    addBubble("model", answer);

    const botMsg = { id: `m_${Date.now()}`, role: "model", text: answer };
    persistSharedHistory([...sharedMessages, botMsg], true);

    await addDoc(collection(ref, "messages"), { role: "model", text: answer, createdAt: serverTimestamp(), platform: "web" });
    await setDoc(ref, { updatedAt: serverTimestamp() }, { merge: true });
    await loadConversations();
    if (conversationSelect) conversationSelect.value = conversationId;
  } catch (error) {
    console.error("Gemini chat error:", error);
    addBubble("model", "متأسفانه درخواست انجام نشد. لطفاً اتصال یا تنظیمات Firebase را بررسی کنید.");
  } finally {
    setBusy(false);
    if (input) input.focus();
  }
}

if (launcher) {
  launcher.addEventListener("click", async () => {
    if (!panel) return;
    panel.hidden = !panel.hidden;
    launcher.setAttribute("aria-expanded", String(!panel.hidden));
    if (!panel.hidden) {
      sharedMessages = readSharedHistory();
      renderSharedMessages(sharedMessages);
      if (currentUser) {
        try { await loadConversations(); } catch (e) { console.warn(e); }
      }
      if (input) input.focus();
    }
  });
}
if ($("aiChatClose")) $("aiChatClose").addEventListener("click", () => { if (panel) panel.hidden = true; if (launcher) launcher.setAttribute("aria-expanded", "false"); });
if ($("aiNewChat")) $("aiNewChat").addEventListener("click", () => {
  conversationId = null;
  if (conversationSelect) conversationSelect.value = "";
  persistSharedHistory([], true);
  showWelcome();
  if (footnote) footnote.textContent = "گفت‌وگوی جدید آماده است (همگام با اپلیکیشن).";
});
if (conversationSelect) conversationSelect.addEventListener("change", async () => {
  try { await loadConversation(conversationSelect.value); } catch (e) { console.error(e); }
});
if (form) form.addEventListener("submit", event => {
  event.preventDefault();
  const text = input ? input.value.trim() : "";
  if (text) sendMessage(text);
});
if (input) input.addEventListener("keydown", event => {
  if (event.key === "Enter" && !event.shiftKey) { event.preventDefault(); if (form) form.requestSubmit(); }
});

if (auth && db) {
  onAuthStateChanged(auth, async user => {
    currentUser = user;
    if (user) {
      model = getPortfolioGemini();
      setStatus(`متصل به حساب ${user.displayName || user.email || ""}`);
      if (footnote) footnote.textContent = "تاریخچه این گفت‌وگو با اپلیکیشن و حساب شما یکپارچه است.";
      try { await loadConversations(); } catch (e) { console.warn("Could not load chat list", e); }
    } else {
      model = null;
      conversationId = null;
      if (conversationSelect) conversationSelect.innerHTML = '<option value="">تاریخچه مشترک با برنامه</option>';
      setStatus("همگام با تاریخچه محلی اپلیکیشن");
      if (footnote) footnote.textContent = "تاریخچه گفت‌وگوهای اپلیکیشن به‌صورت مشترک نمایش داده می‌شود.";
    }
  });
} else {
  setStatus("همگام با تاریخچه اپلیکیشن");
  if (footnote) footnote.textContent = "تاریخچه گفت‌وگوهای اپلیکیشن به‌صورت مشترک با وب‌سایت نگهداری می‌شود.";
}
