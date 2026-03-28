# 🌿 Eco Consumption Tracker

A console-based Java application that helps families track their daily water and energy consumption, earn rewards for eco-friendly behavior, and compete on a leaderboard.

---

## 📋 Features

- 💧 **Water & Energy Tracking** — Log daily consumption by exact amount or usage level
- 🏆 **Reward System** — Earn points and badges for efficient consumption
- 📊 **Smart Analyzer** — Weekly feedback and trend analysis
- 🥇 **Leaderboard** — Compete with other users
- 🛒 **Eco Shop** — Spend points on rewards and eco donations
- 🎯 **Goal Management** — Set and track daily consumption goals
- 💾 **Data Persistence** — All data saved locally via CSV files

---

## 🏗️ Project Structure

```
src/
├── AppAction/        → Eco actions (Water, Energy, General)
├── AppData/          → Core data models (User, History, Goals)
├── AppLogic/         → Business logic (Rewards, Leaderboard, DataManager)
├── AppReward/        → Shop system
└── Main/             → Entry point
```

---

## 🚀 How to Run

### Requirements
- Java 17+
- Eclipse IDE (or any Java IDE)

### Steps
1. Clone the repository
```bash
git clone https://github.com/hackerman0y/consumption-tracker.git
```
2. Open in Eclipse → **File → Import → Existing Projects into Workspace**
3. Run `src/Main/Mainprog.java`

---

## 🎮 How It Works

1. **Create or load** your player profile
2. **Set your daily goals** for water (L/person) and energy (kWh/person)
3. **Log consumption** daily — either by exact amount or usage level
4. **Earn points** for low usage and consistency
5. **Unlock badges** and climb the leaderboard
6. **Spend points** in the Eco Shop

---

## 🏅 Badges System

| Badge | Condition |
|-------|-----------|
| 🆕 First Steps | Log your first record |
| 💧 Water Guardian | Achieve low water usage |
| ⚡ Energy Master | Achieve low energy usage |
| 📅 Consistent Logger | Log 7+ records |
| 🔥 Streak Keeper | 14-day logging streak |
| 🌍 Eco Warrior | Reach 500 points |
| 🏅 Eco Champion | Reach 1000 points |

---

## 🛠️ Tech Stack

- **Language:** Java 17
- **Paradigm:** Object-Oriented Programming
- **Storage:** CSV files
- **IDE:** Eclipse

---

## 📈 Roadmap

- [ ] Migrate to Maven Web Application
- [ ] Add MySQL database via JDBC
- [ ] Build Servlet-based web interface
- [ ] Add JSP pages for dashboard
- [ ] Implement session management for multi-user web support

---

## 👤 Author

**Yousef Hassan**  
Computer Science Student — AASTMT  
[GitHub](https://github.com/hackerman0y)
