# BloodDonorFinder

BloodDonorFinder is a JavaFX desktop application designed to facilitate blood donation matching between hospitals and eligible donors.

## Features
- **Hospital Dashboard**: Request blood of specific groups, see statistics, and match with nearby donors.
- **Donor Registry**: Register donors with geolocation coordinates, contact details, and blood group.
- **Intelligent Matching**: Uses coordinates (Haversine formula) to sort compatible donors by proximity.
- **Eligibility Engine**: Checks donor eligibility based on the standard 56-day cooldown interval.
- **Auto-Notifications**: Dispatches notification records to matching donors.
- **Database Fallback**: Defaults to MySQL, but automatically falls back to an embedded SQLite database if MySQL credentials are invalid or unavailable.

## Prerequisites
- JDK 21 or higher
- Apache Maven

## Running the Application
To run the application:
```powershell
$env:JAVA_HOME="C:\Program Files\Apache NetBeans\jdk"; & "C:\Program Files\Apache NetBeans\java\maven\bin\mvn.cmd" compile javafx:run
```
