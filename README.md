# SpendWise

SpendWise is a full-stack personal finance application built with Spring Boot, JPA, MySQL/H2, Bootstrap-style custom CSS, JavaScript, and Chart.js.

## Structure

- `backend/` Spring Boot backend and static frontend
- `frontend/` source-oriented frontend assets and documentation
- `database/spendwise_schema.sql` MySQL schema
- `uploads/` receipt uploads

## Local run (H2)

Requirements: Java 21+, Maven 3.9+.

```powershell
cd backend
mvn spring-boot:run
```

Open http://localhost:8080/index.html

You can also double-click `start-spendwise.bat` from the project folder. A desktop shortcut can be created with PowerShell:

```powershell
$WScript=New-Object -ComObject WScript.Shell
$shortcut=$WScript.CreateShortcut("$env:USERPROFILE\Desktop\SpendWise.lnk")
$shortcut.TargetPath="C:\Users\ACER\OneDrive\Desktop\SpendWise\start-spendwise.bat"
$shortcut.WorkingDirectory="C:\Users\ACER\OneDrive\Desktop\SpendWise"
$shortcut.IconLocation="$env:SystemRoot\System32\shell32.dll,21"
$shortcut.Save()
```

The H2 database is stored in `backend/data/spendwise`. H2 console: http://localhost:8080/h2-console.

## MySQL run

1. Start MySQL.
2. Run `database\spendwise_schema.sql` in MySQL Workbench or CLI.
3. Set environment variables:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-password"
$env:SPRING_PROFILES_ACTIVE="mysql"
cd backend
mvn spring-boot:run
```

## API

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/auth/me`
- `GET|POST /api/transactions`
- `PUT|DELETE /api/transactions/{id}`
- `GET|POST /api/budgets`
- `DELETE /api/budgets/{id}`
- `GET|POST /api/savings-goals`
- `POST /api/savings-goals/{id}/contribute?amount=`
- `GET /api/dashboard`
- `POST /api/coach`
- `POST /api/payments/upi/intents`
- `POST /api/payments/upi/reconcile`

## UPI and external integrations

UPI intents are browser-safe launch URLs. They do not verify payment. Live payments require an authorized payment gateway or bank reconciliation provider, webhook signature validation, and environment credentials. The application currently has a clearly labeled demo reconciliation workflow. Google Pay cannot expose private transaction history through a normal browser.

OCR, PDF/Excel generation, email notifications, payment gateways, and private bank integrations require provider credentials and are not invoked without configuration.
