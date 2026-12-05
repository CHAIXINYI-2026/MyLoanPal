# MyLoanPal

A Java Swing application that connects daily income and expense tracking with student budgeting and education loan repayment planning. It also features a virtual companion pet, Mochi, that responds to the user's financial habits.

**Team:** Ctrl Ssss  
**Course:** WIX1002 OCC 13  
**Project:** FOP Hackathon (Track 8: Fintech & Personal Finance)

## Core Features

- **Income & Expense Tracking:** Record daily transactions and monitor monthly budgets.
- **Savings Pool:** Allocate available surplus funds for future loan repayments.
- **Loan Simulator:** Simulate repayments for education loans, car loans, and credit card debts.
- **Mochi Companion:** An interactive virtual pet that responds to the user's financial habits.
- **Repayment Coach:** Provides repayment calculations and AI-assisted suggestions, with an offline fallback.
- **Admin Dashboard:** Manage financial categories, view student summaries, and export reports.

## UN SDG Alignment

- **SDG 4  Quality Education:** Promotes financial literacy among university students.
- **SDG 12  Responsible Consumption and Production:** Encourages responsible spending and better budgeting habits.

## Technologies Used

- Java (JDK 17 or newer)
- Java Swing
- Object-Oriented Programming (OOP)
- Fixed-capacity arrays and counters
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
│       ├── SimulatorPanel.java
│       ├── PetPanel.java
│       ├── AdvicePanel.java
│       ├── AdminPanel.java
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
├── config.example.txt
├── build.xml
└── README.md
```

## How to Run

1. Open the project in NetBeans using **File, Open Project**.
2. Ensure JDK 17 or newer is configured.
3. Run `myloanpal.Main`.

The `data/` folder contains preset demo data.

## AI Setup (Optional)

The AI features, including pet conversation and repayment advice, require an API key.

1. Copy `config.example.txt` and rename the copy to `config.txt`.
2. Replace the placeholder in `config.txt` with your API key:

   ```text
   API_KEY=your-key
   ```

3. Keep `config.txt` in the project root, next to `build.xml`.
4. Run the application with an active internet connection.

The API key is read from `config.txt`, which is included in `.gitignore` to prevent accidentally uploading it to GitHub.

## Offline Support

If the API key is missing, invalid, or the internet is unavailable, the application uses preset pet messages and local repayment calculations. Other features remain available. AI replies are saved in `data/ai_log.txt`.

