# 👨‍⚕️ Arogyam Doctor & Specialty Microservice (`arogyam-doctor-service`)

[![Framework](https://img.shields.io/badge/Framework-Java%2017%20%2F%20Spring%20Boot%203.2-red.svg)](pom.xml)
[![Architecture](https://img.shields.io/badge/Architecture-MAANG%20Clean%20%2F%20Hexagonal-blue.svg)](README.md)
[![Database](https://img.shields.io/badge/Database-PostgreSQL%20%2B%20Spring%20Data%20JPA-green.svg)](src/main/resources/application.yml)
[![Port](https://img.shields.io/badge/Port-REST%20:8003-orange.svg)](src/main/resources/application.yml)
[![Inter--Service](https://img.shields.io/badge/Inter--Service-Auth%20gRPC%20:50051-red.svg)](src/main/java/com/arogyam/doctor/infrastructure/grpc/AuthGrpcClient.java)
[![Swagger](https://img.shields.io/badge/API%20Docs-Swagger%20UI-brightgreen.svg)](http://localhost:8003/docs)

`arogyam-doctor-service` is an enterprise-grade Doctor & Specialty Management Microservice built with **Java 17 & Spring Boot 3.2** adhering to **MAANG-Style Clean Architecture**, **Spring Data JPA & PostgreSQL** (`arogyam_doctor` DB on Port `5433`), inter-service **gRPC token verification** to Auth Service (Port `50051`), interactive **Swagger UI** (`http://localhost:8003/docs`), and REST HTTP endpoints on Port `8003`.

---

## 🧭 Ingress & Inter-Service Integration Flow

```
                                  🌐 CLIENT REQUEST
                         (React Web Portal / Mobile App)
                                        │
                                        ▼
                        ┌───────────────────────────────┐
                        │   Kong API Gateway (:8000)    │
                        │   Route: /api/v1/doctors/*    │
                        └───────────────┬───────────────┘
                                        │
                                        ▼
                        ┌───────────────────────────────┐
                        │  Doctor Microservice (:8003)  │
                        │  (Java 17 + Spring Boot 3)    │
                        └───────────────┬───────────────┘
                                        │
         ┌──────────────────────────────┴──────────────────────────────┐
         │                                                             │
         ▼ (High-Speed gRPC Call)                                      ▼ (Spring Data JPA)
┌──────────────────────────────────┐                        ┌─────────────────────┐
│    Arogyam Auth Microservice     │                        │ PostgreSQL Database │
│    gRPC Server (:50051)          │                        │ (arogyam_doctor)    │
└──────────────────────────────────┘                        └─────────────────────┘
```

---

## 📋 Complete API Catalog, Business Logic & Integration Details

| HTTP Method | API Path | Authorization Role | Implementation Class | Business Logic Steps | Architectural Benefits & Integration Flow |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **`POST`** | `/api/v1/doctors` | 🔑 Bearer JWT (Doctor) | `CreateDoctorUseCase`<br>`DoctorController.java` | 1. Header থেকে JWT টোকেন গ্রহণ করে `AuthGrpcClient` দিয়ে Auth সার্ভিস থেকে লাইভ ভ্যালিডেশন করা হয়।<br>2. ডাক্তারের মেডিকেল কাউন্সিল লাইসেন্স নাম্বার (`licenseNumber`) এবং ইউজার আইডি দিয়ে ইউনিকনেস যাচাই করা হয়।<br>3. লাইসেন্স ইউনিক থাকলে ডাক্তারের স্পেশালিটি (যেমন `CARDIOLOGY`, `NEUROLOGY`), ভিজিটিং ফি, অভিজ্ঞতার বছর ও চেম্বারের ঠিকানা ডাটাবেসে স্থায়ীভাবে সংরক্ষণ করা হয়। | **ফেক প্রোফাইল প্রতিরোধ:** ভুয়া ডাক্তারের অ্যাকাউন্ট খোলা বন্ধ করে এবং লাইসেন্স নম্বরের ইউনিকনেস নিশ্চিত করে চিকিৎসা সেবার বিশ্বাসযোগ্যতা বাড়ায়। |
| **`GET`** | `/api/v1/doctors/me` | 🔑 Bearer JWT (Doctor) | `GetDoctorUseCase`<br>`DoctorController.java` | 1. লগেড-ইন ডাক্তারের টোকেন থেকে `userId` নিষ্কাশন করা হয়।<br>2. `SpringDataDoctorRepository` দিয়ে ডাক্তারের নিজস্ব প্রোফাইল, চেম্বারের ঠিকানা ও বায়ো রিট্রিভ করা হয়। | **ডাক্তার ড্যাশবোর্ড ইন্টিগ্রেশন:** ডাক্তাররা লগইন করলেই তাদের নিজস্ব প্রোফাইল প্যানেল এক ক্লিকে লোড হয়। |
| **`PUT`** | `/api/v1/doctors/me` | 🔑 Bearer JWT (Doctor) | `UpdateDoctorUseCase`<br>`DoctorController.java` | 1. ডাক্তার তার ভিজিটিং ফি, চেম্বারের ঠিকানা, ফোন নম্বর বা বায়ো পরিবর্তন করতে পারেন।<br>2. আপডেটের সাথে সাথে JPA `@PreUpdate` দিয়ে `updatedAt` টাইমস্ট্যাম্প রিফ্রেশ করা হয়। | **ডাইনামিক স্কেডিউলিং:** ভিজিটিং ফি বা ঠিকানা পরিবর্তন করলে পরবর্তী অ্যাপয়েন্টমেন্টের জন্য রোগীরা রিয়েল-টাইমে আপডেটেড তথ্য দেখতে পায়। |
| **`GET`** | `/api/v1/doctors` | 🌐 Public (No Auth) | `GetDoctorUseCase`<br>`DoctorController.java` | 1. সাধারণ রোগী বা ভিজিটররা বিশেষজ্ঞ ডাক্তার খোঁজার জন্য স্পেশালিটি (`specialization` query parameter) দিয়ে ফিল্টার করতে পারেন।<br>2. পেজিনেশন (`page`, `size`) সাপোর্ট করায় দ্রুত রেসপন্স পাওয়া যায়। | **উচ্চ-গতির সার্চ পেজিনেশন:** রোগীরা হৃদরোগ, চর্মরোগ বা শিশুরোগ বিশেষজ্ঞ ফিল্টার করে এক সেকেন্ডে ডাক্তার তালিকা দেখতে পারেন। |
| **`GET`** | `/api/v1/doctors/{doctorId}`| 🌐 Public (No Auth) | `GetDoctorUseCase`<br>`DoctorController.java` | 1. `doctorId` (যেমন `doc_x1y2z3`) দিয়ে ডাটাবেস থেকে সুনির্দিষ্ট ডাক্তারের প্রোফাইল ও গড় রেটিং ফেচ করা হয়। | **ইন্টার-সার্ভিস অ্যাপয়েন্টমেন্ট ইন্টিগ্রেশন:** অ্যাপয়েন্টমেন্ট বুকিং সার্ভিস রোগী যখন ডাক্তার সিলেক্ট করে তখন এই এন্ডপয়েন্ট থেকে ভিজিটিং ফি ফেচ করে। |
| **`DELETE`**| `/api/v1/doctors/{doctorId}`| 🛡️ ADMIN Only | `DeleteDoctorUseCase`<br>`DoctorController.java` | 1. অ্যাডমিন পারমিশন যাচাই করে ডাক্তারের অ্যাকাউন্ট ও রেকর্ড মুছে ফেলা হয়। | **গভর্নেন্স & RBAC Security:** অননুমোদিত কেউ ডাক্তারের অ্যাকাউন্ট ডিলিট করতে পারবে না। |
| **`GET`** | `/health` | 🌐 Public | `HealthController.java` | 1. সার্ভিস স্ট্যাটাস (`healthy`), পোর্টের তথ্য ও সার্ভিস নেম JSON আকারে রিটার্ন করে। | **গেটওয়ে হেলথ চেক:** Kong API Gateway ও Kubernetes Pod Liveness Probe সার্বক্ষণিক সার্ভিসের স্বাস্থ্য পরীক্ষা করে। |

---

## 📐 Clean Architecture Layout (MAANG Standards)

```text
arogyam-doctor-service/
├── pom.xml                                     # Maven Dependencies (Spring Boot 3.2, JPA, gRPC, Lombok, Swagger UI)
├── .env                                        # এনভায়রনমেন্ট ভ্যারিয়েবল (Port :8003 & DB arogyam_doctor)
├── README.md                                   # বিস্তারিত ডকুমেন্টেশন ও বাংলা গাইড
├── mvnw.cmd                                    # Embedded Maven Wrapper Execution Script
│
└── src/
    ├── main/
    │   ├── proto/                              # gRPC Protobuf চুক্তিসমূহ (auth.proto)
    │   ├── java/com/arogyam/doctor/
    │   │   ├── ArogyamDoctorServiceApplication.java # Spring Boot 3 Main Entrypoint
    │   │   ├── domain/                         # Pure Domain Layer (Specialization.java)
    │   │   ├── application/                    # Application DTOs & Use Cases
    │   │   │   ├── dto/                        # CreateDoctorRequest, UpdateDoctorRequest, DoctorResponse
    │   │   │   └── usecase/                    # CreateDoctorUseCase, GetDoctorUseCase, UpdateDoctorUseCase, DeleteDoctorUseCase
    │   │   ├── infrastructure/                 # Data Layer & External Adapters
    │   │   │   ├── persistence/                # DoctorJpaEntity, SpringDataDoctorRepository
    │   │   │   ├── config/                     # OpenApiConfig (Swagger UI Config) & DatabaseInitializer (Auto DB Create)
    │   │   │   └── grpc/                       # AuthGrpcClient (Inter-Service gRPC to Auth Service :50051)
    │   │   └── presentation/                   # REST Controllers & Health Probes
    │   │       └── controller/                 # DoctorController (@RestController /api/v1/doctors)
    │   └── resources/
    │       └── application.yml                 # Database (arogyam_doctor Port 5433) & gRPC Config
    │
    └── test/                                   # TDD Unit Tests (JUnit 5 & Mockito)
        └── java/com/arogyam/doctor/
            └── application/usecase/
                └── CreateDoctorUseCaseTest.java
```

---

## 🛠️ Step-by-Step Project Run Guide

### পদ্ধতি ১: VS Code-এর "Run" বাটন দিয়ে (সবচেয়ে সহজ 🟢)

1. VS Code-এ **[ArogyamDoctorServiceApplication.java](file:///d:/Code%20Files/My%20Projects/In%20Progress/arogyam-healthcare-platform/arogyam-doctor-service/src/main/java/com/arogyam/doctor/ArogyamDoctorServiceApplication.java)** ফাইলটি ওপেন করুন।
2. কোডের ভেতরে `public static void main(String[] args)` লাইনের উপর থাকা **▶️ Run** বাটনে ক্লিক করুন।

---

### পদ্ধতি ২: টার্মিনাল থেকে Maven Wrapper ব্যবহার করে

আপনার PowerShell বা Command Prompt টার্মিনালে রান করুন:

```powershell
cd arogyam-doctor-service
.\mvnw.cmd spring-boot:run
```

*(সার্ভিসটি পোর্ট **`8003`**-এ সফলভাবে চালু হবে)*।

---

## 🌐 Swagger UI Testing Link

সার্ভিস চালু করার পর ব্রাউজারে নিচের লিংকে ভিজিট করুন:
👉 **[http://localhost:8003/docs](http://localhost:8003/docs)**

এখানে আপনি সমস্ত ডক্টর API সরাসরি টেস্ট করতে পারবেন এবং পছন্দমতো স্পেশালিটি সিলেক্ট করে ডাক্তার সার্চ করতে পারবেন।
