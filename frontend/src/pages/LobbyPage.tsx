import React, { useState, useEffect, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  Container,
  Paper,
  Typography,
  TextField,
  Button,
  Box,
  Alert,
  Grid,
  Card,
  CardContent,
  CardActions,
  Chip,
  IconButton,
  Tooltip,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Avatar,
  Stack,
  Divider,
  CircularProgress,
  Fab,
  Badge
} from '@mui/material';
import {
  Add as AddIcon,
  Remove as RemoveIcon,
  Edit as EditIcon,
  Save as SaveIcon,
  Cancel as CancelIcon,
  PlayArrow as PlayIcon,
  Close as CloseIcon,
  ExitToApp as LeaveIcon,
  PersonRemove as KickIcon,
  CheckCircle as ReadyIcon,
  RadioButtonUnchecked as NotReadyIcon,
  Settings as SettingsIcon,
  Group as GroupIcon,
  Timer as TimerIcon,
  Palette as PaletteIcon
} from '@mui/icons-material';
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
      <Container maxWidth="lg" sx={{ py: 4 }}>
        <Box display="flex" justifyContent="center" alignItems="center" minHeight="50vh">
          <Stack alignItems="center" spacing={2}>
            <CircularProgress size={60} />
            <Typography variant="h6">Loading lobby...</Typography>
          </Stack>
        </Box>
      </Container>
    );
  }

  if (error && !lobby) {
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

  if (!lobby) return null;

  return (
    <Container maxWidth="lg" sx={{ py: 4 }}>
      {/* Header */}
      <Paper elevation={8} sx={{ p: 3, mb: 3, borderRadius: 3 }}>
        <Box display="flex" justifyContent="space-between" alignItems="center">
          <Box>
            <Typography variant="h4" component="h1" gutterBottom>
              Lobby: {lobby.code}
            </Typography>
            <Stack direction="row" spacing={2} alignItems="center">
              <Chip
                icon={<GroupIcon />}
                label={`${lobby.players.length} / ${lobby.maxSeats} players`}
                color="primary"
                variant="outlined"
              />
              {lobby.isGameStarted && (
                <Chip
                  icon={<PlayIcon />}
                  label="Game Started"
                  color="success"
                />
              )}
            </Stack>
          </Box>
          <Stack direction="row" spacing={2}>
            {isHost ? (
              <>
                <Button
                  variant="outlined"
                  color="error"
                  startIcon={<CloseIcon />}
                  onClick={handleCloseLobby}
                >
                  Close Lobby
                </Button>
                {canStartGame && (
                  <Button
                    variant="contained"
                    color="success"
                    startIcon={<PlayIcon />}
                    onClick={handleStartGame}
                    size="large"
                  >
                    Start Game
                  </Button>
                )}
              </>
            ) : (
              <Button
                variant="outlined"
                startIcon={<LeaveIcon />}
                onClick={handleLeaveLobby}
              >
                Leave Lobby
              </Button>
            )}
          </Stack>
        </Box>
      </Paper>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      <Grid container spacing={3}>
        {/* Seats Grid */}
        <Grid item xs={12} lg={8}>
          <Paper elevation={8} sx={{ p: 3, borderRadius: 3 }}>
            <Typography variant="h5" gutterBottom>
              Seats
            </Typography>
            <Grid container spacing={2}>
              {seats.map((seat) => (
                <Grid item xs={6} sm={4} md={3} key={seat.seatNumber}>
                  <Card
                    variant="outlined"
                    sx={{
                      textAlign: 'center',
                      backgroundColor: seat.isEmpty ? 'grey.50' : 'primary.50',
                      borderColor: seat.isEmpty ? 'grey.300' : 'primary.main',
                      borderWidth: 2,
                    }}
                  >
                    <CardContent>
                      <Typography variant="subtitle2" color="text.secondary" gutterBottom>
                        Seat {seat.seatNumber}
                      </Typography>
                      {seat.player ? (
                        <Box>
                          <Avatar
                            sx={{
                              width: 40,
                              height: 40,
                              mx: 'auto',
                              mb: 1,
                              backgroundColor: seat.player.color,
                              border: 2,
                              borderColor: 'white',
                            }}
                          >
                            {seat.player.name.charAt(0).toUpperCase()}
                          </Avatar>
                          <Typography variant="subtitle1" fontWeight="medium">
                            {seat.player.name}
                          </Typography>
                          <Box mt={1}>
                            {seat.player.isReady ? (
                              <Chip
                                icon={<ReadyIcon />}
                                label="Ready"
                                color="success"
                                size="small"
                              />
                            ) : (
                              <Chip
                                icon={<NotReadyIcon />}
                                label="Not Ready"
                                color="default"
                                size="small"
                              />
                            )}
                          </Box>
                          {isHost && seat.player.seatNumber !== 1 && (
                            <Button
                              size="small"
                              color="error"
                              startIcon={<KickIcon />}
                              onClick={() => handleKickPlayer(seat.player!.id)}
                              sx={{ mt: 1 }}
                            >
                              Kick
                            </Button>
                          )}
                        </Box>
                      ) : (
                        <Box>
                          <Avatar
                            sx={{
                              width: 40,
                              height: 40,
                              mx: 'auto',
                              mb: 1,
                              border: 2,
                              borderStyle: 'dashed',
                              borderColor: 'grey.300',
                              backgroundColor: 'transparent',
                            }}
                          />
                          <Typography variant="body2" color="text.secondary">
                            Empty
                          </Typography>
                        </Box>
                      )}
                    </CardContent>
                  </Card>
                </Grid>
              ))}
            </Grid>
            
            {/* Host Controls */}
            {isHost && !lobby.isGameStarted && (
              <Box mt={3} display="flex" gap={2}>
                <Button
                  variant="outlined"
                  startIcon={<AddIcon />}
                  onClick={handleAddSeat}
                  disabled={lobby.maxSeats >= 10}
                >
                  Add Seat
                </Button>
                <Button
                  variant="outlined"
                  color="warning"
                  startIcon={<RemoveIcon />}
                  onClick={handleRemoveSeat}
                  disabled={lobby.maxSeats <= 2}
                >
                  Remove Seat
                </Button>
              </Box>
            )}
          </Paper>
        </Grid>

        {/* Player Info & Controls */}
        <Grid item xs={12} lg={4}>
          <Stack spacing={3}>
            {/* Current Player Info */}
            {currentPlayer && (
              <Paper elevation={8} sx={{ p: 3, borderRadius: 3 }}>
                <Typography variant="h6" gutterBottom>
                  Your Player
                </Typography>
                <Stack spacing={3}>
                  {/* Player Display */}
                  <Box display="flex" alignItems="center" gap={2}>
                    <Avatar
                      sx={{
                        width: 60,
                        height: 60,
                        backgroundColor: currentPlayer.color,
                        border: 2,
                        borderColor: 'white',
                      }}
                    >
                      {currentPlayer.name.charAt(0).toUpperCase()}
                    </Avatar>
                    <Box>
                      <Typography variant="h6">{currentPlayer.name}</Typography>
                      <Typography variant="body2" color="text.secondary">
                        Seat {currentPlayer.seatNumber}
                      </Typography>
                    </Box>
                  </Box>

                  {/* Ready Status */}
                  <Button
                    variant={currentPlayer.isReady ? "contained" : "outlined"}
                    color={currentPlayer.isReady ? "success" : "default"}
                    startIcon={currentPlayer.isReady ? <ReadyIcon /> : <NotReadyIcon />}
                    onClick={handleReadyToggle}
                    fullWidth
                    size="large"
                  >
                    {currentPlayer.isReady ? 'Ready' : 'Not Ready'}
                  </Button>

                  <Divider />

                  {/* Edit Name */}
                  <Box>
                    <Typography variant="subtitle2" gutterBottom>
                      Name
                    </Typography>
                    {isEditingName ? (
                      <Stack spacing={2}>
                        <TextField
                          fullWidth
                          value={newName}
                          onChange={(e) => setNewName(e.target.value)}
                          placeholder="Enter new name"
                          variant="outlined"
                          size="small"
                        />
                        <Stack direction="row" spacing={1}>
                          <Button
                            variant="contained"
                            color="success"
                            startIcon={<SaveIcon />}
                            onClick={handleNameUpdate}
                            size="small"
                          >
                            Save
                          </Button>
                          <Button
                            variant="outlined"
                            startIcon={<CancelIcon />}
                            onClick={() => {
                              setIsEditingName(false);
                              setNewName('');
                            }}
                            size="small"
                          >
                            Cancel
                          </Button>
                        </Stack>
                      </Stack>
                    ) : (
                      <Stack direction="row" spacing={1}>
                        <TextField
                          fullWidth
                          value={currentPlayer.name}
                          InputProps={{ readOnly: true }}
                          variant="outlined"
                          size="small"
                        />
                        <Button
                          variant="outlined"
                          startIcon={<EditIcon />}
                          onClick={() => {
                            setIsEditingName(true);
                            setNewName(currentPlayer.name);
                          }}
                          size="small"
                        >
                          Edit
                        </Button>
                      </Stack>
                    )}
                  </Box>

                  {/* Edit Color */}
                  <Box>
                    <Typography variant="subtitle2" gutterBottom>
                      Color
                    </Typography>
                    {isEditingColor ? (
                      <Stack spacing={2}>
                        <Grid container spacing={1}>
                          {PRESET_COLORS.map((color) => (
                            <Grid item key={color}>
                              <Tooltip title={color}>
                                <IconButton
                                  onClick={() => setSelectedColor(color)}
                                  sx={{
                                    width: 32,
                                    height: 32,
                                    backgroundColor: color,
                                    border: selectedColor === color ? 3 : 1,
                                    borderColor: selectedColor === color ? 'primary.main' : 'grey.300',
                                    '&:hover': {
                                      backgroundColor: color,
                                      opacity: 0.8,
                                    },
                                  }}
                                />
                              </Tooltip>
                            </Grid>
                          ))}
                        </Grid>
                        <Stack direction="row" spacing={1}>
                          <Button
                            variant="contained"
                            color="success"
                            startIcon={<SaveIcon />}
                            onClick={handleColorUpdate}
                            disabled={!selectedColor}
                            size="small"
                          >
                            Save
                          </Button>
                          <Button
                            variant="outlined"
                            startIcon={<CancelIcon />}
                            onClick={() => {
                              setIsEditingColor(false);
                              setSelectedColor('');
                            }}
                            size="small"
                          >
                            Cancel
                          </Button>
                        </Stack>
                      </Stack>
                    ) : (
                      <Stack direction="row" spacing={1} alignItems="center">
                        <Avatar
                          sx={{
                            width: 32,
                            height: 32,
                            backgroundColor: currentPlayer.color,
                          }}
                        />
                        <Button
                          variant="outlined"
                          startIcon={<PaletteIcon />}
                          onClick={() => setIsEditingColor(true)}
                          size="small"
                        >
                          Change
                        </Button>
                      </Stack>
                    )}
                  </Box>
                </Stack>
              </Paper>
            )}

            {/* Game Settings (Host Only) */}
            {isHost && !lobby.isGameStarted && (
              <Paper elevation={8} sx={{ p: 3, borderRadius: 3 }}>
                <Typography variant="h6" gutterBottom>
                  Game Settings
                </Typography>
                {isEditingSettings ? (
                  <Stack spacing={3}>
                    <FormControl fullWidth>
                      <InputLabel>Total Time (minutes)</InputLabel>
                      <Select
                        value={gameSettings.totalTimeMinutes}
                        label="Total Time (minutes)"
                        onChange={(e) => setGameSettings({
                          ...gameSettings,
                          totalTimeMinutes: parseInt(e.target.value as string)
                        })}
                      >
                        {Array.from({ length: 60 }, (_, i) => i + 1).map((num) => (
                          <MenuItem key={num} value={num}>
                            {num} minutes
                          </MenuItem>
                        ))}
                      </Select>
                    </FormControl>
                    <FormControl fullWidth>
                      <InputLabel>Time Increment (seconds)</InputLabel>
                      <Select
                        value={gameSettings.timeIncrementSeconds}
                        label="Time Increment (seconds)"
                        onChange={(e) => setGameSettings({
                          ...gameSettings,
                          timeIncrementSeconds: parseInt(e.target.value as string)
                        })}
                      >
                        {[0, 5, 10, 15, 30, 45, 60, 90, 120, 180, 300].map((num) => (
                          <MenuItem key={num} value={num}>
                            {num} seconds
                          </MenuItem>
                        ))}
                      </Select>
                    </FormControl>
                    <Stack direction="row" spacing={1}>
                      <Button
                        variant="contained"
                        color="success"
                        startIcon={<SaveIcon />}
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
                        size="small"
                      >
                        Save
                      </Button>
                      <Button
                        variant="outlined"
                        startIcon={<CancelIcon />}
                        onClick={() => {
                          setIsEditingSettings(false);
                          setGameSettings({
                            totalTimeMinutes: lobby.totalTimeMinutes,
                            timeIncrementSeconds: lobby.timeIncrementSeconds
                          });
                        }}
                        size="small"
                      >
                        Cancel
                      </Button>
                    </Stack>
                  </Stack>
                ) : (
                  <Stack spacing={3}>
                    <Box>
                      <Typography variant="subtitle2" color="text.secondary">
                        Total Time
                      </Typography>
                      <Typography variant="h6">
                        {lobby.totalTimeMinutes} minutes
                      </Typography>
                    </Box>
                    <Box>
                      <Typography variant="subtitle2" color="text.secondary">
                        Time Increment
                      </Typography>
                      <Typography variant="h6">
                        {lobby.timeIncrementSeconds} seconds
                      </Typography>
                    </Box>
                    <Button
                      variant="outlined"
                      startIcon={<SettingsIcon />}
                      onClick={() => setIsEditingSettings(true)}
                      fullWidth
                    >
                      Edit Settings
                    </Button>
                  </Stack>
                )}
              </Paper>
            )}
          </Stack>
        </Grid>
      </Grid>
    </Container>
  );
};

export default LobbyPage;
