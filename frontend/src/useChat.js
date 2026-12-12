/**
 * CSIS 3275 Chat - FRONTEND Prasanna
 */
import { useCallback, useEffect, useRef, useState } from "react";


export function useChat() {
  const [connected, setConnected] = useState(false);
  const [messages, setMessages] = useState([]); // {kind:"msg"|"system", ...}
  const [users, setUsers] = useState([]);
  const [typingUsers, setTypingUsers] = useState([]);

  const socketRef = useRef(null);

  useEffect(() => {
    const proto = window.location.protocol === "https:" ? "wss" : "ws";
    const ws = new WebSocket(`${proto}://${window.location.host}/chat`);
    socketRef.current = ws;

    ws.onopen = () => setConnected(true);
    ws.onclose = () => {
      setConnected(false);
      setMessages((prev) => [...prev, { kind: "system", text: "Disconnected from server" }]);
    };
    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      switch (data.type) {
        case "history":
          setMessages((data.messages || []).map((m) => ({ kind: "msg", ...m })));
          break;
        case "message":
          setMessages((prev) => [...prev, { kind: "msg", ...data }]);
          break;
        case "system":
          setMessages((prev) => [...prev, { kind: "system", text: data.text }]);
          break;
        case "user_list":
          setUsers(data.users || []);
          break;
        case "typing":
          setTypingUsers((prev) => {
            const set = new Set(prev);
            if (data.is_typing) set.add(data.username);
            else set.delete(data.username);
            return [...set];
          });
          break;
        default:
          break;
      }
    };

    return () => ws.close();
  }, []);

  // Send JSON, buffering until the socket is open.
  const send = useCallback((obj) => {
    const ws = socketRef.current;
    if (!ws) return;
    const payload = JSON.stringify(obj);
    if (ws.readyState === WebSocket.OPEN) ws.send(payload);
    else ws.addEventListener("open", () => ws.send(payload), { once: true });
  }, []);

  const join = useCallback((username, room) => send({ type: "join", username, room }), [send]);
  const sendMessage = useCallback((text) => send({ type: "message", text }), [send]);
  const sendTyping = useCallback((isTyping) => send({ type: "typing", is_typing: isTyping }), [send]);

  return { connected, messages, users, typingUsers, join, sendMessage, sendTyping };
}
