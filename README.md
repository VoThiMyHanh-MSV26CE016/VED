# VED - English Vietnamese Dictionary

A desktop dictionary app written in **Java Swing** with a **MySQL** database,
made as the final project of the Object-Oriented Programming course.

![Login](docs/screenshots/login.png)
![Dictionary](docs/screenshots/dictionary.png)

## Features

| Feature | Description |
|---|---|
| Two-way dictionary | English to Vietnamese (104,780 words) and Vietnamese to English (41,180 words) |
| Fast search | Results appear while typing; accents are optional ("dep" finds "đẹp") |
| Accounts | Register, log in, log out, "Remember me", change password; passwords are stored as salted SHA-256 hashes |
| Roles | Only the **admin** can add, edit and delete dictionary words, and reset a user's password |
| Pronunciation | **Listen** button reads English words aloud with the built-in Windows voice (offline) |
| Favorites | Save words with one click and review them later |
| History | Every word you open is remembered (newest first) |
| Word of the day | A new word every day |
| Flashcards | Flip cards, mark "I know it" / "Not yet" |
| Quiz | 10 questions, 4 answers each, score saved |
| Statistics | Day streak, words looked up, words known, quiz average, 7-day activity chart |
| My Pet | Choose one of the 12 zodiac animals (animated); it levels up when you study and gets sad when you skip days |

## Technologies

- Java 11+ (Swing for the user interface, JDBC for the database)
- MySQL / MariaDB (XAMPP), driver `mysql-connector-j` (Maven)
- NetBeans IDE

## How to run

1. Start **MySQL** in the XAMPP Control Panel.
2. Create the database (XAMPP > Shell):
   ```
   mysql -u root --default-character-set=utf8mb4 < database/schema.sql
   mysql -u root --default-character-set=utf8mb4 < database/words_data.sql
   ```
   If Windows Smart App Control blocks `setup.bat` from the installer, right-click the downloaded zip >
   Properties > tick **Unblock** before unzipping, or run the two commands above in XAMPP Shell
   (details in `release/INSTALL.txt`). Do not turn Smart App Control off.
3. Open the project in NetBeans, **Clean and Build**, then **Run** (main class `com.ved.VED`).
4. Log in with the default admin account: **admin / admin123**, or create a new account.

If MySQL uses another user or password, create a file `db.properties` in the folder the app runs from:
```
user=root
password=your_password
```

## Project structure

```
com.ved
├── VED.java              main class
├── model                 Word, User, Pet, PetMood, PetType, Question (abstract),
│                         FlashcardQuestion, MultipleChoiceQuestion
├── dao                   GenericDAO (interface), WordDAO, UserDAO, FavoriteDAO,
│                         HistoryDAO, StudyDAO, PetDAO  (all SQL is here)
├── exception             WordValidationException, UserValidationException
├── util                  DBConnection, PasswordUtil, SettingsUtil, SpeechUtil
└── view                  LoginFrame, RegisterDialog, MainFrame and one panel per page,
                          plus small reusable components (RoundedButton, InputField, ...)
```

## OOP in this project

| Idea | Where |
|---|---|
| Encapsulation | `Word`, `User`, `Pet`: private fields + getters/setters, input checked in `validate()` |
| Inheritance | `FavoritesPanel` and `HistoryPanel` extend `WordListPage`; every screen extends a Swing class |
| Abstract class | `Question` (subclasses `FlashcardQuestion`, `MultipleChoiceQuestion`), `WordListPage` |
| Interface | `GenericDAO<T>`, `Refreshable`, `LineIcon implements Icon` |
| Polymorphism | `MainFrame` calls `refresh()` on any `Refreshable` page; `question.getPoints()` gives 5 or 10 |
| Overriding | `toString()`, `paintComponent()` in the drawn components |
| Exceptions | custom checked exceptions, `try / catch / finally` around database and file code |
| Enum | `PetMood`, `PetType` (12 zodiac animals) |

## Data source

Dictionary data: **OVDP - Open Vietnamese Dictionary Project** (GNU GPL), from
[github.com/dynamotn/stardict-vi](https://github.com/dynamotn/stardict-vi), converted to SQL for this project.
