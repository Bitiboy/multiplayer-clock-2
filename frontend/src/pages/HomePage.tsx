import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { lobbyApi, playerApi } from '../services/api';
import { PRESET_COLORS } from '../types';

const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const [lobbyCode, setLobbyCode] = useState('');
  const [selectedColor, setSelectedColor] = useState(PRESET_COLORS[0]);
  const [maxSeats, setMaxSeats] = useState(4);
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const validateLobbyCode = (code: string): boolean => {
    // Lobby code should be exactly 6 characters
    return /^[A-Z0-9]{6}$/.test(code);
  };

  const handleCreateLobby = async () => {
    setError('');

    setIsLoading(true);
    
    try {
      // Create lobby with hostId as a random number (in real app, this would be user ID)
      const hostId = Math.floor(Math.random() * 1000000);
      const lobby = await lobbyApi.createLobby({ hostId, maxSeats });
      
      // Store hostId so the user is recognized as the host
      localStorage.setItem('hostId', hostId.toString());
      
      // Navigate to the lobby page
      navigate(`/lobby/${lobby.code}`);
    } catch (error: unknown) {
      console.error('Error creating lobby:', error);
      setError((error as any)?.response?.data?.message || 'Failed to create lobby. Please try again.');
    } finally {
      setIsLoading(false);
    }
  };

  const handleJoinLobby = async () => {
    setError('');
    
    if (!lobbyCode.trim()) {
      setError('Please enter a lobby code');
      return;
    }

    if (!validateLobbyCode(lobbyCode)) {
      setError('Lobby code must be exactly 6 characters');
      return;
    }

    setIsLoading(true);
    
    try {
      // First check if lobby exists and is open
      const lobby = await lobbyApi.getLobbyByCode(lobbyCode);
      
      if (lobby.isGameStarted) {
        setError('This lobby has already started the game');
        return;
      }
      
      // Join the lobby - backend will automatically generate name and color if not provided
      const player = await playerApi.joinLobby({
        lobbyCode,
        color: selectedColor // Optional: backend will generate if not provided
      });
      
      // Store the player information to access the generated name
      localStorage.setItem('currentPlayer', JSON.stringify(player));
      
      // Navigate to the lobby page
      navigate(`/lobby/${lobbyCode}`);
    } catch (error: unknown) {
      console.error('Error joining lobby:', error);
      if ((error as any)?.response?.status === 404) {
        setError('Lobby not found. Please check the lobby code.');
      } else if ((error as any)?.response?.status === 400) {
        setError('Lobby is full or closed. Please try another lobby.');
      } else {
        setError((error as any)?.response?.data?.message || 'Failed to join lobby. Please try again.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-900 to-purple-900 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-2xl p-8 w-full max-w-md">
        <h1 className="text-3xl font-bold text-center text-gray-800 mb-8">
          Multiplayer Clock
        </h1>

        <div className="space-y-6">
          {/* Color Selection */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">
              Preferred Color (Optional)
            </label>
            <div className="flex flex-wrap gap-2">
              {PRESET_COLORS.map((color) => (
                <button
                  key={color}
                  onClick={() => setSelectedColor(color)}
                  className={`w-8 h-8 rounded-full border-2 ${
                    selectedColor === color ? 'border-gray-800' : 'border-gray-300'
                  }`}
                  style={{ backgroundColor: color }}
                  disabled={isLoading}
                />
              ))}
            </div>
            <p className="text-xs text-gray-500 mt-1">A random color will be assigned if this one is taken</p>
          </div>

          {/* Create Lobby Section */}
          <div className="border-t pt-6">
            <h2 className="text-lg font-semibold text-gray-800 mb-4">Create Lobby</h2>
            
            <div className="mb-4">
              <label className="block text-sm font-medium text-gray-700 mb-2">
                Player Limit
              </label>
              <select
                value={maxSeats}
                onChange={(e) => setMaxSeats(parseInt(e.target.value))}
                className="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                disabled={isLoading}
              >
                {Array.from({ length: 9 }, (_, i) => i + 2).map((num) => (
                  <option key={num} value={num}>
                    {num} players
                  </option>
                ))}
              </select>
            </div>

            <button
              onClick={handleCreateLobby}
              className="w-full px-6 py-3 bg-blue-600 text-white rounded-md hover:bg-blue-700 transition-colors font-medium disabled:opacity-50 disabled:cursor-not-allowed"
              disabled={isLoading}
            >
              {isLoading ? 'Creating...' : 'Create New Lobby'}
            </button>
            <p className="text-xs text-gray-500 mt-2 text-center">You'll be assigned a random name automatically</p>
          </div>

          {/* Join Lobby Section */}
          <div className="border-t pt-6">
            <h2 className="text-lg font-semibold text-gray-800 mb-4">Join Lobby</h2>
            
            <div className="flex gap-2">
              <input
                type="text"
                value={lobbyCode}
                onChange={(e) => setLobbyCode(e.target.value.toUpperCase())}
                placeholder="Enter lobby code"
                maxLength={6}
                className="flex-1 px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                disabled={isLoading}
              />
              <button
                onClick={handleJoinLobby}
                className="px-6 py-2 bg-green-600 text-white rounded-md hover:bg-green-700 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
                disabled={isLoading}
              >
                {isLoading ? 'Joining...' : 'Join'}
              </button>
            </div>
            <p className="text-xs text-gray-500 mt-1">Enter the 6-character lobby code</p>
            <p className="text-xs text-gray-500 mt-1">You'll be assigned a random name automatically</p>
          </div>

          {/* Error Message */}
          {error && (
            <div className="text-red-600 text-sm text-center bg-red-50 p-3 rounded-md border border-red-200">
              {error}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default HomePage;
