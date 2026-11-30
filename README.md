# SplitEase 💸
> A modern Expense Splitter Android App built with **Java**, **XML**, **Firebase Authentication**, and **Cloud Firestore**.

---

## 📱 Features

- **Authentication**: Email/Password Sign Up & Login using Firebase Auth.
- **Group Management**: Create groups (e.g., "Goa Trip", "Flatmates") and add friends by their registered email address.
- **Expense Logging**: Add expenses with:
  - Title & Amount (in ₹)
  - Payer selection
  - Equal split among all or selected members (with checkboxes & Select All)
- **Settlement & Debt Simplification**:
  - Automatically calculates net balances.
  - Greedy Min-Cash Flow algorithm reduces complex mutual debts down to simple transactions (e.g., *"Rahul pays Priya ₹500"*).
- **One-Tap Settle Up**: Record payments directly to settle balances in real-time.
- **Real-Time Synchronization**: Instant data updates across all group members' devices using Firestore Snapshot Listeners.

---

## 🏗️ Project Architecture & Tech Stack

- **Platform**: Android (Min SDK: 23, Target SDK: 34)
- **Language**: Java 8
- **UI Toolkit**: XML Layouts + Google Material Design Components 3
- **Backend**:
  - **Firebase Auth**: User credentials and authentication state
  - **Cloud Firestore**: Real-time NoSQL database
- **Pattern**: Clean Separation (Activities, Adapters, Models, Utilities)

### Directory Structure
```
SplitEase/
├── app/
│   ├── build.gradle
│   ├── google-services.json
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/splitease/
│       │   ├── activities/
│       │   │   ├── SplashActivity.java
│       │   │   ├── LoginActivity.java
│       │   │   ├── RegisterActivity.java
│       │   │   ├── MainActivity.java
│       │   │   ├── CreateGroupActivity.java
│       │   │   ├── GroupDetailActivity.java
│       │   │   └── AddExpenseActivity.java
│       │   ├── adapters/
│       │   │   ├── GroupAdapter.java
│       │   │   ├── ExpenseAdapter.java
│       │   │   ├── DebtAdapter.java
│       │   │   └── MemberCheckboxAdapter.java
│       │   ├── models/
│       │   │   ├── User.java
│       │   │   ├── Group.java
│       │   │   ├── Expense.java
│       │   │   └── Settlement.java
│       │   └── utils/
│       │       └── DebtSimplifier.java
│       └── res/
│           ├── layout/
│           ├── values/
│           └── drawable/
├── firestore.rules
├── build.gradle
└── settings.gradle
```

---

## 🧮 Debt Simplification Algorithm (Viva / Viva Voce Explanation)

When $N$ friends share multiple expenses, pairwise debts can become messy (e.g. A owes B, B owes C, C owes A). SplitEase solves this in $O(N \log N)$ time:

1. **Calculate Net Balance for Each Member**:
   $$\text{Net Balance}_i = \sum (\text{Amounts Paid by } i) - \sum (\text{Shares Owed by } i)$$
   - Positive Balance $\rightarrow$ **Creditor** (is owed money)
   - Negative Balance $\rightarrow$ **Debtor** (owes money)
2. **Greedy Matching**:
   - Match the member who owes the most (maximum debtor) with the member who is owed the most (maximum creditor).
   - Resolve the minimum of the two balances in a single transaction.
   - Repeat until all balances reach zero.

---

## 🚀 How to Run the App in Android Studio

### 1. Open the Project
1. Open Android Studio.
2. Select **Open** and choose `C:\Users\nnm23\.gemini\antigravity\scratch\SplitEase`.
3. Let Gradle sync.

### 2. Connect to Firebase
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Create a project named **SplitEase**.
3. Add an Android app with package name:
   ```
   com.example.splitease
   ```
4. Download the `google-services.json` file and place it in the `SplitEase/app/` folder (replacing the placeholder).
5. In Firebase Console:
   - Go to **Authentication** $\rightarrow$ **Sign-in method** $\rightarrow$ Enable **Email/Password**.
   - Go to **Firestore Database** $\rightarrow$ Create Database $\rightarrow$ Apply the rules from `firestore.rules`.

### 3. Run
Click the green **Run ▶** button in Android Studio to launch on your emulator or connected phone.
