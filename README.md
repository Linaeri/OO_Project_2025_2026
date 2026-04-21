# 🍿 Cinema Booking System
## Made by Emma "Lini" Brennan

#### As part of the Object Oriented Software Development module for the SETU Carlow software development course

---

## To build:

- Java 21 or higher required
- MySQL Database required
- Import the provided database dump into MySQL
- Create user `cproject` with password `cproject` and grant access to `cinema_project`
- Double click `run.bat` to build
- Double click `CinemaBookingSystem.jar` to run

---

## Features

### Movie Browsing
- Displays the latest 10 now-playing movies fetched from the TMDB API.
- Each movie shows its poster, title, genre and duration.
- Click any movie to view its full description and upcoming screenings.

---

### Seat Booking
- Browse upcoming screenings for the next 7 days.
- Select number of tickets and pick seats from an interactive visual grid.
- Available seats shown in green, selected in blue, booked in red.
- Seat selection resets automatically if ticket count is lowered.
- Enter name and email to confirm booking.

---

### Admin Panel
- Add new screenings by selecting a movie, screen, date, time and price.
- Update existing screenings with new date, time or price.
- Delete screenings and their associated bookings.
- Refresh the movie list with the latest 10 now-playing films from TMDB.

---

## Technical Stack
- Java 21
- Java Swing (GUI)
- MySQL Database Integration
- JDBC for database connectivity
- TMDB API for live movie data
- org.json for JSON parsing
- Object-Oriented Programming principles
- Event-driven programming (Listeners & Handlers)

---

## Known Limitations
- No payment gateway integration (simulated booking only).
- No user authentication for admin access.

---

## Final Note
This system delivers a simulation of a cinema booking experience, from browsing live movie data to selecting seats and confirming bookings, all integrated with a MySQL database for persistent data storage.

---

_Compiled and built using Java 21_  
_Backend powered by MySQL Database_  
_Movie data provided by the TMDB API_

_All names and emails used are for demo purposes only and do not actually exist_