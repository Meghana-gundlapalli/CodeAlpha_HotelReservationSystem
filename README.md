# Hotel Reservation System (CodeAlpha Java Internship – Task 4)

A console-based hotel booking system using OOP and CSV file persistence.

## Features
- **Room categories:** Standard (Rs. 1500/night, 4 rooms), Deluxe (Rs. 2500, 3 rooms), Suite (Rs. 4500, 2 rooms)
- **Search** available rooms by category and date range
- **Book** rooms – double-booking prevented (check-out day is available for the next guest)
- **Cancel** bookings – full refund if cancelled 2+ days before check-in, otherwise 50%; cancelled rooms become available again
- **Payment simulation:** card (Luhn-validated, number never stored), UPI ID, or pay at hotel; returns a payment reference
- **Booking details view** by booking ID or guest name
- **File I/O persistence:** `data/bookings.csv`, saved after every booking/cancellation and loaded on start
- Validation: past dates, check-out before check-in, invalid input

## Structure
```
src/RoomCategory.java      – categories and rates
src/Room.java              – room record
src/Booking.java           – reservation model
src/Hotel.java             – availability, booking, cancellation logic
src/PaymentService.java    – simulated payment gateway
src/BookingRepository.java – CSV load/save
src/HotelException.java    – business-rule errors
src/Main.java              – console menu
```

## Requirements
JDK 17 or newer.

## Build and run
```bash
javac -d out src/*.java
java -cp out Main
```
Test card number (valid Luhn, simulated): `4111111111111111`. Test UPI ID: `name@okbank`.
To reset all bookings, delete the `data/` folder.
