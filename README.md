# Salla7ly 🔧 (صلحلي)

> A desktop application that connects people who need something repaired with verified technicians, through repair requests and competing offers.
> **Backend:** ASP.NET Core Web API (.NET) | **GUI:** Java Swing

**صلحلي** منصة تربط العميل اللي محتاج يصلّح جهاز أو حاجة تالفة بالفنيين المتخصصين. العميل ينشر طلب إصلاح، الفنيين يقدموا عروض (سعر + وقت الوصول)، والعميل يقارن ويختار الأنسب.

---

## ✨ Features

### Core
- **Repair Requests & Bidding**: the client posts a request, technicians submit offers (price + ETA), the client picks the best one.
- **Verified Technician Profiles**: ID verification, certificates, previous work, and client ratings.
- **Emergency Orders**: urgent requests (gas / electricity) are highlighted in red for technicians.
- **Flexible Pricing**: the offer is the initial cost; spare parts or extra materials are added after the client approves.

### Extra (planned / if time allows)
- AI-powered damage detection from photos
- Interactive device diagnosis
- Repair parts shop

---

## 🏗️ Architecture

```
Java Swing Desktop Client
        │   HTTP + JSON (JWT)
        ▼
ASP.NET Core Web API  (Controllers → MediatR Commands/Queries)
        ▼
Application  →  Domain
        ▼
Infrastructure (EF Core)  →  MySQL
```

| Part | Tech |
|---|---|
| Backend | ASP.NET Core Web API, Clean Architecture, EF Core (Pomelo MySQL provider), FluentValidation, JWT, Swagger |
| Database | MySQL 8 |
| Desktop GUI | Java Swing, `java.net.http.HttpClient`, JSON (Gson / Jackson) |

The GUI talks to the backend **only** through the REST API. **Swagger** is the source of truth for the contract.

---

## 📁 Project Structure

```
salla7ly/
├── backend/
│   ├── src/
│   │   ├── FixItForMe.Api/             # Controllers, Program.cs, middleware
│   │   ├── FixItForMe.Application/     # Features (Commands / Queries), validators
│   │   ├── FixItForMe.Domain/          # Entities, enums, Result, domain events
│   │   ├── FixItForMe.Infrastructure/  # EF Core, migrations, auth, file storage
│   │   └── FixItForMe.Contracts/       # Request / Response DTOs
│   └── database/
│       └── seed/
├── desktop-client/                     # Java Swing app (Maven)
│   ├── pom.xml
│   └── src/main/java/com/salla7ly/
│       ├── Main.java
│       ├── api/                        # ApiClient, TokenStore
│       ├── dto/                        # mirrors FixItForMe.Contracts
│       ├── validator/
│       └── ui/
│           ├── auth/
│           ├── client/
│           ├── technician/
│           ├── admin/
│           └── common/
├── README.md
└── LICENSE
```

---

## 🔌 API Overview

All endpoints are under `/api/v1`.

| Controller | Endpoints |
|---|---|
| Auth | `POST /auth/register`, `POST /auth/login`, `GET /auth/me` |
| Technician | `GET/PUT /technicians/me`, `POST /technicians/me/documents`, `GET /technicians/requests` |
| Admin | `GET /admin/technicians/pending`, `POST /admin/technicians/{id}/approve`, `POST /admin/technicians/{id}/reject` |
| ClientRequests | `POST /requests`, `GET /requests/mine`, `GET /requests/{id}`, `POST /requests/{id}/cancel` |
| Offers | `POST /requests/{id}/offers`, `GET /requests/{id}/offers`, `POST /offers/{id}/accept`, `POST /offers/{id}/withdraw` |
| JobParts | `GET /jobs/{id}`, `PATCH /jobs/{id}/status`, `POST /jobs/{id}/parts`, `POST /jobs/parts/{partId}/approve` |
| Reviews | `POST /jobs/{id}/review`, `GET /technicians/{id}/reviews` |
| Notifications | `GET /notifications`, `POST /notifications/{id}/read` |

Full details are in Swagger (`/swagger`) when the API is running.

---

## 🚀 Getting Started

### Prerequisites
- .NET SDK 8+
- MySQL 8+ (local install or Docker)
- JDK 17+ and Maven 3.8+

### 1. Run the backend

```bash
git clone https://github.com/Choas-Boss/Salla7ly.git
cd Salla7ly/backend

# set your connection string (stored locally, not committed)
cd src/FixItForMe.Api
dotnet user-secrets set "ConnectionStrings:Default" "Server=localhost;Port=3306;Database=salla7ly;User=root;Password=YOUR_PASSWORD;"

# create the database
dotnet ef database update --project ../FixItForMe.Infrastructure --startup-project .

# run
dotnet run
```

Swagger will be available at `https://localhost:<port>/swagger`.

### 2. Run the desktop client

```bash
cd desktop-client
cp config.example.properties config.properties
# edit config.properties: api.baseUrl=https://localhost:<port>/api/v1

mvn clean compile exec:java -Dexec.mainClass="com.salla7ly.Main"
```

---

## 🌿 Git Workflow

- `main` is the stable branch: changes go in through Pull Requests only.
- Branch naming: `name/feature` (e.g. `hesham/auth`, `hoda/requests`).
- Always run `git pull origin main` before starting work and before pushing.
- Any change to the API contract (endpoints / DTOs) must be announced to the whole team.
- Commit messages: short and clear (`Add AcceptOffer command`).

---

## 📄 License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
