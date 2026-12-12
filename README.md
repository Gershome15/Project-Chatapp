# CSIS 3275 — Real-Time Chat Application

A multi-room, real-time chat app.
**Backend:** Java / Spring Boot 3 + WebSocket + SQLite (run in Eclipse).
**Frontend:** React + Vite (npm).

> Team of 2. Work split = backend vs frontend — see [`WORKPLAN.md`](WORKPLAN.md).
> How to use the running app — see [`MANUAL.md`](MANUAL.md).

---

## 1. Project structure

```
chat-app/
├── backend/                         # Gershome — Spring Boot (Eclipse)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/csis3275/chat/
│       │   ├── ChatApplication.java     # main / entry point
│       │   ├── WebSocketConfig.java      # registers /chat endpoint
│       │   ├── ChatHandler.java          # all chat logic
│       │   └── MessageStore.java         # SQLite history
│       └── resources/application.properties
├── frontend/                        # Prasanna — React + Vite (npm)
│   ├── package.json
│   ├── vite.config.js               # proxies /chat -> :8080
│   ├── index.html
│   └── src/
│       ├── main.jsx
│       ├── App.jsx                   # join + chat screens
│       ├── useChat.js                # WebSocket hook
│       └── styles.css
├── README.md
├── WORKPLAN.md
├── MANUAL.md
└── .gitignore
```

You run **two servers** in development: the backend on `:8080` and the Vite dev server on `:5173`. You open the app at **`:5173`**; Vite forwards the WebSocket to the backend.

---

## 2. Prerequisites
- **JDK 17+** (project targets Java 21) and **Eclipse** (Spring Tools / "Eclipse IDE for Enterprise Java and Web Developers" recommended).
- **Node.js 18+** (includes npm).

---

## 3. Run the backend Gershome

### Option A — Eclipse
1. **File → Import… → Maven → Existing Maven Projects**.
2. Select the `chat-app/backend` folder → **Finish**. Eclipse downloads the Spring Boot dependencies (needs internet the first time).
3. Open `ChatApplication.java` → **Run As → Java Application** (or *Spring Boot App*).
4. Console shows: `Chat backend on http://localhost:8080`.

### Option B — terminal
```bash
cd chat-app/backend
mvn spring-boot:run
```

Leave the backend running.

---

## 4. Run the frontend Prasanna

In a **second** terminal:
```bash
cd chat-app/frontend
npm install        # first time only
npm run dev
```
Vite prints a URL (default **http://localhost:5173**). Open it in your browser.
To test real-time chat, open a **second** browser tab to the same URL, join with a different name and the **same room**.

> Production build: `npm run build` creates `frontend/dist/`. To serve it from Spring Boot instead of Vite, copy `dist/*` into `backend/src/main/resources/static/` and open `http://localhost:8080`.

---

## 5. GitHub collaboration — step by step

Backend lives in `backend/`, frontend in `frontend/`, so the two members almost never touch the same files.

### One-time setup (either member)
```bash
cd chat-app
git init
git add .
git commit -m "Initial project scaffold"
git branch -M main
git remote add origin https://github.com/<owner>/<repo>.git
git push -u origin main
```
On GitHub → **Settings → Collaborators** → add the second member.

### Daily workflow (both members)
```bash
git checkout main
git pull origin main                      # start from latest

git checkout -b feature/backend-typing     # Gershome example
# or
git checkout -b feature/frontend-sidebar   # Prasanna example

# ...do your work...
git add .
git commit -m "Describe what you changed"
git push -u origin feature/backend-typing
```

### Merge via Pull Request
1. Open a **Pull Request** from your branch into `main` on GitHub.
2. Teammate reviews + approves.
3. **Merge**, then delete the branch.
4. Both run `git checkout main && git pull origin main`.

### Merge conflict
```bash
git pull origin main        # markers appear if two edits overlap
# edit the file, remove <<<<< ===== >>>>> markers, keep the right lines
git add <file> && git commit && git push
```
> The only truly shared thing is the **event contract** in `WORKPLAN.md`. Change it together, never alone.

---

## 6. Troubleshooting

| Problem | Fix |
|---|---|
| Messages don't appear live | Both tabs must use the **same room** (case-sensitive). |
| Frontend loads but no chat / WS error | Backend not running, or not on `:8080`. Start it first. |
| `npm run dev` port busy | Vite will offer another port — use the URL it prints. |
| Backend port 8080 busy | Change `server.port` in `application.properties`, and the proxy target in `vite.config.js` to match. |
| Eclipse can't resolve Spring imports | Right-click project → **Maven → Update Project**. Needs internet for the first dependency download. |
| `chat.db` locked / weird history | Stop the backend, delete `backend/chat.db`, restart (it is recreated). |
