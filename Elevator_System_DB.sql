DROP TABLE IF EXISTS Invoices, Visit_SpareParts, Maintenance_and_Visits, Elevators, Spare_Parts, Installation_Projects, Employees, Buildings, Clients CASCADE;

CREATE TABLE Clients (
    ClientID INT PRIMARY KEY,
    FirstName VARCHAR(50) NOT NULL,
    MiddleName VARCHAR(50),
    LastName VARCHAR(50) NOT NULL,
    Phone VARCHAR(20) NOT NULL,
    Email VARCHAR(100) UNIQUE,
    City VARCHAR(50) NOT NULL,
    Street VARCHAR(100) NOT NULL
);

CREATE TABLE Buildings (
    BuildingID INT PRIMARY KEY,
    BuildingName VARCHAR(100) NOT NULL,
    City VARCHAR(50) NOT NULL,
    Street VARCHAR(100) NOT NULL,
    FloorsCount INT NOT NULL CHECK (FloorsCount > 0),
    ContactPerson VARCHAR(100),
    ClientID INT NOT NULL,
    CONSTRAINT fk_building_client FOREIGN KEY (ClientID) REFERENCES Clients(ClientID)
);

CREATE TABLE Employees (
    EmployeeID INT PRIMARY KEY,
    FirstName VARCHAR(50) NOT NULL,
    MiddleName VARCHAR(50),
    LastName VARCHAR(50) NOT NULL,
    City VARCHAR(50) NOT NULL,
    Street VARCHAR(100) NOT NULL,
    SSN VARCHAR(20) UNIQUE NOT NULL,
    JobTitle VARCHAR(50) NOT NULL CHECK (JobTitle IN ('Engineer', 'Technician', 'Accountant', 'Manager')),
    Salary NUMERIC(10, 2) NOT NULL CHECK (Salary > 0),
    Phone VARCHAR(20) NOT NULL,
    Email VARCHAR(100) UNIQUE NOT NULL,
    HireDate DATE NOT NULL,
    InsurancePolicyNo VARCHAR(50) UNIQUE,
    InsuranceCompany VARCHAR(100),
    SupervisorID INT
);

CREATE TABLE Installation_Projects (
    ProjectID INT PRIMARY KEY,
    ProjectName VARCHAR(100) NOT NULL,
    StartDate DATE NOT NULL,
    ExpectedEndDate DATE NOT NULL,
    Status VARCHAR(30) NOT NULL CHECK (Status IN ('In Progress', 'Completed')),
    LeadEngineerID INT NOT NULL,
    BuildingID INT NOT NULL,
    CONSTRAINT chk_project_dates CHECK (ExpectedEndDate >= StartDate),
    CONSTRAINT uq_project_building UNIQUE (ProjectID, BuildingID),
    CONSTRAINT fk_project_engineer FOREIGN KEY (LeadEngineerID) REFERENCES Employees(EmployeeID),
    CONSTRAINT fk_project_building FOREIGN KEY (BuildingID) REFERENCES Buildings(BuildingID)
);

CREATE TABLE Elevators (
    ElevatorID INT PRIMARY KEY,
    Model VARCHAR(100) NOT NULL,
    Type VARCHAR(30) NOT NULL CHECK (Type IN ('Hydraulic', 'Traction', 'Freight')),
    Capacity_KG INT NOT NULL CHECK (Capacity_KG > 0),
    Speed NUMERIC(5, 2) NOT NULL CHECK (Speed > 0),
    InstallationYear INT NOT NULL CHECK (InstallationYear >= 1990),
    Status VARCHAR(30) NOT NULL CHECK (Status IN ('Operational', 'Out of Service', 'Under Maintenance')),
    SerialNumber VARCHAR(100) UNIQUE NOT NULL,
    ProjectID INT,
    BuildingID INT NOT NULL,
    CONSTRAINT fk_elevator_project_building
        FOREIGN KEY (ProjectID, BuildingID)
        REFERENCES Installation_Projects(ProjectID, BuildingID),
    CONSTRAINT fk_elevator_building FOREIGN KEY (BuildingID) REFERENCES Buildings(BuildingID)
);

CREATE TABLE Maintenance_and_Visits (
    MaintenanceID INT PRIMARY KEY,
    StartDate DATE,
    EndDate DATE,
    Cost NUMERIC(12, 2) NOT NULL CHECK (Cost >= 0),
    MaintenanceType VARCHAR(50) NOT NULL,
    VisitDate DATE NOT NULL,
    TechnicalReport TEXT,
    ElevatorID INT NOT NULL,
    AssignedTechnicianID INT NOT NULL,
    CONSTRAINT chk_maintenance_period CHECK (
        (StartDate IS NULL AND EndDate IS NULL)
        OR
        (
            StartDate IS NOT NULL
            AND (EndDate IS NULL OR EndDate >= StartDate)
        )
    ),
    CONSTRAINT fk_maintenance_elevator FOREIGN KEY (ElevatorID) REFERENCES Elevators(ElevatorID),
    CONSTRAINT fk_maintenance_technician FOREIGN KEY (AssignedTechnicianID) REFERENCES Employees(EmployeeID)
);

CREATE TABLE Spare_Parts (
    PartID INT PRIMARY KEY,
    PartName VARCHAR(100) NOT NULL,
    UnitPrice NUMERIC(12, 2) NOT NULL CHECK (UnitPrice >= 0),
    StockQuantity INT NOT NULL DEFAULT 0 CHECK (StockQuantity >= 0),
    ReorderLevel INT NOT NULL DEFAULT 0 CHECK (ReorderLevel >= 0)
);

CREATE TABLE Visit_SpareParts (
    MaintenanceID INT NOT NULL,
    PartID INT NOT NULL,
    QuantityUsed INT NOT NULL CHECK (QuantityUsed > 0),
    CONSTRAINT pk_visit_spareparts PRIMARY KEY (MaintenanceID, PartID),
    CONSTRAINT fk_vsp_maintenance FOREIGN KEY (MaintenanceID) REFERENCES Maintenance_and_Visits(MaintenanceID),
    CONSTRAINT fk_vsp_part FOREIGN KEY (PartID) REFERENCES Spare_Parts(PartID)
);

CREATE TABLE Invoices (
    InvoiceID INT PRIMARY KEY,
    IssueDate DATE NOT NULL DEFAULT CURRENT_DATE,
    TotalAmount NUMERIC(12, 2) NOT NULL CHECK (TotalAmount >= 0),
    PaidAmount NUMERIC(12, 2) NOT NULL DEFAULT 0 CHECK (PaidAmount >= 0 AND PaidAmount <= TotalAmount),
    RemainingBalance NUMERIC(12, 2) GENERATED ALWAYS AS (TotalAmount - PaidAmount) STORED CHECK (RemainingBalance >= 0),
    InvoiceType VARCHAR(30) NOT NULL CHECK (InvoiceType IN ('Installation', 'Maintenance')),
    PaymentStatus VARCHAR(30) NOT NULL CHECK (PaymentStatus IN ('Paid', 'Unpaid', 'Partially Paid')),
    ClientID INT NOT NULL,
    ProjectID INT,
    MaintenanceID INT,
    CONSTRAINT fk_invoice_client FOREIGN KEY (ClientID) REFERENCES Clients(ClientID),
    CONSTRAINT fk_invoice_project FOREIGN KEY (ProjectID) REFERENCES Installation_Projects(ProjectID),
    CONSTRAINT fk_invoice_maintenance FOREIGN KEY (MaintenanceID) REFERENCES Maintenance_and_Visits(MaintenanceID),
    CONSTRAINT chk_invoice_source_xor CHECK (
        (ProjectID IS NOT NULL AND MaintenanceID IS NULL AND InvoiceType = 'Installation')
        OR
        (MaintenanceID IS NOT NULL AND ProjectID IS NULL AND InvoiceType = 'Maintenance')
    ),
    CONSTRAINT chk_invoice_payment_status CHECK (
        (PaidAmount = 0 AND PaymentStatus = 'Unpaid')
        OR
        (PaidAmount = TotalAmount AND TotalAmount > 0 AND PaymentStatus = 'Paid')
        OR
        (PaidAmount > 0 AND PaidAmount < TotalAmount AND PaymentStatus = 'Partially Paid')
    )
);

ALTER TABLE Employees
    ADD CONSTRAINT fk_employee_supervisor FOREIGN KEY (SupervisorID) REFERENCES Employees(EmployeeID),
    ADD CONSTRAINT chk_employee_no_self_supervise CHECK (SupervisorID IS NULL OR SupervisorID <> EmployeeID);

ALTER TABLE Buildings
    ADD CONSTRAINT chk_building_name_length CHECK (LENGTH(BTRIM(BuildingName)) >= 2);

ALTER TABLE Buildings
    DROP CONSTRAINT fk_building_client,
    ADD CONSTRAINT fk_building_client FOREIGN KEY (ClientID) REFERENCES Clients(ClientID) ON DELETE RESTRICT;

ALTER TABLE Elevators
    DROP CONSTRAINT fk_elevator_building,
    ADD CONSTRAINT fk_elevator_building FOREIGN KEY (BuildingID) REFERENCES Buildings(BuildingID) ON DELETE RESTRICT;

ALTER TABLE Invoices
    DROP CONSTRAINT fk_invoice_client,
    ADD CONSTRAINT fk_invoice_client FOREIGN KEY (ClientID) REFERENCES Clients(ClientID) ON DELETE RESTRICT;

CREATE OR REPLACE FUNCTION check_invoice_client_consistency()
RETURNS TRIGGER AS $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM Invoices i
        LEFT JOIN Installation_Projects ip ON i.ProjectID = ip.ProjectID
        LEFT JOIN Buildings project_building ON ip.BuildingID = project_building.BuildingID
        LEFT JOIN Maintenance_and_Visits mv ON i.MaintenanceID = mv.MaintenanceID
        LEFT JOIN Elevators e ON mv.ElevatorID = e.ElevatorID
        LEFT JOIN Buildings maintenance_building ON e.BuildingID = maintenance_building.BuildingID
        WHERE
            (i.ProjectID IS NOT NULL
             AND i.ClientID IS DISTINCT FROM project_building.ClientID)
            OR
            (i.MaintenanceID IS NOT NULL
             AND i.ClientID IS DISTINCT FROM maintenance_building.ClientID)
    ) THEN
        RAISE EXCEPTION
            'Invoice ClientID must match the client associated with its project or maintenance activity.';
    END IF;

    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE CONSTRAINT TRIGGER trg_invoice_client_consistency
AFTER INSERT OR UPDATE OR DELETE ON Invoices
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION check_invoice_client_consistency();

CREATE CONSTRAINT TRIGGER trg_building_invoice_client_consistency
AFTER UPDATE OR DELETE ON Buildings
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION check_invoice_client_consistency();

CREATE CONSTRAINT TRIGGER trg_project_invoice_client_consistency
AFTER UPDATE OR DELETE ON Installation_Projects
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION check_invoice_client_consistency();

CREATE CONSTRAINT TRIGGER trg_elevator_invoice_client_consistency
AFTER UPDATE OR DELETE ON Elevators
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION check_invoice_client_consistency();

CREATE CONSTRAINT TRIGGER trg_maintenance_invoice_client_consistency
AFTER UPDATE OR DELETE ON Maintenance_and_Visits
DEFERRABLE INITIALLY DEFERRED
FOR EACH ROW EXECUTE FUNCTION check_invoice_client_consistency();

INSERT INTO Clients (ClientID, FirstName, MiddleName, LastName, Phone, Email, City, Street) VALUES
(1, 'Ahmad', 'Mahmoud', 'Saleh', '0599111222', 'ahmad.saleh@example.ps', 'Nablus', 'Rafidia St'),
(2, 'Rami', 'Yousef', 'Mansour', '0599222333', 'rami.mansour@example.ps', 'Nablus', 'Al-Makhfia St'),
(3, 'Laila', 'Khaled', 'Haddad', '0599333444', 'laila.haddad@example.ps', 'Ramallah', 'Al-Masyoun St'),
(4, 'Tariq', 'Samir', 'Darwish', '0599444555', 'tariq.darwish@example.ps', 'Nablus', 'Tunis St'),
(5, 'Nadia', 'Omar', 'Khoury', '0599555666', 'nadia.khoury@example.ps', 'Bethlehem', 'Manger St');

INSERT INTO Buildings (BuildingID, BuildingName, City, Street, FloorsCount, ContactPerson, ClientID) VALUES
(10, 'Al-Quds Tower', 'Nablus', 'Rafidia St', 12, 'Eng. Sami Odeh', 1),
(11, 'Al-Shifa Medical Center', 'Nablus', 'Al-Makhfia St', 8, 'Dr. Hani Qasem', 2),
(12, 'Capital Business Center', 'Ramallah', 'Al-Masyoun St', 15, 'Mona Jaber', 3),
(13, 'Al-Najah Residential', 'Nablus', 'Tunis St', 10, 'Ziad Nassar', 4),
(14, 'Golden Star Hotel', 'Bethlehem', 'Manger St', 9, 'Fadi Barakat', 5);

INSERT INTO Employees (EmployeeID, FirstName, MiddleName, LastName, City, Street, SSN, JobTitle, Salary, Phone, Email, HireDate, InsurancePolicyNo, InsuranceCompany, SupervisorID) VALUES
(101, 'Mahmoud', 'Ali', 'Hassan', 'Nablus', 'Sufyan St', '900111222', 'Manager', 6500.00, '0598101101', 'm.hassan@elevators.ps', '2021-01-15', 'POL-1001', 'Palestine Insurance', NULL),
(102, 'Sami', 'Fawzi', 'Odeh', 'Nablus', 'Belghit St', '900222333', 'Engineer', 4800.00, '0598102102', 's.odeh@elevators.ps', '2022-03-01', 'POL-1002', 'Palestine Insurance', 101),
(103, 'Dina', 'Adel', 'Nassar', 'Ramallah', 'Rukab St', '900333444', 'Engineer', 4700.00, '0598103103', 'd.nassar@elevators.ps', '2022-06-10', 'POL-1003', 'Al-Mashreq Insurance', 101),
(104, 'Omar', 'Hasan', 'Darwish', 'Nablus', 'Al-Quds St', '900444555', 'Technician', 3200.00, '0598104104', 'o.darwish@elevators.ps', '2023-02-20', 'POL-1004', 'Al-Mashreq Insurance', 102),
(105, 'Karim', 'Majed', 'Salim', 'Bethlehem', 'Hebron Rd', '900555666', 'Technician', 3100.00, '0598105105', 'k.salim@elevators.ps', '2024-01-05', 'POL-1005', 'Trust Insurance', 103);

INSERT INTO Installation_Projects (ProjectID, ProjectName, StartDate, ExpectedEndDate, Status, LeadEngineerID, BuildingID) VALUES
(501, 'Al-Quds Tower Main Lift', '2026-01-10', '2026-06-30', 'In Progress', 102, 10),
(502, 'Al-Shifa Hospital Bed Lift', '2025-09-01', '2026-02-15', 'Completed', 102, 11),
(503, 'Capital Center Panoramic Lift', '2026-03-01', '2026-10-30', 'In Progress', 103, 12),
(504, 'Al-Najah Housing Twin Lifts', '2025-11-01', '2026-04-01', 'Completed', 102, 13),
(505, 'Golden Star Guest Elevator', '2026-05-01', '2026-11-20', 'In Progress', 103, 14);

INSERT INTO Spare_Parts (PartID, PartName, UnitPrice, StockQuantity, ReorderLevel) VALUES
(201, 'Traction Steel Cable 10mm', 150.00, 40, 10),
(202, 'Infrared Door Sensor', 220.00, 8, 10),
(203, 'Main Control Board V3', 950.00, 6, 5),
(204, 'Hydraulic Valve Unit', 680.00, 12, 4),
(205, 'Emergency Backup Battery 12V', 110.00, 25, 8);

INSERT INTO Elevators (ElevatorID, Model, Type, Capacity_KG, Speed, InstallationYear, Status, SerialNumber, ProjectID, BuildingID) VALUES
(301, 'KONE MonoSpace 500', 'Traction', 1000, 1.75, 2026, 'Operational', 'SN-ELV-301', 501, 10),
(302, 'Otis Gen2 Bed-Lift', 'Hydraulic', 1600, 1.00, 2025, 'Operational', 'SN-ELV-302', 502, 11),
(303, 'Schindler 5500 Panorama', 'Traction', 1250, 2.00, 2026, 'Under Maintenance', 'SN-ELV-303', 503, 12),
(304, 'ThyssenKrupp Twin-A', 'Traction', 900, 1.60, 2026, 'Operational', 'SN-ELV-304', 504, 13),
(305, 'Mitsubishi Heavy Freight', 'Freight', 2500, 0.75, 2018, 'Out of Service', 'SN-ELV-305', NULL, 14);

INSERT INTO Maintenance_and_Visits (MaintenanceID, StartDate, EndDate, Cost, MaintenanceType, VisitDate, TechnicalReport, ElevatorID, AssignedTechnicianID) VALUES
(701, NULL, NULL, 250.00, 'Preventive Maintenance', '2026-04-10', 'Routine cable tension and sensor check completed.', 301, 104),
(702, '2026-05-02', '2026-05-03', 900.00, 'Emergency Repair', '2026-05-02', 'Replaced faulty door sensor and calibrated alignment.', 303, 104),
(703, NULL, NULL, 300.00, 'Preventive Maintenance', '2026-06-15', 'Hydraulic oil level and valve inspection passed.', 302, 105),
(704, '2026-07-12', '2026-07-13', 1200.00, 'Emergency Repair', '2026-07-12', 'Control board diagnostics and backup battery test.', 305, 105),
(705, NULL, NULL, 280.00, 'Preventive Maintenance', '2026-08-20', 'Quarterly safety inspection and lubrication done.', 304, 104);

INSERT INTO Visit_SpareParts (MaintenanceID, PartID, QuantityUsed) VALUES
(701, 201, 2),
(702, 202, 1),
(703, 204, 1),
(704, 203, 1),
(704, 205, 2);

INSERT INTO Invoices (InvoiceID, IssueDate, TotalAmount, PaidAmount, InvoiceType, PaymentStatus, ClientID, ProjectID, MaintenanceID) VALUES
(901, '2026-02-01', 15000.00, 15000.00, 'Installation', 'Paid', 1, 501, NULL),
(902, '2026-02-20', 22000.00, 10000.00, 'Installation', 'Partially Paid', 2, 502, NULL),
(903, '2026-04-12', 250.00, 250.00, 'Maintenance', 'Paid', 1, NULL, 701),
(904, '2026-05-04', 1120.00, 0.00, 'Maintenance', 'Unpaid', 3, NULL, 702),
(905, '2026-07-14', 2250.00, 1000.00, 'Maintenance', 'Partially Paid', 5, NULL, 704);
