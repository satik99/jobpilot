# ✈️ JobPilot

[![CI](https://github.com/satik99/jobpilot/actions/workflows/ci.yml/badge.svg)](https://github.com/satik99/jobpilot/actions/workflows/ci.yml)

**Track your job search on a Kanban board and see how well your resume fits each job, with AI.**

JobPilot is a full-stack app built with **Spring Boot 4, Spring AI, PostgreSQL + pgvector and React**.
Upload your resume, paste a job description, and get a match score, the skills you're missing, and tailored suggestions.

![Board](docs/screenshots/board.png)

## Features
- **Kanban board**: drag applications from Wishlist → Applied → Interview → Offer, with optimistic updates and a status timeline
- **Resume upload**: PDF text extraction with Apache PDFBox (magic-byte check, page limit)
- **AI match score**: blends keyword skill coverage (60%) with semantic similarity from OpenAI embeddings (40%)
- **Best-fit ranking**: ranks all your jobs for a resume using pgvector cosine search (HNSW index)
- **AI feedback**: GPT-written summary and suggestions via Spring AI structured output, with a rule-based fallback
- **Secure by design**: JWT auth, BCrypt, per-user ownership checks on every query, prompt-injection safeguards, CSP

![Match](docs/screenshots/match.png)

## Architecture
```mermaid
flowchart LR
  U[Browser<br/>React + TypeScript] -->|/api| N[Nginx]
  N --> B[Spring Boot 4<br/>REST API]
  B --> P[(PostgreSQL<br/>+ pgvector)]
  B -->|Spring AI| O[OpenAI<br/>embeddings + chat]
```

## How matching works
1. **Skill coverage:** a catalog of ~50 skills with aliases ("Postgres" = "PostgreSQL", "k8s" = "Kubernetes") is matched against the job description and resume using symbol-aware regex boundaries, so "Java" doesn't match inside "JavaScript". Skills listed after "Nice to have" count half.
2. **Semantic similarity:** the resume and job description are embedded with `text-embedding-3-small` (1536 dimensions), stored in pgvector and compared with cosine distance (`<=>`).
3. **Overall score** = 60% skills + 40% semantic. The score is computed in code, never by the LLM, so prompt injection in a job posting can't change it.
4. **Feedback:** the LLM receives the job description and resume as tagged, untrusted data and returns a typed `{summary, suggestions}` object. If the call fails, rule-based feedback is used instead.

## Security highlights
| Concern | Mitigation |
|---|---|
| IDOR | Every query filters by the authenticated user; other users' data returns 404; covered by regression tests |
| Passwords | BCrypt hashing; generic login errors (no user enumeration) |
| Tokens | Signed HS256 JWT, stateless, secret from the environment |
| XSS | React escaping, `javascript:` URLs rejected server-side, CSP header, AI output never rendered as HTML |
| Uploads | 2 MB limit, `%PDF-` magic-byte check, page limit, NUL stripping, filename sanitising |
| Prompt injection | Untrusted content is tagged; the score is computed outside the LLM |
| Containers | Multi-stage builds, non-root user, backend not exposed publicly |

## Tech stack
- **Backend:** Java 21, Spring Boot 4, Spring Security, Spring Data JPA, Flyway, Spring AI, Apache PDFBox, JJWT
- **Database:** PostgreSQL 16 + pgvector
- **Frontend:** React, TypeScript, Vite, TanStack Query, React Router, dnd-kit, Tailwind CSS
- **Testing & DevOps:** JUnit 5, MockMvc, Testcontainers, Docker Compose, Nginx, GitHub Actions

## Run it
```bash
git clone https://github.com/satik99/jobpilot.git && cd jobpilot
echo "JWT_SECRET=$(openssl rand -base64 48)" > .env
echo "OPENAI_API_KEY=sk-..." >> .env
docker compose up --build
```
Then open http://localhost:3000.

## Development
```bash
docker compose up -d db                       # Postgres on :5433
export OPENAI_API_KEY=sk-...
./mvnw spring-boot:run                        # API on :8080
cd frontend && npm install && npm run dev     # UI on :5173 (proxies /api)
./mvnw test                                   # integration tests (needs Docker)
```

## API
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Get a JWT |
| GET | `/api/auth/me` | Current user |
| GET, POST | `/api/applications` | List (filter by `status`, search with `q`) / create |
| GET, PUT, DELETE | `/api/applications/{id}` | Read / update / delete |
| PATCH | `/api/applications/{id}/status` | Move a card on the board |
| GET | `/api/applications/{id}/timeline` | Status history |
| GET, POST | `/api/resumes` | List / upload a PDF |
| POST | `/api/applications/{id}/match` | Run an AI match |
| GET | `/api/applications/{id}/matches` | Match history |
| GET | `/api/resumes/{id}/best-matches` | Rank jobs for a resume (pgvector) |

## Roadmap
- Refresh tokens in httpOnly cookies with rotation
- Login rate limiting (Redis)
- Cloud deployment
