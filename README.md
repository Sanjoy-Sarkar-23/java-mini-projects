# 💬 NexusChat

A real-time chat application built with **Java WebSocket**, **Embedded Jetty**, and a modern dark UI. Supports named chat rooms — create a room and share the ID for others to join. Runs as a **web app** or a **native desktop app** (no browser required).

---

## ✨ Features

- 🔐 **Private Chat Rooms** — Create a room, get a unique 8-character ID, share it to invite others
- ⚡ **Real-time Messaging** — Instant delivery via WebSocket (JSR-356)
- 💬 **Message Grouping** — Consecutive messages from the same user are grouped together
- 🖥️ **Desktop Mode** — Opens as a native window using JavaFX WebView (no browser needed)
- 🌐 **Web Mode** — Auto-opens in your default browser
- 📦 **Fat JAR** — Single portable JAR file, runs anywhere Java is installed
- 🍎 **Mac & Windows & Linux** — Works on all major platforms

---

## 🗂️ Project Structure

```
chat-app/
├── backend/
│   ├── pom.xml                                   # Maven build file
│   └── src/
│       └── main/
│           ├── java/com/chatapp/
│           │   ├── Main.java                     # Web mode entry point (Jetty server)
│           │   ├── DesktopApp.java               # Desktop mode entry point (JavaFX)
│           │   ├── ChatEndpoint.java             # WebSocket endpoint with room logic
│           │   └── Message.java                  # Message model (JSON)
│           └── resources/
│               └── webapp/
│                   └── index.html                # Frontend UI (bundled in JAR)
└── frontend/
    └── index.html                                # Standalone frontend (legacy)
```

---

## 🛠️ Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| Java (JDK) | 11+ | Required |
| Maven | 3.6+ | Required |
| JavaFX (OpenJFX) | 17+ | Only for desktop mode |

> **Mac**: Install via `brew install openjdk` and `brew install openjfx`  
> **Windows**: Download from [adoptium.net](https://adoptium.net)

---

## 🚀 Getting Started

### 1. Clone / Download

```bash
git clone https://github.com/your-username/chat-app.git
cd chat-app/backend
```

### 2. Choose Your Run Mode

#### 🌐 Web Mode — opens automatically in your browser

```bash
mvn exec:java
```

Then open → **http://localhost:8080**

---

#### 🖥️ Desktop Mode — native window, no browser needed

```bash
mvn javafx:run
```

A native app window opens automatically.

---

#### 📦 Build a Portable JAR

```bash
mvn package
java -jar target/chat-app.jar
```

> The JAR includes everything — Jetty, WebSocket, and the frontend.  
> Share `chat-app.jar` with anyone. They just need Java installed.

---

## 💬 How to Use

### Creating a Room

1. Enter your **name**
2. Optionally enter a **room name**
3. Click **✦ Create a Room**
4. A unique **8-character Room ID** appears in the header (e.g. `A1B2C3D4`)
5. Click the Room ID badge to **copy it** and share with others

### Joining a Room

1. Enter your **name**
2. Paste the **Room ID** (8 characters) in the "Join Room" field
3. Click **→ Join Room**

> Rooms are automatically deleted when everyone leaves.

---

## ⚙️ How It Works

```
Browser / JavaFX WebView
        │
        │  WebSocket (ws://localhost:8080/chat)
        ▼
  Embedded Jetty Server
        │
        ▼
  ChatEndpoint.java
  ├── type: "create"  → creates room, returns 8-char Room ID
  ├── type: "join"    → joins existing room by ID
  ├── type: "message" → broadcasts to all users in the same room
  └── type: "leave"   → notifies room, cleans up empty rooms
```

### WebSocket Message Format (JSON)

```json
// Create a room
{ "type": "create", "username": "Alice", "roomName": "Team Standup" }

// Join a room
{ "type": "join", "username": "Bob", "roomId": "A1B2C3D4" }

// Send a message
{ "type": "message", "content": "Hello everyone!" }
```

---

## 🎨 UI Overview

| Element | Description |
|---------|-------------|
| **Lobby** | Name input, create room, join by ID |
| **Header** | Room name, clickable Room ID badge (copies to clipboard), live indicator |
| **Chat area** | Grouped message bubbles, system notices for join/leave events |
| **Input bar** | Message input with send button, Enter key support |

---

## 📦 Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 11, Embedded Jetty 9.4 |
| WebSocket | JSR-356 (`javax.websocket`) |
| JSON | Jackson Databind 2.15 |
| Frontend | HTML5, Vanilla CSS, Vanilla JS |
| Desktop | JavaFX 17 WebView |
| Build | Apache Maven 3 |

---

## 🔧 Configuration

Edit `Main.java` to change the default port:

```java
public static final int PORT = 8080;  // ← change this
```

Then rebuild:

```bash
mvn package
java -jar target/chat-app.jar
```

---

## 🍎 Mac App Packaging (Optional)

After building the JAR, use `jpackage` (bundled with JDK 14+) to create a `.app`:

```bash
jpackage \
  --input target \
  --name NexusChat \
  --main-jar chat-app.jar \
  --main-class com.chatapp.Main \
  --type app-image \
  --icon icon.icns
```

This creates a `NexusChat.app` you can drag to `/Applications`.

---

## 🐛 Troubleshooting

| Problem | Solution |
|---------|----------|
| Port 8080 already in use | Change `PORT` in `Main.java` and rebuild |
| `mvn javafx:run` fails | Install OpenJFX 17: `brew install openjfx` (Mac) |
| Browser doesn't auto-open | Manually visit `http://localhost:8080` |
| Room ID not found | IDs are case-insensitive but must be exactly 8 characters |
| JAR exits immediately | Make sure you're running `java -jar target/chat-app.jar`, not the shaded intermediate jar |

---

## 📄 License

MIT — free to use, modify, and distribute.

---

<div align="center">
  Built with ☕ Java + 💜 JavaFX · NexusChat
</div>
