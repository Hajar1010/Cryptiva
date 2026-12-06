# Cryptiva – Password Manager

**Cryptiva** is a desktop password manager built with **Java and JavaFX**. It provides a simple interface for organizing, managing, and generating passwords, with features designed to make credential management easier.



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




## 🛠️ Technologies Used

- **Java** – Main programming language.
- **JavaFX** – Desktop graphical user interface.
- **SQLite** – Local database storage through `VaultDatabase`.
- **JDBC** – Database connectivity.
- **Cryptography** – Password verification, key derivation, and vault encryption through `CryptoService`.
- **SecureRandom** – Secure random password generation.
- **Git & GitHub** – Version control and project management.

## 🔒 Security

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
   git clone https://github.com/YOUR-USERNAME/Cryptiva.git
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
│
└── README.md
```

*The structure above illustrates the main application and supporting classes; adjust it to match the actual repository.*

##  Project Goals

- Practice Java programming and Object-Oriented Programming.
- Build a desktop application using JavaFX.
- Work with SQLite databases and JDBC.
- Understand password hashing and encryption.
- Implement secure random password generation.
- Develop an interactive, multi-screen application.
- Practice organizing and managing a Java project.

