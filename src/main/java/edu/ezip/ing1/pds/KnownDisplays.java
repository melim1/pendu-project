package edu.ezip.ing1.pds;
import java.util.ArrayList;
import java.util.List;

public class KnownDisplays {
    private final List<PlayerDisplayInfo> displays;

    public KnownDisplays() {
        this.displays = new ArrayList<>();
    }

    /**
     * Ajoute un display à la liste s'il n'existe pas déjà
     */
    public void addDisplay(String ip, int port) {
        PlayerDisplayInfo newDisplay = new PlayerDisplayInfo(ip, port);
        if (!displays.contains(newDisplay)) {
            displays.add(newDisplay);
            System.out.println("PlayerDisplay enregistré: " + newDisplay);
        }
    }

    /**
     * Retourne la liste des displays enregistrés
     */
    public List<PlayerDisplayInfo> getDisplays() {
        return new ArrayList<>(displays);
    }

    /**
     * Retourne le nombre de displays enregistrés
     */
    public int size() {
        return displays.size();
    }
}
