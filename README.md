# Skill Swap App

[![Java](https://img.shields.io/badge/Java-17%2B-orange.svg)](https://www.oracle.com/java/)
[![UI](https://img.shields.io/badge/UI-Java%20Swing-blue.svg)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![Dependencies](https://img.shields.io/badge/Dependencies-Zero%20External-brightgreen.svg)](#requirements)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A modular **Java Swing desktop application** for peer-to-peer skill swapping, mentor-led course enrollments, and interactive skill assessments — built cleanly with pure JDK libraries, salted password hashing, JSON persistence, and zero external dependencies.

---

## Table of Contents

- [Features](#features)
- [Role Capabilities](#role-capabilities)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Requirements](#requirements)
- [Quick Start](#quick-start)
- [Demo Accounts](#demo-accounts)
- [Running Tests](#running-tests)
- [License](#license)

---

## Features

- **Peer Skill Swap Hub**
  - Manage **Skills You Offer** and **Skills You Want** directly on your profile.
  - Discover peers ranked by a compatibility score (`0–100%`) that rewards mutual skill matches and peer ratings.
  - Propose 1:1 skill exchange sessions with custom schedules, accept/decline/cancel proposals, and rate completed swaps (`1–5` stars + feedback).
- **Course Catalog & Enrollment Workflow**
  - Browse seeded and mentor-created courses with live keyword search and category filters (`Programming`, `Frontend`, `Data`, `Tooling`).
  - Clear enrollment lifecycle: `Request Access` → `Pending Approval` → `Enrolled` (or `Rejected` with re-request support).
- **Interactive Quiz & Review Runner**
  - Bidirectional navigation (`Previous` / `Next` + clickable question pills), progress bar, and live elapsed timer.
  - Instant grading (`70%` pass threshold) with a post-quiz breakdown showing your answer, the correct answer, and explanations.
  - Persistent quiz attempt history tracking best scores per course.
- **Security & Local JSON Persistence**
  - Salted `PBKDF2WithHmacSHA256` password hashing (`65,536` iterations) with constant-time verification.
  - Two-step password recovery flow using time-limited 6-digit verification codes.
  - Zero-dependency custom JSON codec (`JsonCodec`) persisting application state safely to `data/skillswap-db.json`.

---

## Role Capabilities

| Capability | Learner | Mentor | Admin |
| :--- | :---: | :---: | :---: |
| Browse & filter courses | ✅ | ✅ | ✅ |
| Request course access & take quizzes | ✅ | — | — |
| Peer Skill Swap discovery & proposals | ✅ | ✅ | — |
| Claim/leave courses to mentor | — | ✅ | — |
| Create courses & author quiz questions | — | ✅ | ✅ |
| Approve / reject course access requests | — | ✅ *(own courses)* | ✅ *(all courses)* |
| Manage user roles, delete users & view analytics | — | — | ✅ |

---

## Architecture

```mermaid
flowchart LR
    UI["Swing UI Layer (ui/)"] --> Service["SkillSwapService (service/)"]
    Service --> Security["PasswordHasher & ValidationUtils (security/)"]
    Service --> Model["Domain Models (model/)"]
    Service --> Storage["FileDataStore & JsonCodec (storage/)"]
    Storage --> DB[("data/skillswap-db.json")]
```

---

## Project Structure

```text
Skill-Swap-App/
├── src/
│   ├── main/java/com/skillswap/
│   │   ├── SkillSwapApp.java            # Application entry point
│   │   ├── model/                       # Domain entities & status/role enums
│   │   ├── security/                    # PBKDF2 hashing & input validation
│   │   ├── storage/                     # Zero-dependency JSON codec & atomic file store
│   │   ├── service/                     # Auth, course workflow, quiz & swap matching engine
│   │   └── ui/                          # Dark-slate Swing theme, dashboards, swap hub & quiz runner
│   └── test/java/com/skillswap/
│       └── SkillSwapTestSuite.java      # Unit, persistence & Swing UI smoke tests
├── scripts/
│   ├── run.ps1                          # Compile & launch on Windows PowerShell
│   └── test.ps1                         # Compile & execute automated tests
├── run.bat                              # One-click Windows launcher
├── .gitignore
└── LICENSE
```

---

## Requirements

- **Java Development Kit (JDK) 17 or newer** (verified on JDK 27).
- No Maven, Gradle, or external JARs required.

---

## Quick Start

### Windows (PowerShell / Command Prompt)

```powershell
# Clone the repository
git clone https://github.com/hemAshr1/Skill-Swap-App.git
cd Skill-Swap-App

# Compile and launch the desktop app
.\scripts\run.ps1
```

Or simply double-click **`run.bat`**.

### macOS / Linux

```bash
git clone https://github.com/hemAshr1/Skill-Swap-App.git
cd Skill-Swap-App

mkdir -p out/main
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
java -cp out/main com.skillswap.SkillSwapApp
```

---

## Demo Accounts

On first launch, `SeedData` initializes sample courses and accounts in `data/skillswap-db.json`:

| Role | Username | Password | Preloaded State |
| :--- | :--- | :--- | :--- |
| **Learner** | `learner_sam` | `learner123` | Enrolled in `Python`, pending `Java`, offers `Python` & `UI Design` |
| **Mentor** | `mentor_alex` | `mentor123` | Mentors `Java` & `SQL & Databases`, wants `Python` & `UI Design` |
| **Mentor** | `mentor_priya` | `mentor123` | Mentors `Web Development` & `Git & DevOps` |
| **Admin** | `admin` | `admin123` | Full platform analytics, user management & catalog oversight |

---

## Running Tests

### Windows (PowerShell)

```powershell
.\scripts\test.ps1
```

### macOS / Linux

```bash
mkdir -p out/main out/test
javac -encoding UTF-8 -d out/main $(find src/main/java -name "*.java")
javac -encoding UTF-8 -cp out/main -d out/test $(find src/test/java -name "*.java")
java -cp out/main:out/test com.skillswap.SkillSwapTestSuite
```

---

## License

This project is licensed under the [MIT License](LICENSE).
