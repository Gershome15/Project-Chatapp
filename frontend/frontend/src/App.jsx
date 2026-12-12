/**
 * CSIS 3275 Chat - FRONTEND Prasanna
 * Join screen + chat screen.
 */
import { useEffect, useRef, useState } from "react";
import { useChat } from "./useChat.js";


export default function App() {
  const { messages, users, typingUsers, join, sendMessage, sendTyping } = useChat();

  const [joined, setJoined] = useState(false);
  const [username, setUsername] = useState("");
  const [room, setRoom] = useState("");
  const [activeRoom, setActiveRoom] = useState("");
  const [draft, setDraft] = useState("");

  const endRef = useRef(null);
  const typingTimer = useRef(null);

  // Auto-scroll to the newest message.
  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, typingUsers]);

  function handleJoin(e) {
    e.preventDefault();
    const u = username.trim();
    const r = room.trim() || "general";
    if (!u) return;
    join(u, r);
    setActiveRoom(r);
    setJoined(true);
  }

  function handleSend(e) {
    e.preventDefault();
    const text = draft.trim();
    if (!text) return;
    sendMessage(text);
    setDraft("");
    sendTyping(false);
    clearTimeout(typingTimer.current);
  }

  function handleDraft(e) {
    setDraft(e.target.value);
    sendTyping(true);
    clearTimeout(typingTimer.current);
    typingTimer.current = setTimeout(() => sendTyping(false), 1200);
  }

  // ---- Join screen ----
  if (!joined) {
    return (
      <section id="join-screen">
        <form className="join-card" onSubmit={handleJoin}>
          <h1>CSIS 3275 Chat</h1>
          <p className="subtitle">Enter a name and a room to start chatting.</p>
          <input
            type="text"
            placeholder="Your name"
            maxLength={20}
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            autoFocus
          />
          <input
            type="text"
            placeholder="Room (e.g. general)"
            maxLength={20}
            value={room}
            onChange={(e) => setRoom(e.target.value)}
          />
          <button type="submit">Join Chat</button>
        </form>
      </section>
    );
  }

  // ---- Chat screen ----
  const typingText =
    typingUsers.length === 0
      ? ""
      : typingUsers.length === 1
      ? `${typingUsers[0]} is typing...`
      : `${typingUsers.length} people are typing...`;

  return (
    <section id="chat-screen">
      <aside id="sidebar">
        <div className="sidebar-head">#{activeRoom}</div>
        <h3>Online</h3>
        <ul id="user-list">
          {users.map((u) => (
            <li key={u}>{u}</li>
          ))}
        </ul>
        <button id="leave-btn" onClick={() => window.location.reload()}>
          Leave
        </button>
      </aside>

      <main id="chat-main">
        <div id="messages">
          {messages.map((m, i) =>
            m.kind === "system" ? (
              <div key={i} className="msg system">
                {m.text}
              </div>
            ) : (
              <div key={i} className={"msg" + (m.username === username ? " mine" : "")}>
                <div className="meta">
                  {m.username} · {m.timestamp}
                </div>
                <div className="bubble">{m.text}</div>
              </div>
            )
          )}
          <div ref={endRef} />
        </div>

        <div id="typing-indicator">{typingText}</div>

        <form id="message-form" onSubmit={handleSend}>
          <input
            type="text"
            placeholder="Type a message..."
            value={draft}
            onChange={handleDraft}
            autoFocus
          />
          <button type="submit">Send</button>
        </form>
      </main>
    </section>
  );
}
