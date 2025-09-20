import React, { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { lobbyApi, playerApi } from '../services/api';
import type { Lobby, Player } from '../types';
import { PRESET_COLORS } from '../types';

interface Seat {
  seatNumber: number;
  player: Player | null;
  isEmpty: boolean;
}

const LobbyPage: React.FC = () => {
  const { lobbyId } = useParams<{ lobbyId: string }>();
  const navigate = useNavigate();
  
  const [lobby, setLobby] = useState<Lobby | null>(null);
  const [currentPlayer, setCurrentPlayer] = useState<Player | null>(null);
  const [seats, setSeats] = useState<Seat[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');
  const [isEditingName, setIsEditingName] = useState(false);
  const [isEditingColor, setIsEditingColor] = useState(false);
  const [newName, setNewName] = useState('');
  const [selectedColor, setSelectedColor] = useState('');
  const [gameSettings, setGameSettings] = useState({
    totalTimeMinutes: 10,
    timeIncrementSeconds: 30
  });
  const [isEditingSettings, setIsEditingSettings] = useState(false);
  
  const intervalRef = useRef<number | null>(null);

  // Get hostId from localStorage or generate a new one
  const hostId = useRef(
    parseInt(localStorage.getItem("hostId") || "0") || Math.floor(Math.random() * 1000000)
  ).current;
  useEffect(() => {
    if (lobbyId) {
      // Load current player from localStorage
      const storedPlayer = localStorage.getItem("currentPlayer");
      if (storedPlayer) {
        try {
          const player = JSON.parse(storedPlayer);
          setCurrentPlayer(player);
        } catch (error) {
          console.error("Error parsing stored player:", error);
        }
      }
      
      fetchLobbyData();
      // Set up polling for real-time updates
      intervalRef.current = window.setInterval(fetchLobbyData, 2000);
    }

    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
      // Clear stored player data when component unmounts
      localStorage.removeItem("currentPlayer");
      localStorage.removeItem("hostId");
    };
  }, [lobbyId]);
  const fetchLobbyData = async () => {
    if (!lobbyId) return;
    
    try {
      const lobbyData = await lobbyApi.getLobbyByCode(lobbyId);
      setLobby(lobbyData);
      setGameSettings({
        totalTimeMinutes: lobbyData.totalTimeMinutes,
        timeIncrementSeconds: lobbyData.timeIncrementSeconds
      });
      
      // Create seats array
      const seatsArray: Seat[] = [];
      for (let i = 1; i <= lobbyData.maxSeats; i++) {
        const player = lobbyData.players.find(p => p.seatNumber === i);
        seatsArray.push({
          seatNumber: i,
          player: player || null,
          isEmpty: !player
        });
      }
      setSeats(seatsArray);
      
      // Update current player with latest data from server
      const storedPlayer = localStorage.getItem("currentPlayer");
      if (storedPlayer) {
        try {
          const currentPlayerData = JSON.parse(storedPlayer);
          const updatedPlayer = lobbyData.players.find(p => p.id === currentPlayerData.id);
          if (updatedPlayer) {
            setCurrentPlayer(updatedPlayer);
          }
        } catch (error) {
          console.error("Error parsing stored player in fetchLobbyData:", error);
        }
      }      
      setError('');
    } catch (error: any) {
      console.error('Error fetching lobby data:', error);
      setError('Failed to load lobby data');
    } finally {
      setIsLoading(false);
    }
  };

  const handleReadyToggle = async () => {
    if (!currentPlayer) return;
    
    try {
      const updatedPlayer = await playerApi.updateReadyStatus(currentPlayer.id, {
        isReady: !currentPlayer.isReady
      });
      setCurrentPlayer(updatedPlayer);
    } catch (error: any) {
      console.error('Error updating ready status:', error);
      setError('Failed to update ready status');
    }
  };

  const handleNameUpdate = async () => {
    if (!currentPlayer || !newName.trim()) return;
    
    try {
      const updatedPlayer = await playerApi.updateName(currentPlayer.id, {
        name: newName.trim()
      });
      setCurrentPlayer(updatedPlayer);
      setIsEditingName(false);
      setNewName('');
    } catch (error: any) {
      console.error('Error updating name:', error);
      setError('Failed to update name');
    }
  };

  const handleColorUpdate = async () => {
    if (!currentPlayer || !selectedColor) return;
    
    try {
      const updatedPlayer = await playerApi.updateColor(currentPlayer.id, {
        color: selectedColor
      });
      setCurrentPlayer(updatedPlayer);
      setIsEditingColor(false);
      setSelectedColor('');
    } catch (error: any) {
      console.error('Error updating color:', error);
      setError('Failed to update color');
    }
  };

  const handleAddSeat = async () => {
    if (!lobby) return;
    
    try {
      await lobbyApi.addSeat(lobby.id, hostId);
      await fetchLobbyData();
    } catch (error: any) {
      console.error('Error adding seat:', error);
      setError('Failed to add seat');
    }
  };

  const handleRemoveSeat = async () => {
    if (!lobby) return;
    
    try {
      await lobbyApi.removeSeat(lobby.id, hostId);
      await fetchLobbyData();
    } catch (error: any) {
      console.error('Error removing seat:', error);
      setError('Failed to remove seat');
    }
  };

  const handleStartGame = async () => {
    if (!lobby) return;
    
    try {
      await lobbyApi.startGame(lobby.id, hostId);
      await fetchLobbyData();
    } catch (error: any) {
      console.error('Error starting game:', error);
      setError('Failed to start game');
    }
  };

  const handleCloseLobby = async () => {
    if (!lobby) return;
    
    try {
      await lobbyApi.closeLobby(lobby.id, hostId);
      navigate('/');
    } catch (error: any) {
      console.error('Error closing lobby:', error);
      setError('Failed to close lobby');
    }
  };

  const handleLeaveLobby = async () => {
    if (!currentPlayer) return;
    
    try {
      await playerApi.leavePlayer(currentPlayer.id);
      navigate('/');
    } catch (error: any) {
      console.error('Error leaving lobby:', error);
      setError('Failed to leave lobby');
    }
  };

  const handleKickPlayer = async (playerId: number) => {
    if (!lobby) return;
    
    try {
      await playerApi.kickPlayer(playerId, hostId);
      await fetchLobbyData();
    } catch (error: any) {
      console.error('Error kicking player:', error);
      setError('Failed to kick player');
    }
  };

  const isHost = lobby?.hostId === hostId;
  const allPlayersReady = lobby?.players && lobby.players.length > 0 && lobby.players.every(p => p.isReady);
  const canStartGame = isHost && allPlayersReady && !lobby?.isGameStarted;

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-900 to-purple-900 flex items-center justify-center">
        <div className="text-white text-xl">Loading lobby...</div>
      </div>
    );
  }

  if (error && !lobby) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-blue-900 to-purple-900 flex items-center justify-center">
        <div className="bg-white rounded-lg shadow-2xl p-8 max-w-md">
          <h1 className="text-2xl font-bold text-red-600 mb-4">Error</h1>
          <p className="text-gray-600 mb-4">{error}</p>
          <button
            onClick={() => navigate('/')}
            className="w-full px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
          >
            Back to Home
          </button>
        </div>
      </div>
    );
  }

  if (!lobby) return null;

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-900 to-purple-900 p-4">
      <div className="max-w-6xl mx-auto">
        {/* Header */}
        <div className="bg-white rounded-lg shadow-2xl p-6 mb-6">
          <div className="flex justify-between items-center">
            <div>
              <h1 className="text-3xl font-bold text-gray-800">
                Lobby: {lobby.code}
              </h1>
              <p className="text-gray-600">
                {lobby.players.length} / {lobby.maxSeats} players
                {lobby.isGameStarted && <span className="text-green-600 ml-2">• Game Started</span>}
              </p>
            </div>
            <div className="flex gap-2">
              {isHost ? (
                <>
                  <button
                    onClick={handleCloseLobby}
                    className="px-4 py-2 bg-red-600 text-white rounded-md hover:bg-red-700"
                  >
                    Close Lobby
                  </button>
                  {canStartGame && (
                    <button
                      onClick={handleStartGame}
                      className="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700"
                    >
                      Start Game
                    </button>
                  )}
                </>
              ) : (
                <button
                  onClick={handleLeaveLobby}
                  className="px-4 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700"
                >
                  Leave Lobby
                </button>
              )}
            </div>
          </div>
        </div>

        {error && (
          <div className="bg-red-100 border border-red-400 text-red-700 px-4 py-3 rounded mb-4">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Seats Grid */}
          <div className="lg:col-span-2">
            <div className="bg-white rounded-lg shadow-2xl p-6">
              <h2 className="text-2xl font-bold text-gray-800 mb-6">Seats</h2>
              <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
                {seats.map((seat) => (
                  <div
                    key={seat.seatNumber}
                    className={`border-2 rounded-lg p-4 text-center ${
                      seat.isEmpty 
                        ? 'border-gray-300 bg-gray-50' 
                        : 'border-blue-500 bg-blue-50'
                    }`}
                  >
                    <div className="text-sm font-medium text-gray-600 mb-2">
                      Seat {seat.seatNumber}
                    </div>
                    {seat.player ? (
                      <div>
                        <div
                          className="w-8 h-8 rounded-full mx-auto mb-2 border-2 border-white shadow-md"
                          style={{ backgroundColor: seat.player.color }}
                        />
                        <div className="font-medium text-gray-800">
                          {seat.player.name}
                        </div>
                        <div className="text-sm text-gray-600">
                          {seat.player.isReady ? (
                            <span className="text-green-600">✓ Ready</span>
                          ) : (
                            <span className="text-gray-500">Not Ready</span>
                          )}
                        </div>
                        {isHost && seat.player.seatNumber !== 1 && (
                          <button
                            onClick={() => handleKickPlayer(seat.player!.id)}
                            className="mt-2 px-2 py-1 text-xs bg-red-500 text-white rounded hover:bg-red-600"
                          >
                            Kick
                          </button>
                        )}
                      </div>
                    ) : (
                      <div className="text-gray-400">
                        <div className="w-8 h-8 rounded-full mx-auto mb-2 border-2 border-dashed border-gray-300" />
                        <div>Empty</div>
                      </div>
                    )}
                  </div>
                ))}
              </div>
              
              {/* Host Controls */}
              {isHost && !lobby.isGameStarted && (
                <div className="mt-6 flex gap-2">
                  <button
                    onClick={handleAddSeat}
                    disabled={lobby.maxSeats >= 10}
                    className="px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700 disabled:bg-gray-400"
                  >
                    Add Seat
                  </button>
                  <button
                    onClick={handleRemoveSeat}
                    disabled={lobby.maxSeats <= 2}
                    className="px-4 py-2 bg-orange-600 text-white rounded-md hover:bg-orange-700 disabled:bg-gray-400"
                  >
                    Remove Seat
                  </button>
                </div>
              )}
            </div>
          </div>

          {/* Player Info & Controls */}
          <div className="space-y-6">
            {/* Current Player Info */}
            {currentPlayer && (
              <div className="bg-white rounded-lg shadow-2xl p-6">
                <h2 className="text-2xl font-bold text-gray-800 mb-4">Your Player</h2>
                <div className="space-y-4">
                  {/* Player Display */}
                  <div className="flex items-center gap-4">
                    <div
                      className="w-12 h-12 rounded-full border-2 border-white shadow-md"
                      style={{ backgroundColor: currentPlayer.color }}
                    />
                    <div>
                      <div className="font-medium text-gray-800">{currentPlayer.name}</div>
                      <div className="text-sm text-gray-600">Seat {currentPlayer.seatNumber}</div>
                    </div>
                  </div>

                  {/* Ready Status */}
                  <div className="flex items-center gap-2">
                    <button
                      onClick={handleReadyToggle}
                      className={`px-4 py-2 rounded-md font-medium ${
                        currentPlayer.isReady
                          ? 'bg-green-600 text-white hover:bg-green-700'
                          : 'bg-gray-300 text-gray-700 hover:bg-gray-400'
                      }`}
                    >
                      {currentPlayer.isReady ? 'Ready ✓' : 'Not Ready'}
                    </button>
                  </div>

                  {/* Edit Name */}
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Name
                    </label>
                    {isEditingName ? (
                      <div className="flex gap-2">
                        <input
                          type="text"
                          value={newName}
                          onChange={(e) => setNewName(e.target.value)}
                          className="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                          placeholder="Enter new name"
                        />
                        <button
                          onClick={handleNameUpdate}
                          className="px-3 py-2 bg-green-600 text-white rounded-md hover:bg-green-700"
                        >
                          Save
                        </button>
                        <button
                          onClick={() => {
                            setIsEditingName(false);
                            setNewName('');
                          }}
                          className="px-3 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700"
                        >
                          Cancel
                        </button>
                      </div>
                    ) : (
                      <div className="flex gap-2">
                        <span className="flex-1 px-3 py-2 bg-gray-100 rounded-md">
                          {currentPlayer.name}
                        </span>
                        <button
                          onClick={() => {
                            setIsEditingName(true);
                            setNewName(currentPlayer.name);
                          }}
                          className="px-3 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
                        >
                          Edit
                        </button>
                      </div>
                    )}
                  </div>

                  {/* Edit Color */}
                  <div>
                    <label className="block text-sm font-medium text-gray-700 mb-2">
                      Color
                    </label>
                    {isEditingColor ? (
                      <div>
                        <div className="grid grid-cols-5 gap-2 mb-2">
                          {PRESET_COLORS.map((color) => (
                            <button
                              key={color}
                              onClick={() => setSelectedColor(color)}
                              className={`w-8 h-8 rounded-full border-2 ${
                                selectedColor === color ? 'border-gray-800' : 'border-gray-300'
                              }`}
                              style={{ backgroundColor: color }}
                            />
                          ))}
                        </div>
                        <div className="flex gap-2">
                          <button
                            onClick={handleColorUpdate}
                            disabled={!selectedColor}
                            className="px-3 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 disabled:bg-gray-400"
                          >
                            Save
                          </button>
                          <button
                            onClick={() => {
                              setIsEditingColor(false);
                              setSelectedColor('');
                            }}
                            className="px-3 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700"
                          >
                            Cancel
                          </button>
                        </div>
                      </div>
                    ) : (
                      <div className="flex gap-2">
                        <div
                          className="w-8 h-8 rounded-full border-2 border-gray-300"
                          style={{ backgroundColor: currentPlayer.color }}
                        />
                        <button
                          onClick={() => setIsEditingColor(true)}
                          className="px-3 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
                        >
                          Change
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            )}

            {/* Game Settings (Host Only) */}
            {isHost && !lobby.isGameStarted && (
              <div className="bg-white rounded-lg shadow-2xl p-6">
                <h2 className="text-2xl font-bold text-gray-800 mb-4">Game Settings</h2>
                {isEditingSettings ? (
                  <div className="space-y-4">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-2">
                        Total Time (minutes)
                      </label>
                      <input
                        type="number"
                        value={gameSettings.totalTimeMinutes}
                        onChange={(e) => setGameSettings({
                          ...gameSettings,
                          totalTimeMinutes: parseInt(e.target.value) || 10
                        })}
                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                        min="1"
                        max="60"
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-2">
                        Time Increment (seconds)
                      </label>
                      <input
                        type="number"
                        value={gameSettings.timeIncrementSeconds}
                        onChange={(e) => setGameSettings({
                          ...gameSettings,
                          timeIncrementSeconds: parseInt(e.target.value) || 30
                        })}
                        className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                        min="0"
                        max="300"
                      />
                    </div>
                    <div className="flex gap-2">
                      <button
                        onClick={async () => {
                          try {
                            await lobbyApi.updateGameSettings(lobby.id, hostId, gameSettings);
                            setIsEditingSettings(false);
                            await fetchLobbyData();
                          } catch (error) {
                            console.error('Error updating settings:', error);
                            setError('Failed to update settings');
                          }
                        }}
                        className="px-4 py-2 bg-green-600 text-white rounded-md hover:bg-green-700"
                      >
                        Save
                      </button>
                      <button
                        onClick={() => {
                          setIsEditingSettings(false);
                          setGameSettings({
                            totalTimeMinutes: lobby.totalTimeMinutes,
                            timeIncrementSeconds: lobby.timeIncrementSeconds
                          });
                        }}
                        className="px-4 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700"
                      >
                        Cancel
                      </button>
                    </div>
                  </div>
                ) : (
                  <div className="space-y-4">
                    <div>
                      <div className="text-sm font-medium text-gray-700">Total Time</div>
                      <div className="text-lg font-semibold text-gray-800">
                        {lobby.totalTimeMinutes} minutes
                      </div>
                    </div>
                    <div>
                      <div className="text-sm font-medium text-gray-700">Time Increment</div>
                      <div className="text-lg font-semibold text-gray-800">
                        {lobby.timeIncrementSeconds} seconds
                      </div>
                    </div>
                    <button
                      onClick={() => setIsEditingSettings(true)}
                      className="w-full px-4 py-2 bg-blue-600 text-white rounded-md hover:bg-blue-700"
                    >
                      Edit Settings
                    </button>
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default LobbyPage;
