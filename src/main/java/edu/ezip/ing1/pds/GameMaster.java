package edu.ezip.ing1.pds;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class GameMaster {
    private static final int PORT = 2025;
    private static final int CONNECTION_TIMEOUT = 1000; // 1 seconde

    private final GameState gameState;
    private final KnownDisplays knownDisplays;
    private ServerSocket serverSocket;

    public GameMaster(String secretWord) {
        this.gameState = new GameState(secretWord);
        this.knownDisplays = new KnownDisplays();
    }

    /**
     * Démarre le serveur et traite les connexions
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("GameMaster démarré sur le port " + PORT);
            System.out.println("Mot secret: " + gameState.getSecretWord());
            System.out.println("En attente de connexions...\n");

            while (gameState.getGameStatus() == GameStatus.PLAYING) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    processConnectionFixed(clientSocket);
                } catch (IOException e) {
                    System.err.println("Erreur lors de l'acceptation de connexion: " + e.getMessage());
                }
            }

            System.out.println("\nPartie terminée: " + gameState.getGameStatus());
            System.out.println("Mot secret: " + gameState.getSecretWord());

        } catch (IOException e) {
            System.err.println("Erreur lors du démarrage du serveur: " + e.getMessage());
        } finally {
            stop();
        }
    }

    /**
     * Traite une connexion cliente
     */
    private void processConnectionFixed(Socket clientSocket) {
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String messageType = reader.readLine();

            if (messageType == null) {
                System.err.println("Message vide reçu");
                return;
            }

            if (messageType.equals("HELLO")) {
                handleHelloMessage(reader);
            } else if (messageType.equals("GUESS")) {
                handleGuessMessage(reader);
            } else {
                System.err.println("Type de message inconnu: " + messageType);
            }

        } catch (IOException e) {
            System.err.println("Erreur lors du traitement de la connexion: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                // Ignorer
            }
        }
    }

    /**
     * Traite un message HELLO
     */
    private void handleHelloMessage(BufferedReader reader) {
        try {
            String ip = reader.readLine();
            String portStr = reader.readLine();

            if (ip == null || portStr == null) {
                System.err.println("Message HELLO incomplet");
                return;
            }

            try {
                int port = Integer.parseInt(portStr);
                HelloMessage helloMsg = new HelloMessage(ip, port);

                if (!helloMsg.validate()) {
                    System.err.println("Message HELLO invalide");
                    return;
                }

                knownDisplays.addDisplay(ip, port);
                // Envoyer l'état actuel du jeu au nouveau display
                broadcastGameState();

            } catch (NumberFormatException e) {
                System.err.println("Port invalide dans message HELLO");
            }

        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du message HELLO: " + e.getMessage());
        }
    }

    /**
     * Traite un message GUESS
     */
    private void handleGuessMessage(BufferedReader reader) {
        try {
            String letterStr = reader.readLine();

            if (letterStr == null || letterStr.length() != 1) {
                System.err.println("Message GUESS invalide");
                return;
            }

            char letter = letterStr.charAt(0);
            GuessMessage guessMsg = new GuessMessage(letter);

            if (!guessMsg.validate()) {
                System.err.println("Lettre invalide dans message GUESS: " + letter);
                return;
            }

            // Traiter la proposition
            boolean stateChanged = gameState.processGuess(letter);

            if (stateChanged) {
                System.out.println("Lettre proposée: " + letter);
                System.out.println("Mot masqué: " + gameState.getMaskedWord());
                System.out.println("Erreurs: " + gameState.getErrorCount() + "/8");
                System.out.println("État: " + gameState.getGameStatus() + "\n");

                // Diffuser le nouvel état
                broadcastGameState();
            }

        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture du message GUESS: " + e.getMessage());
        }
    }

    /**
     * Diffuse l'état du jeu à tous les PlayerDisplay enregistrés
     */
    private void broadcastGameState() {
        DisplayMessage displayMsg = new DisplayMessage(
                gameState.getMaskedWord(),
                gameState.getProposedLetters(),
                gameState.getErrorCount(),
                gameState.getGameStatus()
        );

        for (PlayerDisplayInfo display : knownDisplays.getDisplays()) {
            try (Socket socket = new Socket()) {
                socket.connect(new java.net.InetSocketAddress(display.getIp(), display.getPort()), CONNECTION_TIMEOUT);
                displayMsg.sendTo(socket);
            } catch (SocketTimeoutException e) {
                System.err.println("Timeout lors de la connexion à " + display);
            } catch (IOException e) {
                System.err.println("Erreur lors de l'envoi à " + display + ": " + e.getMessage());
            }
        }
    }

    /**
     * Arrête le serveur
     */
    private void stop() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                System.out.println("GameMaster arrêté");
            } catch (IOException e) {
                System.err.println("Erreur lors de l'arrêt du serveur: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java GameMaster <mot_secret>");
            System.exit(1);
        }

        String secretWord = args[0];
        if (secretWord.isEmpty()) {
            System.err.println("Le mot secret ne peut pas être vide");
            System.exit(1);
        }

        GameMaster gameMaster = new GameMaster(secretWord);
        gameMaster.start();
    }
}
