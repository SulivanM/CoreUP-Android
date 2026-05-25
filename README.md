# CoreUP Android

App Android pour CoreUP — thème futuriste noir/blanc, animations fluides.

## Stack
- **Kotlin + Jetpack Compose** (Material 3)
- **Hilt** (injection de dépendances)
- **Retrofit + OkHttp** (API REST)
- **DataStore** (token persistant)
- **Claude AI** (coach fitness intégré)

## Configuration

### 1. URL du backend
Dans `app/build.gradle.kts`, modifier :
```kotlin
buildConfigField("String", "BASE_URL", "\"http://10.0.2.2/CoreUP/public/\"")
```
- Émulateur Android → `10.0.2.2` = localhost de la machine host
- Appareil physique → IP locale de ta machine (ex: `192.168.1.X`)

### 2. Clé API Anthropic (Claude)
```kotlin
buildConfigField("String", "ANTHROPIC_API_KEY", "\"sk-ant-...\"")
```

> ⚠️ Pour la prod : utilise le proxy backend PHP (`POST /api/ai/chat`)
> et enlève la clé du `BuildConfig`.

### 3. Backend — variable d'environnement
Dans le fichier `env` de CodeIgniter :
```env
ANTHROPIC_API_KEY = sk-ant-...
```

## Features
- 🔐 Auth JWT (Bearer token)
- 🏋️ Bibliothèque d'exercices avec recherche
- 📋 Gestion de programmes
- 👥 Système d'amis complet :
  - Recherche d'utilisateurs
  - Envoi / annulation de demandes
  - Acceptation / refus de demandes
  - Suppression d'amis
- 🤖 Coach IA Claude (chat fitness en temps réel)

## Architecture
```
ui/screens/
├── auth/       → Login
├── home/       → Dashboard navigation
├── exercises/  → Liste + recherche
├── programs/   → CRUD programmes
├── friends/    → Amis, recherche, demandes
└── ai/         → Chat Claude AI
```
