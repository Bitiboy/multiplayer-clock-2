import axios from 'axios';
import type { 
  Lobby, 
  Player, 
  CreateLobbyRequest, 
  JoinLobbyRequest,
  GameSettingsRequest,
  UpdateNameRequest,
  UpdateColorRequest,
  UpdateReadyRequest
} from '../types';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' }
});

export const lobbyApi = {
  createLobby: (request: CreateLobbyRequest): Promise<Lobby> => 
    api.post('/lobbies', request).then(res => res.data),
  
  getLobbyByCode: (code: string): Promise<Lobby> => 
    api.get(`/lobbies/${code}`).then(res => res.data),
  
  addSeat: (lobbyId: number, hostId: number): Promise<Lobby> => 
    api.put(`/lobbies/${lobbyId}/seats/add`, {}, { 
      headers: { hostId: hostId.toString() } 
    }).then(res => res.data),
  
  removeSeat: (lobbyId: number, hostId: number): Promise<Lobby> => 
    api.put(`/lobbies/${lobbyId}/seats/remove`, {}, { 
      headers: { hostId: hostId.toString() } 
    }).then(res => res.data),
  
  canRemoveSeat: (lobbyId: number): Promise<{ canRemove: boolean }> => 
    api.get(`/lobbies/${lobbyId}/can-remove-seat`).then(res => res.data),
  
  updateGameSettings: (lobbyId: number, hostId: number, request: GameSettingsRequest): Promise<Lobby> => 
    api.put(`/lobbies/${lobbyId}/settings`, request, { 
      headers: { hostId: hostId.toString() } 
    }).then(res => res.data),
  
  startGame: (lobbyId: number, hostId: number): Promise<Lobby> => 
    api.post(`/lobbies/${lobbyId}/start`, {}, { 
      headers: { hostId: hostId.toString() } 
    }).then(res => res.data),
  
  closeLobby: (lobbyId: number, hostId: number): Promise<void> => 
    api.delete(`/lobbies/${lobbyId}`, { 
      headers: { hostId: hostId.toString() } 
    }).then(res => res.data)
};

export const playerApi = {
  joinLobby: (request: JoinLobbyRequest): Promise<Player> => 
    api.post('/players/join', request).then(res => res.data),
  
  updateName: (playerId: number, request: UpdateNameRequest): Promise<Player> => 
    api.put(`/players/${playerId}/name`, request).then(res => res.data),
  
  updateColor: (playerId: number, request: UpdateColorRequest): Promise<Player> => 
    api.put(`/players/${playerId}/color`, request).then(res => res.data),
  
  updateReadyStatus: (playerId: number, request: UpdateReadyRequest): Promise<Player> => 
    api.put(`/players/${playerId}/ready`, request).then(res => res.data),
  
  removePlayer: (playerId: number): Promise<void> => 
    api.delete(`/players/${playerId}`).then(res => res.data),
  
  kickPlayer: (playerId: number, hostId: number): Promise<void> => 
    api.delete(`/players/${playerId}/kick`, { 
      headers: { hostId: hostId.toString() } 
    }).then(res => res.data),
  
  leavePlayer: (playerId: number): Promise<void> => 
    api.delete(`/players/${playerId}/leave`).then(res => res.data),
  
  getAvailableColors: (lobbyId: number): Promise<string[]> => 
    api.get(`/players/colors/${lobbyId}`).then(res => res.data)
};
