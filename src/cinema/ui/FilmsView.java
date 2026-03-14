package cinema.ui;

import cinema.controller.CinemaService;
import cinema.model.Film;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Vue de gestion des films
 */
public class FilmsView extends BaseView {

    private TableView<Film> tableFilms;
    private TextField txtTitre, txtGenre, txtDuree, txtRealisateur, txtPrix;
    private Film filmSelectionne;

    public FilmsView(CinemaService service) {
        super(service);
    }

    @Override
    protected void initialiserVue() {
        VBox content = new VBox(20);

        Label titre = new Label("🎞️ Gestion des Films");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titre.setStyle("-fx-text-fill: white;");

        Label sous = new Label("Gérez le catalogue des films");
        sous.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px;");

        HBox corps = new HBox(20);
        VBox formulaire = creerFormulaire();
        VBox tableSection = creerSectionTable();
        HBox.setHgrow(tableSection, Priority.ALWAYS);
        corps.getChildren().addAll(formulaire, tableSection);

        content.getChildren().addAll(titre, sous, corps);
        this.setCenter(content);
        chargerFilms();
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(12);
        form.setStyle(getStyleCarte());
        form.setMinWidth(280);
        form.setMaxWidth(300);

        Label titreForm = new Label("🎬 Ajouter / Modifier");
        titreForm.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        titreForm.setStyle("-fx-text-fill: white;");

        txtTitre = champ("Titre du film");
        txtGenre = champ("Genre (Action, Drame...)");
        txtDuree = champ("Durée (en minutes)");
        txtRealisateur = champ("Réalisateur");
        txtPrix = champ("Prix (MAD)");

        Button btnSave = new Button("✓ Enregistrer");
        btnSave.setStyle(getStyleBtnPrimaire());
        btnSave.setMaxWidth(Double.MAX_VALUE);
        btnSave.setOnAction(e -> enregistrerFilm());

        Button btnClear = new Button("✕ Effacer");
        btnClear.setStyle("-fx-background-color: transparent; -fx-text-fill: #9ca3af;" +
                         "-fx-border-color: #2d1b69; -fx-border-width: 1;" +
                         "-fx-background-radius: 8; -fx-border-radius: 8;" +
                         "-fx-padding: 10 20; -fx-cursor: hand;");
        btnClear.setMaxWidth(Double.MAX_VALUE);
        btnClear.setOnAction(e -> effacer());

        form.getChildren().addAll(titreForm,
            label("Titre *"), txtTitre,
            label("Genre"), txtGenre,
            label("Durée"), txtDuree,
            label("Réalisateur"), txtRealisateur,
            label("Prix (MAD) *"), txtPrix,
            btnSave, btnClear
        );
        return form;
    }

    private VBox creerSectionTable() {
        VBox section = new VBox(15);
        section.setStyle(getStyleCarte());
        VBox.setVgrow(section, Priority.ALWAYS);

        HBox headerTable = new HBox();
        headerTable.setAlignment(Pos.CENTER_LEFT);
        Label titreT = new Label("Catalogue des Films");
        titreT.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        titreT.setStyle("-fx-text-fill: white;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnSuppr = new Button("🗑 Supprimer");
        btnSuppr.setStyle(getStyleBtnDanger());
        btnSuppr.setOnAction(e -> supprimerFilm());
        headerTable.getChildren().addAll(titreT, spacer, btnSuppr);

        tableFilms = new TableView<>();
        tableFilms.setStyle("-fx-background-color: #12121a; -fx-border-color: #2d1b69;" +
                           "-fx-border-radius: 8; -fx-background-radius: 8;");
        tableFilms.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tableFilms, Priority.ALWAYS);

        TableColumn<Film, Integer> colId = col("ID", "id"); colId.setMaxWidth(50);
        TableColumn<Film, String> colTitre = col("Titre", "titre");
        TableColumn<Film, String> colGenre = col("Genre", "genre");
        TableColumn<Film, String> colDuree = col("Durée", "dureeFormatee");
        TableColumn<Film, String> colReal = col("Réalisateur", "realisateur");
        TableColumn<Film, Double> colPrix = col("Prix", "prix");

        tableFilms.getColumns().addAll(colId, colTitre, colGenre, colDuree, colReal, colPrix);
        tableFilms.getSelectionModel().selectedItemProperty().addListener((o, ov, nv) -> {
            if (nv != null) { filmSelectionne = nv; remplir(nv); }
        });

        section.getChildren().addAll(headerTable, tableFilms);
        return section;
    }

    private <T> TableColumn<Film, T> col(String titre, String propriete) {
        TableColumn<Film, T> c = new TableColumn<>(titre);
        c.setCellValueFactory(new PropertyValueFactory<>(propriete));
        return c;
    }

    private TextField champ(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #12121a; -fx-text-fill: white;" +
                   "-fx-prompt-text-fill: #4b5563; -fx-border-color: #2d1b69;" +
                   "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;" +
                   "-fx-padding: 10 12;");
        return tf;
    }

    private Label label(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 12px; -fx-font-weight: bold;");
        return l;
    }

    private void chargerFilms() {
        tableFilms.setItems(FXCollections.observableArrayList(service.getFilms()));
    }

    private void enregistrerFilm() {
        try {
            String titre = txtTitre.getText().trim();
            String genre = txtGenre.getText().trim();
            int duree = txtDuree.getText().isEmpty() ? 90 : Integer.parseInt(txtDuree.getText().trim());
            String real = txtRealisateur.getText().trim();
            double prix = txtPrix.getText().isEmpty() ? 80 : Double.parseDouble(txtPrix.getText().trim());

            if (titre.isEmpty()) { alerte("Erreur", "Le titre est obligatoire"); return; }

            if (filmSelectionne != null) {
                filmSelectionne.setTitre(titre);
                filmSelectionne.setGenre(genre);
                filmSelectionne.setDuree(duree);
                filmSelectionne.setRealisateur(real);
                filmSelectionne.setPrix(prix);
                service.modifierFilm(filmSelectionne);
            } else {
                service.ajouterFilm(titre, genre, duree, real, prix);
            }
            chargerFilms();
            effacer();
        } catch (NumberFormatException ex) {
            alerte("Erreur", "Durée et prix doivent être des nombres valides");
        }
    }

    private void supprimerFilm() {
        Film f = tableFilms.getSelectionModel().getSelectedItem();
        if (f == null) { alerte("Attention", "Sélectionnez un film"); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer \"" + f.getTitre() + "\" ?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer ce film ?");
        confirm.getDialogPane().setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #7c3aed; -fx-border-width: 2;");
        confirm.showAndWait().ifPresent(b -> { if (b == ButtonType.YES) { service.supprimerFilm(f.getId()); chargerFilms(); effacer(); } });
    }

    private void remplir(Film f) {
        txtTitre.setText(f.getTitre());
        txtGenre.setText(f.getGenre());
        txtDuree.setText(String.valueOf(f.getDuree()));
        txtRealisateur.setText(f.getRealisateur());
        txtPrix.setText(String.valueOf(f.getPrix()));
    }

    private void effacer() {
        txtTitre.clear(); txtGenre.clear(); txtDuree.clear();
        txtRealisateur.clear(); txtPrix.clear();
        filmSelectionne = null;
        tableFilms.getSelectionModel().clearSelection();
    }

    private void alerte(String t, String m) {
        Alert a = new Alert(Alert.AlertType.WARNING, m, ButtonType.OK);
        a.setTitle(t); a.setHeaderText(null);
        a.getDialogPane().setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #7c3aed; -fx-border-width: 2;");
        a.showAndWait();
    }

    @Override
    public void rafraichir() { chargerFilms(); }
}