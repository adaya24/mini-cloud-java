# ☁️ MiniCloud — Local Private Cloud Console

A full AWS clone built entirely in **Java** using **Spring Boot**, featuring a modern HTML/CSS web dashboard and a **Java Swing** desktop login screen.

---

## 🧱 Architecture

```
minicloud/
├── src/main/java/com/minicloud/
│   ├── MiniCloudApplication.java       # Spring Boot entry point
│   ├── model/                          # JPA Entities
│   │   ├── IamUser.java
│   │   ├── IamPolicy.java
│   │   ├── Ec2Instance.java
│   │   ├── S3Bucket.java / S3Object.java
│   │   ├── Vpc.java / Subnet.java / SecurityGroup.java
│   │   └── RdsInstance.java
│   ├── repository/                     # Spring Data JPA repos
│   ├── service/                        # Business logic
│   │   ├── IamService.java
│   │   ├── Ec2Service.java
│   │   ├── S3Service.java
│   │   ├── NetworkingService.java
│   │   └── RdsService.java
│   ├── controller/                     # REST Controllers
│   │   ├── AuthController.java
│   │   ├── IamController.java
│   │   ├── Ec2Controller.java
│   │   ├── S3Controller.java
│   │   ├── ServiceControllers.java     # VPC + RDS
│   │   └── DashboardController.java
│   ├── security/                       # JWT Auth
│   │   ├── JwtUtil.java
│   │   ├── JwtFilter.java
│   │   └── SecurityConfig.java
│   ├── config/
│   │   └── AppInitializer.java         # Seed data on startup
│   └── swing/
│       └── LoginFrame.java             # Java Swing login UI
└── src/main/resources/
    ├── application.properties
    └── static/
        ├── login.html                  # Web login page
        ├── index.html                  # Dashboard
        ├── css/main.css
        ├── js/ (auth.js, api.js, dashboard.js)
        └── pages/
            ├── ec2.html
            ├── s3.html
            ├── rds.html
            ├── networking.html
            └── iam.html
```

---

## 🚀 Running MiniCloud

### Option 1: Maven (Recommended for Development)

**Prerequisites:** Java 17+, Maven 3.8+

```bash
cd minicloud
mvn spring-boot:run
```

Then open: **http://localhost:8080**

---

### Option 2: Docker Compose

```bash
cd minicloud
docker-compose up --build
```

---

### Option 3: Run the JAR

```bash
mvn clean package -DskipTests
java -jar target/minicloud-1.0.0.jar
```

---

### Option 4: Java Swing Login (Desktop)

Compile and run the standalone Swing login screen:

```bash
# Compile (after building the project)
javac -cp target/minicloud-1.0.0.jar \
  src/main/java/com/minicloud/swing/LoginFrame.java \
  -d out/

# Run
java -cp out com.minicloud.swing.LoginFrame
```

The Swing login will authenticate against the running Spring Boot backend and open the web console in your browser automatically.

---

## 🔐 Default Credentials

| User | Password | Role |
|------|----------|------|
| `admin` | `minicloud123` | Administrator |
| `developer` | `dev123456` | Developer |

---

## 🌐 API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login, returns JWT |
| GET | `/api/auth/me` | Get current user |

### EC2
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/ec2/instances` | List all instances |
| POST | `/api/ec2/instances` | Launch instance |
| POST | `/api/ec2/instances/{id}/start` | Start instance |
| POST | `/api/ec2/instances/{id}/stop` | Stop instance |
| DELETE | `/api/ec2/instances/{id}` | Terminate instance |
| GET | `/api/ec2/instances/{id}/metrics` | Get CPU/network metrics |

### S3
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/s3/buckets` | List buckets |
| POST | `/api/s3/buckets` | Create bucket |
| DELETE | `/api/s3/buckets/{name}` | Delete bucket |
| GET | `/api/s3/buckets/{name}/objects` | List objects |
| POST | `/api/s3/buckets/{name}/objects` | Upload file |
| GET | `/api/s3/buckets/{name}/objects/{key}` | Download file |
| DELETE | `/api/s3/buckets/{name}/objects/{key}` | Delete object |

### IAM
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/iam/users` | List users |
| POST | `/api/iam/users` | Create user |
| PUT | `/api/iam/users/{id}` | Update user |
| DELETE | `/api/iam/users/{id}` | Delete user |
| GET | `/api/iam/policies` | List policies |
| POST | `/api/iam/policies` | Create policy |

### Networking
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/networking/vpcs` | List VPCs |
| POST | `/api/networking/vpcs` | Create VPC |
| GET | `/api/networking/subnets` | List subnets |
| POST | `/api/networking/subnets` | Create subnet |
| GET | `/api/networking/security-groups` | List security groups |
| POST | `/api/networking/security-groups` | Create security group |

### RDS
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/rds/instances` | List DB instances |
| POST | `/api/rds/instances` | Create DB instance |
| POST | `/api/rds/instances/{id}/start` | Start instance |
| POST | `/api/rds/instances/{id}/stop` | Stop instance |
| DELETE | `/api/rds/instances/{id}` | Delete instance |

---

## ⚙️ Services Simulated

| AWS Service | MiniCloud Equivalent | Features |
|-------------|----------------------|----------|
| EC2 | Compute Instances | Launch, Start, Stop, Reboot, Terminate, CPU Metrics |
| S3 | Object Storage | Buckets, File Upload/Download/Delete, ACL |
| RDS | Managed Databases | MySQL/Postgres/MariaDB, Start/Stop |
| VPC | Virtual Network | VPCs, Subnets, Security Groups |
| IAM | Identity & Access | Users, Roles, Policies, JWT Auth |

---

## 🛠️ Tech Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Security, JPA/Hibernate
- **Database:** H2 In-Memory (auto-seeded on startup)
- **Auth:** JWT (JJWT library)
- **Frontend:** Pure HTML5, CSS3, Vanilla JavaScript
- **Desktop Login:** Java Swing (no dependencies)
- **Container:** Docker + docker-compose

---

## 🗂️ H2 Console

Access the embedded database console at: http://localhost:8080/h2-console  
- JDBC URL: `jdbc:h2:mem:miniclouddb`
- Username: `sa` | Password: *(empty)*
