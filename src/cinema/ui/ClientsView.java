package cinema.ui;

import cinema.controller.CinemaService;
import cinema.model.Client;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Vue de gestion des clients
 */
public class ClientsView extends BaseView {

    private TableView<Client> tableClients;
    private TextField txtNom, txtPrenom, txtEmail, txtTel;
    private Client clientSelectionne;

    public ClientsView(CinemaService service) {
        super(service);
    }

    @Override
    protected void initialiserVue() {
        VBox content = new VBox(20);

        // Header
        HBox header = creerHeader();

        // Corps : formulaire + table
        HBox corps = new HBox(20);
        HBox.setHgrow(corps, Priority.ALWAYS);

        VBox formulaire = creerFormulaire();
        VBox tableSection = creerSectionTable();
        HBox.setHgrow(tableSection, Priority.ALWAYS);

        corps.getChildren().addAll(formulaire, tableSection);
        content.getChildren().addAll(header, corps);

        this.setCenter(content);
        chargerClients();
    }

    private HBox creerHeader() {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titres = new VBox(3);
        Label titre = new Label("👥 Gestion des Clients");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 26));
        titre.setStyle("-fx-text-fill: white;");

        Label sous = new Label("Ajouter, modifier ou supprimer des clients");
        sous.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 13px;");

        titres.getChildren().addAll(titre, sous);
        header.getChildren().add(titres);
        return header;
    }

    private VBox creerFormulaire() {
        VBox form = new VBox(15);
        form.setStyle(getStyleCarte());
        form.setMinWidth(280);
        form.setMaxWidth(300);

        Label titreForm = new Label("➕ Nouveau Client");
        titreForm.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        titreForm.setStyle("-fx-text-fill: white;");

        Region sep = new Region();
        sep.setStyle("-fx-background-color: " + BORDER_COLOR + "; -fx-min-height: 1;");

        txtNom = creerChamp("Nom *");
        txtPrenom = creerChamp("Prénom *");
        txtEmail = creerChamp("Email *");
        txtTel = creerChamp("Téléphone");

        Button btnAjouter = new Button("✓ Enregistrer");
        btnAjouter.setStyle(getStyleBtnPrimaire());
        btnAjouter.setMaxWidth(Double.MAX_VALUE);
        btnAjouter.setOnAction(e -> enregistrerClient());

        Button btnEffacer = new Button("✕ Effacer");
        btnEffacer.setStyle("-fx-background-color: transparent;" +
                           "-fx-text-fill: #9ca3af;" +
                           "-fx-border-color: #2d1b69; -fx-border-width: 1;" +
                           "-fx-background-radius: 8; -fx-border-radius: 8;" +
                           "-fx-padding: 10 20; -fx-cursor: hand;");
        btnEffacer.setMaxWidth(Double.MAX_VALUE);
        btnEffacer.setOnAction(e -> effacerFormulaire());

        form.getChildren().addAll(titreForm, sep,
            creerLabelChamp("Nom"), txtNom,
            creerLabelChamp("Prénom"), txtPrenom,
            creerLabelChamp("Email"), txtEmail,
            creerLabelChamp("Téléphone"), txtTel,
            btnAjouter, btnEffacer
        );

        return form;
    }

    private VBox creerSectionTable() {
        VBox section = new VBox(15);
        section.setStyle(getStyleCarte());
        VBox.setVgrow(section, Priority.ALWAYS);

        HBox headerTable = new HBox();
        headerTable.setAlignment(Pos.CENTER_LEFT);

        Label titre = new Label("Liste des Clients");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 15));
        titre.setStyle("-fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnSuppr = new Button("🗑 Supprimer");
        btnSuppr.setStyle(getStyleBtnDanger());
        btnSuppr.setOnAction(e -> supprimerClient());

        headerTable.getChildren().addAll(titre, spacer, btnSuppr);

        tableClients = new TableView<>();
        tableClients.setStyle(
            "-fx-background-color: #12121a;" +
            "-fx-border-color: #2d1b69;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );
        tableClients.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tableClients, Priority.ALWAYS);

        TableColumn<Client, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setMaxWidth(50);

        TableColumn<Client, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Client, String> colPrenom = new TableColumn<>("Prénom");
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        TableColumn<Client, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Client, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        styleColonnes(colId, colNom, colPrenom, colEmail, colTel);
        tableClients.getColumns().addAll(colId, colNom, colPrenom, colEmail, colTel);

        // Sélection pour modifier
        tableClients.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                clientSelectionne = newVal;
                remplirFormulaire(newVal);
            }
        });

        section.getChildren().addAll(headerTable, tableClients);
        return section;
    }

    @SafeVarargs
    private void styleColonnes(TableColumn<Client, ?>... cols) {
        for (TableColumn<Client, ?> col : cols) {
            col.setStyle("-fx-text-fill: white; -fx-background-color: transparent;");
        }
    }

    private TextField creerChamp(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #12121a;" +
                   "-fx-text-fill: white;" +
                   "-fx-prompt-text-fill: #4b5563;" +
                   "-fx-border-color: #2d1b69;" +
                   "-fx-border-width: 1;" +
                   "-fx-border-radius: 8;" +
                   "-fx-background-radius: 8;" +
                   "-fx-padding: 10 12;");
        return tf;
    }

    private Label creerLabelChamp(String texte) {
        Label l = new Label(texte);
        l.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 12px; -fx-font-weight: bold;");
        return l;
    }

    private void chargerClients() {
        tableClients.setItems(FXCollections.observableArrayList(service.getClients()));
    }

    private void enregistrerClient() {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String email = txtEmail.getText().trim();
        String tel = txtTel.getText().trim();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            afficherAlerte("Erreur", "Veuillez remplir les champs obligatoires (*)");
            return;
        }

        if (clientSelectionne != null) {
            clientSelectionne.setNom(nom);
            clientSelectionne.setPrenom(prenom);
            clientSelectionne.setEmail(email);
            clientSelectionne.setTelephone(tel);
            service.modifierClient(clientSelectionne);
        } else {
            service.ajouterClient(nom, prenom, email, tel);
        }

        chargerClients();
        effacerFormulaire();
    }

    private void supprimerClient() {
        Client c = tableClients.getSelectionModel().getSelectedItem();
        if (c == null) {
            afficherAlerte("Attention", "Veuillez sélectionner un client");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer le client " + c.getNomComplet() + " ?",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer le client ?");
        styleDialog(confirm);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                service.supprimerClient(c.getId());
                chargerClients();
                effacerFormulaire();
            }
        });
    }

    private void remplirFormulaire(Client c) {
        txtNom.setText(c.getNom());
        txtPrenom.setText(c.getPrenom());
        txtEmail.setText(c.getEmail());
        txtTel.setText(c.getTelephone());
    }

    private void effacerFormulaire() {
        txtNom.clear(); txtPrenom.clear();
        txtEmail.clear(); txtTel.clear();
        clientSelectionne = null;
        tableClients.getSelectionModel().clearSelection();
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        styleDialog(alert);
        alert.showAndWait();
    }

    private void styleDialog(Alert alert) {
        alert.getDialogPane().setStyle(
            "-fx-background-color: #1a1a2e;" +
            "-fx-border-color: #7c3aed;" +
            "-fx-border-width: 2;" +
            "-fx-border-radius: 12;"
        );
        if (alert.getDialogPane().getScene() != null) {
            alert.getDialogPane().getScene().setFill(javafx.scene.paint.Color.TRANSPARENT);
        }
    }

    @Override
    public void rafraichir() {
        chargerClients();
    }
}