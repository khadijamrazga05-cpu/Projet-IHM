package cinema.controller;

import cinema.model.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service principal gérant toutes les opérations du cinéma
 * Joue le rôle de contrôleur (MVC)
 */
public class CinemaService {

    private List<Client> clients = new ArrayList<>();
    private List<Film> films = new ArrayList<>();
    private List<Salle> salles = new ArrayList<>();
    private List<Seance> seances = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();

    private int nextClientId = 1;
    private int nextFilmId = 1;
    private int nextSalleId = 1;
    private int nextSeanceId = 1;
    private int nextReservationId = 1;

    public CinemaService() {
        initialiserDonneesTest();
    }

    // ===== INITIALISATION DES DONNÉES DE TEST =====
    private void initialiserDonneesTest() {
        // Salles
        Salle s1 = new Salle(nextSalleId++, "Salle 1 - Grand Écran", 150, "2D");
        Salle s2 = new Salle(nextSalleId++, "Salle 2 - 3D Premium", 100, "3D");
        Salle s3 = new Salle(nextSalleId++, "Salle IMAX", 200, "IMAX");
        salles.add(s1); salles.add(s2); salles.add(s3);

        // Films
        Film f1 = new Film(nextFilmId++, "Dune: Partie 2", "Science-Fiction", 166, "Denis Villeneuve", 80.0);
        Film f2 = new Film(nextFilmId++, "Oppenheimer", "Drame historique", 180, "Christopher Nolan", 90.0);
        Film f3 = new Film(nextFilmId++, "Spider-Man: No Way Home", "Action/Super-héros", 148, "Jon Watts", 75.0);
        Film f4 = new Film(nextFilmId++, "Avatar 3", "Science-Fiction", 190, "James Cameron", 100.0);
        films.add(f1); films.add(f2); films.add(f3); films.add(f4);

        // Séances
        seances.add(new Seance(nextSeanceId++, f1, s1, LocalDateTime.now().plusDays(1).withHour(14).withMinute(0)));
        seances.add(new Seance(nextSeanceId++, f1, s2, LocalDateTime.now().plusDays(1).withHour(18).withMinute(30)));
        seances.add(new Seance(nextSeanceId++, f2, s3, LocalDateTime.now().plusDays(2).withHour(20).withMinute(0)));
        seances.add(new Seance(nextSeanceId++, f3, s1, LocalDateTime.now().plusDays(3).withHour(16).withMinute(0)));
        seances.add(new Seance(nextSeanceId++, f4, s3, LocalDateTime.now().plusDays(4).withHour(19).withMinute(0)));

        // Clients
        Client c1 = new Client(nextClientId++, "Benali", "Ahmed", "ahmed.benali@email.com", "0612345678");
        Client c2 = new Client(nextClientId++, "Mouhcine", "Sara", "sara.m@email.com", "0698765432");
        Client c3 = new Client(nextClientId++, "Tazi", "Youssef", "y.tazi@email.com", "0654321987");
        clients.add(c1); clients.add(c2); clients.add(c3);

        // Réservations
        reservations.add(new Reservation(nextReservationId++, c1, seances.get(0), 2, "A1, A2"));
        reservations.add(new Reservation(nextReservationId++, c2, seances.get(2), 1, "C5"));
        reservations.add(new Reservation(nextReservationId++, c3, seances.get(1), 3, "B3, B4, B5"));
    }

    // ===== CLIENTS =====
    public List<Client> getClients() { return new ArrayList<>(clients); }

    public Client ajouterClient(String nom, String prenom, String email, String telephone) {
        Client c = new Client(nextClientId++, nom, prenom, email, telephone);
        clients.add(c);
        return c;
    }

    public void modifierClient(Client client) {
        clients.replaceAll(c -> c.getId() == client.getId() ? client : c);
    }

    public void supprimerClient(int id) {
        clients.removeIf(c -> c.getId() == id);
    }

    public Client rechercherClientParEmail(String email) {
        return clients.stream().filter(c -> c.getEmail().equalsIgnoreCase(email)).findFirst().orElse(null);
    }

    // ===== FILMS =====
    public List<Film> getFilms() { return new ArrayList<>(films); }

    public Film ajouterFilm(String titre, String genre, int duree, String realisateur, double prix) {
        Film f = new Film(nextFilmId++, titre, genre, duree, realisateur, prix);
        films.add(f);
        return f;
    }

    public void modifierFilm(Film film) {
        films.replaceAll(f -> f.getId() == film.getId() ? film : f);
    }

    public void supprimerFilm(int id) {
        films.removeIf(f -> f.getId() == id);
    }

    // ===== SALLES =====
    public List<Salle> getSalles() { return new ArrayList<>(salles); }

    public Salle ajouterSalle(String nom, int capacite, String type) {
        Salle s = new Salle(nextSalleId++, nom, capacite, type);
        salles.add(s);
        return s;
    }

    // ===== SÉANCES =====
    public List<Seance> getSeances() { return new ArrayList<>(seances); }

    public Seance ajouterSeance(Film film, Salle salle, LocalDateTime dateHeure) {
        Seance s = new Seance(nextSeanceId++, film, salle, dateHeure);
        seances.add(s);
        return s;
    }

    public void supprimerSeance(int id) {
        seances.removeIf(s -> s.getId() == id);
    }

    // ===== RÉSERVATIONS =====
    public List<Reservation> getReservations() { return new ArrayList<>(reservations); }

    public Reservation ajouterReservation(Client client, Seance seance, int nombrePlaces, String siege) {
        if (seance.getPlacesDisponibles() < nombrePlaces) {
            throw new IllegalArgumentException("Pas assez de places disponibles !");
        }
        seance.setPlacesDisponibles(seance.getPlacesDisponibles() - nombrePlaces);
        Reservation r = new Reservation(nextReservationId++, client, seance, nombrePlaces, siege);
        reservations.add(r);
        return r;
    }

    public void annulerReservation(int id) {
        Reservation r = reservations.stream().filter(res -> res.getId() == id).findFirst().orElse(null);
        if (r != null) {
            r.setStatut("ANNULEE");
            if (r.getSeance() != null) {
                r.getSeance().setPlacesDisponibles(r.getSeance().getPlacesDisponibles() + r.getNombrePlaces());
            }
        }
    }

    public List<Reservation> getReservationsParClient(int clientId) {
        return reservations.stream()
                .filter(r -> r.getClient() != null && r.getClient().getId() == clientId)
                .collect(Collectors.toList());
    }

    // ===== STATISTIQUES =====
    public int getNombreClientsTotal() { return clients.size(); }
    public int getNombreFilmsTotal() { return films.size(); }
    public int getNombreSeancesTotal() { return seances.size(); }
    public int getNombreReservationsTotal() { return reservations.size(); }

    public double getRevenuTotal() {
        return reservations.stream()
                .filter(r -> "CONFIRMEE".equals(r.getStatut()))
                .mapToDouble(Reservation::getPrixTotal)
                .sum();
    }
}