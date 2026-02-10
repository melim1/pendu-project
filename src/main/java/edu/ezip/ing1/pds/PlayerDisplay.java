package edu.ezip.ing1.pds;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Programme PlayerDisplay - reçoit et affiche l'état du jeu
 */
public class PlayerDisplay {
    private static final int GAMEMASTER_PORT = 2025;

    private final int port;
    private ServerSocket serverSocket;

    public PlayerDisplay(int port) {
        this.port = port;
    }

    /**
     * Affiche l'état du jeu reçu
     */
    private void displayGameState(DisplayMessage message) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("ÉTAT DU JEU DU PENDU");
        System.out.println("=".repeat(50));
        System.out.println("Mot: " + message.getMaskedWord());
        System.out.println("Lettres proposées: " + (message.getProposedLetters().isEmpty() ? "aucune" : message.getProposedLetters()));
        System.out.println("Erreurs: " + message.getErrorCount() + "/8");
        System.out.println("État: " + message.getGameStatus());
        System.out.println("=".repeat(50) + "\n");
    }

    /**
     * Reçoit et affiche l'état du jeu
     * @return true si le jeu continue, false si le jeu est terminé
     */
    private boolean receiveAndDisplayState(Socket clientSocket) {
        DisplayMessage message = DisplayMessage.fromSocket(clientSocket);

        if (message == null) {
            System.err.println("Erreur: Message DISPLAY invalide ou mal formé");
            return true; // Continuer à écouter
        }

        if (!message.validate()) {
            System.err.println("Erreur: Message DISPLAY invalide (validation échouée)");
            return true; // Continuer à écouter
        }

        // Afficher l'état du jeu
        displayGameState(message);

        // Vérifier si le jeu est terminé
        if (message.getGameStatus() == GameStatus.WIN) {
            System.out.println("🎉 VICTOIRE ! Vous avez trouvé le mot !");
            return false;
        } else if (message.getGameStatus() == GameStatus.LOSE) {
            System.out.println("💀 DÉFAITE ! Trop d'erreurs...");
            return false;
        }

        return true; // Le jeu continue
    }

    /**
     * Démarre le PlayerDisplay
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("PlayerDisplay démarré sur le port " + port);
            System.out.println("En attente des mises à jour du GameMaster...\n");

            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    boolean continueGame = receiveAndDisplayState(clientSocket);
                    clientSocket.close();

                    if (!continueGame) {
                        break; // Le jeu est terminé
                    }
                } catch (IOException e) {
                    System.err.println("Erreur lors de la réception d'une connexion: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.err.println("Erreur lors du démarrage du serveur: " + e.getMessage());
        } finally {
            stop();
        }
    }

    /**
     * Arrête le serveur
     */
    private void stop() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                System.out.println("\nPlayerDisplay arrêté");
            } catch (IOException e) {
                System.err.println("Erreur lors de l'arrêt du serveur: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java PlayerDisplay <port>");
            System.exit(1);
        }

        try {
            int port = Integer.parseInt(args[0]);

            if (port == GAMEMASTER_PORT) {
                System.err.println("Le port du PlayerDisplay ne peut pas être " + GAMEMASTER_PORT);
                System.exit(1);
            }

            if (port < 1 || port > 65535) {
                System.err.println("Le port doit être entre 1 et 65535");
                System.exit(1);
            }

            PlayerDisplay display = new PlayerDisplay(port);
            display.start();

        } catch (NumberFormatException e) {
            System.err.println("Le port doit être un nombre entier valide");
            System.exit(1);
        }
    }
}

