# 🏟️ StadiumAI — Smart Stadium Assistant for FIFA World Cup 2026

> **Google PromptWars | Challenge 4: Smart Stadiums & Tournament Operations**

A full-stack, GenAI-powered assistant that enhances the stadium experience for fans, organizers, volunteers, and venue staff during FIFA World Cup 2026.

---

## 🎯 Chosen Vertical

**Challenge 4 — Smart Stadiums & Tournament Operations**

This solution targets the complete FIFA World Cup 2026 stadium experience, with AI-driven support across all key use cases: navigation, crowd management, accessibility, transportation, sustainability, and multilingual assistance.

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | React 18 + Vite |
| Backend | Java 17 + Spring Boot 3.2 |
| AI Engine | Google Gemini 2.0 Flash (via Java WebClient) |
| HTTP Client | Spring WebFlux WebClient (non-blocking) |
| Testing | JUnit 5 + Mockito + MockMvc |
| Styling | Vanilla CSS (dark theme, glassmorphism) |

---

## 🏗️ Architecture

```
React (Port 3000)
     │
     │ REST API
     ▼
Spring Boot (Port 8081)
     │
     │ HTTPS WebClient
     ▼
Google Gemini 2.0 Flash API
```

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🤖 AI Chat | Natural language Q&A about any stadium topic |
| 👥 Crowd Management | Real-time crowd density monitoring and safe routing |
| 🚇 Transportation | Metro, shuttle, parking, and rideshare status |
| ♿ Accessibility | Wheelchair access, audio aids, sign language info |
| 🌍 Multilingual | 8 languages: EN, ES, FR, AR, PT, DE, ZH, JA |
| 🌿 Sustainability | Solar power, water recycling, carbon offset metrics |
| ⚡ Quick Actions | One-tap prompts for common stadium queries |
| 👔 User Personas | Tailored responses for Fan, Staff, Volunteer, Organizer |
| 🔆 High Contrast | Accessibility toggle for visual impairment |

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Node.js 18+
- Maven 3.8+
- Google Gemini API Key (free at https://aistudio.google.com/apikey)

### 1. Set your API Key

**Windows (PowerShell):**
```powershell
$env:GEMINI_API_KEY = "your-api-key-here"
```

**Mac/Linux:**
```bash
export GEMINI_API_KEY=your-api-key-here
```

### 2. Start the Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs at: `http://localhost:8081`

### 3. Start the Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at: `http://localhost:3000`

### 4. Run Tests

```bash
cd backend
mvn test
```

---

## 🔐 Security Measures

- **API Key via Environment Variable** — never hardcoded in source
- **Input Validation** — `@NotBlank`, `@Size`, `@Pattern` on all request fields
- **Input Sanitization** — HTML tag stripping and control character removal before sending to AI
- **CORS Restricted** — Only React frontend origins allowed
- **Safety Settings** — Gemini API safety filters enabled for harassment and hate speech
- **Rate Limit Handling** — Graceful error messages on HTTP 429

---

## 🧠 How the AI Works

1. User sends a message with their role (fan/staff/volunteer/organizer) and language
2. Spring Boot validates and sanitizes the input
3. The **StadiumContextService** generates a live context snapshot (crowd %, gate status, transport)
4. **GeminiService** injects this context + a stadium-specific system prompt into the Gemini API request
5. Gemini 2.0 Flash returns a tailored, context-aware response
6. The response is returned to the React frontend and displayed

**System Prompt Design:**
```
You are StadiumAI, the official smart assistant for FIFA World Cup 2026.
Current venue context: {live data injected here}
User type: {fan|staff|volunteer|organizer}
Respond in the user's language. Be concise and actionable.
```

---

## 📁 Project Structure

```
Hackathon_Vb/
├── frontend/                 # React + Vite
│   └── src/
│       ├── components/       # ChatAssistant, Dashboard, QuickActions, etc.
│       ├── services/api.js   # Axios API calls
│       ├── App.jsx           # Root component
│       └── index.css         # Design system
├── backend/                  # Spring Boot
│   └── src/
│       ├── main/java/com/stadium/
│       │   ├── controller/   # ChatController, StadiumController
│       │   ├── service/      # GeminiService, StadiumContextService
│       │   ├── dto/          # ChatRequest, ChatResponse, StadiumStatus
│       │   └── config/       # WebClient, CORS
│       └── test/             # JUnit5 + MockMvc tests
├── .gitignore
└── README.md
```

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/chat` | Send message → AI response |
| `GET` | `/api/stadium/status` | Current crowd/gate/transport status |
| `GET` | `/api/stadium/venues` | All FIFA 2026 host venues |
| `GET` | `/api/chat/health` | Backend health check |

---

## 💡 Assumptions

- Stadium data is simulated (in production, this would connect to real IoT sensors, ticketing systems, and transport APIs)
- The application uses Gemini 2.0 Flash for its speed and generosity on the free tier
- The primary venue in the demo is MetLife Stadium (New York/New Jersey), with all 12 FIFA 2026 venues listed
- Language detection is user-controlled (language selector) rather than automatic, for reliability
- No authentication is implemented as this is a public-facing fan assistant (no sensitive data stored)

---

## 🏆 Evaluation Alignment

| Criterion | Implementation |
|-----------|----------------|
| **Code Quality** | Clean layered architecture (DTOs, Services, Controllers), Javadoc, JSDoc |
| **Security** | Env vars for secrets, input validation + sanitization, CORS restrictions |
| **Efficiency** | Async WebClient (non-blocking), React component memoization, 30s status polling |
| **Testing** | 10+ unit/integration tests covering validation, parsing, and error handling |
| **Accessibility** | ARIA labels, roles, live regions, focus styles, high-contrast mode |
| **Problem Alignment** | All 6 problem areas covered: navigation, crowd, transport, accessibility, sustainability, multilingual |

---

*Built for Google PromptWars Virtual — Challenge 4: Smart Stadiums & Tournament Operations*
