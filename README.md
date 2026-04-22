# Donato – Food Donation Android App

An Android application that connects food donors with NGOs to enable efficient food redistribution using real-time data and location tracking.


## Overview

Donato is a Java-based Android application designed to reduce food wastage by connecting donors with NGOs. The application allows donors to share food details along with location, and enables NGOs to view and collect donations in real time.
The system uses Firebase Realtime Database for instant data synchronization and Firebase Cloud Messaging (FCM) for push notifications.


## Features

- Dual role login (Donor and NGO)
- Firebase Authentication for secure login
- Firebase Realtime Database for real-time data synchronization
- Location-based food donation tracking
- Push notifications using Firebase Cloud Messaging (FCM)
- Food donation and receiving system
- Real-time updates


## Tech Stack

- Java (Android)
- XML (UI Design)
- Firebase Authentication
- Firebase Realtime Database
- Firebase Cloud Messaging (FCM)


## Application Flow

1. User logs in as Donor or NGO  
2. Donor adds food details along with location  
3. Data is stored in Firebase Realtime Database  
4. NGOs receive notifications about available food  
5. NGO views and accepts the donation  
6. Food is collected and marked as completed  


## Screenshots

### Landing / Available Food
![Available](screenshots/available.jpeg)

### Login
![Login](screenshots/login.jpeg)

### Register
![Register](screenshots/register.jpeg)

### Donate Food
![Donate](screenshots/donate.jpeg)

### Food Map
![Map](screenshots/map.jpeg)

### Receive Requests
![Receive](screenshots/receive.jpeg)

### Notification
![Notification](screenshots/notification.jpeg)

### Claimed Status
![Claimed](screenshots/claimed.jpeg)

### History
![History](screenshots/history.jpeg)


## Setup Instructions

1. Clone the repository  
2. Open the project in Android Studio  
3. Add your `google-services.json` file  
4. Sync Gradle and run the application  


## Future Enhancements

- Advanced notification system  
- AI-based food demand prediction  
- Multi-language support  


## License

This project is developed for academic and learning purposes.


## License

This project is for academic and learning purposes.
