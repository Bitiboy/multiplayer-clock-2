import axios from 'axios';
import type { Lobby, Player, CreateLobbyRequest, JoinLobbyRequest } from '../types';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { 'Content-Type': 'application/json' }
});

export const lobbyApi = {
  createLobby: (request: CreateLobbyRequest): Promise<Lobby> => api.post('/lobbies', request).then(res => res.data),
  getLobbyByCode: (code: string): Promise<Lobby> => api.get(`/lobbies/${code}`).then(res => res.data)
};

export const playerApi = {
  joinLobby: (request: JoinLobbyRequest): Promise<Player> => api.post('/players/join', request).then(res => res.data)
};
