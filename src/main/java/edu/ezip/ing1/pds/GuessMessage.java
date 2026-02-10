package edu.ezip.ing1.pds;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
public class GuessMessage {
    private final char letter;

    public GuessMessage(char letter) {
        this.letter = letter;
    }

    /**
     * Valide le message GUESS
     * @return true si le message est valide, false sinon
     */
    public boolean validate() {
        // La lettre doit être minuscule ou '_' (pour terminer)
        return (letter >= 'a' && letter <= 'z') || letter == '_';
    }

    public char getLetter() {
        return letter;
    }

    /**
     * Convertit le message en format texte pour l'envoi
     */
    @Override
    public String toString() {
        return "GUESS\n" + letter;
    }

    /**
     * Lit un message GUESS depuis une socket
     * @param socket la socket depuis laquelle lire
     * @return le GuessMessage lu, ou null si le format est invalide
     */
    public static GuessMessage fromSocket(Socket socket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String messageType = reader.readLine();
            if (messageType == null || !messageType.equals("GUESS")) {
                return null;
            }

            String letterStr = reader.readLine();
            if (letterStr == null || letterStr.length() != 1) {
                return null;
            }

            return new GuessMessage(letterStr.charAt(0));
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Envoie le message GUESS à travers une socket
     */
    public void sendTo(Socket socket) throws IOException {
        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
        writer.println("GUESS");
        writer.println(letter);
    }
}
