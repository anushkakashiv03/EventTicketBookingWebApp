# Event Ticket Booking System

A full-stack web application for booking event tickets built with Spring Boot and MySQL.

## Overview

This application allows users to browse events, book tickets, and manage bookings. Admins can manage events and view statistics through a dedicated dashboard.

## Features

**User Features**
- User registration and authentication
- Browse and search events by name, category, or date
- Real-time seat availability
- Book tickets with multiple pricing tiers
- View and cancel bookings
- Password reset via OTP

**Admin Features**
- Event management (Create, Read, Update, Delete)
- Dashboard with statistics
- Booking overview

## Technology Stack

**Backend**
- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- MySQL 8.0
- Maven

**Frontend**
- HTML5
- CSS3
- JavaScript

## Prerequisites

- Java JDK 17 or higher
- MySQL Server 8.0 or higher
- Maven 3.6 or higher
- IDE (Eclipse/IntelliJ/VS Code)

---

## Installation

### 1. Clone Repository
```bash
git clone https://github.com/yourusername/event-ticket-booking.git
cd event-ticket-booking
```

### 2. Configure Database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/MovieTicketBooking
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Create Database
```sql
CREATE DATABASE MovieTicketBooking;
USE MovieTicketBooking;

CREATE TABLE admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_name VARCHAR(255) NOT NULL UNIQUE,
    admin_password VARCHAR(255) NOT NULL,
    status VARCHAR(50) DEFAULT 'Logged Out'
);

INSERT INTO admin VALUES (1, 'admin', 'admin123', 'Logged Out');
```

### 4. Run Application
```bash
mvn clean install
mvn spring-boot:run
```

### 5. Access Application
- Main Application: http://localhost:9090/complete.html
- API Documentation: http://localhost:9090/swagger-ui.html

---

## API Endpoints

### User APIs
- `POST /user/register` - Register new user
- `POST /user/login` - User login
- `GET /user/signout` - User logout
- `GET /user/profile` - Get user profile
- `POST /user/resetPassword` - Request password reset
- `POST /user/verifyOTP` - Verify OTP and reset password

### Admin APIs
- `POST /admin/login` - Admin login
- `POST /admin/logout` - Admin logout

### Event APIs
- `GET /shows/allShows` - Get all events
- `GET /shows/getShow` - Get event by name
- `GET /shows/search` - Search events
- `GET /shows/filterByCategory` - Filter by category
- `GET /shows/filterByDate` - Filter by date
- `POST /shows/addShow` - Add event (Admin)
- `PUT /shows/updateShow` - Update event (Admin)
- `POST /shows/removeShow` - Delete event (Admin)

### Booking APIs
- `POST /shows/book` - Book tickets
- `GET /shows/myBookings` - Get user bookings
- `POST /shows/cancelBooking` - Cancel booking

---

## Project Structure

```
src/main/java/
├── Config/
│   ├── GlobalExceptionHandler.java
│   ├── OpenAPIConfig.java
│   └── WebConfig.java
├── Controller/
│   ├── AdminController.java
│   ├── ShowController.java
│   └── UserController.java
├── Model/
│   ├── Admin.java
│   ├── Booking.java
│   ├── Shows.java
│   └── User.java
├── Repository/
│   ├── AdminRepo.java
│   ├── BookingRepo.java
│   ├── ShowRepo.java
│   └── UserRepo.java
└── Service/
    ├── AdminService.java
    ├── EmailService.java
    ├── ShowService.java
    └── UserService.java

src/main/resources/
├── static/
│   ├── complete.html
│   ├── about.html
│   └── contact.html
└── application.properties
```

---

## Default Credentials

**Admin Login**
- Username: `admin`
- Password: `admin123`

---

## License

This project is licensed under the MIT License.

---

## Contact

For questions or support, please open an issue in the repository.
