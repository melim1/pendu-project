package edu.ezip.ing1.pds;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class GameState {
    private final String secretWord;
    private String maskedWord;
    private final Set<Character> proposedLetters;
    private int errorCount;
    private GameStatus gameStatus;
    private static final int MAX_ERRORS = 8;

    public GameState(String secretWord) {
        this.secretWord = secretWord.toLowerCase();
        this.proposedLetters = new HashSet<>();
        this.errorCount = 0;
        this.gameStatus = GameStatus.PLAYING;
        updateMaskedWord();
    }

    /**
     * Traite une proposition de lettre
     * @param letter la lettre proposée
     * @return true si l'état du jeu a été modifié, false sinon
     */
    public boolean processGuess(char letter) {
        letter = Character.toLowerCase(letter);

        // Vérifier si la lettre a déjà été proposée
        if (proposedLetters.contains(letter)) {
            return false;
        }

        // Ajouter la lettre aux lettres proposées
        proposedLetters.add(letter);

        // Vérifier si la lettre est dans le mot secret
        if (!secretWord.contains(String.valueOf(letter))) {
            errorCount++;
        }

        // Mettre à jour le mot masqué et l'état du jeu
        updateMaskedWord();
        updateGameStatus();

        return true;
    }

    /**
     * Vérifie si une lettre a déjà été proposée
     */
    public boolean isLetterAlreadyProposed(char letter) {
        return proposedLetters.contains(Character.toLowerCase(letter));
    }

    /**
     * Met à jour le mot masqué en fonction des lettres proposées
     */
    private void updateMaskedWord() {
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < secretWord.length(); i++) {
            char c = secretWord.charAt(i);
            if (proposedLetters.contains(c)) {
                masked.append(c);
            } else {
                masked.append("_");
            }
            if (i < secretWord.length() - 1) {
                masked.append(" ");
            }
        }
        this.maskedWord = masked.toString();
    }

    /**
     * Met à jour l'état de la partie (PLAYING, WIN, LOSE)
     */
    private void updateGameStatus() {
        if (errorCount >= MAX_ERRORS) {
            gameStatus = GameStatus.LOSE;
        } else if (!maskedWord.contains("_")) {
            gameStatus = GameStatus.WIN;
        } else {
            gameStatus = GameStatus.PLAYING;
        }
    }

    public String getMaskedWord() {
        return maskedWord;
    }

    /**
     * Retourne les lettres proposées sous forme de chaîne séparée par des espaces
     */
    public String getProposedLetters() {
        return proposedLetters.stream()
                .sorted()
                .map(String::valueOf)
                .collect(Collectors.joining(" "));
    }

    public int getErrorCount() {
        return errorCount;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public String getSecretWord() {
        return secretWord;
    }
}
