# Annotation Platform

A Spring Boot-based web application for managing and processing annotations.

## 🚀 Technologies Used

- Java 17
- Spring Boot 3.4.5
- Spring Security
- Spring Data JPA
- MySQL
- Thymeleaf
- Bootstrap 5.3.5
- Bootstrap Icons
- Chart.js
- Lombok

## 📋 Prerequisites

- Java 17 or higher
- Docker (for the MySQL database) — or your own MySQL server

## 🛠️ Installation

1. Clone the repository:
```bash
git clone https://github.com/medreda11/Annotation-Platform.git
cd Annotation-Platform
```

2. Start MySQL (runs in Docker on port 3307, database `annotation_db`):
```bash
docker compose up -d
```

3. Build and run the application:
```bash
./mvnw clean package -DskipTests
java -jar target/annotation-platform-0.0.1-SNAPSHOT.jar
```

The application will be available at `http://localhost:8085`.
A default admin account is created on first start: **admin / admin**.

### Configuration

Defaults in `application.properties` match the Docker setup. Override them with environment variables:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3307/annotation_db?...` |
| `DB_USERNAME` | `annotation` |
| `DB_PASSWORD` | `annotation` |
| `SERVER_PORT` | `8085` |

## 🔧 Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── mon-projet/
│   │           ├── config/
│   │           ├── controller/
│   │           ├── model/
│   │           ├── repository/
│   │           ├── service/
│   │           └── AnnotationPlatformApplication.java
│   └── resources/
│       ├── static/
│       ├── templates/
│       └── application.properties
└── test/
```

## 🔐 Security

The application uses Spring Security for authentication and authorization. Make sure to configure your security settings in the application properties.

## 🎨 Frontend

- Bootstrap 5.3.5 for responsive design
- Bootstrap Icons for UI elements
- Chart.js for data visualization
- Thymeleaf as the template engine

## 📦 Dependencies

Key dependencies include:
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Spring Boot Starter Thymeleaf
- MySQL Connector
- Lombok
- Spring Boot DevTools

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Authors

- Mohamed Reda El-badraoui

## 🙏 Acknowledgments

- Spring Boot Team
- Bootstrap Team
- All contributors who have helped shape this project 
