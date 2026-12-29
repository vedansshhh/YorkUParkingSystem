# YorkU Parking System

A Java desktop app for booking and paying for campus parking. Clients reserve a space, pay a deposit and settle the rest at checkout, while managers control which lots and spaces are open.

**Java 17 · Swing · Maven · JUnit 5**

<p>
  <img src="docs/welcome.png" alt="Welcome screen with client, manager and super manager login, checkout and registration" width="380">
  <img src="docs/login.png" alt="Client login screen with role selection" width="380">
</p>

## Features

**Clients**
- Register and log in as a student, faculty member, non-faculty staff member or visitor
- Book one of 200 spaces by licence plate and time, priced by role
- Pay a one-hour deposit when booking and the balance at checkout
- Extend or cancel a booking from the dashboard, or get directions to the booked space
- Pay by credit card, or by mobile with a one-time code (both simulated)

**Managers**
- Enable or disable a whole parking lot or a single space
- See the status of every space in one view

**Super managers**
- Generate manager accounts with random passwords

| Role | Hourly rate |
|---|---:|
| Student | $5 |
| Faculty | $8 |
| Non-faculty staff | $10 |
| Visitor | $15 |

## Design

The code is split into packages for the interface (`gui`), booking and parking logic (`service`), payments (`payment`), and data models (`models`). Data is stored in CSV files, so there is no database to set up.

| Pattern | Where | Purpose |
|---|---|---|
| Strategy | `PaymentStrategy`, `CreditCardPayment`, `MobilePayment` | Switch payment method without changing the checkout code |
| Decorator | `ExtendedBooking` wraps `Booking` | Add the cost of extra hours to an existing booking |
| Factory | `UserFactory` | Create the right user type from a role |
| Observer | `Observer`, `UserNotifier` | Notify users of status changes |
| Singleton | `ParkingSystem` | Keep one shared system instance |

Strategy runs in the live payment flow. The others are standalone classes that aren't connected to the interface yet.

## Run it

Requires Java 17 or later and Maven.

```bash
git clone https://github.com/vedansshhh/YorkUParkingSystem.git
cd YorkUParkingSystem/YorkUParkingSystem
mvn compile exec:java
```

Sample accounts for every role, including manager and super manager, are in `src/main/resources/users.csv`. Run the app from the folder above, because it reads its data files by relative path.

## Tests

```bash
mvn test
```

The suite has 163 JUnit 5 tests covering bookings, checkout, payments, users, parking spaces and login.

## Known limitations

- Passwords are stored in plain text, and payments are simulated. This is a course project, not production software.
- Bookings record a length in hours but not a date, so a space stays occupied until the client checks out or cancels.

## Author

**Vedansh Patel** · [GitHub](https://github.com/vedansshhh) · [LinkedIn](https://www.linkedin.com/in/vedansh-patel-862a78249/)

Built as a group project for EECS 3311 (Software Design) at York University.
