# BankingSystemJava

Java OOP + JDBC + MySQL ile hazirlanmis sade bank sistemi. Layihe CV ve portfolio ucun uygundur: istifadeci qeydiyyati, login, hesab balansi, pul yatirma, pul cixarma, transfer ve transaction history funksiyalari var.

## Texnologiyalar

- Java 17
- MySQL
- JDBC
- Maven
- OOP architecture

## Struktur

```text
src/main/java/com/cvbank
  app/        Console menu and application entry point
  dao/        JDBC database operations
  model/      User, Account, Transaction entities
  service/    Business logic
  util/       Database connection helper
database/
  schema.sql  MySQL database tables
```

## Funksiyalar

- Yeni istifadeci ve bank hesabi yaratmaq
- Username/password ile login
- Balansi gostermek
- Pul yatirmaq
- Pul cixarmaq
- Basqa hesaba transfer etmek
- Transaction history gostermek
- JDBC `PreparedStatement` istifadesi
- Transfer ve balans emeliyyatlarinda SQL transaction istifadesi

## Screenshot

![BankingSystemJava console preview](docs/screenshots/banking-console.png)

## MySQL setup

1. MySQL-de `database/schema.sql` faylini ise sal:

```sql
SOURCE database/schema.sql;
```

2. MySQL connection melumatlarini environment variable kimi ver:

```bash
set BANK_DB_URL=jdbc:mysql://localhost:3306/banking_system_java
set BANK_DB_USER=root
set BANK_DB_PASSWORD=your_password
```

## Run

```bash
mvn clean compile
mvn exec:java
```

## CV ucun tesvir

**Banking System Java** - Java, JDBC ve MySQL istifade edilerek OOP prinsipleri ile hazirlanmis konsol esasli bank tetbiqi. Layihede istifadeci qeydiyyati ve login, avtomatik bank hesabi yaratma, balans idareetmesi, deposit/withdraw, hesablararasi transfer ve transaction history modullari hazirlanib. Melumat bazasi emeliyyatlari DAO pattern ile ayrilib ve pul emeliyyatlarinda data consistency ucun SQL transactions istifade olunub.
