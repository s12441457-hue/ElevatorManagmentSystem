================================================================================
                        Elevator Management System
================================================================================

A desktop application built with Java Swing and PostgreSQL to manage elevator
installation and maintenance operations, including clients, buildings,
employees, spare parts, invoicing, and user authentication.

--------------------------------------------------------------------------------
1. Features
--------------------------------------------------------------------------------
- Authentication & Role-Based Access: Secure login using the `users` table
  supporting ADMIN, ENGINEER, TECHNICIAN, and ACCOUNTANT roles.
- Employee & Technician Management: Add, update, and search employee records
  with supervisor hierarchy support.
- Elevators & Buildings: Register elevators, link them to buildings and clients,
  and track their operational status (Operational, Under Maintenance, Out of Service).
- Maintenance & Spare Parts: Schedule maintenance visits, log technical reports,
  and track consumed spare parts with automatic stock synchronization via triggers.
- Invoicing & Dashboard: Generate installation/maintenance invoices (with automatic
  remaining balance calculation and client consistency checks) and view key system
  statistics from the main dashboard.

--------------------------------------------------------------------------------
2. Tech Stack
--------------------------------------------------------------------------------
- Language & UI: Java (Swing) + FlatLaf (flatlaf-3.5.4)
- IDE & Build Tool: Apache NetBeans / Maven
- Database: PostgreSQL (pgAdmin 4)
- Database Driver: PostgreSQL JDBC Driver (org.postgresql:postgresql 42.7.4)

--------------------------------------------------------------------------------
3. Prerequisites
--------------------------------------------------------------------------------
- JDK 26 (or JDK 17+ matching the configured project SDK in NetBeans)
- PostgreSQL and pgAdmin 4
- Apache NetBeans (or any Maven-compatible IDE such as IntelliJ IDEA)

--------------------------------------------------------------------------------
4. Installation & Setup
--------------------------------------------------------------------------------

A. GitHub Repository
   Link: https://github.com/s12441457-hue/ElevatorManagmentSystem
   To clone:
     git clone https: //github.com/s12441457-hue/ElevatorManagmentSystem.git
     cd ElevatorManagmentSystem

B. Database Setup (PostgreSQL)
   1. Open pgAdmin 4 and create a new database named: Elevator_System_DB
   2. Restore / run the provided SQL dump file: DataBase_ES.sql
      (This file contains all 10 tables, constraints, triggers, indexes,
       and sample data.)

C. Configure Database Connection
   Open: src/main/java/com/mycompany/elevatormanagmentsystem/db/DBConnection.java
   Update the credentials to match your local PostgreSQL setup:

     private static final String URL = "jdbc:postgresql://localhost:5432/Elevator_System_DB";
     private static final String USER = "postgres";
     private static final String PASSWORD = "**********";

D. Run the Application
   1. Open the "ElevatorManagmentSystem" folder in NetBeans (File -> Open Project).
   2. Ensure PostgreSQL is running and Elevator_System_DB is restored.
   3. Run "Clean and Build" (Maven will automatically download all dependencies,
      including FlatLaf and the PostgreSQL JDBC driver).
   4. Run the project.

--------------------------------------------------------------------------------
5. Default Login Credentials (from `users` table)
--------------------------------------------------------------------------------
- Admin:      admin  / admin123   (Role: ADMIN)
- Engineer:   sami   / sami123    (Role: ENGINEER)
- Engineer:   dina   / dina123    (Role: ENGINEER)
- Technician: omar   / omar123    (Role: TECHNICIAN)
- Technician: karim  / karim123   (Role: TECHNICIAN)

--------------------------------------------------------------------------------
6. Project Structure
--------------------------------------------------------------------------------
ElevatorManagmentSystem/
├── pom.xml
└── src/
    └── main/
        └── java/
            └── com/mycompany/elevatormanagmentsystem/
                ├── dao/             (Data Access Objects: Building, Client, Elevator,
                │                     Employee, InstallationProjects, Invoice,
                │                     MaintenanceVisit, SparePart, VisitSparePart)
                ├── db/              (DBConnection.java)
                ├── model/           (Entity/Model classes)
                ├── ui/              (Swing forms including DashboardForm.java)
                └── ui/components/   (SidebarPanel.java, ReportExportUtil.java)

================================================================================
