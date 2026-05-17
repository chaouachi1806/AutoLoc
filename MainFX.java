import javafx.application.Application;
import javafx.animation.ScaleTransition;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import model.Assurable;
import model.Camion;
import model.Client;
import model.Location;
import model.Moto;
import model.Vehicule;
import model.Voiture;
import service.Parc;
import exceptions.PermisManquantException;
import exceptions.VehiculeIndisponibleException;
import exceptions.VehiculeNonAssurableException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MainFX extends Application {

    static Parc<Vehicule> parc = new Parc<>();
    static List<Client> clients = new ArrayList<>();

    // ─── COULEURS DARK MODE ───────────────────────────────────
    static final String BG_DARK     = "#0f1117";
    static final String BG_CARD     = "#1a1d2e";
    static final String BG_SIDEBAR  = "#13151f";
    static final String ACCENT      = "#6c63ff";
    static final String ACCENT2     = "#00d4aa";
    static final String TEXT_WHITE  = "#ffffff";
    static final String TEXT_GRAY   = "#8892a4";
    static final String DANGER      = "#ff4757";
    static final String SUCCESS     = "#2ed573";
    static final String WARNING     = "#ffa502";

    private StackPane contenu = new StackPane();
    private Label pageTitle   = new Label();
    private String menuActif  = "";

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
         sauvegarde.charger(parc, clients);

    stage.setOnCloseRequest(e -> sauvegarde.sauvegarder(parc, clients));
    // ← FIN

    stage.setTitle("🚗 AutoLoc — Agence de Location");

        stage.setTitle("🚗 Agence de Location");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + BG_DARK + ";");

        // ── SIDEBAR ──
        VBox sidebar = buildSidebar();
        root.setLeft(sidebar);

        // ── CONTENU ──
        VBox mainArea = new VBox(0);
        mainArea.setStyle("-fx-background-color: " + BG_DARK + ";");

        // Header
        HBox header = buildHeader();
        mainArea.getChildren().add(header);

        // Zone de contenu
        contenu.setPadding(new Insets(24));
        contenu.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(contenu, Priority.ALWAYS);

        // Page accueil
        contenu.getChildren().add(buildAccueil());
        mainArea.getChildren().add(contenu);
        root.setCenter(mainArea);

        Scene scene = new Scene(root, 1100, 680);
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    // ─── SIDEBAR ─────────────────────────────────────────────

    private VBox buildSidebar() {
        VBox sidebar = new VBox(4);
        sidebar.setStyle("-fx-background-color: " + BG_SIDEBAR + ";");
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(0));

        // Logo
        VBox logo = new VBox(4);
        logo.setPadding(new Insets(28, 20, 24, 20));
        logo.setStyle("-fx-border-color: #1e2130; -fx-border-width: 0 0 1 0;");

        Label icon = new Label("🚗");
        icon.setStyle("-fx-font-size: 32px;");
        Label appName = new Label("AutoLoc");
        appName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_WHITE + ";");
        Label appSub = new Label("Gestion de location");
        appSub.setStyle("-fx-font-size: 11px; -fx-text-fill: " + TEXT_GRAY + ";");
        logo.getChildren().addAll(icon, appName, appSub);
        sidebar.getChildren().add(logo);

        // Séparateur titre
        Label sectionVeh = sidebarSection("VÉHICULES");
        sidebar.getChildren().add(sectionVeh);

        // Boutons menu
        String[][] items = {
            {"➕", "Ajouter Véhicule"},
            {"📋", "Voir Véhicules"},
            {"📊", "Statistiques"},
            {"💹", "Graphiques"},
        };
        for (String[] item : items)
            sidebar.getChildren().add(buildMenuBtn(item[0], item[1]));

        Label sectionCli = sidebarSection("CLIENTS");
        sidebar.getChildren().add(sectionCli);

        String[][] itemsCli = {
            {"👤", "Ajouter Client"},
            {"🔑", "Louer Véhicule"},
            {"↩️", "Retourner Véhicule"},
            {"💰", "Dépenses Client"},
        };
        for (String[] item : itemsCli)
            sidebar.getChildren().add(buildMenuBtn(item[0], item[1]));

        // Version en bas
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label version = new Label("v1.0 — Projet Java");
        version.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT_GRAY + ";");
        version.setPadding(new Insets(16, 20, 16, 20));
        sidebar.getChildren().addAll(spacer, version);

        return sidebar;
    }

    private Label sidebarSection(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT_GRAY +
                     "; -fx-font-weight: bold;");
        lbl.setPadding(new Insets(16, 20, 6, 20));
        return lbl;
    }

    private Button buildMenuBtn(String icon, String label) {
        Button btn = new Button(icon + "  " + label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(11, 20, 11, 20));

        String styleNormal = "-fx-background-color: transparent;" +
                             "-fx-text-fill: " + TEXT_GRAY + ";" +
                             "-fx-font-size: 13px;" +
                             "-fx-cursor: hand;" +
                             "-fx-background-radius: 0;";
        String styleHover  = "-fx-background-color: #1e2130;" +
                             "-fx-text-fill: " + TEXT_WHITE + ";" +
                             "-fx-font-size: 13px;" +
                             "-fx-cursor: hand;" +
                             "-fx-background-radius: 0;";
        String styleActif  = "-fx-background-color: " + ACCENT + "22;" +
                             "-fx-text-fill: " + ACCENT + ";" +
                             "-fx-font-size: 13px;" +
                             "-fx-font-weight: bold;" +
                             "-fx-cursor: hand;" +
                             "-fx-background-radius: 0;" +
                             "-fx-border-color: " + ACCENT + ";" +
                             "-fx-border-width: 0 0 0 3;";

        btn.setStyle(styleNormal);
        btn.setOnMouseEntered(e -> {
            if (!menuActif.equals(label)) btn.setStyle(styleHover);
        });
        btn.setOnMouseExited(e -> {
            if (!menuActif.equals(label)) btn.setStyle(styleNormal);
        });

        btn.setOnAction(e -> {
            menuActif = label;
            // reset tous les boutons (on recrée la sidebar)
            contenu.getChildren().clear();
            pageTitle.setText(label);
            switch (label) {
                case "Ajouter Véhicule"   -> contenu.getChildren().add(vueAjouterVehicule());
                case "Voir Véhicules"     -> contenu.getChildren().add(vueVehicules());
                case "Ajouter Client"     -> contenu.getChildren().add(vueAjouterClient());
                case "Louer Véhicule"     -> contenu.getChildren().add(vueLouer());
                case "Retourner Véhicule" -> contenu.getChildren().add(vueRetourner());
                case "Statistiques"       -> contenu.getChildren().add(vueStatistiques());
                case "Graphiques"         -> contenu.getChildren().add(vueGraphiques());
                case "Dépenses Client"    -> contenu.getChildren().add(vueDepenses());
            }
            btn.setStyle(styleActif);
        });

        return btn;
    }

    // ─── HEADER ──────────────────────────────────────────────

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle(
            "-fx-background-color: " + BG_CARD + ";" +
            "-fx-border-color: #1e2130;" +
            "-fx-border-width: 0 0 1 0;"
        );

        pageTitle.setText("Tableau de bord");
        pageTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;" +
                           "-fx-text-fill: " + TEXT_WHITE + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Stats rapides dans le header
        HBox stats = new HBox(20);
        stats.setAlignment(Pos.CENTER);
        stats.getChildren().addAll(
            statBadge("🚗 " + parc.getListeVehicules().size(), "véhicules", ACCENT),
            statBadge("✅ " + parc.getVehiculesDisponibles().size(), "disponibles", ACCENT2),
            statBadge("👤 " + clients.size(), "clients", WARNING)
        );

        header.getChildren().addAll(pageTitle, spacer, stats);
        return header;
    }

    private VBox statBadge(String val, String label, String color) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(6, 14, 6, 14));
        box.setStyle("-fx-background-color: " + color + "22;" +
                     "-fx-background-radius: 8;");
        Label v = new Label(val);
        v.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label l = new Label(label);
        l.setStyle("-fx-font-size: 10px; -fx-text-fill: " + TEXT_GRAY + ";");
        box.getChildren().addAll(v, l);
        return box;
    }

    // ─── PAGE ACCUEIL ─────────────────────────────────────────

    private VBox buildAccueil() {
        VBox box = new VBox(24);
        box.setAlignment(Pos.TOP_LEFT);
        box.setMaxWidth(800);

        Label titre = new Label("Bienvenue sur AutoLoc 👋");
        titre.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_WHITE + ";");
        Label sub = new Label("Gérez vos véhicules et clients facilement depuis le menu à gauche.");
        sub.setStyle("-fx-font-size: 14px; -fx-text-fill: " + TEXT_GRAY + ";");

        // Cards résumé
        HBox cards = new HBox(16);
        cards.getChildren().addAll(
            resumeCard("🚗", "Véhicules", String.valueOf(parc.getListeVehicules().size()), ACCENT),
            resumeCard("✅", "Disponibles", String.valueOf(parc.getVehiculesDisponibles().size()), ACCENT2),
            resumeCard("👤", "Clients", String.valueOf(clients.size()), WARNING),
            resumeCard("🔑", "En location", String.valueOf(parc.getVehiculesLoues().size()), DANGER)
        );

        box.getChildren().addAll(titre, sub, cards);
        return box;
    }

    private VBox resumeCard(String icon, String label, String val, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setPrefWidth(160);
        card.setStyle(
            "-fx-background-color: " + BG_CARD + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + color + "44;" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1;"
        );
        Label ic  = new Label(icon);
        ic.setStyle("-fx-font-size: 28px;");
        Label v   = new Label(val);
        v.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_GRAY + ";");
        card.getChildren().addAll(ic, v, lbl);
        return card;
    }

    // ─── HELPERS UI ───────────────────────────────────────────

    private VBox carte(String titre) {
        VBox box = new VBox(14);
        box.setPadding(new Insets(24));
        box.setMaxWidth(600);
        box.setStyle(
            "-fx-background-color: " + BG_CARD + ";" +
            "-fx-background-radius: 14;"
        );
        Label t = new Label(titre);
        t.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_WHITE + ";");
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #1e2130;");
        box.getChildren().addAll(t, sep);
        return box;
    }

    private TextField champ(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.setStyle(
            "-fx-background-color: #0f1117;" +
            "-fx-text-fill: " + TEXT_WHITE + ";" +
            "-fx-prompt-text-fill: " + TEXT_GRAY + ";" +
            "-fx-border-color: #2a2d3e;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10px;" +
            "-fx-font-size: 13px;"
        );
        return tf;
    }

    private Button btnPrimaire(String texte) {
        Button btn = new Button(texte);
        btn.setStyle(
            "-fx-background-color: " + ACCENT + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11px 28px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: #8b85ff;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11px 28px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: " + ACCENT + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11px 28px;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        ));
        return btn;
    }

    private Label msgLabel() {
        Label lbl = new Label();
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold;");
        return lbl;
    }

    private void setMsg(Label lbl, String txt, boolean ok) {
        lbl.setText(txt);
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: "
                     + (ok ? SUCCESS : DANGER) + ";");
    }

    // ─── VUE : AJOUTER VÉHICULE ──────────────────────────────

    private VBox vueAjouterVehicule() {
        VBox box = carte("➕ Ajouter un Véhicule");

        ComboBox<String> type = new ComboBox<>();
        type.getItems().addAll("Voiture", "Moto", "Camion");
        type.setPromptText("Choisir le type...");
        type.setStyle("-fx-background-color: #0f1117; -fx-text-fill: white;" +
                      "-fx-border-color: #2a2d3e; -fx-border-radius: 8;" +
                      "-fx-font-size: 13px;");
        type.setMaxWidth(Double.MAX_VALUE);

        TextField immat  = champ("Immatriculation (ex: TN-123-AA)");
        TextField marque = champ("Marque");
        TextField modele = champ("Modèle");
        TextField prix   = champ("Prix par jour (dt)");
        TextField extra  = champ("Nombre de portes / Cylindrée / Poids max");

        type.setOnAction(e -> {
            if (type.getValue() == null) return;
            switch (type.getValue()) {
                case "Voiture" -> extra.setPromptText("Nombre de portes (ex: 5)");
                case "Moto"    -> extra.setPromptText("Cylindrée en cm³ (ex: 125)");
                case "Camion"  -> extra.setPromptText("Poids max en tonnes (ex: 18)");
            }
        });

        Label msg = msgLabel();
        Button ajouter = btnPrimaire("✅ Ajouter le véhicule");

        ajouter.setOnAction(e -> {
            try {
                if (type.getValue() == null || immat.getText().isBlank()
                    || marque.getText().isBlank() || modele.getText().isBlank()
                    || prix.getText().isBlank() || extra.getText().isBlank()) {
                    setMsg(msg, "❌ Remplissez tous les champs !", false);
                    return;
                }
                String im = immat.getText().trim().toUpperCase();
                String ma = marque.getText().trim();
                String mo = modele.getText().trim();
                double px = Double.parseDouble(prix.getText().trim().replace(",", "."));

                switch (type.getValue()) {
                    case "Voiture" -> parc.ajouter(new Voiture(im, ma, mo, px,
                            Integer.parseInt(extra.getText().trim())));
                    case "Moto"    -> parc.ajouter(new Moto(im, ma, mo, px,
                            Integer.parseInt(extra.getText().trim())));
                    case "Camion"  -> parc.ajouter(new Camion(im, ma, mo, px,
                            Double.parseDouble(extra.getText().trim().replace(",", "."))));
                }
                setMsg(msg, "✅ Véhicule " + im + " ajouté !", true);
                sauvegarde.sauvegarder(parc, clients);
                immat.clear(); marque.clear(); modele.clear();
                prix.clear(); extra.clear(); type.setValue(null);
            } catch (NumberFormatException ex) {
                setMsg(msg, "❌ Valeur numérique invalide !", false);
            }
        });

        box.getChildren().addAll(type, immat, marque, modele, prix, extra, ajouter, msg);
        return box;
    }

    // ─── VUE : VOIR VÉHICULES ────────────────────────────────

    private VBox vueVehicules() {
        VBox box = new VBox(14);
        box.setMaxWidth(900);

        Label titre = new Label("📋 Liste des Véhicules");
        titre.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_WHITE + ";");

        // Filtres
        HBox filtres = new HBox(10);
        Button btnTous  = filtreBtn("Tous");
        Button btnDispo = filtreBtn("Disponibles");
        Button btnLoues = filtreBtn("Loués");
        filtres.getChildren().addAll(btnTous, btnDispo, btnLoues);

        TableView<Vehicule> table = buildTable(parc.getListeVehicules());

        btnTous.setOnAction(e  -> { table.getItems().setAll(parc.getListeVehicules()); });
        btnDispo.setOnAction(e -> { table.getItems().setAll(parc.getVehiculesDisponibles()); });
        btnLoues.setOnAction(e -> { table.getItems().setAll(parc.getVehiculesLoues()); });

        box.getChildren().addAll(titre, filtres, table);
        return box;
    }

    private Button filtreBtn(String txt) {
        Button btn = new Button(txt);
        btn.setStyle(
            "-fx-background-color: #1e2130;" +
            "-fx-text-fill: " + TEXT_GRAY + ";" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 7px 16px;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: " + ACCENT + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 7px 16px;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: #1e2130;" +
            "-fx-text-fill: " + TEXT_GRAY + ";" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 7px 16px;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        ));
        return btn;
    }

    private TableView<Vehicule> buildTable(List<Vehicule> liste) {
        TableView<Vehicule> table = new TableView<>();
        table.setStyle(
            "-fx-background-color: " + BG_CARD + ";" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #1e2130;"
        );
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Vehicule, String> c1 = col("Immatriculation",
            d -> new SimpleStringProperty(d.getValue().getImmatriculation()));
        TableColumn<Vehicule, String> c2 = col("Marque",
            d -> new SimpleStringProperty(d.getValue().getMarque()));
        TableColumn<Vehicule, String> c3 = col("Modèle",
            d -> new SimpleStringProperty(d.getValue().getModele()));
        TableColumn<Vehicule, String> c4 = col("Type", d -> new SimpleStringProperty(
            d.getValue() instanceof Voiture ? "🚗 Voiture" :
            d.getValue() instanceof Moto    ? "🏍️ Moto"   : "🚛 Camion"));
        TableColumn<Vehicule, String> c5 = col("Prix/jour", d -> new SimpleStringProperty(
            String.format("%.2f dt", d.getValue().getPrixBase())));
        TableColumn<Vehicule, String> c6 = col("Statut", d -> new SimpleStringProperty(
            d.getValue().isEstLoue() ? "❌ Loué" : "✅ Disponible"));

        table.getColumns().addAll(c1, c2, c3, c4, c5, c6);
        table.getItems().addAll(liste);
        table.setPrefHeight(400);
        return table;
    }

    private TableColumn<Vehicule, String> col(String titre,
            javafx.util.Callback<TableColumn.CellDataFeatures<Vehicule, String>,
            javafx.beans.value.ObservableValue<String>> factory) {
        TableColumn<Vehicule, String> col = new TableColumn<>(titre);
        col.setCellValueFactory(factory);
        col.setStyle("-fx-alignment: CENTER-LEFT;");
        return col;
    }

    // ─── VUE : AJOUTER CLIENT ────────────────────────────────

    private VBox vueAjouterClient() {
        VBox box = carte("👤 Ajouter un Client");

        TextField id  = champ("ID client (ex: C001)");
        TextField nom = champ("Nom complet");

        CheckBox permis = new CheckBox("  A un permis de conduire");
        permis.setStyle("-fx-font-size: 13px; -fx-text-fill: " + TEXT_GRAY + ";");

        Label msg = msgLabel();
        Button ajouter = btnPrimaire("✅ Ajouter le client");

        ajouter.setOnAction(e -> {
            if (id.getText().isBlank() || nom.getText().isBlank()) {
                setMsg(msg, "❌ Remplissez tous les champs !", false);
                return;
            }
            String idC = id.getText().trim();
            for (Client c : clients) {
                if (c.getId().equalsIgnoreCase(idC)) {
                    setMsg(msg, "❌ ID déjà utilisé !", false);
                    return;
                }
            }
            clients.add(new Client(idC, nom.getText().trim(), permis.isSelected()));
            setMsg(msg, "✅ Client " + nom.getText().trim() + " ajouté !", true);
            sauvegarde.sauvegarder(parc, clients);
            id.clear(); nom.clear(); permis.setSelected(false);
        });

        box.getChildren().addAll(id, nom, permis, ajouter, msg);
        return box;
    }

    // ─── VUE : LOUER ─────────────────────────────────────────

    private VBox vueLouer() {
        VBox box = carte("🔑 Louer un Véhicule");

        TextField idClient = champ("ID client");
        TextField immat    = champ("Immatriculation du véhicule");

        DatePicker debut = new DatePicker(LocalDate.now());
        DatePicker fin   = new DatePicker(LocalDate.now().plusDays(3));
        debut.setStyle("-fx-background-color: #0f1117; -fx-font-size: 13px;");
        fin.setStyle("-fx-background-color: #0f1117; -fx-font-size: 13px;");

        HBox dates = new HBox(12, new VBox(4, labelGray("Date début"), debut),
                                  new VBox(4, labelGray("Date fin"), fin));

        CheckBox assurance = new CheckBox("  Avec assurance");
        assurance.setStyle("-fx-font-size: 13px; -fx-text-fill: " + TEXT_GRAY + ";");

        Label msg = msgLabel();
        Button louer = btnPrimaire("🔑 Confirmer la location");

        louer.setOnAction(e -> {
            try {
                Client client = clients.stream()
                    .filter(c -> c.getId().equalsIgnoreCase(idClient.getText().trim()))
                    .findFirst().orElse(null);
                if (client == null) { setMsg(msg, "❌ Client introuvable !", false); return; }

                Vehicule v = parc.trouver(immat.getText().trim().toUpperCase());
                if (v == null) { setMsg(msg, "❌ Véhicule introuvable !", false); return; }

                if (debut.getValue() == null || fin.getValue() == null) {
                    setMsg(msg, "❌ Choisissez les dates !", false); return;
                }

                client.louer(v, debut.getValue(), fin.getValue(), assurance.isSelected());
                setMsg(msg, "✅ Location créée avec succès !", true);
                sauvegarde.sauvegarder(parc, clients);
                idClient.clear(); immat.clear();

            } catch (PermisManquantException ex) {
                setMsg(msg, "❌ " + ex.getMessage(), false);
            } catch (VehiculeIndisponibleException ex) {
                setMsg(msg, "❌ " + ex.getMessage(), false);
            } catch (VehiculeNonAssurableException ex) {
                setMsg(msg, "❌ " + ex.getMessage(), false);
            } catch (IllegalArgumentException ex) {
                setMsg(msg, "❌ Dates invalides !", false);
            }
        });

        box.getChildren().addAll(idClient, immat, dates, assurance, louer, msg);
        return box;
    }

    // ─── VUE : RETOURNER ─────────────────────────────────────

    private VBox vueRetourner() {
        VBox box = carte("↩️ Retourner un Véhicule");

        TextField idClient = champ("ID client");
        TextField immat    = champ("Immatriculation du véhicule");

        Label msg = msgLabel();
        Button retourner = btnPrimaire("↩️ Confirmer le retour");

        retourner.setOnAction(e -> {
            Client client = clients.stream()
                .filter(c -> c.getId().equalsIgnoreCase(idClient.getText().trim()))
                .findFirst().orElse(null);
            if (client == null) { setMsg(msg, "❌ Client introuvable !", false); return; }

            Vehicule v = parc.trouver(immat.getText().trim().toUpperCase());
            if (v == null) { setMsg(msg, "❌ Véhicule introuvable !", false); return; }

            client.retournerVehicule(v);
            setMsg(msg, "✅ Véhicule " + v.getImmatriculation() + " retourné !", true);
            sauvegarde.sauvegarder(parc, clients);
            idClient.clear(); immat.clear();
        });

        box.getChildren().addAll(idClient, immat, retourner, msg);
        return box;
    }

    // ─── VUE : STATISTIQUES ──────────────────────────────────

    private VBox vueStatistiques() {
        VBox box = new VBox(16);
        box.setMaxWidth(800);

        Label titre = new Label("📊 Statistiques du Parc");
        titre.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_WHITE + ";");

        List<Vehicule> tous = parc.getListeVehicules();
        int nbV = 0, nbM = 0, nbC = 0;
        for (Vehicule v : tous) {
            if (v instanceof Voiture) nbV++;
            else if (v instanceof Moto) nbM++;
            else if (v instanceof Camion) nbC++;
        }
        double revenu = clients.stream()
            .flatMap(c -> c.getLocations().stream())
            .mapToDouble(Location::getMontantTotal).sum();

        HBox cards = new HBox(12);
        cards.getChildren().addAll(
            resumeCard("🚗", "Voitures",    String.valueOf(nbV), ACCENT),
            resumeCard("🏍️", "Motos",       String.valueOf(nbM), ACCENT2),
            resumeCard("🚛", "Camions",     String.valueOf(nbC), WARNING),
            resumeCard("💰", "Revenu total", String.format("%.0f dt", revenu), SUCCESS)
        );

        // Tableau stats
        VBox statsBox = new VBox(8);
        statsBox.setStyle("-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12;");
        statsBox.setPadding(new Insets(16));

        String[][] stats = {
            {"Total véhicules",  String.valueOf(tous.size())},
            {"Disponibles",      String.valueOf(parc.getVehiculesDisponibles().size())},
            {"En location",      String.valueOf(parc.getVehiculesLoues().size())},
            {"Total clients",    String.valueOf(clients.size())},
            {"Revenu total",     String.format("%.2f dt", revenu)}
        };

        for (String[] s : stats) {
            HBox ligne = new HBox();
            ligne.setPadding(new Insets(10, 12, 10, 12));
            ligne.setStyle("-fx-background-color: #0f1117; -fx-background-radius: 8;");
            Label cle = new Label(s[0]);
            cle.setStyle("-fx-text-fill: " + TEXT_GRAY + "; -fx-font-size: 13px;");
            Label val = new Label(s[1]);
            val.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + TEXT_WHITE + ";");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            ligne.getChildren().addAll(cle, sp, val);
            statsBox.getChildren().add(ligne);
        }

        box.getChildren().addAll(titre, cards, statsBox);
        return box;
    }

    // ─── VUE : GRAPHIQUES ────────────────────────────────────

    private VBox vueGraphiques() {
        VBox box = new VBox(16);
        box.setMaxWidth(800);

        Label titre = new Label("💹 Graphiques");
        titre.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_WHITE + ";");

        // PieChart types de véhicules
        List<Vehicule> tous = parc.getListeVehicules();
        long nbV = tous.stream().filter(v -> v instanceof Voiture).count();
        long nbM = tous.stream().filter(v -> v instanceof Moto).count();
        long nbC = tous.stream().filter(v -> v instanceof Camion).count();

        PieChart pie = new PieChart(FXCollections.observableArrayList(
            new PieChart.Data("Voitures (" + nbV + ")", nbV == 0 ? 0.001 : nbV),
            new PieChart.Data("Motos ("    + nbM + ")", nbM == 0 ? 0.001 : nbM),
            new PieChart.Data("Camions ("  + nbC + ")", nbC == 0 ? 0.001 : nbC)
        ));
        pie.setTitle("Répartition des véhicules");
        pie.setStyle("-fx-background-color: " + BG_CARD + ";");
        pie.setPrefHeight(280);

        // BarChart disponibilité
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis   yAxis = new NumberAxis();
        xAxis.setStyle("-fx-tick-label-fill: " + TEXT_GRAY + ";");
        yAxis.setStyle("-fx-tick-label-fill: " + TEXT_GRAY + ";");

        BarChart<String, Number> bar = new BarChart<>(xAxis, yAxis);
        bar.setTitle("Disponibilité");
        bar.setStyle("-fx-background-color: " + BG_CARD + ";");
        bar.setPrefHeight(280);
        bar.setLegendVisible(false);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Disponibles", parc.getVehiculesDisponibles().size()));
        series.getData().add(new XYChart.Data<>("Loués",       parc.getVehiculesLoues().size()));
        bar.getData().add(series);

        HBox charts = new HBox(16, pie, bar);
        box.getChildren().addAll(titre, charts);
        return box;
    }

    // ─── VUE : DÉPENSES ──────────────────────────────────────

    private VBox vueDepenses() {
        VBox box = carte("💰 Dépenses d'un Client");

        TextField idClient = champ("ID client");
        Label msg = msgLabel();
        Button chercher = btnPrimaire("🔍 Chercher");
        VBox result = new VBox(8);

        chercher.setOnAction(e -> {
            result.getChildren().clear();
            Client client = clients.stream()
                .filter(c -> c.getId().equalsIgnoreCase(idClient.getText().trim()))
                .findFirst().orElse(null);

            if (client == null) { setMsg(msg, "❌ Client introuvable !", false); return; }
            msg.setText("");

            Label nomL = new Label("👤 " + client.getNom() +
                                   (client.isAPermis() ? "  ✅ Permis" : "  ❌ Sans permis"));
            nomL.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: " + TEXT_WHITE + ";");
            result.getChildren().add(nomL);

            if (client.getLocations().isEmpty()) {
                Label vide = new Label("Aucune location enregistrée.");
                vide.setStyle("-fx-text-fill: " + TEXT_GRAY + ";");
                result.getChildren().add(vide);
            } else {
                for (Location loc : client.getLocations()) {
                    HBox ligne = new HBox(10);
                    ligne.setPadding(new Insets(8, 12, 8, 12));
                    ligne.setStyle("-fx-background-color: #0f1117; -fx-background-radius: 8;");
                    Label l = new Label("🚗 " + loc.toString());
                    l.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_GRAY + ";");
                    ligne.getChildren().add(l);
                    result.getChildren().add(ligne);
                }
                Label total = new Label(String.format("💰 Total : %.2f dt", client.getTotalDepenses()));
                total.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: " + ACCENT2 + ";");
                result.getChildren().add(total);
            }
        });

        box.getChildren().addAll(idClient, chercher, msg, result);
        return box;
    }

    // ─── HELPER ──────────────────────────────────────────────

    private Label labelGray(String txt) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_GRAY + ";");
        return l;
    }
}