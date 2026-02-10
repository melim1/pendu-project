package edu.ezip.ing1.pds;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


public class HelloMessage {
    private final String ip;
    private final int port;

    public HelloMessage(String ip, int port) {
        this.ip = ip;
        this.port = port;
    }

    /**
     * Valide le message HELLO
     * @return true si le message est valide, false sinon
     */
    public boolean validate() {
        // L'adresse IP ne doit pas être vide
        if (ip == null || ip.trim().isEmpty()) {
            return false;
        }
        // Le port doit être différent de 2025
        if (port == 2025) {
            return false;
        }
        // Le port doit être dans la plage valide
        if (port < 1 || port > 65535) {
            return false;
        }
        return true;
    }

    public String getIp() {
        return ip;
    }

    public int getPort() {
        return port;
    }

    /**
     * Convertit le message en format texte pour l'envoi
     */
    @Override
    public String toString() {
        return "HELLO\n" + ip + "\n" + port;
    }

    /**
     * Lit un message HELLO depuis une socket
     * @param socket la socket depuis laquelle lire
     * @return le HelloMessage lu, ou null si le format est invalide
     */
    public static HelloMessage fromSocket(Socket socket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String messageType = reader.readLine();
            if (messageType == null || !messageType.equals("HELLO")) {
                return null;
            }

            String ip = reader.readLine();
            if (ip == null) {
                return null;
            }

            String portStr = reader.readLine();
            if (portStr == null) {
                return null;
            }

            try {
                int port = Integer.parseInt(portStr);
                return new HelloMessage(ip, port);
            } catch (NumberFormatException e) {
                return null;
            }
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Envoie le message HELLO à travers une socket
     */
    public void sendTo(Socket socket) throws IOException {
        PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
        writer.println("HELLO");
        writer.println(ip);
        writer.println(port);
    }
}
