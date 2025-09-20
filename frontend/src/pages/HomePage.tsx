import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Container,
  Paper,
  Typography,
  TextField,
  Button,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Box,
  Alert,
  Divider,
  Stack,
  CircularProgress,
  Card,
  CardContent,
  CardActions,
  Grid,
  IconButton,
  Tooltip
} from '@mui/material';
import {
  Add as AddIcon,
  Login as LoginIcon,
  Palette as PaletteIcon,
  Group as GroupIcon
} from '@mui/icons-material';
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
    <Container maxWidth="sm" sx={{ py: 4 }}>
      <Paper elevation={8} sx={{ p: 4, borderRadius: 3 }}>
        <Box textAlign="center" mb={4}>
          <Typography variant="h3" component="h1" gutterBottom color="primary" fontWeight="bold">
            Multiplayer Clock
          </Typography>
          <Typography variant="subtitle1" color="text.secondary">
            Create or join a lobby to start playing
          </Typography>
        </Box>

        <Stack spacing={4}>
          {/* Color Selection */}
          <Card variant="outlined">
            <CardContent>
              <Box display="flex" alignItems="center" gap={1} mb={2}>
                <PaletteIcon color="primary" />
                <Typography variant="h6" component="h2">
                  Preferred Color (Optional)
                </Typography>
              </Box>
              <Grid container spacing={1}>
                {PRESET_COLORS.map((color) => (
                  <Grid item key={color}>
                    <Tooltip title={color}>
                      <IconButton
                        onClick={() => setSelectedColor(color)}
                        sx={{
                          width: 40,
                          height: 40,
                          backgroundColor: color,
                          border: selectedColor === color ? 3 : 1,
                          borderColor: selectedColor === color ? 'primary.main' : 'grey.300',
                          '&:hover': {
                            backgroundColor: color,
                            opacity: 0.8,
                          },
                        }}
                        disabled={isLoading}
                      />
                    </Tooltip>
                  </Grid>
                ))}
              </Grid>
              <Typography variant="caption" color="text.secondary" mt={1} display="block">
                A random color will be assigned if this one is taken
              </Typography>
            </CardContent>
          </Card>

          {/* Create Lobby Section */}
          <Card variant="outlined">
            <CardContent>
              <Box display="flex" alignItems="center" gap={1} mb={3}>
                <AddIcon color="primary" />
                <Typography variant="h6" component="h2">
                  Create Lobby
                </Typography>
              </Box>
              
              <FormControl fullWidth margin="normal">
                <InputLabel id="max-seats-label">Player Limit</InputLabel>
                <Select
                  labelId="max-seats-label"
                  value={maxSeats}
                  label="Player Limit"
                  onChange={(e) => setMaxSeats(parseInt(e.target.value as string))}
                  disabled={isLoading}
                >
                  {Array.from({ length: 9 }, (_, i) => i + 2).map((num) => (
                    <MenuItem key={num} value={num}>
                      <Box display="flex" alignItems="center" gap={1}>
                        <GroupIcon fontSize="small" />
                        {num} players
                      </Box>
                    </MenuItem>
                  ))}
                </Select>
              </FormControl>
            </CardContent>
            <CardActions>
              <Button
                fullWidth
                variant="contained"
                size="large"
                onClick={handleCreateLobby}
                disabled={isLoading}
                startIcon={isLoading ? <CircularProgress size={20} /> : <AddIcon />}
                sx={{ mx: 2, mb: 2 }}
              >
                {isLoading ? 'Creating...' : 'Create New Lobby'}
              </Button>
            </CardActions>
            <Box px={2} pb={2}>
              <Typography variant="caption" color="text.secondary" textAlign="center" display="block">
                You'll be assigned a random name automatically
              </Typography>
            </Box>
          </Card>

          <Divider>
            <Typography variant="body2" color="text.secondary">
              OR
            </Typography>
          </Divider>

          {/* Join Lobby Section */}
          <Card variant="outlined">
            <CardContent>
              <Box display="flex" alignItems="center" gap={1} mb={3}>
                <LoginIcon color="primary" />
                <Typography variant="h6" component="h2">
                  Join Lobby
                </Typography>
              </Box>
              
              <Box display="flex" gap={2} alignItems="flex-start">
                <TextField
                  fullWidth
                  label="Lobby Code"
                  placeholder="Enter 6-character code"
                  value={lobbyCode}
                  onChange={(e) => setLobbyCode(e.target.value.toUpperCase())}
                  inputProps={{ maxLength: 6 }}
                  disabled={isLoading}
                  variant="outlined"
                />
                <Button
                  variant="contained"
                  onClick={handleJoinLobby}
                  disabled={isLoading || !lobbyCode.trim()}
                  startIcon={isLoading ? <CircularProgress size={20} /> : <LoginIcon />}
                  sx={{ minWidth: 120 }}
                >
                  {isLoading ? 'Joining...' : 'Join'}
                </Button>
              </Box>
              <Typography variant="caption" color="text.secondary" mt={1} display="block">
                You'll be assigned a random name automatically
              </Typography>
            </CardContent>
          </Card>

          {/* Error Message */}
          {error && (
            <Alert severity="error" sx={{ mt: 2 }}>
              {error}
            </Alert>
          )}
        </Stack>
      </Paper>
    </Container>
  );
};

export default HomePage;
