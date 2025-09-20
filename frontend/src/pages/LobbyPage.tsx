import React from 'react';
import { useParams } from 'react-router-dom';

const LobbyPage: React.FC = () => {
  const { lobbyId } = useParams<{ lobbyId: string }>();

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-900 to-purple-900 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-2xl p-8 w-full max-w-4xl">
        <h1 className="text-3xl font-bold text-center text-gray-800 mb-8">
          Lobby: {lobbyId}
        </h1>
        <p className="text-center text-gray-600">
          Lobby functionality coming soon...
        </p>
        <div className="mt-8 text-center">
          <button
            onClick={() => window.history.back()}
            className="px-6 py-2 bg-gray-600 text-white rounded-md hover:bg-gray-700 transition-colors"
          >
            Back to Main Page
          </button>
        </div>
      </div>
    </div>
  );
};

export default LobbyPage;
