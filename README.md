# MyLoanPal

A Java Swing application that connects daily income and expense tracking with student budgeting, cloud data synchronization, and education loan repayment planning. It also features an interactive virtual companion pet, Mochi, that responds to the user's financial habits.

**Team:** Ctrl Ssss  
**Course:** WIX1002 OCC 13  
**Project:** FOP Hackathon (Track 8: Fintech & Personal Finance) 
**Video:** https://youtu.be/PNdFQYvgSis?si=rE7ieCjT763HvJtK

## Core Features

- **Income & Expense Tracking:** Record daily transactions and monitor monthly budgets.
- **Savings Pool:** Allocate available surplus funds for future loan repayments.
- **Loan Simulator:** Simulate repayments for education loans, car loans, and credit card debts.
- **Mochi Companion:** An interactive virtual pet that reacts to the user's financial habits.
- **Mochi AI Coach:** Provides tailored repayment strategies (`Balanced`, `Aggressive`, `Gentle`), payoff calculations, and open-ended student Q&A with built-in offline fallback.
- **Cloud Data Sync:** Automatically synchronizes user accounts, transactions, budgets, loans, and pet states with the cloud backend while maintaining local `.txt` caching.
- **Admin Dashboard:** Manage financial categories, view student summaries, and export reports.

## UN SDG Alignment

- **SDG 4 — Quality Education:** Promotes financial literacy among university students.
- **SDG 12 — Responsible Consumption and Production:** Encourages responsible spending and better budgeting habits.

## Technologies Used

- Java (JDK 17 or newer)
- Java Swing
- Object-Oriented Programming (OOP)
- Fixed-capacity arrays and counters
- HTTP Networking (`java.net.HttpURLConnection`) for cloud sync and AI proxy integration
- File I/O (`BufferedReader` and `BufferedWriter`)
- Plain-text data storage (`.txt` files)
- Custom exception handling

## Project Structure

```text
MyLoanPal/
├── src/
│   └── myloanpal/
│       ├── Main.java
│       ├── MainFrame.java
│       ├── LoginPanel.java
│       ├── TransactionPanel.java
│       ├── BudgetPanel.java
│       ├── LoanPanel.java
│       ├── SimulatorPanel.java
│       ├── PetPanel.java
│       ├── AdvicePanel.java
│       ├── AdminPanel.java
│       ├── RepaymentCoach.java
│       ├── AIHelper.java
│       ├── CloudSyncService.java
│       ├── FileManager.java
│       ├── MintTheme.java
│       └── ...
├── data/
│   ├── users.txt
│   ├── transactions.txt
│   ├── budgets.txt
│   ├── loans.txt
│   ├── payments.txt
│   ├── savings.txt
│   ├── pets.txt
│   ├── categories.txt
│   └── ai_log.txt
├── build.xml
└── README.md

## How to Run

1. Open the project in NetBeans using **File, Open Project**.
2. Ensure JDK 17 or newer is configured.
3. Run `myloanpal.Main`.

The `data/` folder contains preset demo data.

## AI Integration & Offline Support

Live AI features (Mochi conversation and repayment strategy advice) work out of the box with an active internet connection—no local API key or config.txt setup is required, as requests are routed securely through an external cloud proxy.

If the internet is unavailable or rate limits are reached, the application automatically switches to Smart Offline mode, using preset pet responses and local rule-based repayment calculations so all features remain usable. All AI replies shown in the app are logged locally in data/ai_log.txt.


