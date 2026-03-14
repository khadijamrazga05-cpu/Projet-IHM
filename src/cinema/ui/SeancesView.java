package cinema.ui;

import cinema.controller.CinemaService;
import cinema.model.Film;
import cinema.model.Salle;
import cinema.model.Seance;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/**
 * Vue de gestion des séances.
 */
public class SeancesView extends BaseView {

    private TableView<Seance> tableSeances;
    private ComboBox<Film>  cbFilm;
    private ComboBox<Salle> cbSalle;
    private DatePicker      dpDate;
    private TextField       txtHeure;

    public SeancesView(CinemaService service) {
        super(service);
    }

    @Override
    protected void initialiserVue() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(10, 0, 0, 0));

        Label titre = new Label("🎭 Gestion des Séances");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titre.setStyle("-fx-text-fill: white;");
        Label sous = new Label("Planifiez et gérez les séances");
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
        form.setMinWidth(270);
        form.setMaxWidth(290);

        Label t = new Label("📅 Nouvelle Séance");
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        t.setStyle("-fx-text-fill: white;");

        cbFilm = new ComboBox<>();
        cbFilm.setItems(FXCollections.observableArrayList(service.getFilms()));
        cbFilm.setPromptText("Choisir un film...");
        cbFilm.setStyle(getStyleChamp());
        cbFilm.setMaxWidth(Double.MAX_VALUE);

        cbSalle = new ComboBox<>();
        cbSalle.setItems(FXCollections.observableArrayList(service.getSalles()));
        cbSalle.setPromptText("Choisir une salle...");
        cbSalle.setStyle(getStyleChamp());
        cbSalle.setMaxWidth(Double.MAX_VALUE);

        dpDate = new DatePicker(LocalDate.now().plusDays(1));
        dpDate.setStyle(getStyleChamp());
        dpDate.setMaxWidth(Double.MAX_VALUE);

        txtHeure = new TextField("20:00");
        txtHeure.setPromptText("HH:MM");
        txtHeure.setStyle(getStyleChamp());

        Button btnAjouter = new Button("✓ Créer la Séance");
        btnAjouter.setStyle(getStyleBtnPrimaire());
        btnAjouter.setMaxWidth(Double.MAX_VALUE);
        btnAjouter.setOnAction(e -> ajouter());

        form.getChildren().addAll(t,
            lbl("Film *"),       cbFilm,
            lbl("Salle *"),      cbSalle,
            lbl("Date *"),       dpDate,
            lbl("Heure (HH:MM)"), txtHeure,
            btnAjouter
        );
        return form;
    }

    // ── Table ──────────────────────────────────────────────────────────────

    private VBox creerTable() {
        VBox section = new VBox(15);
        section.setStyle(getStyleCarte());
        VBox.setVgrow(section, Priority.ALWAYS);

        HBox h = new HBox();
        h.setAlignment(Pos.CENTER_LEFT);
        Label t = new Label("Programme des Séances");
        t.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        t.setStyle("-fx-text-fill: white;");
        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button btnDel = new Button("🗑 Supprimer");
        btnDel.setStyle(getStyleBtnDanger());
        btnDel.setOnAction(e -> supprimer());
        h.getChildren().addAll(t, sp, btnDel);

        tableSeances = new TableView<>();
        tableSeances.setStyle("-fx-background-color: #12121a; -fx-border-color: #2d1b69;"
            + "-fx-border-radius: 8; -fx-background-radius: 8;");
        tableSeances.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tableSeances, Priority.ALWAYS);

        TableColumn<Seance, Integer> colId     = col("ID",           "id");                 colId.setMaxWidth(50);
        TableColumn<Seance, String>  colFilm   = col("Film",         "titreFilm");
        TableColumn<Seance, String>  colSalle  = col("Salle",        "nomSalle");
        TableColumn<Seance, String>  colDate   = col("Date & Heure", "dateHeureFormatee");
        TableColumn<Seance, Integer> colPlaces = col("Places dispo", "placesDisponibles");
        TableColumn<Seance, Double>  colPrix   = col("Prix",         "prixBase");

        tableSeances.getColumns().addAll(colId, colFilm, colSalle, colDate, colPlaces, colPrix);

        section.getChildren().addAll(h, tableSeances);
        return section;
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private <T> TableColumn<Seance, T> col(String titre, String prop) {
        TableColumn<Seance, T> c = new TableColumn<>(titre);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        return c;
    }

    private Label lbl(String texte) {
        Label l = new Label(texte);
        l.setStyle(getStyleLabel());
        return l;
    }

    // ── Logique ────────────────────────────────────────────────────────────

    private void charger() {
        tableSeances.setItems(FXCollections.observableArrayList(service.getSeances()));
    }

    private void ajouter() {
        Film  film  = cbFilm.getValue();
        Salle salle = cbSalle.getValue();
        LocalDate date = dpDate.getValue();
        String heureStr = txtHeure.getText().trim();

        if (film == null || salle == null || date == null || heureStr.isEmpty()) {
            alerte("Erreur", "Veuillez remplir tous les champs obligatoires");
            return;
        }

        try {
            LocalTime heure = LocalTime.parse(heureStr);
            service.ajouterSeance(film, salle, LocalDateTime.of(date, heure));
            charger();
        } catch (DateTimeParseException ex) {
            alerte("Erreur", "Format d'heure invalide — utilisez HH:MM (ex: 20:00)");
        }
    }

    private void supprimer() {
        Seance s = tableSeances.getSelectionModel().getSelectedItem();
        if (s == null) { alerte("Attention", "Sélectionnez une séance"); return; }
        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer cette séance ?", ButtonType.YES, ButtonType.NO);
        c.setTitle("Confirmation"); c.setHeaderText(null);
        c.getDialogPane().setStyle("-fx-background-color: #1a1a2e;"
            + "-fx-border-color: #7c3aed; -fx-border-width: 2;");
        c.showAndWait().ifPresent(b -> {
            if (b == ButtonType.YES) { service.supprimerSeance(s.getId()); charger(); }
        });
    }

    private void alerte(String t, String m) {
        Alert a = new Alert(Alert.AlertType.WARNING, m, ButtonType.OK);
        a.setTitle(t); a.setHeaderText(null);
        a.getDialogPane().setStyle("-fx-background-color: #1a1a2e;"
            + "-fx-border-color: #7c3aed; -fx-border-width: 2;");
        a.showAndWait();
    }

    @Override
    public void rafraichir() { charger(); }
}