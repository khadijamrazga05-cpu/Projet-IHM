package cinema.ui;

import cinema.controller.CinemaService;
import javafx.scene.layout.BorderPane;

/**
 * Classe de base abstraite pour toutes les vues.
 * Chaque vue doit étendre cette classe et implémenter
 * initialiserVue() et rafraichir().
 */
public abstract class BaseView extends BorderPane {

    protected CinemaService service;

    // Constantes de couleurs du thème violet/noir/blanc
    protected static final String VIOLET       = "#7c3aed";
    protected static final String VIOLET_DARK  = "#6d28d9";
    protected static final String DARK_BG      = "#0a0a0f";
    protected static final String CARD_BG      = "#1a1a2e";
    protected static final String BORDER_COLOR = "#2d1b69";
    protected static final String TEXT_LIGHT   = "#e5e7eb";
    protected static final String TEXT_MUTED   = "#9ca3af";

    /**
     * Constructeur unique — prend uniquement le service.
     * MainApp appellera simplement : new DashboardView(service)
     */
    public BaseView(CinemaService service) {
        this.service = service;
        this.setStyle("-fx-background-color: " + DARK_BG + ";");
        initialiserVue();
    }

    /** Construit les composants de la vue. */
    protected abstract void initialiserVue();

    /** Recharge les données affichées. */
    public abstract void rafraichir();

    // ── Helpers de style réutilisables ──────────────────────────────────────

    protected String getStyleCarte() {
        return "-fx-background-color: " + CARD_BG + ";"
             + "-fx-background-radius: 12;"
             + "-fx-border-radius: 12;"
             + "-fx-border-color: " + BORDER_COLOR + ";"
             + "-fx-border-width: 1;"
             + "-fx-padding: 20;"
             + "-fx-effect: dropshadow(gaussian, rgba(124,58,237,0.15), 10, 0, 0, 4);";
    }

    protected String getStyleBtnPrimaire() {
        return "-fx-background-color: " + VIOLET + ";"
             + "-fx-text-fill: white;"
             + "-fx-font-size: 13px;"
             + "-fx-font-weight: bold;"
             + "-fx-padding: 10 20;"
             + "-fx-background-radius: 8;"
             + "-fx-cursor: hand;";
    }

    protected String getStyleBtnDanger() {
        return "-fx-background-color: #dc2626;"
             + "-fx-text-fill: white;"
             + "-fx-font-size: 13px;"
             + "-fx-padding: 10 20;"
             + "-fx-background-radius: 8;"
             + "-fx-cursor: hand;";
    }

    protected String getStyleChamp() {
        return "-fx-background-color: #12121a;"
             + "-fx-text-fill: white;"
             + "-fx-prompt-text-fill: #4b5563;"
             + "-fx-border-color: " + BORDER_COLOR + ";"
             + "-fx-border-width: 1;"
             + "-fx-border-radius: 8;"
             + "-fx-background-radius: 8;"
             + "-fx-padding: 10 12;";
    }

    protected String getStyleLabel() {
        return "-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px; -fx-font-weight: bold;";
    }
}