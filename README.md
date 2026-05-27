# CoreUP Android

App Android pour CoreUP.

## Stack
- **Kotlin + Jetpack Compose** (Material 3)
- **Retrofit + OkHttp** (API REST)

## Configuration

### 1. URL du backend
Dans `app/build.gradle.kts`, modifier :
```kotlin
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2/CoreUP/public/\"")
```
- Émulateur Android → `10.0.2.2` = localhost de la machine host
- Appareil physique → IP locale de ta machine (ex: `192.168.1.X`)

## Features
- 🔐 Auth JWT (Bearer token)
- 🏋️ Bibliothèque d'exercices avec recherche
- 📋 Gestion de programmes
- 👥 Système d'amis complet

## Architecture
```
ui/screens/
├── auth/       → Login
├── home/       → Dashboard navigation
├── exercises/  → Liste + recherche
├── programs/   → CRUD programmes
├── friends/    → Amis, recherche, demandes
└── ai/         → Chat Avec UN LLM Plus Tard
```
