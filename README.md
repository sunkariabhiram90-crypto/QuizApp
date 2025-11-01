# 🎯 Java Console Quiz App

A **console-based Quiz Application** built entirely in **Java**, designed for learning, assignments, and interview practice.  
This app lets users log in, take quizzes by category and difficulty, add new questions, and view highscores — all stored persistently in CSV files.

---

## 🧩 Overview

This project demonstrates:
- Java **file handling** (CSV persistence)
- **Object-Oriented Design** (Model–Repository–Controller pattern)
- **User authentication** with password hashing (PBKDF2)
- **Modular Java code** organization
- Handling **multiple-choice** and **multi-select** questions
- **Command-line UI** for full interactivity

---


---

## 🧠 Features

✅ User Login / Register with secure password hashing  
✅ Guest mode (play without registration)  
✅ Choose **category**, **difficulty**, and **number of questions** before starting  
✅ Supports **MCQ**, **True/False**, and **Multiple-Select** questions  
✅ Random shuffling of questions and options  
✅ Time-limited quizzes (optional)  
✅ Add new questions through console input  
✅ Save & display **highscores**  
✅ **CSV-based** data persistence (no database needed)  
✅ Organized clean code for beginners and students  

---

## ⚙️ File Descriptions

### `data/questions.csv`
Stores all quiz questions.


| Field | Description |
|--------|-------------|
| `id` | Unique question ID |
| `category` | e.g. “Java Basics”, “SQL” |
| `difficulty` | easy / medium / hard |
| `type` | MCQ / TF / MULTI |
| `question` | The question text |
| `options` | Choices separated by `;` |
| `answerIndices` | 0-based index(es), separated by `,` |
| `explanation` | Optional explanation |

**Example:**

---

## 💡 How the App Works

### 🧍 User Flow

1. **Login / Register / Guest**
   - Register: Enter username, password, and location.
   - Login: Validate credentials.
   - Guest: Auto-create `guest_<timestamp>` user.

2. **Main Menu**

-1.Login / Register
-2.Take Quiz (requires login)
-3.Add Question
-4.List Categories
-5.List Difficulties
-6.View Highscores
-7.Logout
-8.Exit


3. **Select Category & Difficulty**
- User chooses from available categories (e.g., “Java Basics”, “SQL”)
- Then selects difficulty (easy / medium / hard / all)

4. **Take Quiz**
- Choose question count (up to 10)
- Optionally shuffle questions or set a timer
- Answer each question (MCQ, TF, or MULTI)
- Results saved in `highscores.csv`

5. **Add Question**
- Input details step-by-step through the console
- Automatically appended to `questions.csv`

6. **View Highscores**
- Lists all stored scores with username and location

---

---

## 🧱 Code Modules Overview

| File | Description |
|------|--------------|
| `QuizApp.java` | Main program & menu system |
| `Quiz.java` | Runs quiz sessions, scoring, and timing |
| `Question.java` | Model class for each question |
| `QuestionRepository.java` | Handles loading and saving questions |
| `UserRepository.java` | Handles user login, register, and guest data |
| `PasswordUtil.java` | Implements PBKDF2 password hashing and verification |

---

## 🧪 Future Enhancements

- Add **Edit/Delete Question** features  
- Introduce **SQLite** or **JSON** persistence  
- Add **JUnit Tests** for parsing and repository logic  
- Implement **GUI (Swing / JavaFX)** version  
- Add **Leaderboard sorting** (by score/time)

---

## 🔒 Security Notes

- Passwords are stored as **PBKDF2** hashes with a unique salt per user.  
- CSV files are stored in plain text; use a database for production.  
- No internet connectivity — all data is stored locally.

---

## 📘 Learning Objectives

This project helps beginners understand:

- File I/O in Java (`BufferedReader`, `BufferedWriter`)  
- Collections and object lists  
- Modular class structure (`model`, `repo`, `auth`)  
- User input and console-based interaction  
- Exception handling and validation  
- Basic authentication flow and password hashing

---

### 🧾 Markdown Format Note

> This README is written in **Markdown format** (`.md` extension),  
> which supports *plain text* with **simple formatting** like  
> **bold**, *italic*, headers (`#`), lists (`-`, `*`), tables,  
> and code blocks (using backticks `` ` ``).  

Markdown is widely supported by platforms like **GitHub**, **GitLab**, and **VS Code** for easy documentation formatting.

---