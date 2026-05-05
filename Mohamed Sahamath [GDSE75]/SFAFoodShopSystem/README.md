# SFA Food Shop System

Simple JavaFX + Maven + MVC desktop application for a 1st semester project.

## Package structure
- `lk.ijse.sfafoodshop`
- `controller`
- `dao`
- `model`
- `util`
- `view`

## Database connection
Edit this file before running:

`src/main/java/lk/ijse/sfafoodshop/util/DBConnection.java`

Change:
- `URL`
- `USERNAME`
- `PASSWORD`

## Run in IntelliJ
Use **Launcher.java** as the main class when running directly from IntelliJ.

Main class:
`lk.ijse.sfafoodshop.Launcher`

This avoids the common JavaFX error:
`JavaFX runtime components are missing`

## Run with Maven
Use the Maven goal:

```bash
mvn clean javafx:run
```

## Default admin login
- username: `admin`
- password: `admin123`
