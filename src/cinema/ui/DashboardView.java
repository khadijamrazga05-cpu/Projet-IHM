package cinema.ui;

import cinema.controller.CinemaService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Vue du tableau de bord principal
 * Affiche les statistiques générales du cinéma
 */
public class DashboardView extends BaseView {

    public DashboardView(CinemaService service) {
        super(service);
    }

    @Override
    protected void initialiserVue() {
        VBox content = new VBox(25);
        content.setPadding(new Insets(10));

        // En-tête
        VBox header = creerHeader();

        // Cartes statistiques
        GridPane statsGrid = creerCarteStats();

        // Section activité récente
        VBox activite = creerSectionActivite();

        content.getChildren().addAll(header, statsGrid, activite);
        this.setCenter(content);
    }

    private VBox creerHeader() {
        VBox header = new VBox(5);

        Label titre = new Label("🎬 Tableau de Bord");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
        titre.setStyle("-fx-text-fill: white;");

        Label sousTitre = new Label("Bienvenue dans votre espace de gestion Cinema");
        sousTitre.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 14px;");

        // Ligne décorative
        Region ligne = new Region();
        ligne.setStyle("-fx-background-color: " + VIOLET + "; -fx-min-height: 3; -fx-max-height: 3; -fx-background-radius: 2;");
        ligne.setMaxWidth(100);

        header.getChildren().addAll(titre, sousTitre, ligne);
        return header;
    }

    private GridPane creerCarteStats() {
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(10, 0, 0, 0));

        // Colonne constraints
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            grid.getColumnConstraints().add(col);
        }

        grid.add(creerCarteStatistique("👥", "Clients", String.valueOf(service.getNombreClientsTotal()), "#7c3aed"), 0, 0);
        grid.add(creerCarteStatistique("🎞️", "Films", String.valueOf(service.getNombreFilmsTotal()), "#2563eb"), 1, 0);
        grid.add(creerCarteStatistique("🎭", "Séances", String.valueOf(service.getNombreSeancesTotal()), "#059669"), 2, 0);
        grid.add(creerCarteStatistique("💰", "Revenu Total", String.format("%.0f MAD", service.getRevenuTotal()), "#d97706"), 3, 0);

        return grid;
    }

    private VBox creerCarteStatistique(String icone, String label, String valeur, String couleur) {
        VBox carte = new VBox(12);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setStyle(getStyleCarte());
        carte.setPadding(new Insets(20));

        HBox iconRow = new HBox(10);
        iconRow.setAlignment(Pos.CENTER_LEFT);

        Label iconeLabel = new Label(icone);
        iconeLabel.setFont(Font.font(28));
        iconeLabel.setStyle("-fx-background-color: " + couleur + "33;" +
                           "-fx-background-radius: 10;" +
                           "-fx-padding: 8 12;");

        iconRow.getChildren().add(iconeLabel);

        Label valeurLabel = new Label(valeur);
        valeurLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        valeurLabel.setStyle("-fx-text-fill: white;");

        Label labelLabel = new Label(label);
        labelLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 13px;");

        // Barre colorée en bas
        Region barre = new Region();
        barre.setStyle("-fx-background-color: " + couleur + "; -fx-min-height: 3; -fx-background-radius: 2;");
        barre.setMaxWidth(40);

        carte.getChildren().addAll(iconRow, valeurLabel, labelLabel, barre);

        // Effet hover
        carte.setOnMouseEntered(e -> carte.setStyle(getStyleCarte() +
                "-fx-effect: dropshadow(gaussian, rgba(124,58,237,0.4), 20, 0, 0, 6);" +
                "-fx-border-color: " + couleur + ";"));
        carte.setOnMouseExited(e -> carte.setStyle(getStyleCarte()));

        return carte;
    }

    private VBox creerSectionActivite() {
        VBox section = new VBox(15);
        section.setStyle(getStyleCarte());

        HBox headerSection = new HBox();
        headerSection.setAlignment(Pos.CENTER_LEFT);

        Label titre = new Label("📊 Résumé des Réservations");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        titre.setStyle("-fx-text-fill: white;");

        headerSection.getChildren().add(titre);

        // Mini statistiques
        HBox miniStats = new HBox(30);
        miniStats.setAlignment(Pos.CENTER_LEFT);
        miniStats.setPadding(new Insets(15, 0, 0, 0));

        miniStats.getChildren().addAll(
            creerMiniStat("Réservations Totales", String.valueOf(service.getNombreReservationsTotal()), "#7c3aed"),
            creerMiniStat("Salles Disponibles", String.valueOf(service.getSalles().size()), "#059669"),
            creerMiniStat("Films à l'Affiche", String.valueOf(service.getFilms().size()), "#2563eb")
        );

        section.getChildren().addAll(headerSection, miniStats);
        return section;
    }

    private VBox creerMiniStat(String label, String valeur, String couleur) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-background-color: " + couleur + "22;" +
                    "-fx-border-color: " + couleur + "44;" +
                    "-fx-border-width: 1;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-radius: 8;" +
                    "-fx-padding: 12 20;");

        Label v = new Label(valeur);
        v.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        v.setStyle("-fx-text-fill: " + couleur + ";");

        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 12px;");

        box.getChildren().addAll(v, l);
        return box;
    }

    @Override
    public void rafraichir() {
        initialiserVue();
    }
}