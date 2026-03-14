package cinema.ui;

import cinema.controller.CinemaService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application JavaFX — Cinéma Étoile.
 */
public class MainApp extends Application {

    private CinemaService service;
    private BorderPane    mainLayout;

    private static final String DARK_BG    = "#0a0a0f";
    private static final String SIDEBAR_BG = "#12121a";
    private static final String VIOLET     = "#7c3aed";
    private static final String BORDER     = "#2d1b69";
    private static final String TEXT_MUTED = "#6b7280";

    @Override
    public void start(Stage primaryStage) {
        service    = new CinemaService();
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: " + DARK_BG + ";");
        mainLayout.setLeft(creerSidebar());

        // Vue par défaut : Tableau de bord
        afficherVue(new DashboardView(service));

        Scene scene = new Scene(mainLayout, 1200, 750);

        // Chargement du CSS pour le thème violet/noir
        try {
            String cssPath = getClass().getResource("style.css").toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            // CSS optionnel — les styles inline restent actifs
            System.out.println("Info: style.css non chargé, styles inline utilisés.");
        }

        primaryStage.setTitle("🎬 Cinéma Étoile — Système de Gestion");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    // ── Sidebar ────────────────────────────────────────────────────────────

    private VBox creerSidebar() {
        VBox sidebar = new VBox(5);
        sidebar.setStyle(
            "-fx-background-color: " + SIDEBAR_BG + ";"
            + "-fx-border-color: transparent " + BORDER + " transparent transparent;"
            + "-fx-border-width: 0 2 0 0;"
            + "-fx-min-width: 220px; -fx-max-width: 220px;"
        );
        sidebar.setPadding(new Insets(25, 15, 25, 15));

        // Logo
        Label ico = new Label("🎬");
        ico.setFont(Font.font(32));

        Label name = new Label("CinémaÉtoile");
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 17));
        name.setStyle("-fx-text-fill: white;");

        Label sub = new Label("Système de Gestion");
        sub.setStyle("-fx-text-fill: " + VIOLET + "; -fx-font-size: 11px;");

        Region sep = new Region();
        sep.setStyle("-fx-background-color: " + BORDER + "; -fx-min-height: 1; -fx-max-height: 1;");
        VBox.setMargin(sep, new Insets(10, 0, 10, 0));

        sidebar.getChildren().addAll(ico, name, sub, sep);

        // Boutons de navigation
        String[][] menus = {
            {"📊", "Tableau de Bord", "dashboard"},
            {"👥", "Clients",         "clients"},
            {"🎞️", "Films",           "films"},
            {"🎭", "Séances",         "seances"},
            {"🎫", "Réservations",    "reservations"},
        };

        for (String[] m : menus) {
            sidebar.getChildren().add(btnMenu(m[0], m[1], m[2], sidebar));
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label ver = new Label("v1.0 — Projet IHM");
        ver.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 10px;");
        ver.setPadding(new Insets(0, 0, 0, 5));

        sidebar.getChildren().addAll(spacer, ver);
        return sidebar;
    }

    private Button btnMenu(String icone, String texte, String action, VBox sidebar) {
        Button btn = new Button(icone + "  " + texte);
        btn.setFont(Font.font("Segoe UI", 14));
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(styleNormal(false));

        btn.setOnMouseEntered(e -> { if (!isActive(btn)) btn.setStyle(styleNormal(true)); });
        btn.setOnMouseExited(e  -> { if (!isActive(btn)) btn.setStyle(styleNormal(false)); });

        btn.setOnAction(e -> {
            // Réinitialiser tous les boutons
            sidebar.getChildren().stream()
                .filter(n -> n instanceof Button)
                .forEach(n -> { ((Button) n).setUserData(null); ((Button) n).setStyle(styleNormal(false)); });
            // Activer ce bouton
            btn.setUserData("active");
            btn.setStyle(styleActif());
            // Naviguer
            afficherVue(switch (action) {
                case "clients"      -> new ClientsView(service);
                case "films"        -> new FilmsView(service);
                case "seances"      -> new SeancesView(service);
                case "reservations" -> new ReservationsView(service);
                default             -> new DashboardView(service);
            });
        });

        return btn;
    }

    private boolean isActive(Button btn) {
        return "active".equals(btn.getUserData());
    }

    private String styleNormal(boolean hover) {
        return "-fx-background-color: " + (hover ? "#1e1b4b" : "transparent") + ";"
             + "-fx-text-fill: " + (hover ? "white" : "#9ca3af") + ";"
             + "-fx-padding: 12 15; -fx-background-radius: 8; -fx-border-radius: 8;"
             + "-fx-cursor: hand; -fx-alignment: CENTER_LEFT;";
    }

    private String styleActif() {
        return "-fx-background-color: " + VIOLET + ";"
             + "-fx-text-fill: white; -fx-font-weight: bold;"
             + "-fx-padding: 12 15; -fx-background-radius: 8; -fx-border-radius: 8;"
             + "-fx-cursor: hand; -fx-alignment: CENTER_LEFT;"
             + "-fx-effect: dropshadow(gaussian, rgba(124,58,237,0.4), 10, 0, 0, 3);";
    }

    private void afficherVue(BaseView vue) {
        mainLayout.setCenter(vue);
    }

    public static void main(String[] args) {
        launch(args);
    }
}