# Multiplayer Clock Game

A real-time multiplayer clock game built with React/TypeScript frontend and Spring Boot/Kotlin backend.

## Tech Stack

### Frontend
- **Vite** - Build tool and dev server
- **React 18** - UI framework
- **TypeScript** - Type safety
- **Tailwind CSS** - Styling
- **React Router** - Client-side routing
- **Axios** - HTTP client
- **Yarn** - Package manager (managed with Corepack)

### Backend
- **Spring Boot 3.3.4** - Application framework
- **Kotlin** - Programming language
- **JPA/Hibernate** - ORM
- **PostgreSQL** - Database
- **Gradle** - Build tool

## Project Structure

```
multiplayer-clock-2/
├── frontend/                 # React/TypeScript frontend
│   ├── src/
│   │   ├── components/       # Reusable UI components
│   │   ├── pages/           # Page components
│   │   ├── services/        # API services
│   │   ├── types/           # TypeScript type definitions
│   │   └── main.tsx         # App entry point
│   ├── package.json
│   └── vite.config.ts
├── backend/                  # Spring Boot/Kotlin backend
│   ├── src/main/kotlin/com/multiplayerclock/
│   │   ├── player/          # Player domain
│   │   │   ├── Player.kt
│   │   │   ├── PlayerRepository.kt
│   │   │   └── PlayerService.kt
│   │   ├── lobby/           # Lobby domain
│   │   │   ├── Lobby.kt
│   │   │   ├── LobbyRepository.kt
│   │   │   └── LobbyService.kt
│   │   ├── game/            # Game domain
│   │   │   ├── Game.kt
│   │   │   ├── GameState.kt
│   │   │   └── GameRepository.kt
│   │   ├── controller/      # REST controllers
│   │   │   ├── LobbyController.kt
│   │   │   └── PlayerController.kt
│   │   └── MultiplayerClockBackendApplication.kt
│   ├── src/main/resources/
│   │   └── application.yml
│   └── build.gradle.kts
└── Requirements.md           # Feature requirements
```

## Domain Organization

The backend follows domain-driven design principles with code organized by domain concepts:

- **Player Domain**: Player entity, repository, and service
- **Lobby Domain**: Lobby management, seat handling, game settings
- **Game Domain**: Game state, turn management, timing
- **Controller Layer**: REST API endpoints

## Features Implemented

### Lobby Management
- ✅ Create lobbies with customizable player limits (2-10 players)
- ✅ Join lobbies with unique 6-character codes
- ✅ Host controls for adding/removing seats
- ✅ Player ready status system
- ✅ Game settings configuration

### Player Management
- ✅ Customizable player names and colors
- ✅ Random name generation (adjective + animal)
- ✅ Name and color validation
- ✅ Seat assignment system

### Game Features
- ✅ Turn-based gameplay structure
- ✅ Configurable time settings
- ✅ Real-time lobby updates

## Setup Instructions

### Prerequisites
- Node.js 18+ with Corepack enabled
- Java 21+
- PostgreSQL 13+

### Database Setup
1. Create PostgreSQL database:
```sql
CREATE DATABASE multiplayer_clock;
```

2. Update database credentials in `backend/src/main/resources/application.yml`

### Backend Setup
```bash
cd backend
./gradlew bootRun
```

The backend will start on http://localhost:8080

### Frontend Setup
```bash
cd frontend
yarn install
yarn dev
```

The frontend will start on http://localhost:5173

## API Endpoints

### Lobby Endpoints
- `POST /api/lobbies` - Create lobby
- `GET /api/lobbies/{code}` - Get lobby by code
- `POST /api/lobbies/{id}/seats` - Add seat
- `DELETE /api/lobbies/{id}/seats` - Remove seat
- `PUT /api/lobbies/{id}/settings` - Update game settings
- `POST /api/lobbies/{id}/start` - Start game
- `GET /api/lobbies/{id}/players` - Get lobby players
- `DELETE /api/lobbies/{id}` - Close lobby

### Player Endpoints
- `POST /api/players/join` - Join lobby
- `PUT /api/players/{id}/name` - Update player name
- `PUT /api/players/{id}/color` - Update player color
- `PUT /api/players/{id}/ready` - Update ready status
- `DELETE /api/players/{id}` - Remove player

## Development Notes

- Frontend uses Tailwind CSS for styling
- Backend uses JPA with automatic schema updates
- CORS is configured for local development
- All API responses use JSON format
- Error handling includes proper HTTP status codes

## Next Steps

To complete the implementation, you'll need to:

1. **Frontend Components**: Create the remaining React components for lobby management and game interface
2. **Real-time Updates**: Implement WebSocket connections for live updates
3. **Game Logic**: Complete the turn-based game mechanics
4. **Timer System**: Implement the countdown timer functionality
5. **Mobile Responsiveness**: Ensure the UI works well on mobile devices
6. **Testing**: Add unit and integration tests
7. **Deployment**: Set up production deployment configuration

The foundation is solid with proper domain organization, REST API structure, and modern tech stack choices.
