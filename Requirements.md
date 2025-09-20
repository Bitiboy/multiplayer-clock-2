# Feature functional requirements

## Features

- Create game lobbies with customizable player limits (2-10 players)
- Join lobbies with a unique 6-character code
- Customize player names and colors
- Real-time updates using WebSocket
- Turn-based gameplay with configurable time settings
- Responsive design for desktop and mobile

## Main Page Requirements

From the main page, there should ba a 'Create Lobby' button.

GIVEN on the main page,
When I click the 'Create Lobby' button,
THEN a lobby is created AND I am added to the lobby as a player with a random name AND I am taken to the page for that lobby.

## Lobby Requirements
When I create a lobby, I become the host.

In the lobby, a seat is a functional location to place a player.

There should always be a minimum of 2 and maximum of 10 seats.

A seat is "open" when unoccupied by a player.

The host is always assigned to seat 1.

The next player to join the lobby, should be assigned to the first available seat.

In lobby, all players should see all seats, including connected players and open seats.

