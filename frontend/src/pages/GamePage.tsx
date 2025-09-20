import React, { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Container,
  Paper,
  Typography,
  Button,
  Alert,
  Box,
  Card,
  CardContent,
  Avatar,
  Stack,
  CircularProgress,
  Chip,
  LinearProgress
} from '@mui/material';
import {
  PlayArrow as PlayIcon,
  Stop as StopIcon,
  ExitToApp as LeaveIcon,
  Timer as TimerIcon,
} from '@mui/icons-material';
import { gameApi, lobbyApi } from '../services/api';
import type { Game, GameState, CurrentPlayer, Player, Lobby } from '../types';

interface PlayerClock {
  player: Player;
  gameState: GameState;
  isCurrentPlayer: boolean;
}

const GamePage: React.FC = () => {
  const { lobbyId } = useParams<{ lobbyId: string }>();
  const navigate = useNavigate();
  
  const [game, setGame] = useState<Game | null>(null);
  const [lobby, setLobby] = useState<Lobby | null>(null);
  const [playerClocks, setPlayerClocks] = useState<PlayerClock[]>([]);
  const [currentPlayer, setCurrentPlayer] = useState<CurrentPlayer | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');
  const [isGameActive, setIsGameActive] = useState(false);
  
  const intervalRef = useRef<number | null>(null);
  const timerRef = useRef<number | null>(null);

  // Get hostId from localStorage
  const hostId = parseInt(localStorage.getItem("hostId") || "0");
  const currentPlayerData = JSON.parse(localStorage.getItem("currentPlayer") || "{}");

  useEffect(() => {
    if (lobbyId) {
      fetchGameData();
      // Set up polling for real-time updates
      intervalRef.current = window.setInterval(fetchGameData, 1000);
    }

    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
      }
      if (timerRef.current) {
        clearInterval(timerRef.current);
      }
    };
  }, [lobbyId]);

  const fetchGameData = async () => {
    if (!lobbyId) return;
    
    try {
      // Fetch lobby data
      const lobbyData = await lobbyApi.getLobbyByCode(lobbyId);
      setLobby(lobbyData);
      
      if (!lobbyData.isGameStarted) {
        // Game hasn't started yet, redirect to lobby
        navigate(`/lobby/${lobbyId}`);
        return;
      }
      
      // Fetch game data
      const gameData = await gameApi.getGameByLobbyId(lobbyData.id);
      setGame(gameData);
      
      // Fetch game states
      const gameStates = await gameApi.getGameStates(gameData.id);
      
      // Fetch current player info
      const currentPlayerInfo = await gameApi.getCurrentPlayer(gameData.id);
      setCurrentPlayer(currentPlayerInfo);
      
      // Combine player and game state data
      const clocks: PlayerClock[] = lobbyData.players.map(player => {
        const gameState = gameStates.find(gs => gs.playerId === player.id);
        return {
          player,
          gameState: gameState!,
          isCurrentPlayer: player.id === currentPlayerInfo.playerId
        };
      });
      
      setPlayerClocks(clocks);
      setIsGameActive(gameData.isActive);
      
      setError('');
    } catch (error: any) {
      console.error('Error fetching game data:', error);
      setError('Failed to load game data');
    } finally {
      setIsLoading(false);
    }
  };

  const handleEndTurn = async () => {
    if (!game || !currentPlayerData.id) return;
    
    try {
      await gameApi.endTurn(game.id, currentPlayerData.id);
      await fetchGameData();
    } catch (error: any) {
      console.error('Error ending turn:', error);
      setError('Failed to end turn');
    }
  };

  const handleEndGame = async () => {
    if (!game || !hostId) return;
    
    try {
      await gameApi.endGame(game.id, hostId);
      navigate(`/lobby/${lobbyId}`);
    } catch (error: any) {
      console.error('Error ending game:', error);
      setError('Failed to end game');
    }
  };

  const handleLeaveGame = async () => {
    try {
      await lobbyApi.closeLobby(lobby?.id || 0, hostId);
      navigate('/');
    } catch (error: any) {
      console.error('Error leaving game:', error);
      setError('Failed to leave game');
    }
  };

  const formatTime = (seconds: number): string => {
    const minutes = Math.floor(seconds / 60);
    const remainingSeconds = seconds % 60;
    return `${minutes}:${remainingSeconds.toString().padStart(2, '0')}`;
  };

  const getTimeColor = (seconds: number): string => {
    if (seconds <= 30) return '#f44336'; // Red
    if (seconds <= 60) return '#ff9800'; // Orange
    return '#4caf50'; // Green
  };

  if (isLoading) {
    return (
      <Container maxWidth="lg" sx={{ py: 4 }}>
        <Box display="flex" justifyContent="center" alignItems="center" minHeight="50vh">
          <Stack alignItems="center" spacing={2}>
            <CircularProgress size={60} />
            <Typography variant="h6">Loading game...</Typography>
          </Stack>
        </Box>
      </Container>
    );
  }

  if (error && !game) {
    return (
      <Container maxWidth="sm" sx={{ py: 4 }}>
        <Paper elevation={8} sx={{ p: 4, textAlign: 'center' }}>
          <Typography variant="h4" color="error" gutterBottom>
            Error
          </Typography>
          <Typography variant="body1" color="text.secondary" paragraph>
            {error}
          </Typography>
          <Button
            variant="contained"
            onClick={() => navigate('/')}
            size="large"
          >
            Back to Home
          </Button>
        </Paper>
      </Container>
    );
  }

  if (!game || !lobby) return null;

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      {/* Header */}
      <Paper elevation={8} sx={{ p: 3, mb: 3, borderRadius: 3 }}>
        <Box display="flex" justifyContent="space-between" alignItems="center">
          <Box>
            <Typography variant="h4" component="h1" gutterBottom>
              Game: {lobby.code}
            </Typography>
            <Stack direction="row" spacing={2} alignItems="center">
              <Chip
                icon={<TimerIcon />}
                label={`${game.totalTimeMinutes} min + ${game.timeIncrementSeconds}s`}
                color="primary"
                variant="outlined"
              />
              {isGameActive && (
                <Chip
                  icon={<PlayIcon />}
                  label="Game Active"
                  color="success"
                />
              )}
            </Stack>
          </Box>
          <Stack direction="row" spacing={2}>
            {hostId && (
              <Button
                variant="outlined"
                color="error"
                startIcon={<StopIcon />}
                onClick={handleEndGame}
              >
                End Game
              </Button>
            )}
            <Button
              variant="outlined"
              startIcon={<LeaveIcon />}
              onClick={handleLeaveGame}
            >
              Leave
            </Button>
          </Stack>
        </Box>
      </Paper>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {/* Current Turn Indicator */}
      {currentPlayer && (
        <Paper elevation={4} sx={{ p: 3, mb: 3, borderRadius: 3, backgroundColor: 'primary.50' }}>
          <Box textAlign="center">
            <Typography variant="h5" gutterBottom>
              Current Turn
            </Typography>
            <Box display="flex" alignItems="center" justifyContent="center" gap={2}>
              <Avatar
                sx={{
                  width: 60,
                  height: 60,
                  backgroundColor: playerClocks.find(pc => pc.player.id === currentPlayer.playerId)?.player.color || 'grey.500',
                }}
              >
                {currentPlayer.playerName.charAt(0).toUpperCase()}
              </Avatar>
              <Box>
                <Typography variant="h4" fontWeight="bold">
                  {currentPlayer.playerName}
                </Typography>
                <Typography variant="h6" color="text.secondary">
                  Seat {currentPlayer.seatNumber}
                </Typography>
              </Box>
            </Box>
            <Typography variant="h3" fontWeight="bold" color="primary" sx={{ mt: 2 }}>
              {formatTime(currentPlayer.remainingTimeSeconds)}
            </Typography>
          </Box>
        </Paper>
      )}

      {/* Player Clocks */}
      <Box display="flex" flexWrap="wrap" gap={3}>
        {playerClocks.map((clock) => (
          <Box sx={{ width: { xs: "100%", sm: "50%", md: "33.33%" }, p: 1 }} key={clock.player.id}>
            <Card
              elevation={clock.isCurrentPlayer ? 8 : 4}
              sx={{
                border: clock.isCurrentPlayer ? 3 : 1,
                borderColor: clock.isCurrentPlayer ? 'primary.main' : 'grey.300',
                backgroundColor: clock.isCurrentPlayer ? 'primary.50' : 'white',
              }}
            >
              <CardContent>
                <Box textAlign="center">
                  <Avatar
                    sx={{
                      width: 80,
                      height: 80,
                      mx: 'auto',
                      mb: 2,
                      backgroundColor: clock.player.color,
                      border: 3,
                      borderColor: clock.isCurrentPlayer ? 'primary.main' : 'white',
                    }}
                  >
                    {clock.player.name.charAt(0).toUpperCase()}
                  </Avatar>
                  
                  <Typography variant="h6" fontWeight="bold" gutterBottom>
                    {clock.player.name}
                  </Typography>
                  
                  <Typography variant="body2" color="text.secondary" gutterBottom>
                    Seat {clock.player.seatNumber}
                  </Typography>
                  
                  <Typography
                    variant="h3"
                    fontWeight="bold"
                    sx={{
                      color: getTimeColor(clock.gameState.remainingTimeSeconds),
                      mb: 2
                    }}
                  >
                    {formatTime(clock.gameState.remainingTimeSeconds)}
                  </Typography>
                  
                  <LinearProgress
                    variant="determinate"
                    value={(clock.gameState.remainingTimeSeconds / (game.totalTimeMinutes * 60)) * 100}
                    sx={{
                      height: 8,
                      borderRadius: 4,
                      backgroundColor: 'grey.200',
                      '& .MuiLinearProgress-bar': {
                        backgroundColor: getTimeColor(clock.gameState.remainingTimeSeconds),
                      },
                    }}
                  />
                  
                  {clock.isCurrentPlayer && (
                    <Chip
                      icon={<PlayIcon />}
                      label="Current Turn"
                      color="primary"
                      sx={{ mt: 2 }}
                    />
                  )}
                </Box>
              </CardContent>
            </Card>
          </Box>
        ))}
      </Box>

      {/* End Turn Button (only for current player) */}
      {currentPlayer && currentPlayer.playerId === currentPlayerData.id && (
        <Box textAlign="center" mt={4}>
          <Button
            variant="contained"
            size="large"
            startIcon={<PlayIcon />}
            onClick={handleEndTurn}
            sx={{ minWidth: 200 }}
          >
            End Turn
          </Button>
        </Box>
      )}
    </Container>
  );
};

export default GamePage;
