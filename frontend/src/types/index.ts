export interface Player {
  id: number;
  name: string;
  color: string;
  isReady: boolean;
  seatNumber: number;
  lobbyId?: number;
}

export interface Lobby {
  players: Player[];
  id: number;
  code: string;
  hostId: number;
  maxSeats: number;
  isGameStarted: boolean;
  totalTimeMinutes: number;
  timeIncrementSeconds: number;
}

export interface CreateLobbyRequest {
  hostId: number;
  maxSeats: number;
}

export interface JoinLobbyRequest {
  lobbyCode: string;
  name?: string;
  color?: string;
}

export interface GameSettingsRequest {
  totalTimeMinutes: number;
  timeIncrementSeconds: number;
}

export interface UpdateNameRequest {
  name: string;
}

export interface UpdateColorRequest {
  color: string;
}

export interface UpdateReadyRequest {
  isReady: boolean;
}

export const PRESET_COLORS = [
  '#FF6B6B', '#4ECDC4', '#45B7D1', '#96CEB4', '#FFEAA7',
  '#DDA0DD', '#98D8C8', '#F7DC6F', '#BB8FCE', '#85C1E9'
];

export const ADJECTIVES = [
  'Swift', 'Brave', 'Clever', 'Bright', 'Bold', 'Quick', 'Sharp', 'Wise',
  'Strong', 'Calm', 'Wild', 'Gentle', 'Fierce', 'Noble', 'Proud', 'Free'
];

export const ANIMALS = [
  'Tiger', 'Eagle', 'Wolf', 'Lion', 'Fox', 'Bear', 'Hawk', 'Panther',
  'Falcon', 'Lynx', 'Raven', 'Cobra', 'Shark', 'Rhino', 'Buffalo', 'Stag'
];

export interface Game {
  id: number;
  lobbyId: number;
  currentPlayerId: number;
  totalTimeMinutes: number;
  timeIncrementSeconds: number;
  isActive: boolean;
  startedAt: string;
}

export interface GameState {
  id: number;
  gameId: number;
  playerId: number;
  remainingTimeSeconds: number;
  isActive: boolean;
  turnStartedAt?: string;
}

export interface CurrentPlayer {
  playerId: number;
  playerName: string;
  seatNumber: number;
  remainingTimeSeconds: number;
  turnStartedAt?: string;
}
