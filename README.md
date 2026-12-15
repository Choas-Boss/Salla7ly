# Salla7ly 🔧 (صلحلي)

> A desktop application (Java Swing) that connects people who need something repaired with verified technicians, through repair requests and competing offers.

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

Layered architecture:

```
Presentation (Swing UI)
        ↓
Business Layer (Services + Validators)
        ↓
DAO Layer (Interfaces → JDBC Implementations)
        ↓
Database (MySQL)
```

| Layer | Package | Responsibility |
|---|---|---|
| Model | `model` | Entities and Enums (`User`, `Client`, `Technician`, `RepairRequest`, `Offer`, `Order`, `Review`, `UserRole`, `RequestStatus`, `OrderStatus`) |
| DAO Interfaces | `dao` | CRUD contracts (`save`, `findById`, `update`, `delete`) |
| DAO Implementations | `dao.impl` | JDBC + SQL |
| Business | `service`, `validator` | Business rules and input validation (`AuthService`, `RequestService`, `OfferService`, `OrderService`) |
| Presentation | `ui` | Swing screens connected to the services |

---

## 📁 Project Structure

```
salla7ly/
├── pom.xml
├── README.md
├── LICENSE
├── config.example.properties
├── database/
│   ├── schema.sql
│   └── seed.sql
└── src/main/java/com/salla7ly/
    ├── Main.java
    ├── model/
    ├── dao/
    │   └── impl/
    ├── service/
    ├── validator/
    ├── util/
    └── ui/
        ├── auth/
        ├── client/
        ├── technician/
        ├── admin/
        └── common/
```

---

## 🚀 Getting Started

### Prerequisites
- JDK 17+
- Maven 3.8+
- MySQL 8+

### Setup

```bash
# 1. Clone
git clone https://github.com/USERNAME/salla7ly.git
cd salla7ly

# 2. Create the database
mysql -u root -p < database/schema.sql
mysql -u root -p salla7ly < database/seed.sql

# 3. Configure the connection
cp config.example.properties config.properties
# then edit config.properties with your DB username/password

# 4. Run
mvn clean compile exec:java -Dexec.mainClass="com.salla7ly.Main"
```

---

## 🌿 Git Workflow

- `main` is protected: changes only go in through Pull Requests.
- Branch naming: `name/feature` (e.g. `hesham/auth`, `hoda/requests`).
- Always run `git pull origin main` before starting work and before pushing.
- Commit messages: short and clear (`Add OfferService.acceptOffer`).


## 📄 License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
