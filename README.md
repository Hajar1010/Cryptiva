# Cryptiva – Password Manager

**Cryptiva** is a desktop password manager built with **Java and JavaFX**. It provides a simple interface for organizing, managing, and generating passwords, with features designed to make credential management easier.

##  Features

###  Account Management
- Create an account and log in using a master password.
- Password verification during login.
- Forgot master password interface with a confirmation-code flow.

###  Password Management
- Add, edit, view, and delete saved credentials.
- Organize passwords into categories.
- Mark important credentials as favorites.
- Search and filter saved passwords.
- View recently added credentials.

###  Password Health
- Identify weak passwords.
- Detect reused passwords.
- Identify potentially old passwords.
- View an overview of password health.

###  Password Generator
- Generate random passwords using `SecureRandom`.
- Customize password length.
- Choose uppercase letters, lowercase letters, numbers, and symbols.

###  Trash Management
- Move deleted credentials to Trash.
- Restore deleted credentials.
- Permanently delete credentials.
- Empty the Trash.

###  Settings
- Manage account and security settings.
- Configure auto-lock preferences.
- Enable or disable notifications.
- Export and import encrypted vault backups.
- Delete an account.

###  User Interface
- Dark-themed JavaFX interface.
- Dashboard with password statistics.
- Navigation sidebar.
- Modal windows for password operations.
- Keyboard shortcuts for zooming:
  - `Ctrl +` to zoom in.
  - `Ctrl -` to zoom out.
  - `Ctrl 0` to reset zoom.


## Technologies Used

- **Java** – Main programming language.
- **JavaFX** – Desktop graphical user interface.
- **SQLite** – Local database storage through `VaultDatabase`.
- **JDBC** – Database connectivity.
- **Cryptography** – Password verification, key derivation, and vault encryption through `CryptoService`.
- **SecureRandom** – Secure random password generation.
- **Git & GitHub** – Version control and project management.

## Application Preview

*Screenshots of Cryptiva will be added here soon.*


## Project Goals

This project aims to strengthen my understanding of:

- Java programming and object-oriented concepts.
- Building desktop applications with JavaFX.
- Designing interactive graphical user interfaces.
- Managing application data using Java collections.
- Implementing password generation with `SecureRandom`.
- Organizing a multi-screen Java application.


## Future plans
- SQLite storage (done)
- password hashing (done)
- AES encryption (done)
- email confirmation 



##  Security

Cryptiva integrates cryptographic services to protect account authentication and saved vault data.

The application uses:
- Password hashing and verification for master-password authentication.
- Key derivation for accessing the encrypted vault.
- Encryption and decryption for vault data and exported backups.
- Secure random number generation for password creation.

**Note:** Cryptiva is an educational project. Its security implementation has not undergone an independent security audit. The application should not be considered a production-ready password manager.

##  Getting Started

### Prerequisites

- Java Development Kit (JDK).
- JavaFX SDK and required JavaFX libraries.
- SQLite JDBC driver.
- The supporting `VaultDatabase` and `CryptoService` classes.

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/hajar1010/Cryptiva.git
   ```

2. Open the project in Visual Studio Code.

3. Configure JavaFX and the SQLite JDBC dependency.

4. Make sure the project contains the required supporting classes and resources.

5. Run the application from `App.java`.

##  Project Structure

```text
Cryptiva/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── cryptiva/
│       │           ├── App.java
│       │           ├── VaultDatabase.java
│       │           └── CryptoService.java
│       │
│       └── resources/
│           └── images/
│── target/
│   └──classes
└── README.md
```

*The structure above illustrates the main application and supporting classes; adjust it to match the actual repository.*

## Author

**Hajar1010**

[Author's GitHub profil](https://github.com/Hajar1010)

---

*Cryptiva – Your Digital Identity, Secured.*

