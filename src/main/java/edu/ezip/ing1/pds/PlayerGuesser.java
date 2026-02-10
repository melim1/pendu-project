package edu.ezip.ing1.pds;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;


public class PlayerGuesser {
    private static final int GAMEMASTER_PORT = 2025;

    private final String gameMasterIP;
    private final String playerDisplayIP;
    private final int playerDisplayPort;

    public PlayerGuesser(String gameMasterIP, String playerDisplayIP, int playerDisplayPort) {
        this.gameMasterIP = gameMasterIP;
        this.playerDisplayIP = playerDisplayIP;
        this.playerDisplayPort = playerDisplayPort;
    }

    /**
     * Envoie un message HELLO au GameMaster
     */
    private void sendHelloMessage() {
        HelloMessage helloMsg = new HelloMessage(playerDisplayIP, playerDisplayPort);

        try (Socket socket = new Socket(gameMasterIP, GAMEMASTER_PORT)) {
            helloMsg.sendTo(socket);
            System.out.println("Message HELLO envoyé au GameMaster");
        } catch (IOException e) {
            System.err.println("Erreur lors de l'envoi du message HELLO: " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Envoie un message GUESS avec la lettre proposée
     */
    private boolean sendGuessMessage(char letter) {
        GuessMessage guessMsg = new GuessMessage(letter);

        if (!guessMsg.validate()) {
            System.err.println("Lettre invalide: " + letter);
            return false;
        }

        try (Socket socket = new Socket(gameMasterIP, GAMEMASTER_PORT)) {
            guessMsg.sendTo(socket);
            System.out.println("Lettre '" + letter + "' envoyée au GameMaster");
            return true;
        } catch (IOException e) {
            System.err.println("Erreur lors de l'envoi du message GUESS: " + e.getMessage());
            return false;
        }
    }

    /**
     * Lit l'entrée utilisateur et valide qu'elle contient une seule lettre
     */
    private char readUserInput(BufferedReader reader) throws IOException {
        String line = reader.readLine();

        if (line == null) {
            return '_'; // EOF, terminer le programme
        }

        line = line.trim();

        if (line.length() != 1) {
            throw new IllegalArgumentException("Vous devez entrer exactement une lettre");
        }

        return line.charAt(0);
    }

    /**
     * Démarre le PlayerGuesser
     */
    public void start() {
        // Envoyer le message HELLO au démarrage
        sendHelloMessage();

        System.out.println("\nEntrez une lettre à proposer (ou '_' pour quitter):");

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            while (true) {
                System.out.print("> ");

                try {
                    char letter = readUserInput(reader);

                    // Vérifier si l'utilisateur veut quitter
                    if (letter == '_') {
                        System.out.println("Fin du programme PlayerGuesser");
                        break;
                    }

                    // Vérifier que c'est une lettre minuscule
                    if (letter < 'a' || letter > 'z') {
                        System.err.println("Erreur: Vous devez entrer une lettre minuscule (a-z)");
                        continue;
                    }

                    // Envoyer la proposition
                    sendGuessMessage(letter);

                } catch (IllegalArgumentException e) {
                    System.err.println("Erreur: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors de la lecture de l'entrée standard: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Usage: java PlayerGuesser <ip_gamemaster> <ip_playerdisplay> <port_playerdisplay>");
            System.exit(1);
        }

        String gameMasterIP = args[0];
        String playerDisplayIP = args[1];

        try {
            int playerDisplayPort = Integer.parseInt(args[2]);

            if (playerDisplayPort == GAMEMASTER_PORT) {
                System.err.println("Le port du PlayerDisplay ne peut pas être " + GAMEMASTER_PORT);
                System.exit(1);
            }

            PlayerGuesser guesser = new PlayerGuesser(gameMasterIP, playerDisplayIP, playerDisplayPort);
            guesser.start();

        } catch (NumberFormatException e) {
            System.err.println("Le port doit être un nombre entier valide");
            System.exit(1);
        }
    }
}
