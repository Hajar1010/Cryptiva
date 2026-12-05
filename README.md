# Cryptiva – Password Manager

**Cryptiva** is a desktop password manager built with **Java and JavaFX**. It provides a simple interface for organizing, managing, and generating passwords, with features designed to make credential management easier.

## Features

- **User Authentication:** Create an account and log in using an email address and master password.
- **Dashboard:** View password statistics, favorites, and recently saved credentials.
- **Password Management:** Add, view, edit, and delete saved credentials.
- **Password Generator:** Generate random passwords using uppercase letters, lowercase letters, numbers, and symbols.
- **Favorites:** Mark important credentials for quick access.
- **Search and Categories:** Find credentials using the search bar and filter them by category.
- **Recently Added:** View recently saved credentials and sort them by date.
- **Password Health:** View password security categories, including strong, weak, reused, and old passwords.
- **Trash:** Restore deleted credentials or permanently remove them.
- **Settings:** Manage account and security preferences, including master password changes and auto-lock settings.
- **Import / Export Interface:** Access options for importing and exporting vault backups.
- **Zoom Controls:** Adjust the application interface using `Ctrl +`, `Ctrl -`, and `Ctrl + 0`.

## Technologies Used

- **Java 21**
- **JavaFX** – Desktop graphical user interface
- **SecureRandom** – Random password generation
- **Collections and Streams** – Credential management and filtering
- **Git & GitHub** – Version control

## Application Preview

*Screenshots of Cryptiva will be added here soon.*

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 21 or later
- JavaFX SDK
- An IDE or code editor, such as Visual Studio Code

### Running the Project

1. Clone the repository:

   ```bash
   git clone https://github.com/hajar1010/Cryptiva.git
   ```

2. Open the project in your preferred Java IDE.

3. Configure JavaFX in your project.

4. Run the `App.java` file.

## Project Structure

```text
Cryptiva/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── cryptiva/
│       │           └── App.java
│       └── resources/
│           └── images/
│               ├── logo.png
│               ├── globe.png
│               └── ...
└── README.md
```

## Security Note

Cryptiva currently uses an in-memory account and credential storage approach in the provided implementation. Passwords are not yet encrypted or persisted in a database.

The project is a learning application and should not be used to store real or sensitive credentials in its current state.

## Project Goals

This project aims to strengthen my understanding of:

- Java programming and object-oriented concepts.
- Building desktop applications with JavaFX.
- Designing interactive graphical user interfaces.
- Managing application data using Java collections.
- Implementing password generation with `SecureRandom`.
- Organizing a multi-screen Java application.


## Future plans
- SQLite storage
- password hashing
- AES encryption
- better structure (lots of things are coming up)

## Author

**Hajar1010**

[Author's GitHub profil](https://github.com/Hajar1010)

---

*Cryptiva – Your Digital Identity, Secured.*
