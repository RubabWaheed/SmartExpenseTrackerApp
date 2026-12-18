<div align="center">

# 💸 Smart Expense Tracker

### *Know where your money goes, before it's gone.*

An offline-first Android app that records your spending, forecasts your month-end total and warns you **before** the budget runs out.

<p>
  <img alt="Platform" src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img alt="Language" src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" />
  <img alt="UI" src="https://img.shields.io/badge/Material-3-00796B?style=for-the-badge&logo=materialdesign&logoColor=white" />
</p>
<p>
  <img alt="Database" src="https://img.shields.io/badge/SQLite-offline-003B57?style=flat-square&logo=sqlite&logoColor=white" />
  <img alt="Firebase" src="https://img.shields.io/badge/Firebase-Auth-FFCA28?style=flat-square&logo=firebase&logoColor=black" />
  <img alt="Tests" src="https://img.shields.io/badge/Unit%20tests-JUnit%204-25A162?style=flat-square" />
  <img alt="Version" src="https://img.shields.io/badge/Version-1.1-F57C00?style=flat-square" />
  <img alt="License" src="https://img.shields.io/badge/License-MIT-blue?style=flat-square" />
</p>

**[✨ Features](#-features)** · **[📱 Screens](#-screens)** · **[🚀 Quick start](#-quick-start)** · **[🧠 Smart logic](#-smart-logic)** · **[🏗 Architecture](#-architecture)** · **[🧪 Testing](#-testing)** · **[🗺 Roadmap](#-roadmap)**

</div>

---

## ✨ Features

| | Feature | What it does |
|---|---|---|
| 🧾 | **Quick entry** | Add, edit and delete expenses in a few taps, with validation |
| 🔮 | **Month-end forecast** | Predicts your total from your current pace |
| 🎯 | **Safe daily limit** | Tells you exactly how much you can spend today |
| 🔔 | **Two-level alerts** | Notification at **80 %** and again at **100 %** of budget |
| 🏷 | **Auto category** | Type "biryani" or "careem" and the category is picked for you |
| 📸 | **Receipt photos** | Attach a photo to any expense, it survives screen rotation |
| 📊 | **Category report** | Colourful bar chart for any month |
| 💱 | **Currency converter** | Live rates to PKR, cached for 24 hours, works offline |
| 🌗 | **Dark mode** | System, light or dark, switches instantly |
| 🎨 | **Material You** | Dynamic colours on Android 12 and newer |
| 🔐 | **Firebase login** | Email accounts with separate data per user, or just continue offline |

<details>
<summary><b>👀 Click to see the auto-category keywords</b></summary>

| Category | Example keywords |
|----------|------------------|
| 🍔 Food | lunch, dinner, biryani, pizza, chai, coffee, grocery, canteen |
| 🚕 Transport | bus, taxi, uber, careem, indrive, fuel, rickshaw, metro |
| 🛍 Shopping | clothes, shoes, shirt, mall, daraz |
| 💡 Bills | electricity, gas, water, internet, wifi, rent, recharge |
| 💊 Health | doctor, medicine, pharmacy, hospital, clinic, gym |
| 📚 Education | book, fee, course, tuition, stationery, photocopy |
| 🎬 Entertainment | movie, cinema, game, netflix, spotify, party |
| 💰 Other | anything else |

The suggestion is rule based, and it **never** overrides a category you picked yourself.

</details>

---

## 📱 Screens

| Login | Dashboard | Add expense |
|:---:|:---:|:---:|
| ![Login](docs/screenshots/login.png) | ![Dashboard](docs/screenshots/dashboard.png) | ![Add](docs/screenshots/add-expense.png) |

| Reports | Currency | Settings (dark) |
|:---:|:---:|:---:|
| ![Reports](docs/screenshots/reports.png) | ![Currency](docs/screenshots/currency.png) | ![Settings](docs/screenshots/settings-dark.png) |

> 📌 Add your own screenshots to `docs/screenshots/` using the file names above and they appear here automatically.

### 🧭 How you move around

```mermaid
flowchart LR
    A([🔐 Login]) --> B([🏠 Dashboard])
    B --> C([➕ Add / Edit])
    B --> D([📊 Reports])
    B --> E([💱 Currency])
    B --> F([⚙️ Settings])
    F -->|Log out| A
    style A fill:#CFF3EA,stroke:#00796B,color:#00201B
    style B fill:#00796B,stroke:#00796B,color:#fff
    style C fill:#FFE7CC,stroke:#F57C00,color:#3A1D00
    style D fill:#CFF3EA,stroke:#00796B,color:#00201B
    style E fill:#CFF3EA,stroke:#00796B,color:#00201B
    style F fill:#CFF3EA,stroke:#00796B,color:#00201B
```

---

## 🚀 Quick start

Pick the path that suits you. Click to expand.

<details open>
<summary><b>🅰️ Android Studio (recommended)</b></summary>

1. Unzip the project, then **File ▸ Open** and choose the `SmartExpenseTracker` folder.
2. Wait for Gradle sync. Internet is needed the first time. Install **SDK 34** if asked.
3. Plug in a phone (USB debugging on) or start an emulator running Android 8.0+.
4. Press ▶ **Run**.

To get a shareable APK: **Build ▸ Build Bundle(s) / APK(s) ▸ Build APK(s)**
Result: `app/build/outputs/apk/debug/app-debug.apk`

</details>

<details>
<summary><b>🅱️ Command line</b></summary>

```bash
# run the unit tests
./gradlew testDebugUnitTest

# build a debug APK
./gradlew assembleDebug

# install on a connected device
./gradlew installDebug
```

On Windows use `gradlew.bat` instead of `./gradlew`.

</details>

<details>
<summary><b>🅲 No Android Studio? Build on GitHub</b></summary>

1. Upload the whole folder to a GitHub repository, **including** the hidden `.github` folder.
2. Open the **Actions** tab and run **Build APK**.
3. Download the `SmartExpenseTracker-apk` artifact.

</details>

<details>
<summary><b>🔐 Turn on Firebase login (optional)</b></summary>

1. In the [Firebase console](https://console.firebase.google.com) create a project and add an Android app with package `com.student.smartexpense`.
2. Under **Authentication** enable **Email/Password**.
3. Download `google-services.json` into the `app/` folder.
4. Rebuild.

No file? No problem. The app detects that and hides cloud login. Tap **Continue offline** and everything else works.

</details>

📋 Full tool list and versions: see [`requirements.md`](requirements.md).

---

## 🎮 Using the app

- **Tap** an expense to edit it
- **Long-press** an expense to delete it (with confirmation)
- Set your **monthly budget** in Settings to unlock advice and alerts
- Use **Previous / Next** in Reports to look at other months
- Pick **Light / Dark / Follow system** in Settings ▸ Appearance

---

## 🧠 Smart logic

The calculations live in plain Java classes with no Android code, so they are easy to test.

| Value | Rule |
|-------|------|
| 🔮 Month-end forecast | `spent × days in month ÷ day of month` |
| 🎯 Safe daily limit | `(budget − spent) ÷ days left (including today)`, never below zero |
| 🚨 Over budget | `spent > budget` |
| ⚠️ Near limit | `80 %` or more used |
| 📈 At risk | forecast is greater than budget |
| ✅ On track | none of the above |

<details>
<summary><b>🧮 Try it yourself: worked example</b></summary>

Pretend it is **day 10 of a 30-day month**, your budget is **Rs 30,000** and you have spent **Rs 12,000**.

- Forecast = 12,000 × 30 ÷ 10 = **Rs 36,000**, above budget, so the status is **At risk** 📈
- Days left (including today) = 30 − 10 + 1 = 21
- Safe daily limit = (30,000 − 12,000) ÷ 21 ≈ **Rs 857 per day**

The dashboard shows this advice for you automatically.

</details>

---

## 🏗 Architecture

A simple layered design: screens stay thin, logic stays testable.

```mermaid
flowchart TB
    subgraph UI["🖥 UI layer"]
        A1[Activities] --- A2[XML layouts] --- A3[RecyclerView adapter] --- A4[Chart view]
    end
    subgraph LOGIC["🧠 Logic layer"]
        L1[SmartInsights] --- L2[CategorySuggester] --- L3[Money]
    end
    subgraph DATA["💾 Data and services"]
        D1[(SQLite<br/>expenses)]
        D2[(SharedPreferences<br/>budget, theme, cache)]
        D3[Firebase Auth]
        D4[REST API<br/>exchange rates]
    end
    UI --> LOGIC
    UI --> DATA
```

<details>
<summary><b>🗄 Database design</b></summary>

One table, `expenses`, with an index on `(user_id, date)`.

| Column | Type | Purpose |
|--------|------|---------|
| `id` | INTEGER PK | Unique row number |
| `user_id` | TEXT | Firebase user ID, or `local` when offline |
| `title` | TEXT | What was bought |
| `amount_minor` | INTEGER | Amount in **paisa**, avoids decimal rounding errors |
| `category` | TEXT | One of eight categories |
| `date` | INTEGER | Time in milliseconds |
| `note` | TEXT | Optional note |
| `receipt_path` | TEXT | Location of the photo file |

- Queries use `ContentValues` and parameterised conditions, which blocks SQL injection
- Monthly totals use `SUM` with a date range, the report uses `GROUP BY category`
- Photos are stored as files, the database only keeps the path
- Data stays on the device and is not synced to the cloud

</details>

<details>
<summary><b>🗂 Project structure</b></summary>

```
SmartExpenseTracker/
├── app/src/main/java/com/student/smartexpense/
│   ├── App.java                 app start, theme, dynamic colour
│   ├── data/                    Expense model, SQLite helper
│   ├── logic/                   SmartInsights, CategorySuggester, Money
│   ├── network/                 RateClient (REST)
│   ├── ui/                      Activities, adapter, chart view
│   └── util/                    Notifier, Prefs, Months
├── app/src/main/res/            layouts, colours, themes, icons
├── app/src/test/                JUnit tests
├── docs/screenshots/            put your screenshots here
├── .github/workflows/           one-click APK build
├── requirements.md
├── CHANGELOG.md
└── README.md
```

</details>

<details>
<summary><b>🧩 Design challenges and how they were solved</b></summary>

| Challenge | Solution |
|-----------|----------|
| Money precision | Store whole paisa, never floating point |
| Activity recreated while camera is open | Pending photo path saved in instance state |
| Sharing a file with the camera app | `FileProvider` with a temporary content URI |
| Network on the main thread | `ExecutorService` plus a `Handler` for the result |
| Firebase is optional | Plugin applied only if `google-services.json` exists |

</details>

---

## 🧪 Testing

Six JUnit tests cover amount parsing and validation, formatting, forecast and daily limit, budget levels and category suggestion.

```bash
./gradlew testDebugUnitTest
```

<details>
<summary><b>✅ Manual test checklist (tick as you go)</b></summary>

- [ ] Save with empty title or zero amount shows an error and saves nothing
- [ ] Add an expense: it appears in the list and the total updates
- [ ] Edit, then long-press delete: changes saved, dialog shown, row removed
- [ ] Cross 80 % and 100 % of budget: one notification at each level
- [ ] Take a receipt photo, rotate the phone: photo stays attached
- [ ] Convert a currency, then repeat offline: saved rates are used
- [ ] Switch theme: colours change at once
- [ ] Register and sign in with Firebase: data is separate per user

</details>

---

## ⚠️ Known limitations

- No cloud backup or sync of expenses yet
- Database work runs on the main thread, which suits small data sets
- One budget figure is used for every month
- Currency results are indicative, bank rates differ

---

## 🗺 Roadmap

- [ ] ☁️ Sync with Cloud Firestore
- [ ] 🏛 Move to Room with MVVM and LiveData
- [ ] 🤖 Read amounts from receipts with ML Kit text recognition
- [ ] 🎯 Budgets per category
- [ ] 🔁 Recurring bills
- [ ] 📤 CSV export
- [ ] 🌐 Urdu language support
- [ ] 👆 Fingerprint app lock

---

## 🛠 Tech stack

| Area | Choice |
|------|--------|
| Language | Java 17 |
| UI | XML layouts, Material 3 |
| Min / target SDK | 26 / 34 |
| Storage | SQLite, SharedPreferences |
| Auth | Firebase Authentication |
| Network | `HttpURLConnection`, ExchangeRate-API open endpoint |
| Build | Gradle 8.7, Android Gradle Plugin 8.5.2 |
| Tests | JUnit 4 |

---

<div align="center">

### 👩‍💻 Designed and developed by **Rubab Waheed**

If you like this project, give it a ⭐ and share it with a friend who always asks *"where did my money go?"*

Released under the [MIT License](LICENSE).

</div>
