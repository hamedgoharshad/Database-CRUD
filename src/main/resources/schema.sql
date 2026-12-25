-- Schema and sample data of the software-company database.
-- Dates are Jalali and always stored as yyyy/MM/dd, so they sort and compare as text.

CREATE TABLE Department (
    Id   INTEGER PRIMARY KEY AUTOINCREMENT,
    Name TEXT NOT NULL
);

CREATE TABLE Language (
    Id   INTEGER PRIMARY KEY AUTOINCREMENT,
    Name TEXT NOT NULL
);

CREATE TABLE Platform (
    Id   INTEGER PRIMARY KEY AUTOINCREMENT,
    Name TEXT NOT NULL
);

CREATE TABLE Server (
    Id       INTEGER PRIMARY KEY AUTOINCREMENT,
    Config   TEXT    NOT NULL,
    IsOnline INTEGER NOT NULL CHECK (IsOnline IN (0, 1)),
    Power    INTEGER NOT NULL
);

CREATE TABLE ProjectManager (
    PersonalId   INTEGER PRIMARY KEY AUTOINCREMENT,
    Name         TEXT    NOT NULL,
    Phone        TEXT    NOT NULL,
    DepartmentId INTEGER NOT NULL REFERENCES Department (Id)
);

CREATE TABLE Employee (
    PersonalId   INTEGER PRIMARY KEY AUTOINCREMENT,
    Name         TEXT    NOT NULL,
    Age          INTEGER NOT NULL CHECK (Age BETWEEN 16 AND 120),
    Skill        TEXT    NOT NULL,
    DepartmentId INTEGER NOT NULL REFERENCES Department (Id)
);

CREATE TABLE Computer (
    Id          INTEGER PRIMARY KEY AUTOINCREMENT,
    Brand       TEXT NOT NULL,
    Config      TEXT NOT NULL,
    DeveloperId INTEGER REFERENCES Employee (PersonalId) ON DELETE SET NULL
);

CREATE TABLE Project (
    Id          INTEGER PRIMARY KEY AUTOINCREMENT,
    Name        TEXT    NOT NULL UNIQUE,
    StartDate   TEXT    NOT NULL,
    ReleaseDate TEXT    NOT NULL,
    IsPublic    INTEGER NOT NULL CHECK (IsPublic IN (0, 1)),
    PmId        INTEGER NOT NULL REFERENCES ProjectManager (PersonalId),
    LanguageId  INTEGER NOT NULL REFERENCES Language (Id),
    PlatformId  INTEGER NOT NULL REFERENCES Platform (Id)
);

CREATE TABLE Task (
    Id          INTEGER PRIMARY KEY AUTOINCREMENT,
    Deadline    TEXT    NOT NULL,
    PmId        INTEGER NOT NULL REFERENCES ProjectManager (PersonalId),
    ProjectId   INTEGER NOT NULL REFERENCES Project (Id),
    Description TEXT
);

CREATE TABLE Document (
    Id           INTEGER PRIMARY KEY AUTOINCREMENT,
    Title        TEXT    NOT NULL,
    LastModified TEXT    NOT NULL,
    ProjectId    INTEGER NOT NULL REFERENCES Project (Id)
);

CREATE TABLE Developer_Task (
    DeveloperId INTEGER NOT NULL REFERENCES Employee (PersonalId) ON DELETE CASCADE,
    TaskId INTEGER NOT NULL REFERENCES Task (Id) ON DELETE CASCADE,
    PRIMARY KEY (DeveloperId, TaskId)
);

CREATE TABLE Developer_Document (
    DeveloperId INTEGER NOT NULL REFERENCES Employee (PersonalId) ON DELETE CASCADE,
    DocumentId INTEGER NOT NULL REFERENCES Document (Id) ON DELETE CASCADE,
    PRIMARY KEY (DeveloperId, DocumentId)
);

CREATE TABLE Developer_Project (
    DeveloperId INTEGER NOT NULL REFERENCES Employee (PersonalId) ON DELETE CASCADE,
    ProjectId INTEGER NOT NULL REFERENCES Project (Id) ON DELETE CASCADE,
    PRIMARY KEY (DeveloperId, ProjectId)
);

CREATE TABLE Project_Server (
    ProjectId INTEGER NOT NULL REFERENCES Project (Id) ON DELETE CASCADE,
    ServerId INTEGER NOT NULL REFERENCES Server (Id) ON DELETE CASCADE,
    PRIMARY KEY (ProjectId, ServerId)
);

INSERT INTO Department (Id, Name) VALUES
    (1, 'Android App Development'),
    (2, 'ios App Development'),
    (3, 'Web Development'),
    (4, 'Content Production'),
    (5, 'Motion graphics'),
    (6, 'Financial'),
    (7, 'Marketing'),
    (8, 'Networking'),
    (9, 'Facilities'),
    (10, 'Cleaning');

INSERT INTO Language (Id, Name) VALUES
    (1, 'English'),
    (2, 'Persian'),
    (3, 'Spanish'),
    (4, 'Hindi'),
    (5, 'Portuguese'),
    (6, 'Russian'),
    (7, 'Japanese'),
    (8, 'French'),
    (9, 'German'),
    (10, 'Italian');

INSERT INTO Platform (Id, Name) VALUES
    (1, 'ios'),
    (2, 'android'),
    (3, 'web'),
    (4, 'windows'),
    (5, 'mac os'),
    (6, 'linux'),
    (7, 'unix'),
    (8, 'windows phone'),
    (9, 'open BSD'),
    (10, 'chrome os');

INSERT INTO Server (Id, Config, IsOnline, Power) VALUES
    (1, 'i9', 1, 2000),
    (2, 'i9', 1, 20000),
    (3, 'i9', 1, 343054),
    (4, 'i9', 1, 530),
    (5, 'i9', 0, 350),
    (6, 'i9', 0, 68186),
    (7, 'i9', 0, 10000),
    (8, 'i9', 1, 60000),
    (9, 'i9', 1, 200),
    (10, 'i5', 1, 80000);

INSERT INTO ProjectManager (PersonalId, Name, Phone, DepartmentId) VALUES
    (1, 'taghi', '0000000001', 1),
    (2, 'naghi', '0000000002', 2),
    (3, 'alborz', '0000000003', 3),
    (4, 'kamran', '0000000004', 4),
    (5, 'hasan', '0000000005', 5),
    (6, 'ashkbus', '0000000006', 6),
    (7, 'elnaz', '0000000007', 7),
    (8, 'khosro', '0000000008', 8),
    (9, 'nima', '0000000009', 9),
    (10, 'zohre', '0000000010', 10);

INSERT INTO Employee (PersonalId, Name, Age, Skill, DepartmentId) VALUES
    (1, 'hamed', 58, 'android', 1),
    (2, 'zahra', 49, 'ios', 2),
    (3, 'amin', 18, 'writing', 4),
    (4, 'iman', 23, 'graphic', 5),
    (5, 'maryam', 69, 'financial analyser', 6),
    (6, 'fatame', 26, 'graphic motion', 5),
    (7, 'hosein', 63, 'cleaning', 10),
    (8, 'mostafa', 37, 'marketing', 7),
    (9, 'kianush', 86, 'frontend', 3),
    (10, 'asghar', 46, 'backend', 3);

INSERT INTO Computer (Id, Brand, Config, DeveloperId) VALUES
    (1, 'Hp', 'i5', 1),
    (2, 'Asus', 'i5', 2),
    (3, 'Dell', 'i3', 3),
    (4, 'Acer', 'i7', 4),
    (5, 'Apple', 'i5', 5),
    (6, 'Hp', 'i3', 6),
    (7, 'MSI', 'i9', 7),
    (8, 'Hp', 'i9', 8),
    (9, 'Apple', 'i3', 9),
    (10, 'Apple', 'i3', 10);

INSERT INTO Project (Id, Name, StartDate, ReleaseDate, IsPublic, PmId, LanguageId, PlatformId) VALUES
    (1, 'Uber', '1394/11/12', '1399/01/01', 1, 1, 1, 1),
    (2, 'Editor', '1396/11/01', '1399/01/01', 1, 2, 1, 2),
    (4, 'browser', '1389/03/21', '1399/01/01', 1, 4, 4, 4),
    (5, 'ide', '1387/11/08', '1402/01/01', 1, 5, 5, 5),
    (6, 'paint', '1393/12/05', '1399/01/01', 0, 6, 6, 6),
    (7, 'snapp food', '1396/01/05', '1399/01/01', 1, 7, 7, 7),
    (8, 'calculator', '1391/04/06', '1399/01/01', 1, 8, 8, 8),
    (9, 'reminder', '1399/06/04', '1399/01/01', 1, 9, 9, 9),
    (10, 'calendar', '1385/10/10', '1399/01/01', 0, 10, 10, 10),
    (11, 'laundry', '1398/10/04', '1401/05/01', 1, 1, 2, 5);

INSERT INTO Task (Id, Deadline, PmId, ProjectId, Description) VALUES
    (1, '1399/01/01', 1, 1, 'get user location from google map'),
    (2, '1399/01/01', 2, 1, 'add nearby location detector to map'),
    (3, '1399/01/01', 3, 2, 'add font customization feature to editor'),
    (4, '1399/01/01', 4, 2, 'add C++ support to editor'),
    (6, '1400/12/30', 6, 4, 'add new live themes to browser'),
    (7, '1399/01/01', 7, 5, 'add fts3 search support to IDE Database'),
    (8, '1399/01/01', 8, 6, 'add 3D model viewer to paint'),
    (9, '1399/01/01', 9, 7, 'add Store feature to snapp food'),
    (10, '1399/01/01', 10, 8, 'add engineering cal to calculator'),
    (11, '1402/10/21', 3, 2, 'add dark mode');

INSERT INTO Document (Id, Title, LastModified, ProjectId) VALUES
    (1, 'actions', '1401/05/30', 1),
    (2, 'actions', '1401/05/30', 2),
    (4, 'actions', '1401/05/30', 4),
    (5, 'actions', '1401/05/30', 5),
    (6, 'actions', '1401/05/30', 6),
    (7, 'actions', '1401/05/30', 7),
    (8, 'actions', '1401/05/30', 8),
    (9, 'actions', '1401/05/30', 9),
    (10, 'actions', '1401/05/30', 10);

INSERT INTO Developer_Task (DeveloperId, TaskId) VALUES
    (1, 1),
    (2, 2),
    (3, 3),
    (4, 4),
    (6, 6),
    (7, 7),
    (8, 8),
    (9, 9),
    (10, 10);

INSERT INTO Developer_Document (DeveloperId, DocumentId) VALUES
    (1, 1),
    (2, 2),
    (4, 4),
    (5, 5),
    (6, 6),
    (7, 7),
    (8, 8),
    (9, 9),
    (10, 10);

INSERT INTO Developer_Project (DeveloperId, ProjectId) VALUES
    (1, 1),
    (2, 2),
    (4, 4),
    (5, 5),
    (6, 6),
    (7, 7),
    (8, 8),
    (9, 9),
    (10, 10);

INSERT INTO Project_Server (ProjectId, ServerId) VALUES
    (1, 1),
    (2, 2),
    (4, 4),
    (5, 5),
    (6, 6),
    (7, 7),
    (8, 8),
    (9, 9),
    (10, 10);
