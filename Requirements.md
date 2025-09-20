# Feature functional requirements

## Features

- Create game lobbies with customizable player limits (2-10 players)
- Join lobbies with a unique 6-character code
- Customize player names and colors
- Real-time updates using WebSocket
- Turn-based gameplay with configurable time settings
- Responsive design for desktop and mobile

## Lobby Requirements
When I create a lobby, I become the host.

In the lobby, a seat is a functional location to place a player.

There should always be a minimum of 2 and maximum of 10 seats.

A seat is "open" when unoccupied by a player.

The host is always assigned to seat 1.

The next player to join the lobby, should be assigned to the first available seat.

AS host,
WHEN I click 'Add Seat'
THEN a new, open, seat is added.

AS host,
GIVEN there is at least 1 open seat AND there are more than 2 seats in the lobby,
THEN the 'Remove Seat' button is enabled.

AS a non-host player,
I do not see 'Remove Seat' or 'Add Seat' buttons.

AS host,
WHEN I click 'Remove Seat'
THEN the last open seat is removed.

All players should see which seat every player is in.

The host alone can see a 'Start Match' button.

### Joining a Lobby
A lobby is "open" if the game has not begun AND there are available seats.
A lobby is "full" if the game has not begun AND there are NO available seats.
When a game is started, the lobby is closed.

A lobby code is valid if the lobby is open.

AS a user on the main page,
GIVEN I have typed a valid lobby code,
WHEN I click 'Join Lobby'
THEN I am assigned the next open seat in the lobby and taken to that lobby's page.

AS a user on the main page,
GIVEN I have typed an invalid lobby code,
WHEN I click 'Join Lobby',
THEN I am presented with an explanatory error message.

### Leaving a Lobby
AS a non-host player,
I WANT to be able to leave the lobby
SO THAT I don't have to play if I change my mind about playing.

AS a lobby host,
I WANT to be able to close the lobby
SO THAT I don't have to play if I change my mind about playing.

AS a lobby host,
I WANT to be able to kick a player from the lobby
SO THAT I can remove players I don't want to play with.

### Names
WHEN a player joins a lobby
THEN he is assigned a random name, which should be a combination of an English adjective and the name of an animal.

### Colours
Each player should be assigned a colour.
Each player must have a different colour.
Players should be allowed to select a different colour from a set of 10 preset colours.

### Game Settings
AS host
I WANT to decide the time settings
SO THAT they will suit the gameplay we want.

The host should be able to set the total amount of time each player gets to play the game.
The host should be able to set the time increment added to a player's at the end of his turn.

## Gameplay Requirements

### Start Game
On the GamePage, show all player clocks.
When the game starts, start player 1's clock.
Make it clear to all players that it is player 1's turn.
