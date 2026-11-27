
# CareerConnect – AI-Powered Career & Placement Management System

CareerConnect is a web-based career and placement management platform designed to connect students and recruiters through a centralized system.

The platform helps students manage their professional profiles, explore job opportunities, and apply for jobs, while recruiters can manage their companies and job postings.

## 🚀 Technologies Used

- **Backend:** Java, Spring Boot
- **ORM:** Spring Data JPA, Hibernate
- **Database:** MySQL
- **Security:** Spring Security, BCrypt
- **Frontend:** HTML, CSS, Thymeleaf
- **Build Tool:** Maven
- **IDE:** IntelliJ IDEA

## ✨ Features

### Student Module
- Student registration and login
- Student profile management
- Academic details management
- Technical skills management
- Project management
- Certification management
- Resume upload and management

### Recruiter Module
- Recruiter registration and login
- Company creation and profile management
- Company invitation code system
- Recruiter team management
- Job creation and management
- Job publishing and closing
- Automatic job expiry

### Security
- Role-based authentication and authorization
- Password encryption using BCrypt
- Protected student and recruiter modules

## 🛠️ Project Setup

### Prerequisites
- Java JDK
- Maven
- MySQL
- IntelliJ IDEA (recommended)

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/karaiyajhalak-dev/CareerConnect.git
   ```

2. Open the project in IntelliJ IDEA.

3. Create a MySQL database:

   ```sql
   CREATE DATABASE ai_career_placement;
   ```

4. Configure these environment variables in your application run configuration:

    - `DB_URL=jdbc:mysql://localhost:3306/ai_career_placement`
    - `DB_USERNAME=your_mysql_username`
    - `DB_PASSWORD=your_mysql_password`

5. Run the Spring Boot application.

6. Open your browser and visit `http://localhost:8080`.

## 📌 Project Status

The core authentication, student profile, recruiter/company management, and job management modules have been implemented.

Further development will include application management and AI-powered career assistance features.

## 👨‍💻 Developer

**Jhalak Karaiya**

GitHub: [karaiyajhalak-dev](https://github.com/karaiyajhalak-dev)
