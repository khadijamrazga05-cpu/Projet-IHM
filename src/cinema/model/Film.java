package cinema.model;

/**
 * Modèle représentant un film
 */
public class Film {
    private int id;
    private String titre;
    private String genre;
    private int duree; // en minutes
    private String realisateur;
    private String description;
    private double prix;

    public Film() {}

    public Film(int id, String titre, String genre, int duree, String realisateur, double prix) {
        this.id = id;
        this.titre = titre;
        this.genre = genre;
        this.duree = duree;
        this.realisateur = realisateur;
        this.prix = prix;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getDuree() { return duree; }
    public void setDuree(int duree) { this.duree = duree; }

    public String getRealisateur() { return realisateur; }
    public void setRealisateur(String realisateur) { this.realisateur = realisateur; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    public String getDureeFormatee() { return duree + " min"; }

    @Override
    public String toString() { return titre; }
}