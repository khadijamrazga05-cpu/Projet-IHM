package cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Modèle représentant une séance de cinéma
 */
public class Seance {
    private int id;
    private Film film;
    private Salle salle;
    private LocalDateTime dateHeure;
    private int placesDisponibles;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Seance() {}

    public Seance(int id, Film film, Salle salle, LocalDateTime dateHeure) {
        this.id = id;
        this.film = film;
        this.salle = salle;
        this.dateHeure = dateHeure;
        this.placesDisponibles = salle != null ? salle.getCapacite() : 0;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Film getFilm() { return film; }
    public void setFilm(Film film) { this.film = film; }

    public Salle getSalle() { return salle; }
    public void setSalle(Salle salle) { this.salle = salle; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public int getPlacesDisponibles() { return placesDisponibles; }
    public void setPlacesDisponibles(int placesDisponibles) { this.placesDisponibles = placesDisponibles; }

    public String getDateHeureFormatee() {
        return dateHeure != null ? dateHeure.format(FORMATTER) : "";
    }

    public String getTitreFilm() { return film != null ? film.getTitre() : ""; }
    public String getNomSalle() { return salle != null ? salle.getNom() : ""; }

    @Override
    public String toString() {
        return getTitreFilm() + " - " + getDateHeureFormatee();
    }
}