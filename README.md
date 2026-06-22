# 🌍 TravelGenie - AI Trip Planner

TravelGenie is an AI-powered Android application built using **Jetpack Compose**, **Clean Architecture**, and **MVVM**. It helps users discover destinations, create personalized itineraries, manage travel budgets, and save trips for offline access.

---

## ✨ Features

* 🤖 AI-powered itinerary generation
* 🌎 Discover popular destinations
* 📍 Interactive map with attractions
* 💰 Budget breakdown and expense planning
* 📅 Day-wise travel itinerary
* ❤️ Save and manage trips
* 💬 AI Travel Assistant Chat
* 🌙 Light / Dark Theme
* 📶 Offline support using Room Database
* 📊 Travel Analytics Dashboard
* 📄 PDF Export (Planned)

---

## 📱 Screens

* Splash Screen
* Onboarding
* Login / Sign Up
* Home
* Discover
* Destination Detail
* Create Trip
* AI Generating
* Generated Itinerary
* Day Detail
* Map View
* Budget Breakdown
* Activity Detail Bottom Sheet
* Saved Trips
* AI Assistant Chat
* Profile
* Settings Bottom Sheet
* Analytics Dashboard

---

## 🏗 Architecture

* MVVM
* Clean Architecture
* Repository Pattern

```text
Presentation
│
├── UI (Jetpack Compose)
├── ViewModel
│
Domain
│
├── UseCases
├── Repository Interface
│
Data
│
├── Repository Implementation
├── Remote
├── Local
```

---

## 🛠 Tech Stack

### UI

* Jetpack Compose
* Material 3
* Compose Navigation

### Dependency Injection

* Hilt

### Networking

* Retrofit
* OkHttp

### Local Storage

* Room Database
* DataStore

### Async Programming

* Kotlin Coroutines
* Flow / StateFlow

### Maps

* Google Maps Compose

### AI

* Google Gemini API

---

## 📂 Project Structure

```text
com.travelgenie

├── data
│   ├── remote
│   ├── local
│   ├── repository
│   └── model
│
├── domain
│   ├── model
│   ├── repository
│   └── usecase
│
├── presentation
│   ├── home
│   ├── discover
│   ├── tripplanner
│   ├── itinerary
│   ├── map
│   ├── saved
│   ├── profile
│   └── components
│
├── navigation
├── di
└── utils
```

---

## 🔮 Future Enhancements

* Firebase Authentication
* Real-time Weather API
* Hotel Recommendations
* Flight Search
* Push Notifications
* Multi-language Support
* Cloud Sync
* Wear OS Support

---

## 👨‍💻 Built With

* Kotlin
* Jetpack Compose
* Material 3
* Hilt
* Room
* Retrofit
* Google Maps
* Gemini AI


