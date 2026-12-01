# Hospital Patient Appointment and Billing Management System

A Java 17+ menu-driven console application for patient and doctor registration, appointment scheduling, cancellation, emergency-priority waiting lists, appointment search, and billing. The project uses only the Java standard library and has no external dependencies.

## Features

- Registers patients with generated IDs and validates names, age, gender, phone number, and address.
- Registers doctors with generated IDs, specializations, and non-negative consultation fees.
- Books appointments with generated IDs; appointments must be in the future, start on a 30-minute boundary, and fall between 08:00 and 17:30.
- Prevents duplicate patient bookings, overlapping patient appointments, and overlapping appointments for a doctor.
- Cancels scheduled appointments. If a matching waiting request becomes available, the next eligible request is promoted automatically.
- Places doctor-conflicted requests on a priority waiting list; emergency requests are served before standard requests, with arrival order as the tie-breaker.
- Searches appointment records by appointment, patient, or doctor ID and displays their status.
- Generates one bill per non-cancelled appointment. Bills include the doctor's consultation fee, a 5% service charge, and the applicable discount: 10% for patients aged 60+ or, otherwise, 5% for consultation fees of 1,000 or more.
- Provides input validation and user-readable error messages in the console interface.

All records are held in memory and are cleared when the application exits.

## Requirements

- Java Development Kit (JDK) 17 or later.
- A terminal or command prompt in the project directory.

## Compile and run

From the folder containing the `.java` files:

```text
javac *.java
java Main
```

The application starts with an empty registry. Register at least one patient and one doctor before booking an appointment. Enter appointment date/time as `yyyy-MM-dd HH:mm`, for example `2030-05-20 09:30`. Valid appointment times are `:00` or `:30` between 08:00 and 17:30.

## Run tests

The self-contained test runner uses Java assertions implemented in the test class and requires no testing framework:

```text
javac *.java
java HospitalSystemTest
```

The test runner exits with an error if any test fails and prints a pass/fail summary.

## Menu

1. Register Patient
2. Register Doctor
3. View Patients
4. View Doctors
5. Book Appointment
6. Cancel Appointment
7. Search Appointment
8. View All Appointments
9. Generate Bill
10. View Waiting List
11. Exit

## UML class diagram

```mermaid
classDiagram
    class Person {
        <<abstract>>
        -String name
        +getName() String
        +setName(String) void
        +getRole()* String
    }
    class Patient {
        -String patientId
        -int age
        -String gender
        -String phoneNumber
        -String address
        +getRole() String
    }
    class Doctor {
        -String doctorId
        -String specialization
        -BigDecimal consultationFee
        +getRole() String
    }
    class PatientManager {
        -Map~String, Patient~ patients
        +registerPatient(...) Patient
        +getPatient(String) Patient
        +getPatients() List
    }
    class Appointment {
        -String appointmentId
        -String patientId
        -String doctorId
        -LocalDateTime appointmentDateTime
        -Status status
        +cancel() void
        +complete() void
    }
    class AppointmentScheduler {
        -Map~String, Appointment~ appointments
        +bookAppointment(...) Appointment
        +cancelAppointment(String) Appointment
        +validateAppointmentTime(LocalDateTime) void
    }
    class WaitRequest {
        -String requestId
        -String patientId
        -String doctorId
        -LocalDateTime requestedDateTime
        -boolean emergency
        +compareTo(WaitRequest) int
    }
    class WaitingListManager {
        -Queue~WaitRequest~ requests
        +addRequest(...) WaitRequest
        +promoteNextEligible(String, AppointmentScheduler) Appointment
    }
    class AppointmentSearch {
        -AppointmentScheduler scheduler
        +searchByAppointmentId(String) Appointment
        +searchByPatientId(String) List
        +searchByDoctorId(String) List
    }
    class Billing {
        -BigDecimal consultationFee
        -BigDecimal serviceCharge
        -BigDecimal discount
        -BigDecimal total
        +create(...) Billing
    }
    class HospitalSystem {
        -PatientManager patientManager
        -AppointmentScheduler scheduler
        -WaitingListManager waitingListManager
        +registerPatient(...) Patient
        +registerDoctor(...) Doctor
        +requestAppointment(...) BookingResult
        +cancelAppointment(String) CancellationResult
        +generateBill(String) Billing
    }
    class Main
    class HospitalSystemTest

    Person <|-- Patient
    Person <|-- Doctor
    HospitalSystem --> PatientManager
    HospitalSystem --> AppointmentScheduler
    HospitalSystem --> WaitingListManager
    HospitalSystem --> AppointmentSearch
    HospitalSystem --> Billing
    AppointmentScheduler o-- Appointment
    WaitingListManager o-- WaitRequest
    AppointmentSearch --> AppointmentScheduler
    Main --> HospitalSystem
    HospitalSystemTest --> HospitalSystem
```

## System flowchart

```mermaid
flowchart TD
    A([Start]) --> B[Display menu]
    B --> C{Select operation}
    C -->|Register patient| D[Validate and store patient]
    C -->|Register doctor| E[Validate and store doctor]
    C -->|Book appointment| F[Validate IDs, date, and slot]
    F --> G{Slot available?}
    G -->|Yes| H[Create scheduled appointment]
    G -->|No, doctor busy| I[Add request to priority waiting list]
    G -->|No, duplicate or patient busy| J[Show booking error]
    C -->|Cancel appointment| K[Mark appointment cancelled]
    K --> L{Eligible waiting request?}
    L -->|Yes| M[Promote highest-priority eligible request]
    L -->|No| B
    M --> B
    C -->|Search or view records| N[Display matching records]
    C -->|Generate bill| O[Calculate fee, charge, discount, and total]
    C -->|View waiting list| P[Display emergency-first queue]
    D --> B
    E --> B
    H --> B
    I --> B
    J --> B
    N --> B
    O --> B
    P --> B
    C -->|Exit| Q([End])
```

## Test cases

`HospitalSystemTest.java` runs these ten scenarios:

| # | Test case | Expected result |
|---|---|---|
| 1 | Successful patient registration | Patient is stored with a generated ID and provided data. |
| 2 | Successful doctor registration | Doctor is stored with a generated ID, specialization, and fee. |
| 3 | Successful appointment booking | A scheduled appointment is created with a unique ID. |
| 4 | Duplicate appointment prevention | A repeated patient/time booking is rejected. |
| 5 | Doctor schedule conflict prevention | An overlapping doctor booking is rejected; the request API queues it. |
| 6 | Appointment cancellation | Scheduled appointment status changes to cancelled. |
| 7 | Waiting-list promotion | An emergency request is promoted ahead of a standard request. |
| 8 | Appointment search | Appointment, patient, and doctor ID searches return expected matches. |
| 9 | Billing | Service charge, senior discount, total, and duplicate-bill prevention are verified. |
| 10 | Invalid appointment slots | Past dates and non-30-minute start times are rejected. |

## Team responsibilities

| Team member | Responsibility |
|---|---|
| Chandini Narayana | Team Lead and System Integration |
| Bhoomika N | Patient Management |
| Pallavi Pradhanya | Doctor Management |
| Priyanka G | Appointment Management |
| Pankaj Gowda S | Appointment Validation and Scheduling |
| Sharanu Dodamani | Billing Management |
| Saichythanya H.C.B | Appointment Search and Display |
| Ayush H | Cancellation and Waiting List |
| Karan Yadavrao | User Interface and Main Menu |
| Donit Jiju | Core Coding, Integration and Testing |
| Sinchana N.C. | Documentation ONLY; no Java coding assigned |
