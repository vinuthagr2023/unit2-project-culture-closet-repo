Culture Closet – 
 OverviewCulture Closet is a full-stack web application designed to encourage the sharing and reuse of traditional children's clothing.

 The application connects donors who have children's traditional clothing to share with users looking for cultural and traditional outfits. It provides a platform where users can donate, browse, and request clothing while helping preserve cultural traditions and reduce clothing waste.
 
 Users can register, log in, donate dresses, browse available donations, submit requests, and manage donation requests.

 Technologies Used

Frontend
    • React
    • JavaScript
    • HTML5
    • CSS3
    • React Router
    • Fetch API

Backend
    • Java 21
    • Spring Boot
    • Spring Web
    • Spring Data JPA
    • Spring Security
    • BCrypt Password Encoder
    • REST APIs
    • Maven

Database
    • MySQL
    • Hibernate ORM
    • MySQL Workbench

Development Tools
    • IntelliJ IDEA
    • Visual Studio Code
    • Git
    • GitHub
    • Postman

Installation and Setup

Prerequisites
Install the following before running the application:
    • Java JDK 21
    • Node.js and npm
    • MySQL Server
    • MySQL Workbench (optional)
    • IntelliJ IDEA
    • Visual Studio Code
    • Git

1. Clone the Repository
Open a terminal and run:
git clone <https://github.com/vinuthagr2023/unit2-project-culture-closet-repo>
Navigate into the project:
cd unit2-project-culture-closet-repo

2. Configure MySQL
    1. Start the MySQL server.
    2. Open MySQL Workbench.
    3. Create the database:
CREATE DATABASE unit2_project_db;
    4. Configure your database connection in the backend.

3. Configure Backend Environment Variables
Configure the following environment variables for the Spring Boot application:
DB_HOST=localhost
DB_PORT=3306
DB_NAME=unit2_project_db
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password

Use the environment variable names expected by your actual application.properties configuration.
Do not commit database passwords or other sensitive credentials to GitHub.

4. Run the Backend
Open the java-spring-boot-back-end-app folder in IntelliJ IDEA.
    1. Configure the Java 21 SDK.
    2. Verify the MySQL connection settings.
    3. Allow Maven to download dependencies.
    4. Run Unit2ProjectCultureClosetApplication.java.
The backend runs at:
http://localhost:8080

Hibernate is configured to update the database schema automatically through the application's JPA configuration.

5. Run the Frontend
Open a separate terminal.
Navigate to the frontend directory:
cd react-front-end-app
Install dependencies:
npm install
Start the React development server:
npm run dev
The frontend runs at:
http://localhost:5173
Open the URL in your browser to use Culture Closet.

A Link to wireframes
https://miro.com/app/board/uXjVEK9oLFA=/

A Link to entity relationship diagrams
https://excalidraw.com/#json=am-K372c25-8WSl3x8mOC,H3a1AE07enVq8goKYv7cvA

Application Features
1. User Registration
    • New users can create an account.
    • Registration collects full name, email, phone number, and password.
    • Validates required fields.
    • Validates email format.
    • Phone number must contain exactly 10 digits.
    • Password must contain between 6 and 15 characters.
    • Prevents duplicate email registration.
    • Passwords are securely stored using BCrypt hashing.

2. User Login
    • Registered users can log in using their email and password.
    • Validates login credentials against the database.
    • Displays an appropriate error message for invalid credentials.
    • Passwords are verified using BCrypt password matching.

3. Browse Dresses
    • Displays available donated traditional clothing.
    • Retrieves donation information from the Spring Boot backend.
    • Supports searching and filtering dresses.
    • Allows users to view dress details.
    • Displays clothing information, including gender, age group, size, condition, and cultural tradition.
    • Prevents donors from requesting their own donations.
    • Allows registered users to request available dresses.

4. Add and Manage Donations
    • Logged-in users can donate children's traditional clothing.
    • Donation form collects:
        ◦ Item name
        ◦ Cultural tradition/style
        ◦ Gender
        ◦ Age group
        ◦ Size
        ◦ Clothing condition
        ◦ Dress image
    • Validates required fields.
    • Validates item name and cultural style to prevent numeric characters.
    • Supports image uploads.
    • Saves donation details in the MySQL database.
    • Allows donors to view and manage their own donations.
    • Supports updating and deleting donations.

5. Donation Requests
    • Registered users can request available dresses.
    • Prevents users from requesting their own donations.
    • Creates donation request records in the database.
    • Automatically marks requested donations as unavailable.
    • Tracks request status.

6. Incoming Requests (Donor)
Donors can manage requests received for their donated dresses.
Available actions include:
    • View incoming donation requests.
    • Accept pending requests.
    • Reject pending requests.
    • Provide pickup date and pickup details when accepting a request.
    • Update request status.
    • Manage requests according to their current status.
Only pending requests can be accepted or rejected.

7. My Requests (Requester)
Requesters can view and manage their submitted donation requests.
Features include:
    • View requested dresses.
    • View donor information.
    • Track request status.
    • View pickup date and pickup details for accepted requests.
    • Mark accepted donations as completed.
    • Delete requests when appropriate.

8. Donation Completion and Archiving
    • Allows requesters to mark accepted donations as completed.
    • Maintains donation request history.
    • Uses an archiving approach for donations when necessary.
    • Preserves completed request information.
    • Retains historical donation details and images so existing request records remain meaningful.

9. User Feedback and Validation
    • Provides success and error messages for user actions.
    • Displays validation messages for invalid form inputs.
    • Provides feedback for successful registration, login, donation creation, updating, deletion, and request management.
    • Handles backend connection errors.

Backend REST API Endpoints

The Spring Boot backend exposes REST APIs that allow the React frontend to communicate with the database and manage users, clothing donations, and donation requests.

User APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/users` | Register a new user |
| POST | `/users/login` | Authenticate a user |

Donation APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/donations` | Retrieve all donations |
| POST | `/donations` | Create a new donation |
| PUT | `/donations/{id}` | Update an existing donation |
| DELETE | `/donations/{id}` | Delete a donation |

Donation Request APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/requests` | Retrieve donation requests |
| POST | `/requests` | Submit a donation request |
| PUT | `/requests/{id}/status` | Update a donation request's status |
| PUT | `/requests/{id}/complete` | Mark a donation request as completed |
| GET | `/requests/requester/{requesterId}` | Retrieve requests submitted by a specific requester |
| DELETE | `/requests/{id}` | Delete a donation request |

**Note:** Verify all endpoint mappings against the final Spring Boot controller implementations before publishing. Additional endpoints may be implemented.

Application Configuration

Backend
    • Spring Boot server: Port 8080
    • MySQL server: Port 3306
    • Database: unit2_project_db
    • Java version: 21

Frontend
    • React development server: Port 5173
    • Backend API base URL: http://localhost:8080
CORS is configured to allow communication between the React frontend and Spring Boot backend.

Testing
The application can be tested through the frontend and by sending API requests using Postman.