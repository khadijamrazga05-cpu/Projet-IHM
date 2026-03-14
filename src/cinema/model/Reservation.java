package cinema.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Modèle représentant une réservation
 */
public class Reservation {
    private int id;
    private Client client;
    private Seance seance;
    private int nombrePlaces;
    private double prixTotal;
    private LocalDateTime dateReservation;
    private String numeroTicket;
    private String siege;
    private String statut; // CONFIRMEE, ANNULEE

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Reservation() {
        this.dateReservation = LocalDateTime.now();
        this.statut = "CONFIRMEE";
    }

    public Reservation(int id, Client client, Seance seance, int nombrePlaces, String siege) {
        this();
        this.id = id;
        this.client = client;
        this.seance = seance;
        this.nombrePlaces = nombrePlaces;
        this.siege = siege;
        if (seance != null && seance.getFilm() != null) {
            this.prixTotal = seance.getFilm().getPrix() * nombrePlaces;
        }
        this.numeroTicket = genererNumeroTicket();
    }

    private String genererNumeroTicket() {
        return "TCK-" + String.format("%06d", (int)(Math.random() * 999999));
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Seance getSeance() { return seance; }
    public void setSeance(Seance seance) { this.seance = seance; }

    public int getNombrePlaces() { return nombrePlaces; }
    public void setNombrePlaces(int nombrePlaces) { this.nombrePlaces = nombrePlaces; }

    public double getPrixTotal() { return prixTotal; }
    public void setPrixTotal(double prixTotal) { this.prixTotal = prixTotal; }

    /** Alias getMontantTotal() pour compatibilité */
    public double getMontantTotal() { return prixTotal; }

    public LocalDateTime getDateReservation() { return dateReservation; }
    public void setDateReservation(LocalDateTime d) { this.dateReservation = d; }

    public String getNumeroTicket() { return numeroTicket; }
    public void setNumeroTicket(String n) { this.numeroTicket = n; }

    public String getSiege() { return siege; }
    public void setSiege(String siege) { this.siege = siege; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    // Méthodes pratiques pour TableView
    public String getNomClient()  { return client != null ? client.getNomComplet() : ""; }
    public String getTitreFilm()  { return seance != null ? seance.getTitreFilm() : ""; }
    public String getDateSeance() { return seance != null ? seance.getDateHeureFormatee() : ""; }

    public String getDateReservationFormatee() {
        return dateReservation != null ? dateReservation.format(FORMATTER) : "";
    }

    /** Alias getDateFormatee() pour compatibilité */
    public String getDateFormatee() { return getDateReservationFormatee(); }

    public String getPrixFormate() {
        return String.format("%.2f MAD", prixTotal);
    }
}