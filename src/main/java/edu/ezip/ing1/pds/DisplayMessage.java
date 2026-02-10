package edu.ezip.ing1.pds;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
public class DisplayMessage {
    private final String maskedWord;
    private final String proposedLetters;
    private final int errorCount;
    private final GameStatus gameStatus;

    public DisplayMessage(String maskedWord, String proposedLetters, int errorCount, GameStatus gameStatus) {
        this.maskedWord = maskedWord;
        this.proposedLetters = proposedLetters;
        this.errorCount = errorCount;
        this.gameStatus = gameStatus;
    }

    /**
     * Valide le message DISPLAY
     * @return true si le message est valide, false sinon
     */
    public boolean validate() {
        // Le mot masqué ne doit pas être vide
        if (maskedWord == null || maskedWord.isEmpty()) {
            return false;
        }

        // Le nombre d'erreurs doit être dans [0, 8]
        if (errorCount < 0 || errorCount > 8) {
            return false;
        }

        // Le nombre d'erreurs doit être inférieur ou égal au nombre de lettres proposées
        if (proposedLetters != null && !proposedLetters.isEmpty()) {
            int letterCount = proposedLetters.split(" ").length;
            if (errorCount > letterCount) {
                return false;
            }
        }

        // L'état de la partie doit être valide
        if (gameStatus == null) {
            return false;
        }

        return true;
    }

    public String getMaskedWord() {
        return maskedWord;
    }

    public String getProposedLetters() {
        return proposedLetters;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    /**
     * Convertit le message en format texte pour l'envoi
     */
    @Override
    public String toString() {
        return "DISPLAY\n" + maskedWord + "\n" + proposedLetters + "\n" + errorCount + "\n" + gameStatus;
    }

    /**
     * Lit un message DISPLAY depuis une socket
     * @param socket la socket depuis laquelle lire
     * @return le DisplayMessage lu, ou null si le format est invalide
     */
    public static DisplayMessage fromSocket(Socket socket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String messageType = reader.readLine();
            if (messageType == null || !messageType.equals("DISPLAY")) {
                return null;
            }

            String maskedWord = reader.readLine();
            if (maskedWord == null) {
                return null;
            }

            String proposedLetters = reader.readLine();
            if (proposedLetters == null) {
                proposedLetters = "";
            }

            String errorCountStr = reader.readLine();
            if (errorCountStr == null) {
                return null;
            }

            String gameStatusStr = reader.readLine();
            if (gameStatusStr == null) {
                return null;
            }

            try {
                int errorCount = Integer.parseInt(errorCountStr);
                GameStatus gameStatus = GameStatus.valueOf(gameStatusStr);
                return new DisplayMessage(maskedWord, proposedLetters, errorCount, gameStatus);
            } catch (IllegalArgumentException e) {
                return null;
            }
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Envoie le message DISPLAY à travers une socket
     */
    public void sendTo(Socket socket) throws IOException {
        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
        writer.println("DISPLAY");
        writer.println(maskedWord);
        writer.println(proposedLetters);
        writer.println(errorCount);
        writer.println(gameStatus);
    }
}
