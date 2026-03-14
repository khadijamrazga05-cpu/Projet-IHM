package cinema.model;

/**
 * Modèle représentant une salle de cinéma
 */
public class Salle {
    private int id;
    private String nom;
    private int capacite;
    private String type; // 2D, 3D, IMAX

    public Salle() {}

    public Salle(int id, String nom, int capacite, String type) {
        this.id = id;
        this.nom = nom;
        this.capacite = capacite;
        this.type = type;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    @Override
    public String toString() { return nom + " (" + type + ")"; }
}