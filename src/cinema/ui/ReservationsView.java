package cinema.ui;

import cinema.controller.CinemaService;
import cinema.interfaces.Imprimable;
import cinema.interfaces.Reservable;
import cinema.model.Client;
import cinema.model.Reservation;
import cinema.model.Seance;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Vue de gestion des réservations avec impression de tickets.
 * Implémente Reservable (interface obligatoire).
 */
public class ReservationsView extends BaseView implements Reservable {

    private TableView<Reservation> tableReservations;
    private ComboBox<Client>  cbClient;
    private ComboBox<Seance>  cbSeance;
    private Spinner<Integer>  spPlaces;
    private TextField         txtSieges;

    public ReservationsView(CinemaService service) {
        super(service);
    }

    @Override
    protected void initialiserVue() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(10, 0, 0, 0));

        Label titre = new Label("🎫 Gestion des Réservations");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titre.setStyle("-fx-text-fill: white;");
        Label sous = new Label("Réservez des places et imprimez les tickets");
        sous.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px;");

        HBox corps = new HBox(20);
        VBox form  = creerFormulaire();
        VBox table = creerTable();
        HBox.setHgrow(table, Priority.ALWAYS);
        corps.getChildren().addAll(form, table);

        content.getChildren().addAll(titre, sous, corps);
        this.setCenter(content);
        charger();
    }

    // ── Formulaire ─────────────────────────────────────────────────────────

    private VBox creerFormulaire() {
        VBox form = new VBox(10);
        form.setStyle(getStyleCarte());
        form.setMinWidth(280);
        form.setMaxWidth(300);

        Label t = new Label("🎟️ Nouvelle Réservation");
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        t.setStyle("-fx-text-fill: white;");

        cbClient = new ComboBox<>();
        cbClient.setItems(FXCollections.observableArrayList(service.getClients()));
        cbClient.setPromptText("Sélectionner un client...");
        cbClient.setStyle(getStyleChamp());
        cbClient.setMaxWidth(Double.MAX_VALUE);

        cbSeance = new ComboBox<>();
        cbSeance.setItems(FXCollections.observableArrayList(service.getSeances()));
        cbSeance.setPromptText("Sélectionner une séance...");
        cbSeance.setStyle(getStyleChamp());
        cbSeance.setMaxWidth(Double.MAX_VALUE);

        spPlaces = new Spinner<>(1, 20, 1);
        spPlaces.setStyle(getStyleChamp());
        spPlaces.setMaxWidth(Double.MAX_VALUE);

        txtSieges = new TextField();
        txtSieges.setPromptText("ex: A1, A2, A3");
        txtSieges.setStyle(getStyleChamp());

        Button btnReserver = new Button("🎫 Confirmer la Réservation");
        btnReserver.setStyle(getStyleBtnPrimaire());
        btnReserver.setMaxWidth(Double.MAX_VALUE);
        btnReserver.setOnAction(e -> effectuerReservation());

        form.getChildren().addAll(t,
            lbl("Client *"),           cbClient,
            lbl("Séance *"),           cbSeance,
            lbl("Nombre de places"),   spPlaces,
            lbl("Sièges (optionnel)"), txtSieges,
            btnReserver
        );
        return form;
    }

    // ── Table ──────────────────────────────────────────────────────────────

    private VBox creerTable() {
        VBox section = new VBox(15);
        section.setStyle(getStyleCarte());
        VBox.setVgrow(section, Priority.ALWAYS);

        HBox h = new HBox(10);
        h.setAlignment(Pos.CENTER_LEFT);
        Label t = new Label("Liste des Réservations");
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        t.setStyle("-fx-text-fill: white;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Button btnTicket = new Button("🖨 Imprimer Ticket");
        btnTicket.setStyle(getStyleBtnPrimaire());
        btnTicket.setOnAction(e -> imprimerTicket());

        Button btnAnnuler = new Button("✕ Annuler");
        btnAnnuler.setStyle(getStyleBtnDanger());
        btnAnnuler.setOnAction(e -> annulerReservationSelectionnee());

        h.getChildren().addAll(t, sp, btnTicket, btnAnnuler);

        tableReservations = new TableView<>();
        tableReservations.setStyle("-fx-background-color: #12121a; -fx-border-color: #2d1b69;"
            + "-fx-border-radius: 8; -fx-background-radius: 8;");
        tableReservations.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tableReservations, Priority.ALWAYS);

        TableColumn<Reservation, String>  colTicket  = col("N° Ticket",   "numeroTicket");
        TableColumn<Reservation, String>  colClient  = col("Client",      "nomClient");
        TableColumn<Reservation, String>  colFilm    = col("Film",        "titreFilm");
        TableColumn<Reservation, String>  colDate    = col("Séance",      "dateSeance");
        TableColumn<Reservation, String>  colSiege   = col("Siège(s)",    "siege");
        TableColumn<Reservation, String>  colPrix    = col("Prix Total",  "prixFormate");
        TableColumn<Reservation, String>  colStatut  = col("Statut",      "statut");

        // Couleur statut
        colStatut.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item);
                    setStyle("CONFIRMEE".equals(item)
                        ? "-fx-text-fill: #6ee7b7; -fx-font-weight: bold;"
                        : "-fx-text-fill: #fca5a5; -fx-font-weight: bold;");
                }
            }
        });

        tableReservations.getColumns().addAll(colTicket, colClient, colFilm, colDate, colSiege, colPrix, colStatut);
        section.getChildren().addAll(h, tableReservations);
        return section;
    }

    // ── Interface Reservable ───────────────────────────────────────────────

    @Override
    public boolean estDisponible(int nombrePlaces) {
        Seance s = cbSeance.getValue();
        return s != null && s.getPlacesDisponibles() >= nombrePlaces;
    }

    @Override
    public void reserver(int nombrePlaces) { effectuerReservation(); }

    @Override
    public void annulerReservation(int nombrePlaces) { annulerReservationSelectionnee(); }

    @Override
    public int getPlacesDisponibles() {
        Seance s = cbSeance.getValue();
        return s != null ? s.getPlacesDisponibles() : 0;
    }

    // ── Logique ────────────────────────────────────────────────────────────

    private void effectuerReservation() {
        Client client = cbClient.getValue();
        Seance seance = cbSeance.getValue();
        int    places = spPlaces.getValue();
        String sieges = txtSieges.getText().trim();

        if (client == null || seance == null) {
            alerte("Erreur", "Veuillez sélectionner un client et une séance");
            return;
        }
        if (!estDisponible(places)) {
            alerte("Complet", "Pas assez de places ! Disponibles : " + getPlacesDisponibles());
            return;
        }

        try {
            Reservation r = service.ajouterReservation(client, seance, places,
                                                        sieges.isEmpty() ? "Auto" : sieges);
            charger();
            afficherFenetreTicket(r, false);
        } catch (Exception ex) {
            alerte("Erreur", ex.getMessage());
        }
    }

    private void annulerReservationSelectionnee() {
        Reservation r = tableReservations.getSelectionModel().getSelectedItem();
        if (r == null) { alerte("Attention", "Sélectionnez une réservation"); return; }
        if ("ANNULEE".equals(r.getStatut())) { alerte("Info", "Déjà annulée"); return; }

        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
            "Annuler la réservation " + r.getNumeroTicket() + " ?", ButtonType.YES, ButtonType.NO);
        c.setHeaderText(null); c.setTitle("Annulation");
        c.getDialogPane().setStyle("-fx-background-color: #1a1a2e;"
            + "-fx-border-color: #dc2626; -fx-border-width: 2;");
        c.showAndWait().ifPresent(b -> {
            if (b == ButtonType.YES) { service.annulerReservation(r.getId()); charger(); }
        });
    }

    private void imprimerTicket() {
        Reservation r = tableReservations.getSelectionModel().getSelectedItem();
        if (r == null) { alerte("Attention", "Sélectionnez une réservation"); return; }
        afficherFenetreTicket(r, true);
    }

    // ── Fenêtre ticket ─────────────────────────────────────────────────────

    private void afficherFenetreTicket(Reservation r, boolean modePrint) {

        // Classe anonyme implémentant Imprimable
        Imprimable ticket = new Imprimable() {
            @Override
            public void imprimer() {
                PrinterJob job = PrinterJob.createPrinterJob();
                if (job != null && job.showPrintDialog(null)) {
                    VBox node = construireVisuelTicket(r);
                    new Scene(node); // attacher à une scène pour le rendu
                    if (job.printPage(node)) job.endJob();
                }
            }
            @Override
            public String genererContenuImpression() {
                return "=== TICKET ===\n"
                    + "N°      : " + r.getNumeroTicket() + "\n"
                    + "Client  : " + r.getNomClient()    + "\n"
                    + "Film    : " + r.getTitreFilm()    + "\n"
                    + "Séance  : " + r.getDateSeance()   + "\n"
                    + "Siège   : " + r.getSiege()        + "\n"
                    + "Places  : " + r.getNombrePlaces() + "\n"
                    + "Total   : " + r.getPrixFormate()  + "\n"
                    + "Statut  : " + r.getStatut()       + "\n";
            }
            @Override
            public String getTitreDocument() {
                return "Ticket — " + r.getNumeroTicket();
            }
        };

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("🎫 " + ticket.getTitreDocument());

        VBox root = new VBox(20);
        root.setStyle("-fx-background-color: #0a0a0f; -fx-padding: 30;");
        root.setAlignment(Pos.CENTER);

        Label titreFenetre = new Label(modePrint ? "🖨 Impression du Ticket" : "✅ Réservation Confirmée !");
        titreFenetre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        titreFenetre.setStyle("-fx-text-fill: " + (modePrint ? "white" : "#6ee7b7") + ";");

        VBox visuelTicket = construireVisuelTicket(r);

        HBox btns = new HBox(15);
        btns.setAlignment(Pos.CENTER);

        Button btnPrint = new Button("🖨 Imprimer");
        btnPrint.setStyle(getStyleBtnPrimaire() + " -fx-font-size: 14px; -fx-padding: 12 25;");
        btnPrint.setOnAction(e -> ticket.imprimer());

        Button btnFermer = new Button("✕ Fermer");
        btnFermer.setStyle("-fx-background-color: transparent; -fx-text-fill: #9ca3af;"
            + "-fx-border-color: #2d1b69; -fx-border-width: 1;"
            + "-fx-padding: 12 25; -fx-background-radius: 8; -fx-border-radius: 8; -fx-cursor: hand;");
        btnFermer.setOnAction(e -> stage.close());

        btns.getChildren().addAll(btnPrint, btnFermer);
        root.getChildren().addAll(titreFenetre, visuelTicket, btns);

        stage.setScene(new Scene(root, 480, 660));
        stage.showAndWait();
    }

    /** Construit visuellement le ticket (en-tête violet, corps blanc, pied sombre). */
    private VBox construireVisuelTicket(Reservation r) {
        VBox ticket = new VBox(0);
        ticket.setMaxWidth(420);
        ticket.setMinWidth(380);
        ticket.setStyle("-fx-effect: dropshadow(gaussian, rgba(124,58,237,0.4), 20, 0, 0, 5);");

        // ── En-tête violet ──
        VBox entete = new VBox(4);
        entete.setAlignment(Pos.CENTER);
        entete.setStyle("-fx-background-color: #7c3aed; -fx-padding: 20 25; -fx-background-radius: 12 12 0 0;");

        Label cinemaLbl = new Label("🎬  CINÉMA ÉTOILE");
        cinemaLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        cinemaLbl.setStyle("-fx-text-fill: white;");

        Label billetLbl = new Label("BILLET D'ENTRÉE");
        billetLbl.setStyle("-fx-text-fill: rgba(255,255,255,0.7); -fx-font-size: 11px;");

        entete.getChildren().addAll(cinemaLbl, billetLbl);

        // ── Corps blanc ──
        VBox corps = new VBox(0);
        corps.setStyle("-fx-background-color: white; -fx-padding: 20 25;");

        Label filmTitre = new Label(r.getTitreFilm());
        filmTitre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        filmTitre.setStyle("-fx-text-fill: #1a1a2e;");
        filmTitre.setWrapText(true);
        VBox.setMargin(filmTitre, new Insets(0, 0, 12, 0));

        Label sepTop = new Label("- - - - - - - - - - - - - - - - - - - - - - - - - - - -");
        sepTop.setStyle("-fx-text-fill: #d1d5db; -fx-font-size: 10px;");
        VBox.setMargin(sepTop, new Insets(0, 0, 8, 0));

        corps.getChildren().addAll(filmTitre, sepTop,
            ligneInfo("📅 Date & Heure",  r.getDateSeance()),
            ligneInfo("🏛  Salle",         r.getSeance() != null ? r.getSeance().getNomSalle() : "-"),
            ligneInfo("💺 Siège(s)",       r.getSiege()),
            ligneInfo("🎫 Places",         String.valueOf(r.getNombrePlaces()))
        );

        Label sepMid = new Label("- - - - - - - - - - - - - - - - - - - - - - - - - - - -");
        sepMid.setStyle("-fx-text-fill: #d1d5db; -fx-font-size: 10px;");
        VBox.setMargin(sepMid, new Insets(8, 0, 8, 0));
        corps.getChildren().add(sepMid);

        corps.getChildren().add(ligneInfo("👤 Client", r.getNomClient()));

        HBox prixBox = new HBox();
        prixBox.setPadding(new Insets(10, 0, 0, 0));
        Label prixLbl = new Label("TOTAL : ");
        prixLbl.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label prixVal = new Label(r.getPrixFormate());
        prixVal.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        prixVal.setStyle("-fx-text-fill: #7c3aed;");
        prixBox.getChildren().addAll(prixLbl, prixVal);
        corps.getChildren().add(prixBox);

        // ── Pied code-barre ──
        VBox pied = new VBox(6);
        pied.setAlignment(Pos.CENTER);
        pied.setStyle("-fx-background-color: #f3f4f6; -fx-padding: 12 25;");

        Label numLbl = new Label(r.getNumeroTicket());
        numLbl.setFont(Font.font("Courier New", FontWeight.BOLD, 17));
        numLbl.setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: white;"
            + "-fx-padding: 7 18; -fx-background-radius: 6;");

        Label barres = new Label("▌▌▌ ▌▌ ▌▌▌▌ ▌ ▌▌▌ ▌▌ ▌▌▌▌ ▌ ▌▌");
        barres.setStyle("-fx-text-fill: #1a1a2e; -fx-font-size: 13px;");

        Label statutLbl = new Label("● " + r.getStatut());
        statutLbl.setStyle("CONFIRMEE".equals(r.getStatut())
            ? "-fx-text-fill: #059669; -fx-font-weight: bold;"
            : "-fx-text-fill: #dc2626; -fx-font-weight: bold;");

        pied.getChildren().addAll(numLbl, barres, statutLbl);

        // ── Footer sombre ──
        VBox footer = new VBox(3);
        footer.setAlignment(Pos.CENTER);
        footer.setStyle("-fx-background-color: #1a1a2e; -fx-padding: 10 25; -fx-background-radius: 0 0 12 12;");
        Label footerTxt = new Label("Merci de votre visite • cinema-etoile.ma");
        footerTxt.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11px;");
        Label dateLbl = new Label("Réservé le : " + r.getDateReservationFormatee());
        dateLbl.setStyle("-fx-text-fill: #4b5563; -fx-font-size: 10px;");
        footer.getChildren().addAll(footerTxt, dateLbl);

        ticket.getChildren().addAll(entete, corps, pied, footer);
        return ticket;
    }

    private HBox ligneInfo(String label, String valeur) {
        HBox ligne = new HBox(10);
        ligne.setPadding(new Insets(4, 0, 4, 0));
        ligne.setAlignment(Pos.CENTER_LEFT);

        Label lblLabel = new Label(label);
        lblLabel.setMinWidth(130);
        lblLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 12px;");

        Label lblVal = new Label(valeur != null ? valeur : "-");
        lblVal.setStyle("-fx-text-fill: #1a1a2e; -fx-font-size: 13px; -fx-font-weight: bold;");
        lblVal.setWrapText(true);

        ligne.getChildren().addAll(lblLabel, lblVal);
        return ligne;
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private <T> TableColumn<Reservation, T> col(String titre, String prop) {
        TableColumn<Reservation, T> c = new TableColumn<>(titre);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }

    private Label lbl(String texte) {
        Label l = new Label(texte);
        l.setStyle(getStyleLabel());
        return l;
    }

    private void alerte(String t, String m) {
        Alert a = new Alert(Alert.AlertType.WARNING, m, ButtonType.OK);
        a.setTitle(t); a.setHeaderText(null);
        a.getDialogPane().setStyle("-fx-background-color: #1a1a2e;"
            + "-fx-border-color: #7c3aed; -fx-border-width: 2;");
        a.showAndWait();
    }

    private void charger() {
        tableReservations.setItems(FXCollections.observableArrayList(service.getReservations()));
    }

    @Override
    public void rafraichir() { charger(); }
}