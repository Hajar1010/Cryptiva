//Author Hajar1010
package com.cryptiva;

import java.util.ArrayList;
import javax.crypto.SecretKey;
import java.util.stream.Collectors;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Labeled;

import java.util.List;
import java.util.*;
import java.util.stream.Collectors;
import java.security.SecureRandom;

public class App extends Application {

    private BorderPane root;
    private Stage stage;

    private static final String BACKGROUND = "#0B1120";
    private static final String SIDEBAR = "#111827";
    private static final String CARD = "#1E293B";
    private static final String INPUT = "#273449";
    private static final String WHITE = "#F8FAFC";
    private static final String MUTED = "#94A3B8";
    private static final String PURPLE = "#6366F1";
    private static final String BLUE = "#38BDF8";

    record Credential(
        String id,
        String website,
        String username,
        String password,
        String category,
        String notes,
        String health,
        String addedLabel,
        boolean favorite,
        boolean trashed,
        String deletedDate
    ) {
        Credential with(
            String website, String username, String password,
            String category, String notes, boolean favorite,
            boolean trashed, String deletedDate
        ) {
            return new Credential(
                id, website, username, password, category, notes,
                health, addedLabel, favorite, trashed, deletedDate
            );
        }
    }

    private record UserAccount(
        String fullName,
        String email,
        String masterPassword,
        List<Credential> vault
    ) {}

    private final Map<String, UserAccount> accounts = new HashMap<>();
    private UserAccount activeUser;
    private SecretKey vaultKey;

    private String selectedCategory = "All";
    private String searchQuery = "";
    private boolean newestFirst = true;
    private double zoomFactor = 1.0;

    private List<Credential> currentVault() {
        return activeUser != null ? activeUser.vault() : List.of();
    }

    private void replaceCredential(Credential oldItem, Credential newItem) {
    List<Credential> v = currentVault();
    int idx = v.indexOf(oldItem);
    if (idx >= 0) {
        v.set(idx, newItem);
    }
}

    private void setZoom(double newZoom) {
        zoomFactor = Math.max(0.7, Math.min(1.4, Math.round(newZoom * 100.0) / 100.0));
        root.setScaleX(zoomFactor);
        root.setScaleY(zoomFactor);
    }
    private Node createNavIcon(String imagePath, String fallbackGlyph) {
        var stream = getClass().getResourceAsStream(imagePath);
        if (stream != null) {
            ImageView img = new ImageView(new Image(stream));
            img.setFitWidth(16);
            img.setFitHeight(16);
            img.setPreserveRatio(true);
            img.setSmooth(true);
            return img;
        }
        Label lbl = new Label(fallbackGlyph);
        lbl.setStyle("-fx-text-fill: inherit; -fx-font-size: 13px;");
        return lbl;
    }
    private void syncVaultToDb() {
    if (activeUser != null && vaultKey != null) {
        VaultDatabase.saveVault(activeUser.email(), activeUser.vault(), vaultKey);
    }
}

    @Override
    public void start(Stage stage) {
        VaultDatabase.init();
        this.stage = stage;
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");

        showLoginView();

        Scene scene = new Scene(root, 1180, 720);
        

        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
    if (event.isControlDown() && !event.isAltDown() && !event.isMetaDown()) {
        switch (event.getCode()) {
            case EQUALS, ADD -> {
                setZoom(zoomFactor + 0.1);
                event.consume();
            }
            case MINUS, SUBTRACT -> {
                setZoom(zoomFactor - 0.1);
                event.consume();
            }
            case DIGIT0, NUMPAD0 -> {
                setZoom(1.0);
                event.consume();
            }
            default -> {
                if ("+".equals(event.getText())) {
                    setZoom(zoomFactor + 0.1);
                    event.consume();
                }
            }
        }
    }
});

        stage.setTitle("Cryptiva - Password Manager");
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.setScene(scene);
        ImageView iconView = createLogoView(64);
        if (iconView != null) {
         stage.getIcons().add(iconView.getImage());
        }
        stage.show();
    }
    private void showView(String page) {
        root.setLeft(createSidebar(page));

        Node view = switch (page) {
            case "All Passwords" -> createAllPasswordsView();
            case "Favorites" -> createFavoritesView();
            case "Recently Added" -> createRecentlyAddedView();
            case "Password Health" -> createPasswordHealthView();
            case "Trash" -> createTrashView();
            case "Settings" -> createSettingsScrollView();
            default -> createDashboardContent();
        };

        VBox.setVgrow(view, Priority.ALWAYS);
        root.setCenter(new VBox(createTopBar(), view));
    }

    // =========================
    // SIDEBAR & TOP BAR
    // =========================

    private VBox createSidebar(String activePage) {
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(220);
        sidebar.setMaxHeight(Double.MAX_VALUE);
        sidebar.setPadding(new Insets(22, 14, 18, 14));
        sidebar.setStyle("-fx-background-color: " + SIDEBAR + ";");
        
        ImageView logoImg = createLogoView(22);
        Label logoText = new Label("Cryptiva");
        logoText.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 17px; -fx-font-weight: bold;");

        HBox logo = new HBox(8);
        logo.setPadding(new Insets(0, 0, 0, 8));
        logo.setAlignment(Pos.CENTER_LEFT);
        if (logoImg != null) {
            logo.getChildren().add(logoImg);
        }
        logo.getChildren().add(logoText);
        sidebar.getChildren().addAll(logo, new Region());

        String[] pages = {
            "Dashboard", "All Passwords", "Favorites",
            "Recently Added", "Password Health", "Trash", "Settings"
        };

        for (String page : pages) {
            Button btn = new Button(page);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setAlignment(Pos.CENTER_LEFT);
            btn.setPadding(new Insets(9, 12, 9, 12));
            btn.setGraphicTextGap(10);
            btn.setCursor(javafx.scene.Cursor.HAND);

            Node icon = switch (page) {
                case "Dashboard" -> createNavIcon("/images/layout.png", "⊞");
                case "All Passwords" -> createNavIcon("/images/padlock.png", "🔑");
                case "Favorites" -> createNavIcon("/images/bookmark.png", "★");
                case "Recently Added" -> createNavIcon("/images/recent.png", "🕒");
                case "Password Health" -> createNavIcon("/images/shield.png", "🛡");
                case "Trash" -> createNavIcon("/images/trash.png", "🗑");
                case "Settings" -> createNavIcon("/images/setting.png", "⚙");
                default -> createNavIcon("/images/layout.png", "•");
            };
            btn.setGraphic(icon);

            if (page.equals(activePage)) {
                btn.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + PURPLE + "; -fx-font-weight: bold; -fx-background-radius: 6;");
            } else {
                btn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + WHITE + "; -fx-background-radius: 6;");
            }

            btn.setOnAction(e -> {
                searchQuery = "";
                selectedCategory = "All";
                showView(page);
            });
            sidebar.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("↪  Logout");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setAlignment(Pos.CENTER_LEFT);
        logout.setCursor(javafx.scene.Cursor.HAND);
        logout.setStyle("-fx-background-color: transparent; -fx-text-fill: " + BLUE + ";");

        logout.setOnAction(e -> {
            activeUser = null;
                showLoginView();
        });

        sidebar.getChildren().addAll(spacer, logout);
        return sidebar;
    }
    private HBox createTopBar() {
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(14, 28, 10, 28));
        topBar.setStyle("-fx-background-color: " + BACKGROUND + ";");

        Label username = new Label("●  " + (activeUser != null ? activeUser.fullName() : ""));
        username.setStyle("-fx-text-fill: " + WHITE + ";");
        topBar.getChildren().add(username);
        return topBar;
    }
    // =========================
    // AUTH VIEWS (LOG IN / SIGN UP)
    // =========================

    private void showLoginView() {
        root.setLeft(null);

        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(360);

        HBox brand = new HBox(10);
        brand.setAlignment(Pos.CENTER);
        ImageView logoImg = createLogoView(34);
        if (logoImg != null) brand.getChildren().add(logoImg);
        Label brandTitle = new Label("Cryptiva");
        brandTitle.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 24px; -fx-font-weight: bold;");
        brand.getChildren().add(brandTitle);

        Label subtitle = new Label("Log in or create a new account to\naccess your secure vault.");
        subtitle.setStyle("-fx-text-fill: " + MUTED + "; -fx-text-alignment: center;");
        subtitle.setAlignment(Pos.CENTER);

        TextField emailField = styledInput("Email address", "");
        emailField.setMaxWidth(320);

        HBox passRow = createTogglePasswordField("Master password");
        PasswordField passHidden = (PasswordField) passRow.getProperties().get("hidden");
        TextField passVisible = (TextField) passRow.getProperties().get("visible");

        Label errorLbl = new Label();
        errorLbl.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
        errorLbl.setVisible(false);
        errorLbl.setManaged(false);

        Button loginBtn = new Button("Log in  →");
        loginBtn.setCursor(javafx.scene.Cursor.HAND);
        loginBtn.setPrefWidth(155);
        loginBtn.setStyle("-fx-background-color: " + PURPLE + "; -fx-text-fill: #0B1120; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 14 8 14;");

        Button toSignUpBtn = new Button("Create account  👤+");
        toSignUpBtn.setCursor(javafx.scene.Cursor.HAND);
        toSignUpBtn.setPrefWidth(155);
        toSignUpBtn.setStyle("-fx-background-color: #818CF8; -fx-text-fill: #0B1120; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 14 8 14;");

        Runnable submitLogin = () -> {
            String email = emailField.getText().trim().toLowerCase();
            String pass = passHidden.isVisible() ? passHidden.getText() : passVisible.getText();
            if (email.isBlank() || pass.isBlank()) {
                errorLbl.setText("Please enter your email and master password.");
                errorLbl.setVisible(true);
                errorLbl.setManaged(true);
                return;
            }

            VaultDatabase.UserRow user = VaultDatabase.findUser(email);
            if (user == null || !CryptoService.verifyMasterPassword(pass, user.salt(), user.passwordHash())) {
                errorLbl.setText("Invalid email or master password.");
                errorLbl.setVisible(true);
                errorLbl.setManaged(true);
                 return;
            }
            vaultKey = CryptoService.deriveVaultKey(pass, user.salt());
            List<Credential> loadedVault = new ArrayList<>(VaultDatabase.loadVault(email, vaultKey));
            activeUser = new UserAccount(user.fullName(), user.email(), pass, loadedVault);
            showView("Dashboard");
            };

        loginBtn.setOnAction(e -> submitLogin.run());
        passHidden.setOnAction(e -> submitLogin.run());
        passVisible.setOnAction(e -> submitLogin.run());
        toSignUpBtn.setOnAction(e -> showCreateAccountView());

        HBox buttonsRow = new HBox(10, loginBtn, toSignUpBtn);
        buttonsRow.setAlignment(Pos.CENTER);

        Button forgotBtn = new Button("Forgot master password ?");
        forgotBtn.setCursor(javafx.scene.Cursor.HAND);
        forgotBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + WHITE + "; -fx-font-weight: bold; -fx-font-size: 12px;");
        forgotBtn.setOnAction(e -> openForgotMasterPasswordModal(emailField.getText()));

        card.getChildren().addAll(brand, subtitle, emailField, passRow, errorLbl, buttonsRow, forgotBtn);

        StackPane centerWrap = new StackPane(card);
        centerWrap.setStyle("-fx-background-color: " + BACKGROUND + ";");
        root.setCenter(centerWrap);
    }

    private void showCreateAccountView() {
        root.setLeft(null);

        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(360);

        HBox brand = new HBox(10);
        brand.setAlignment(Pos.CENTER);
        ImageView logoImg = createLogoView(34);
        if (logoImg != null) brand.getChildren().add(logoImg);
        Label brandTitle = new Label("Cryptiva");
        brandTitle.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 24px; -fx-font-weight: bold;");
        brand.getChildren().add(brandTitle);

        Label subtitle = new Label("Create a free account");
        subtitle.setStyle("-fx-text-fill: " + MUTED + ";");

        TextField nameField = styledInput("Full name", "");
        nameField.setMaxWidth(320);

        TextField emailField = styledInput("Email", "");
        emailField.setMaxWidth(320);

        HBox passRow = createTogglePasswordField("Password");
        PasswordField passHidden = (PasswordField) passRow.getProperties().get("hidden");
        TextField passVisible = (TextField) passRow.getProperties().get("visible");

        Label errorLbl = new Label();
        errorLbl.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
        errorLbl.setVisible(false);
        errorLbl.setManaged(false);

        Button createBtn = new Button("Create account  👤+");
        createBtn.setCursor(javafx.scene.Cursor.HAND);
        createBtn.setStyle("-fx-background-color: " + PURPLE + "; -fx-text-fill: #0B1120; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 18 8 18;");
        createBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String rawEmail = emailField.getText().trim();
            String emailKey = rawEmail.toLowerCase();
            String pass = passHidden.isVisible() ? passHidden.getText() : passVisible.getText();
            if (name.isBlank() || rawEmail.isBlank() || pass.isBlank()) {
                errorLbl.setText("All fields are required.");
                errorLbl.setVisible(true);
                errorLbl.setManaged(true);
                return;
            }
            if (VaultDatabase.userExists(emailKey)) {
                errorLbl.setText("An account with this email already exists.");
                errorLbl.setVisible(true);
                errorLbl.setManaged(true);
                return;
            }
            VaultDatabase.saveUser(name, emailKey, pass);
            VaultDatabase.UserRow created = VaultDatabase.findUser(emailKey);
            vaultKey = CryptoService.deriveVaultKey(pass, created.salt());
            UserAccount account = new UserAccount(
                name,
                emailKey,
                pass,
                new ArrayList<>()
            );
            activeUser = account;
            showView("Dashboard");
        });

        Label haveAcct = new Label("Already have an account?");
        haveAcct.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold; -fx-font-size: 12px;");

        Button loginLink = new Button("Log in");
        loginLink.setCursor(javafx.scene.Cursor.HAND);
        loginLink.setStyle("-fx-background-color: transparent; -fx-text-fill: " + PURPLE + "; -fx-font-size: 12px; -fx-padding: 0 0 0 4;");
        loginLink.setOnAction(e -> showLoginView());

        HBox footerRow = new HBox(4, haveAcct, loginLink);
        footerRow.setAlignment(Pos.CENTER);

        card.getChildren().addAll(brand, subtitle, nameField, emailField, passRow, errorLbl, createBtn, footerRow);

        StackPane centerWrap = new StackPane(card);
        centerWrap.setStyle("-fx-background-color: " + BACKGROUND + ";");
        root.setCenter(centerWrap);
    }

    private HBox createTogglePasswordField(String prompt) {
        PasswordField hidden = new PasswordField();
        hidden.setPromptText(prompt);
        hidden.setStyle("-fx-background-color: transparent; -fx-text-fill: " + WHITE + "; -fx-prompt-text-fill: " + MUTED + ";");
        HBox.setHgrow(hidden, Priority.ALWAYS);

        TextField visible = new TextField();
        visible.setPromptText(prompt);
        visible.setStyle("-fx-background-color: transparent; -fx-text-fill: " + WHITE + "; -fx-prompt-text-fill: " + MUTED + ";");
        visible.setVisible(false);
        visible.setManaged(false);
        HBox.setHgrow(visible, Priority.ALWAYS);

        Button eyeBtn = new Button("👁");
        eyeBtn.setCursor(javafx.scene.Cursor.HAND);
        eyeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + BLUE + "; -fx-padding: 0 4 0 4;");
        eyeBtn.setOnAction(e -> {
            boolean show = hidden.isVisible();
            if (show) {
                visible.setText(hidden.getText());
            } else {
                hidden.setText(visible.getText());
            }
            hidden.setVisible(!show);
            hidden.setManaged(!show);
            visible.setVisible(show);
            visible.setManaged(show);
        });

        HBox box = new HBox(4, hidden, visible, eyeBtn);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setMaxWidth(320);
        box.setPadding(new Insets(4, 8, 4, 6));
        box.setStyle("-fx-background-color: " + INPUT + "; -fx-background-radius: 6;");
        box.getProperties().put("hidden", hidden);
        box.getProperties().put("visible", visible);
        return box;
    }

    // =========================
    // DASHBOARD
    // =========================

    private VBox createDashboardContent() {
        VBox content = new VBox(18);
        content.setPadding(new Insets(8, 30, 24, 30));
        content.setStyle("-fx-background-color: " + BACKGROUND + ";");

        Label welcome = new Label("Welcome back!");
        welcome.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label desc = new Label("Manage your passwords and secure your digital life.");
        desc.setStyle("-fx-text-fill: " + MUTED + ";");

        Button addBtn = primaryButton("+ Add Password");
        addBtn.setOnAction(e -> {
            openAddPasswordModal();
            showView("Dashboard");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(new VBox(5, welcome, desc), spacer, addBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        List<Credential> activeItems = currentVault().stream()
            .filter(c -> !c.trashed())
            .toList();
        long activeCount = activeItems.size();
        long favCount = activeItems.stream().filter(Credential::favorite).count();

        String status = activeCount == 0 ? "Empty"
            : activeItems.stream().anyMatch(c -> "Weak".equals(c.health())) ? "Needs Attention"
            : "Strong";

        HBox stats = new HBox(18);
        stats.getChildren().addAll(
            createStatCard("/images/key.png", "🔑", String.valueOf(activeCount), "Total passwords", "Stored credentials"),
            createStatCard("/images/star.png", "★", String.valueOf(favCount), "Favorites", "Important accounts"),
            createStatCard("/images/shield.png", "🛡", status, "Security Status", "Vault overview")
        );

        Label tableTitle = new Label("Saved Passwords");
        tableTitle.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 17px; -fx-font-weight: bold;");

        GridPane tableHeader = new GridPane();
        tableHeader.setHgap(10);
        tableHeader.setPadding(new Insets(12, 14, 12, 14));
        tableHeader.setAlignment(Pos.CENTER_LEFT);
        tableHeader.setStyle("-fx-background-color: " + INPUT + "; -fx-background-radius: 8 8 0 0;");

        double[] widths = {28, 24, 18, 18, 12};
        for (double w : widths) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(w);
            tableHeader.getColumnConstraints().add(cc);
        }

        tableHeader.add(headerCol("Website"), 0, 0);
        tableHeader.add(headerCol("Username"), 1, 0);
        tableHeader.add(headerCol("Password"), 2, 0);
        tableHeader.add(headerCol("Category"), 3, 0);
        tableHeader.add(headerCol("Actions"), 4, 0);
    

        VBox rowsBox = new VBox();
        activeItems.stream().limit(4).forEach(c -> rowsBox.getChildren().add(createTableRow(c)));

        VBox table = new VBox(tableHeader, rowsBox);
        table.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 8;");

        content.getChildren().addAll(header, stats, tableTitle, table);
        return content;
    }

    private VBox createStatCard(String icon, String value, String title, String subtitle) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16));
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 8;");

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-text-fill: " + PURPLE + "; -fx-font-size: 13px;");
        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: " + WHITE + ";");
        Label subLbl = new Label(subtitle);
        subLbl.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 11px;");

        card.getChildren().addAll(iconLbl, valLbl, titleLbl, subLbl);
        return card;
    }
    private VBox createStatCard(String imagePath, String fallbackEmoji, String value, String title, String subtitle) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16));
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 8;");

        Node iconNode;
        var stream = getClass().getResourceAsStream(imagePath);
        if (stream != null) {
            ImageView img = new ImageView(new Image(stream));
            img.setFitWidth(16);
            img.setFitHeight(16);
            img.setPreserveRatio(true);
            img.setSmooth(true);
            iconNode = img;
        } else {
            Label emojiLbl = new Label(fallbackEmoji);
            emojiLbl.setStyle("-fx-text-fill: " + PURPLE + "; -fx-font-size: 13px;");
            iconNode = emojiLbl;
        }

        Label valLbl = new Label(value);
        valLbl.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: " + WHITE + ";");
        Label subLbl = new Label(subtitle);
        subLbl.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 11px;");

        card.getChildren().addAll(iconNode, valLbl, titleLbl, subLbl);
        return card;
    }

    private Label headerCol(String text) {
        Label l = new Label(text);
        l.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(l, Priority.ALWAYS);
        l.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-weight: bold;");
        return l;
    }

    private GridPane createTableRow(Credential c) {
        GridPane row = new GridPane();
        row.setHgap(10);
        row.setPadding(new Insets(10, 14, 10, 14));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-border-color: transparent transparent #334155 transparent;");

        double[] widths = {28, 24, 18, 18, 12};
        for (double w : widths) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(w);
            row.getColumnConstraints().add(cc);
        }

        HBox websiteCell = new HBox(10, createWebsiteIconBadge(), cellLbl(c.website()));
        websiteCell.setAlignment(Pos.CENTER_LEFT);

        Button more = new Button("•••");
        more.setCursor(javafx.scene.Cursor.HAND);
        more.setStyle("-fx-background-color: transparent; -fx-text-fill: " + MUTED + ";");
        more.setOnAction(e -> {
            openDetailsModal(c);
            showView("Dashboard");
        });

        row.add(websiteCell, 0, 0);
        row.add(cellLbl(c.username()), 1, 0);
        row.add(cellLbl("••••••••"), 2, 0);
        row.add(cellLbl(c.category()), 3, 0);
        row.add(more, 4, 0);
        return row;
    }

    private Label cellLbl(String text) {
        Label l = new Label(text);
        l.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(l, Priority.ALWAYS);
        l.setStyle("-fx-text-fill: " + WHITE + ";");
        return l;
    }

    // =========================
    // ALL PASSWORDS
    // =========================

    private ScrollPane createAllPasswordsView() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(8, 30, 24, 30));
        box.setStyle("-fx-background-color: " + BACKGROUND + ";");

        Label title = pageTitle("All Passwords");
        Label sub = pageSubtitle("Manage all your saved credentials in one place.");

        TextField search = styledInput("🔍  Search passwords...", searchQuery);
        Button plusBtn = primaryButton("+");
        plusBtn.setOnAction(e -> {
            openAddPasswordModal();
            showView("All Passwords");
        });

        HBox.setHgrow(search, Priority.ALWAYS);
        HBox searchRow = new HBox(10, search, plusBtn);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        String[] cats = {"All", "Personal", "Work", "Social", "Finance"};
        HBox chips = new HBox(8);
        VBox listContainer = new VBox(12);
        listContainer.setPadding(new Insets(14));
        listContainer.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");

        Label countLbl = new Label();
        countLbl.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 15px; -fx-font-weight: bold;");

        Runnable refreshList = () -> {
            listContainer.getChildren().clear();
            List<Credential> filtered = currentVault().stream()
                .filter(c -> !c.trashed())
                .filter(c -> "All".equals(selectedCategory) || c.category().equalsIgnoreCase(selectedCategory))
                .filter(c -> searchQuery.isBlank()
                    || c.website().toLowerCase().contains(searchQuery.toLowerCase())
                    || c.username().toLowerCase().contains(searchQuery.toLowerCase()))
                .toList();

            countLbl.setText("Saved Credentials (" + filtered.size() + ")");
            for (Credential c : filtered) {
                listContainer.getChildren().add(createCredentialCard(c, false, "All Passwords"));
            }
        };

        for (String cat : cats) {
            Button chip = new Button(cat);
            chip.setCursor(javafx.scene.Cursor.HAND);
            chip.setOnAction(e -> {
                selectedCategory = cat;
                showView("All Passwords");
            });
            boolean active = cat.equalsIgnoreCase(selectedCategory);
            chip.setStyle(active
                ? "-fx-background-color: " + PURPLE + "; -fx-text-fill: white; -fx-background-radius: 14; -fx-padding: 5 12 5 12;"
                : "-fx-background-color: " + INPUT + "; -fx-text-fill: " + MUTED + "; -fx-background-radius: 14; -fx-padding: 5 12 5 12;");
            chips.getChildren().add(chip);
        }

        search.textProperty().addListener((obs, oldV, newV) -> {
            searchQuery = newV == null ? "" : newV;
            refreshList.run();
        });

        refreshList.run();
        box.getChildren().addAll(title, sub, searchRow, chips, countLbl, listContainer);
        return wrapScroll(box);
    }

    // =========================
    // FAVORITES
    // =========================

    private ScrollPane createFavoritesView() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(8, 30, 24, 30));
        box.setStyle("-fx-background-color: " + BACKGROUND + ";");

        Label title = pageTitle("Favorites");
        Label sub = pageSubtitle("Quick access to your most important saved credentials.");

        VBox cardGroup = new VBox(12);
        cardGroup.setPadding(new Insets(14));
        cardGroup.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");

        Label badge = new Label();
        badge.setStyle("-fx-background-color: #7F1D1D; -fx-text-fill: #FCA5A5; -fx-font-weight: bold; -fx-padding: 6 12 6 12; -fx-background-radius: 6;");

        Runnable refreshFavorites = () -> {
            List<Credential> favs = currentVault().stream()
                .filter(c -> !c.trashed() && c.favorite())
                .filter(c -> searchQuery.isBlank()
                    || c.website().toLowerCase().contains(searchQuery.toLowerCase())
                    || c.username().toLowerCase().contains(searchQuery.toLowerCase()))
                .toList();

            badge.setText(favs.size() + " Favorites");
            cardGroup.getChildren().clear();
            for (Credential c : favs) {
                cardGroup.getChildren().add(createCredentialCard(c, true, "Favorites"));
            }
        };

        TextField search = styledInput("🔍  Search favorites...", searchQuery);
        HBox.setHgrow(search, Priority.ALWAYS);

        HBox topRow = new HBox(12, search, badge);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label secTitle = new Label("Latest Credentials");
        secTitle.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 15px; -fx-font-weight: bold;");

        search.textProperty().addListener((obs, o, n) -> {
            searchQuery = n == null ? "" : n;
            refreshFavorites.run();
        });

        refreshFavorites.run();
        box.getChildren().addAll(title, sub, topRow, secTitle, cardGroup);
        return wrapScroll(box);
    }
    // =========================
    // RECENTLY ADDED
    // =========================

    private ScrollPane createRecentlyAddedView() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(8, 30, 24, 30));
        box.setStyle("-fx-background-color: " + BACKGROUND + ";");

        Label title = pageTitle("Recently Added");
        Label sub = pageSubtitle("Your latest saved credentials, all in one place.");

        TextField search = styledInput("🔍  Search recently added...", searchQuery);
        HBox.setHgrow(search, Priority.ALWAYS);

        Button sortBtn = new Button(newestFirst ? "Newest first" : "Oldest first");
        sortBtn.setCursor(javafx.scene.Cursor.HAND);
        sortBtn.setStyle("-fx-background-color: #1E3A8A; -fx-text-fill: #93C5FD; -fx-background-radius: 6; -fx-padding: 7 12 7 12;");
        sortBtn.setOnAction(e -> {
            newestFirst = !newestFirst;
            showView("Recently Added");
        });

        HBox filterRow = new HBox(10, search, sortBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);

        VBox list = new VBox(12);
        list.setPadding(new Insets(14));
        list.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");

        Runnable refreshList = () -> {
            list.getChildren().clear();
            String q = searchQuery == null ? "" : searchQuery.toLowerCase();
            List<Credential> items = currentVault().stream()
                .filter(c -> !c.trashed())
                .filter(c -> q.isBlank()
                    || (c.website() != null && c.website().toLowerCase().contains(q))
                    || (c.username() != null && c.username().toLowerCase().contains(q)))
                .collect(Collectors.toList());
            if (!newestFirst) {
                Collections.reverse(items);
            }

            for (Credential c : items) {
                StackPane iconBadge = new StackPane();
                iconBadge.setPrefSize(40, 40);
                iconBadge.setMinSize(40, 40);
                iconBadge.setMaxSize(40, 40);
                iconBadge.setStyle("-fx-background-color: #243046; -fx-background-radius: 8;");

                var globeStream = getClass().getResourceAsStream("/images/globe.png");
                if (globeStream != null) {
                    ImageView globeView = new ImageView(new Image(globeStream));
                    globeView.setFitWidth(20);
                    globeView.setFitHeight(20);
                    globeView.setPreserveRatio(true);
                    globeView.setSmooth(true);
                    iconBadge.getChildren().add(globeView);
                } else {
                    Label fallbackGlobe = new Label("🌐");
                    fallbackGlobe.setStyle("-fx-text-fill: #A5B4FC; -fx-font-size: 16px;");
                    iconBadge.getChildren().add(fallbackGlobe);
                }

                VBox info = new VBox(3);
                Label site = new Label(c.website());
                site.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold; -fx-font-size: 14px;");
                Label user = new Label(c.username());
                user.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");
                Label time = new Label(c.addedLabel());
                time.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
                info.getChildren().addAll(site, user, time);

                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                Button viewBtn = new Button("👁  •••");
                viewBtn.setCursor(javafx.scene.Cursor.HAND);
                viewBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + MUTED + ";");
                viewBtn.setOnAction(e -> {
                    openDetailsModal(c);
                    showView("Recently Added");
                });

                HBox row = new HBox(12, createWebsiteIconBadge(), info, sp, viewBtn);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(8, 6, 8, 6));
                list.getChildren().add(row);
            }
        };

        search.textProperty().addListener((obs, o, n) -> {
            searchQuery = n == null ? "" : n;
            refreshList.run();
        });

        refreshList.run();
        box.getChildren().addAll(title, sub, filterRow, list);
        return wrapScroll(box);
    }


    // =========================
    // PASSWORD HEALTH
    // =========================

    private ScrollPane createPasswordHealthView() {
        VBox box = new VBox(18);
        box.setPadding(new Insets(8, 30, 24, 30));
        box.setStyle("-fx-background-color: " + BACKGROUND + ";");

        Label title = pageTitle("Password Health");
        Label sub = pageSubtitle("An overview of your vault's password security.");

        List<Credential> activeItems = currentVault().stream()
            .filter(c -> !c.trashed())
            .toList();

        long strongCount = activeItems.stream().filter(c -> "Strong".equals(c.health())).count();
        long weakCount = activeItems.stream().filter(c -> "Weak".equals(c.health())).count();
        long reusedCount = activeItems.stream().filter(this::isPasswordReused).count();
        long oldCount = activeItems.stream().filter(this::isPasswordOld).count();

        HBox cards = new HBox(14);
        cards.getChildren().addAll(
            healthMetricCard(String.valueOf(strongCount), "Strong Passwords", "#22C55E"),
            healthMetricCard(String.valueOf(weakCount), "Weak Passwords", "#EF4444"),
            healthMetricCard(String.valueOf(reusedCount), "Reused Passwords", "#60A5FA"),
            healthMetricCard(String.valueOf(oldCount), "Old Passwords", "#F59E0B")
        );

        VBox issuesCard = new VBox(12);
        issuesCard.setPadding(new Insets(16));
        issuesCard.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");

        Label issuesTitle = new Label("Security Issues");
        issuesTitle.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 15px; -fx-font-weight: bold;");
        issuesCard.getChildren().add(issuesTitle);

        List<Credential> flagged = activeItems.stream()
            .filter(c -> !"Strong".equals(c.health()) || isPasswordReused(c) || isPasswordOld(c))
            .toList();

        for (Credential c : flagged) {
            String issueType;
            if (isPasswordReused(c)) {
                issueType = "Reused";
            } else if (isPasswordOld(c)) {
                issueType = "Old";
            } else {
                issueType = c.health();
            }

            Label label = new Label(c.website() + " — " + issueType + " password");
            label.setStyle("-fx-text-fill: " + WHITE + ";");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);

            String tagColor = switch (issueType) {
                case "Weak" -> "#EF4444";
                case "Reused" -> "#8B5CF6";
                case "Old" -> "#F59E0B";
                default -> "#38BDF8";
            };
            Label tag = new Label(issueType);
            tag.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + tagColor + "; -fx-padding: 3 10 3 10; -fx-background-radius: 10; -fx-font-size: 11px;");

            HBox row = new HBox(label, sp, tag);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6, 4, 6, 4));
            issuesCard.getChildren().add(row);
        }

        box.getChildren().addAll(title, sub, cards, issuesCard);
        return wrapScroll(box);
    }

    private VBox healthMetricCard(String num, String label, String colorHex) {
        VBox c = new VBox(6);
        c.setPadding(new Insets(14));
        c.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(c, Priority.ALWAYS);
        c.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 8;");

        Label n = new Label(num);
        n.setStyle("-fx-text-fill: " + colorHex + "; -fx-font-size: 20px; -fx-font-weight: bold;");
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");
        c.getChildren().addAll(n, l);
        return c;
    }

    // =========================
    // TRASH
    // =========================

    private ScrollPane createTrashView() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(8, 30, 24, 30));
        box.setStyle("-fx-background-color: " + BACKGROUND + ";");

        Label title = pageTitle("Trash");
        Label sub = pageSubtitle("Manage your deleted credentials and restore them when needed.");

        VBox banner = new VBox(6);
        banner.setPadding(new Insets(14));
        banner.setStyle("-fx-background-color: #2A1618; -fx-border-color: #7F1D1D; -fx-border-radius: 8; -fx-background-radius: 8;");
        Label bTitle = new Label("⚠  Deleted passwords");
        bTitle.setStyle("-fx-text-fill: #F87171; -fx-font-weight: bold;");
        Label bDesc = new Label("Items in Trash are kept for 30 days before automatic permanent deletion.");
        bDesc.setStyle("-fx-text-fill: #FCA5A5; -fx-font-size: 12px;");
        banner.getChildren().addAll(bTitle, bDesc);

        List<Credential> trashedItems = currentVault().stream().filter(Credential::trashed).toList();

        Label listHeader = new Label("Deleted Items (" + trashedItems.size() + ")");
        listHeader.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 15px; -fx-font-weight: bold;");

        Button emptyBtn = new Button("Empty Trash");
        emptyBtn.setCursor(javafx.scene.Cursor.HAND);
        emptyBtn.setStyle("-fx-background-color: #991B1B; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 12 6 12;");
        emptyBtn.setOnAction(e -> {
            currentVault().removeIf(Credential::trashed);
            showView("Trash");
        });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox headerRow = new HBox(listHeader, sp, emptyBtn);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        VBox itemsBox = new VBox(10);
        itemsBox.setPadding(new Insets(14));
        itemsBox.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 10;");

        for (Credential c : trashedItems) {
            VBox meta = new VBox(2);
            Label site = new Label(c.website());
            site.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold;");
            Label user = new Label(c.username());
            user.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");
            Label del = new Label(c.deletedDate() == null ? "Deleted recently" : c.deletedDate());
            del.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
            meta.getChildren().addAll(site, user, del);

            Region rSp = new Region();
            HBox.setHgrow(rSp, Priority.ALWAYS);

            Button restore = new Button("↺");
            restore.setCursor(javafx.scene.Cursor.HAND);
            restore.setStyle("-fx-background-color: transparent; -fx-text-fill: #38BDF8;");
            restore.setOnAction(e -> {
                replaceCredential(c, c.with(c.website(), c.username(), c.password(), c.category(), c.notes(), c.favorite(), false, null));
                showView("Trash");
            });

            Button permDelete = new Button("🗑");
            permDelete.setCursor(javafx.scene.Cursor.HAND);
            permDelete.setStyle("-fx-background-color: transparent; -fx-text-fill: #F87171;");
            permDelete.setOnAction(e -> {
                currentVault().remove(c);
                syncVaultToDb();
                showView("Trash");
            });

            HBox row = new HBox(10, meta, rSp, restore, permDelete);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(6));
            itemsBox.getChildren().add(row);
        }

        box.getChildren().addAll(title, sub, banner, headerRow, itemsBox);
        return wrapScroll(box);
    }

    // =========================
    // SETTINGS (WITH MODALS)
    // =========================

    private ScrollPane createSettingsScrollView() {
        VBox content = new VBox(14);
        content.setPadding(new Insets(8, 30, 28, 30));
        content.setStyle("-fx-background-color: " + BACKGROUND + ";");

        content.getChildren().addAll(
            pageTitle("Settings"),
            pageSubtitle("Manage your account and security preferences."),
            sectionTitle("Account Settings"),
            createSettingsCard("👤  Account Information", "Email Address", activeUser != null ? activeUser.email() : "")
        );

        VBox securityCard = new VBox(10);
        securityCard.setPadding(new Insets(16));
        securityCard.setMaxWidth(680);
        securityCard.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 8;");

        Button changeMasterBtn = new Button("change");
        changeMasterBtn.setCursor(javafx.scene.Cursor.HAND);
        changeMasterBtn.setStyle("-fx-background-color: #1E3A8A; -fx-text-fill: #93C5FD; -fx-background-radius: 6; -fx-padding: 3 10 3 10;");
        changeMasterBtn.setOnAction(e -> openChangeMasterPasswordModal());

        Region mSp = new Region();
        HBox.setHgrow(mSp, Priority.ALWAYS);
        HBox masterHeader = new HBox(new Label("🔐  Master Password"), mSp, changeMasterBtn);
        ((Label) masterHeader.getChildren().get(0)).setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold;");

        Label changeHint = new Label("Change Master Password");
        changeHint.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");

        Button autoLockBtn = createOnOffButton(true);
        autoLockBtn.setOnAction(e -> openAutoLockModal(autoLockBtn));

        Region aSp = new Region();
        HBox.setHgrow(aSp, Priority.ALWAYS);
        Label autoLockLbl = new Label("Auto-lock");
        autoLockLbl.setStyle("-fx-text-fill: " + MUTED + ";");
        HBox autoLockRow = new HBox(autoLockLbl, aSp, autoLockBtn);
        autoLockRow.setAlignment(Pos.CENTER_LEFT);

        securityCard.getChildren().addAll(masterHeader, changeHint, autoLockRow);

        VBox prefCard = new VBox(10);
        prefCard.setPadding(new Insets(16));
        prefCard.setMaxWidth(680);
        prefCard.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 8;");

        Label prefTitle = new Label("⚙  App Preferences");
        prefTitle.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold;");

        Region tSp = new Region();
        HBox.setHgrow(tSp, Priority.ALWAYS);
        Label tLbl = new Label("Theme");
        tLbl.setStyle("-fx-text-fill: " + MUTED + ";");
        Label tVal = new Label("Dark Mode");
        tVal.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 12px;");
        HBox themeRow = new HBox(tLbl, tSp, tVal);

        Button notifBtn = createOnOffButton(true);
        Region nSp = new Region();
        HBox.setHgrow(nSp, Priority.ALWAYS);
        Label nLbl = new Label("Notifications");
        nLbl.setStyle("-fx-text-fill: " + MUTED + ";");
        HBox notifRow = new HBox(nLbl, nSp, notifBtn);
        notifRow.setAlignment(Pos.CENTER_LEFT);

        prefCard.getChildren().addAll(prefTitle, themeRow, notifRow);

        Button deleteAcctBtn = new Button("Delete Account");
        deleteAcctBtn.setCursor(javafx.scene.Cursor.HAND);
        deleteAcctBtn.setStyle("-fx-background-color: #991B1B; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 6 14 6 14;");
        deleteAcctBtn.setOnAction(e -> openDeleteAccountModal());

        VBox exportCard = createSettingsCard("⇧  Export Vault", "Create an encrypted backup of your saved passwords.", "Export Backup");
        attachCardActionByText(exportCard, "Export Backup", this::exportVaultBackup);

        VBox importCard = createSettingsCard("⇩  Import Vault", "Restore credentials from an existing backup file.", "Choose Backup File");
        attachCardActionByText(importCard, "Choose Backup File", this::importVaultBackup);

        content.getChildren().addAll(
            sectionTitle("Security Settings"), securityCard,
            sectionTitle("Preferences"), prefCard,
            sectionTitle("Import / Export"),
            exportCard,
            importCard,
            deleteAcctBtn
        );

        return wrapScroll(content);
    }

    private VBox createSettingsCard(String title, String line1, String line2) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(16));
        card.setMaxWidth(680);
        card.setStyle("-fx-background-color: " + CARD + "; -fx-background-radius: 8;");

        Label t = new Label(title);
        t.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold;");
        Label l1 = new Label(line1);
        l1.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");
        Label l2 = new Label(line2);
        l2.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 12px;");

        card.getChildren().addAll(t, l1, l2);
        return card;
    }

    // =========================
    // CREDENTIAL CARD & MODALS
    // =========================

    private HBox createCredentialCard(Credential c, boolean favIcon, String returnPage) {
    VBox left = new VBox(4);
    Label site = new Label(c.website());
    site.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold; -fx-font-size: 14px;");
    Label user = new Label(c.username());
    user.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");
    Label cat = new Label(c.category());
    cat.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + MUTED + "; -fx-font-size: 11px; -fx-padding: 2 8 2 8; -fx-background-radius: 10;");
    left.getChildren().addAll(site, user, cat);

    Region sp = new Region();
    HBox.setHgrow(sp, Priority.ALWAYS);

    Label masked = new Label("••••••••••••");
    masked.setStyle("-fx-text-fill: " + MUTED + ";");

    Button eyeBtn = new Button("👁");
    eyeBtn.setCursor(javafx.scene.Cursor.HAND);
    eyeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2DD4BF;");
    eyeBtn.setOnAction(e ->
        masked.setText(masked.getText().startsWith("•") ? c.password() : "••••••••••••")
    );

    Button favBtn = new Button(c.favorite() ? "★" : "☆");
    favBtn.setCursor(javafx.scene.Cursor.HAND);
    favBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + (c.favorite() ? "#FACC15" : MUTED) + ";");
    favBtn.setOnAction(e -> {
        Credential updated = new Credential(
            c.id(),
            c.website(),
            c.username(),
            c.password(),
            c.category(),
            c.notes(),
            c.health(),
            c.addedLabel(),
            !c.favorite(),
            c.trashed(),
            c.deletedDate()
        );
        replaceCredential(c, updated);
        syncVaultToDb();
        showView(returnPage);
    });

    Button editBtn = new Button("✎");
    editBtn.setCursor(javafx.scene.Cursor.HAND);
    editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #60A5FA;");
    editBtn.setOnAction(e -> {
        openEditPasswordModal(c);
        showView(returnPage);
    });

    Button delBtn = new Button("🗑");
    delBtn.setCursor(javafx.scene.Cursor.HAND);
    delBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #F87171;");
    delBtn.setOnAction(e -> {
        Credential updated = new Credential(
            c.id(),
            c.website(),
            c.username(),
            c.password(),
            c.category(),
            c.notes(),
            c.health(),
            c.addedLabel(),
            c.favorite(),
            true,
            "Deleted just now"
        );
        replaceCredential(c, updated);
        syncVaultToDb();
        showView(returnPage);
    });

    HBox row = new HBox(12, createWebsiteIconBadge(), left, sp, eyeBtn, favBtn, editBtn, delBtn, masked);
    row.setAlignment(Pos.CENTER_LEFT);
    row.setPadding(new Insets(10, 8, 10, 8));
    row.setStyle("-fx-background-color: #162033; -fx-background-radius: 8;");
    return row;
}

    private void openAddPasswordModal() {
        Stage dialog = createModal("🛡  Add New Password", 360, 380);
        TextField siteField = styledInput("Website", "");
        TextField userField = styledInput("Username", "");
        TextField passField = styledInput("Password", "");
        ComboBox<String> catBox = new ComboBox<>(javafx.collections.FXCollections.observableArrayList("Personal", "Work", "Social", "Finance", "Entertainment"));
        catBox.setValue("Personal");
        TextField notesField = styledInput("Add Notes", "");

        Button genBtn = secondaryButton("Generate");
        genBtn.setOnAction(e -> passField.setText(openPasswordGeneratorModal()));

        Button saveBtn = primaryButton("Save Password");
        Button cancelBtn = secondaryButton("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());

        saveBtn.setOnAction(e -> {
            if (!siteField.getText().isBlank() && !userField.getText().isBlank()) {
                String password = passField.getText().isBlank() ? "GenPass!2026" : passField.getText();
                String health = evaluatePasswordHealth(password);
                currentVault().add(0, new Credential(
                    UUID.randomUUID().toString(),
                    siteField.getText().trim(),
                    userField.getText().trim(),
                    password,
                    catBox.getValue(),
                    notesField.getText().trim(),
                    health,
                    "Just now",
                    false,
                    false,
                    null
                ));
                syncVaultToDb();
                dialog.close();
            }
        });

        VBox body = new VBox(10, siteField, userField, new HBox(8, passField, genBtn), catBox, notesField, new HBox(10, saveBtn, cancelBtn));
        body.setPadding(new Insets(18));
        body.setStyle("-fx-background-color: " + SIDEBAR + ";");
        dialog.setScene(new Scene(body));
        dialog.showAndWait();
    }

    private void openEditPasswordModal(Credential c) {
        Stage dialog = createModal("🛡  Edit Password", 360, 380);
        TextField siteField = styledInput("Website", c.website());
        TextField userField = styledInput("Username", c.username());
        TextField passField = styledInput("Password", c.password());
        ComboBox<String> catBox = new ComboBox<>(javafx.collections.FXCollections.observableArrayList("Personal", "Work", "Social", "Finance", "Entertainment"));
        catBox.setValue(c.category());
        TextField notesField = styledInput("Add Notes", c.notes());

        Button genBtn = secondaryButton("Generate");
        genBtn.setOnAction(e -> passField.setText(openPasswordGeneratorModal()));

        Button updateBtn = primaryButton("Update Password");
        Button cancelBtn = secondaryButton("Cancel");
        cancelBtn.setOnAction(e -> dialog.close());

        updateBtn.setOnAction(e -> {
    String website = siteField.getText().trim();
    String username = userField.getText().trim();
    String password = passField.getText();
    String category = catBox.getValue();
    String notes = notesField.getText();
    String health = evaluatePasswordHealth(password);

    Credential updated = new Credential(
        c.id(),
        website,
        username,
        password,
        category,
        notes,
        health,
        c.addedLabel(),
        c.favorite(),
        c.trashed(),
        c.deletedDate()
    );

    replaceCredential(c, updated);
    syncVaultToDb();
    dialog.close();
});

        VBox body = new VBox(10, siteField, userField, new HBox(8, passField, genBtn), catBox, notesField, new HBox(10, updateBtn, cancelBtn));
        body.setPadding(new Insets(18));
        body.setStyle("-fx-background-color: " + SIDEBAR + ";");
        dialog.setScene(new Scene(body));
        dialog.showAndWait();
    }

    private void openDetailsModal(Credential c) {
        Stage dialog = createModal("🛡  Password Details", 360, 370);
        TextField siteField = styledInput("Website", c.website());
        TextField userField = styledInput("Username", c.username());
        TextField passField = styledInput("Password", c.password());
        TextField notesField = styledInput("Notes", c.notes().isBlank() ? "No notes added" : c.notes());

        Button editBtn = primaryButton("Edit");
        Button delBtn = dangerButton("Delete");
        Button closeBtn = secondaryButton("Close");

        editBtn.setOnAction(e -> {
            dialog.close();
            openEditPasswordModal(c);
        });
        delBtn.setOnAction(e -> {
            replaceCredential(c, c.with(c.website(), c.username(), c.password(), c.category(), c.notes(), c.favorite(), true, "Deleted just now"));
            dialog.close();
        });
        closeBtn.setOnAction(e -> dialog.close());

        VBox body = new VBox(10,
            detailRow("Website", siteField),
            detailRow("Username", userField),
            detailRow("Password", passField),
            detailRow("Notes", notesField),
            new HBox(10, editBtn, delBtn, closeBtn)
        );
        body.setPadding(new Insets(18));
        body.setStyle("-fx-background-color: " + SIDEBAR + ";");
        dialog.setScene(new Scene(body));
        dialog.showAndWait();
    }

    private String openPasswordGeneratorModal() {
        Stage dialog = createModal("Password Generator", 350, 340);
        TextField output = styledInput("Generated Password", generateRandomPassword(16, true, true, true, true));
        Slider lengthSlider = new Slider(8, 32, 16);
        Label lenLbl = new Label("Password Length: 16");
        lenLbl.setStyle("-fx-text-fill: " + WHITE + ";");

        CheckBox upper = check("Uppercase Letters (A-Z)", true);
        CheckBox lower = check("Lowercase Letters (a-z)", true);
        CheckBox nums = check("Numbers (0-9)", true);
        CheckBox syms = check("Symbols (!@#$)", true);

        Runnable regen = () -> {
            int len = (int) lengthSlider.getValue();
            lenLbl.setText("Password Length: " + len);
            output.setText(generateRandomPassword(len, upper.isSelected(), lower.isSelected(), nums.isSelected(), syms.isSelected()));
        };
        lengthSlider.valueProperty().addListener((o, a, b) -> regen.run());
        upper.setOnAction(e -> regen.run());
        lower.setOnAction(e -> regen.run());
        nums.setOnAction(e -> regen.run());
        syms.setOnAction(e -> regen.run());

        Button genNew = secondaryButton("↻ Generate New Password");
        genNew.setOnAction(e -> regen.run());
        Button useBtn = primaryButton("Use Password");
        Button cancelBtn = secondaryButton("Cancel");
        cancelBtn.setOnAction(e -> {
            output.setText("");
            dialog.close();
        });
        useBtn.setOnAction(e -> dialog.close());

        VBox body = new VBox(8, output, lenLbl, lengthSlider, upper, lower, nums, syms, genNew, new HBox(10, cancelBtn, useBtn));
        body.setPadding(new Insets(16));
        body.setStyle("-fx-background-color: " + SIDEBAR + ";");
        dialog.setScene(new Scene(body));
        dialog.showAndWait();
        return output.getText();
    }

    private void openChangeMasterPasswordModal() {
    Stage modal = new Stage();
    modal.initOwner(stage);
    modal.initModality(javafx.stage.Modality.APPLICATION_MODAL);
    modal.setTitle("Reset Master Password");

    String accountEmail = activeUser != null ? activeUser.email() : "";

    Label infoLbl = new Label("Forgot your master password? We will send a confirmation code to your email.");
    infoLbl.setWrapText(true);
    infoLbl.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");

    Label emailLbl = new Label("Email: " + (accountEmail.isBlank() ? "(none)" : accountEmail));
    emailLbl.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-weight: bold;");

    javafx.scene.control.TextField codeField = new javafx.scene.control.TextField();
    codeField.setPromptText("Enter 6-digit email confirmation code");

    Button sendCodeBtn = new Button("Send Code");
    sendCodeBtn.setCursor(javafx.scene.Cursor.HAND);

    javafx.scene.control.PasswordField newPassField = new javafx.scene.control.PasswordField();
    newPassField.setPromptText("Enter new master password");

    javafx.scene.control.PasswordField confirmPassField = new javafx.scene.control.PasswordField();
    confirmPassField.setPromptText("Confirm new master password");

    Label statusLbl = new Label("");
    statusLbl.setWrapText(true);
    statusLbl.setStyle("-fx-text-fill: #F59E0B; -fx-font-size: 12px;");

    sendCodeBtn.setOnAction(e -> {
        try {
            sendMasterPasswordResetCode(accountEmail);
            statusLbl.setStyle("-fx-text-fill: #34D399; -fx-font-size: 12px;");
            statusLbl.setText("Confirmation code sent to " + accountEmail + " (valid for 10 minutes).");
        } catch (Exception ex) {
            statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
            statusLbl.setText(ex.getMessage());
        }
    });

    Button saveBtn = new Button("Reset Master Password");
    saveBtn.setCursor(javafx.scene.Cursor.HAND);
    saveBtn.setOnAction(e -> {
        try {
            if (!verifyMasterPasswordResetCode(codeField.getText())) {
                statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
                statusLbl.setText("Invalid or expired email confirmation code.");
                return;
            }
            if (!newPassField.getText().equals(confirmPassField.getText())) {
                statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
                statusLbl.setText("New passwords do not match.");
                return;
            }
            completeMasterPasswordReset(newPassField.getText());
            modal.close();
        } catch (Exception ex) {
            statusLbl.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 12px;");
            statusLbl.setText(ex.getMessage());
        }
    });

    HBox codeRow = new HBox(8, codeField, sendCodeBtn);
    VBox root = new VBox(10, infoLbl, emailLbl, codeRow, newPassField, confirmPassField, saveBtn, statusLbl);
    root.setPadding(new Insets(18));
    root.setStyle("-fx-background-color: " + CARD + ";");

    modal.setScene(new javafx.scene.Scene(root, 420, 290));
    modal.showAndWait();
}

    private void openAutoLockModal(Button toggleBtn) {
        Stage dialog = createModal("Auto-Lock Settings", 340, 320);
        CheckBox enable = check("Enable Auto-Lock", "ON".equals(toggleBtn.getText()));
        ToggleGroup group = new ToggleGroup();
        String[] times = {"1 minute", "5 minutes", "10 minutes", "15 minutes", "30 minutes"};
        VBox radios = new VBox(6);
        for (String t : times) {
            RadioButton rb = new RadioButton(t);
            rb.setToggleGroup(group);
            rb.setStyle("-fx-text-fill: " + WHITE + ";");
            if ("5 minutes".equals(t)) rb.setSelected(true);
            radios.getChildren().add(rb);
        }

        Button saveBtn = primaryButton("Save Settings");
        Button cancelBtn = secondaryButton("Cancel");
        saveBtn.setOnAction(e -> {
            boolean on = enable.isSelected();
            toggleBtn.setText(on ? "ON" : "OFF");
            styleOnOffButton(toggleBtn, on);
            dialog.close();
        });
        cancelBtn.setOnAction(e -> dialog.close());

        VBox body = new VBox(10, enable, radios, new HBox(10, cancelBtn, saveBtn));
        body.setPadding(new Insets(16));
        body.setStyle("-fx-background-color: " + SIDEBAR + ";");
        dialog.setScene(new Scene(body));
        dialog.showAndWait();
    }

    private void openDeleteAccountModal() {
        Stage dialog = createModal("⚠  Delete Account", 350, 220);
        Label warn = new Label("Are you absolutely sure? This action cannot be undone.");
        warn.setWrapText(true);
        warn.setStyle("-fx-text-fill: " + MUTED + ";");
        PasswordField confirmPass = new PasswordField();
        confirmPass.setPromptText("Enter your master password to confirm");
        styleField(confirmPass);

        Button delBtn = dangerButton("Delete Account");
        Button cancelBtn = secondaryButton("Cancel");
        delBtn.setOnAction(e -> {
            if (activeUser != null && confirmPass.getText().equals(activeUser.masterPassword())) {
                accounts.remove(activeUser.email().toLowerCase());
                activeUser = null;
                dialog.close();
                showLoginView();
            }
        });
        cancelBtn.setOnAction(e -> dialog.close());

        VBox body = new VBox(12, warn, confirmPass, new HBox(10, cancelBtn, delBtn));
        body.setPadding(new Insets(18));
        body.setStyle("-fx-background-color: " + SIDEBAR + ";");
        dialog.setScene(new Scene(body));
        dialog.showAndWait();
    }

    // =========================
    // HELPERS
    // =========================

    private String pendingResetCode;
private long pendingResetExpiryMs;

private void sendResetConfirmationCode(String email) {
    if (email == null || email.isBlank()) {
        throw new IllegalArgumentException("Enter your account email first.");
    }
    String normalizedEmail = email.trim().toLowerCase();
    if (!VaultDatabase.userExists(normalizedEmail)) {
        throw new IllegalArgumentException("No account found for " + normalizedEmail + ".");
    }

    int code = ThreadLocalRandom.current().nextInt(100000, 1000000);
    pendingResetCode = String.valueOf(code);
    pendingResetExpiryMs = System.currentTimeMillis() + (10 * 60 * 1000L);

    // Replace this line with your SMTP sender when wiring real email delivery
    System.out.println("[Cryptiva] Reset code for " + normalizedEmail + ": " + pendingResetCode);
}

private boolean isValidResetCode(String inputCode) {
    if (pendingResetCode == null || inputCode == null) return false;
    if (System.currentTimeMillis() > pendingResetExpiryMs) {
        pendingResetCode = null;
        return false;
    }
    return pendingResetCode.trim().equals(inputCode.trim());
}



private void openForgotMasterPasswordModal(String prefillEmail) {
    Stage modal = new Stage();
    modal.initOwner(stage);
    modal.initModality(Modality.APPLICATION_MODAL);
    modal.setTitle("Forgot Master Password");

    Label intro = new Label(
        "Request a 6-digit confirmation code by email to set a new master password. " +
        "Warning: because your vault key is derived from your master password, old encrypted vault items cannot be decrypted after a reset and will be cleared."
    );
    intro.setWrapText(true);
    intro.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 12px;");

    TextField emailInput = styledInput("Account email", prefillEmail != null ? prefillEmail : "");
    Button sendCodeBtn = new Button("Send Code");
    sendCodeBtn.setCursor(javafx.scene.Cursor.HAND);
    sendCodeBtn.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + WHITE + "; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 12 8 12;");

    HBox.setHgrow(emailInput, Priority.ALWAYS);
    HBox emailRow = new HBox(8, emailInput, sendCodeBtn);
    emailRow.setAlignment(Pos.CENTER_LEFT);

    TextField codeInput = styledInput("6-digit confirmation code", "");
    PasswordField newPassInput = new PasswordField();
    newPassInput.setPromptText("New master password");
    newPassInput.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + WHITE + "; -fx-prompt-text-fill: " + MUTED + "; -fx-background-radius: 6; -fx-padding: 8 10 8 10;");

    PasswordField confirmPassInput = new PasswordField();
    confirmPassInput.setPromptText("Confirm new master password");
    confirmPassInput.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + WHITE + "; -fx-prompt-text-fill: " + MUTED + "; -fx-background-radius: 6; -fx-padding: 8 10 8 10;");

    Label statusLbl = new Label();
    statusLbl.setWrapText(true);
    statusLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: " + BLUE + ";");

    sendCodeBtn.setOnAction(e -> {
        try {
            sendResetConfirmationCode(emailInput.getText());
            statusLbl.setStyle("-fx-text-fill: #34D399; -fx-font-size: 12px;");
            statusLbl.setText("Confirmation code sent (valid for 10 minutes).");
        } catch (Exception ex) {
            statusLbl.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
            statusLbl.setText(ex.getMessage());
        }
    });

    Button confirmBtn = primaryButton("Confirm Reset");
    confirmBtn.setOnAction(e -> {
        String email = emailInput.getText().trim().toLowerCase();
        String newPass = newPassInput.getText();
        String confirmPass = confirmPassInput.getText();

        if (!isValidResetCode(codeInput.getText())) {
            statusLbl.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
            statusLbl.setText("Invalid or expired confirmation code.");
            return;
        }
        if (newPass.isBlank() || !newPass.equals(confirmPass)) {
            statusLbl.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
            statusLbl.setText("Passwords must match and cannot be blank.");
            return;
        }

        // Update password hash/salt in VaultDatabase and clear old unreadable vault rows
        VaultDatabase.UserRow updatedUser = VaultDatabase.resetMasterPassword(email, newPass);
        pendingResetCode = null;
        pendingResetExpiryMs = 0L;

        vaultKey = CryptoService.deriveVaultKey(newPass, updatedUser.salt());
        activeUser = new UserAccount(updatedUser.fullName(), updatedUser.email(), newPass, new ArrayList<>());
        modal.close();
        showView("Dashboard");
    });

    VBox layout = new VBox(10, intro, emailRow, codeInput, newPassInput, confirmPassInput, confirmBtn, statusLbl);
    layout.setPadding(new Insets(18));
    layout.setStyle("-fx-background-color: " + BACKGROUND + ";");

    modal.setScene(new Scene(layout, 440, 340));
    modal.showAndWait();
}

    private String pendingResetCode;
private long pendingResetExpiryMs;

private void sendMasterPasswordResetCode(String targetEmail) {
    if (targetEmail == null || targetEmail.isBlank()) {
        throw new IllegalArgumentException("No email address found for this account.");
    }
    int codeInt = java.security.ThreadLocalRandom.current().nextInt(100000, 1000000);
    pendingResetCode = String.valueOf(codeInt);
    pendingResetExpiryMs = System.currentTimeMillis() + (10 * 60 * 1000L);

    // TODO: Wire your real SMTP/mail sender here instead of console output
    System.out.println("[Cryptiva] Confirmation code for " + targetEmail + ": " + pendingResetCode);
}

private boolean verifyMasterPasswordResetCode(String inputCode) {
    if (pendingResetCode == null || inputCode == null) return false;
    if (System.currentTimeMillis() > pendingResetExpiryMs) {
        pendingResetCode = null;
        return false;
    }
    return pendingResetCode.trim().equals(inputCode.trim());
}

private void completeMasterPasswordReset(String newMasterPassword) {
    if (newMasterPassword == null || newMasterPassword.length() < 8) {
        throw new IllegalArgumentException("New master password must be at least 8 characters.");
    }
    // Re-derive / update master password + re-encrypt vaultKey with new master key
    this.vaultKey = CryptoService.deriveKey(newMasterPassword, activeUser); // adjust to your CryptoService / DB method
    syncVaultToDb();
    pendingResetCode = null;
    pendingResetExpiryMs = 0L;
}

    private boolean isPasswordOld(Credential c) {
    if (c == null || c.addedLabel() == null || c.addedLabel().isBlank()) return false;
    String label = c.addedLabel().trim().toLowerCase();

    if (label.contains("year") || label.contains("yr")) {
        int n = extractLeadingInt(label);
        return n >= 1 || label.startsWith("a year") || label.startsWith("1 year");
    }
    if (label.contains("month") || label.contains("mo")) {
        int n = extractLeadingInt(label);
        return n >= 3; // treat 3+ months as old; adjust threshold as needed
    }
    if (label.contains("day")) {
        int n = extractLeadingInt(label);
        return n >= 90;
    }
    return false;
}

private int extractLeadingInt(String text) {
    String digits = text.replaceAll("^\\D*(\\d+).*$", "$1");
    try {
        return digits.equals(text) ? 0 : Integer.parseInt(digits);
    } catch (NumberFormatException e) {
        return 0;
    }
}


    private void attachCardActionByText(VBox card, String actionText, Runnable action) {
    for (Node node : card.lookupAll("*")) {
        if (node instanceof Labeled labeled && actionText.equals(labeled.getText())) {
            labeled.setCursor(javafx.scene.Cursor.HAND);
            labeled.setOnMouseClicked(e -> action.run());
            if (labeled instanceof ButtonBase btn) {
                btn.setOnAction(e -> action.run());
            }
        }
    }
}


    private void attachCardAction(VBox card, Runnable action) {
    card.lookupAll(".button").forEach(node -> {
        if (node instanceof Button btn) {
            btn.setCursor(javafx.scene.Cursor.HAND);
            btn.setOnAction(e -> action.run());
        }
    });
}

    private String serializeVaultPayload(List<Credential> items) {
    StringBuilder sb = new StringBuilder("CRYPTIVA_V1\n");
    for (Credential c : items) {
        sb.append(encodeField(c.website())).append("|")
          .append(encodeField(c.username())).append("|")
          .append(encodeField(c.password())).append("|")
          .append(encodeField(c.category())).append("|")
          .append(encodeField(c.notes())).append("|")
          .append(encodeField(c.health())).append("|")
          .append(encodeField(c.addedLabel())).append("|")
          .append(c.favorite() ? "1" : "0").append("|")
          .append(c.trashed() ? "1" : "0").append("|")
          .append(encodeField(c.deletedDate()))
          .append("\n");
    }
    return sb.toString();
}

private String encodeField(String value) {
    String safe = value == null ? "" : value;
    return java.util.Base64.getEncoder().encodeToString(safe.getBytes(java.nio.charset.StandardCharsets.UTF_8));
}

private String decodeField(String encoded) {
    if (encoded == null || encoded.isEmpty()) return "";
    return new String(java.util.Base64.getDecoder().decode(encoded), java.nio.charset.StandardCharsets.UTF_8);
}

private void exportVaultBackup() {
    if (activeUser == null || vaultKey == null) return;
    javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
    chooser.setTitle("Export Encrypted Vault Backup");
    chooser.setInitialFileName("cryptiva-backup.enc");
    chooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Encrypted Vault (*.enc)", "*.enc"));

    java.io.File file = chooser.showSaveDialog(stage);
    if (file == null) return;

    try {
        String plain = serializeVaultPayload(currentVault());
        String encrypted = CryptoService.encrypt(plain, vaultKey);
        java.nio.file.Files.writeString(file.toPath(), encrypted, java.nio.charset.StandardCharsets.UTF_8);
    } catch (Exception ex) {
        throw new RuntimeException("Failed to export vault backup", ex);
    }
}

private void importVaultBackup() {
    if (activeUser == null || vaultKey == null) return;
    javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
    chooser.setTitle("Import Encrypted Vault Backup");
    chooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Encrypted Vault (*.enc)", "*.enc", "*.txt"));

    java.io.File file = chooser.showOpenDialog(stage);
    if (file == null) return;

    try {
        String encrypted = java.nio.file.Files.readString(file.toPath(), java.nio.charset.StandardCharsets.UTF_8).trim();
        String decrypted = CryptoService.decrypt(encrypted, vaultKey);
        String[] lines = decrypted.split("\\R");
        if (lines.length == 0 || !"CRYPTIVA_V1".equals(lines[0])) {
            throw new IllegalArgumentException("Invalid backup format");
        }

        List<Credential> target = currentVault();
        int idx = target.size() + 1;
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isBlank()) continue;
            String[] parts = lines[i].split("\\|", -1);
            if (parts.length < 10) continue;

            String pw = decodeField(parts[2]);
            String health = parts[5].isBlank() ? evaluatePasswordHealth(pw) : decodeField(parts[5]);
            String delDate = decodeField(parts[9]);

            target.add(new Credential(
                "imp-" + UUID.randomUUID() + "-" + (idx++),
                decodeField(parts[0]),
                decodeField(parts[1]),
                pw,
                decodeField(parts[3]),
                decodeField(parts[4]),
                health,
                decodeField(parts[6]).isBlank() ? "Imported" : decodeField(parts[6]),
                "1".equals(parts[7]),
                "1".equals(parts[8]),
                delDate.isBlank() ? null : delDate
            ));
        }
        syncVaultToDb();
        showView("Settings"); 
    } catch (Exception ex) {
        throw new RuntimeException("Failed to import vault backup", ex);
    }
}

    private java.util.Map<String, java.util.List<Credential>> getReusedPasswordGroups() {
        return currentVault().stream()
            .filter(c -> !c.trashed() && c.password() != null && !c.password().isBlank())
            .collect(java.util.stream.Collectors.groupingBy(Credential::password))
            .entrySet().stream()
            .filter(e -> e.getValue().size() > 1)
            .collect(java.util.stream.Collectors.toMap(
                java.util.Map.Entry::getKey,
                java.util.Map.Entry::getValue
            ));
    }

    private java.util.List<Credential> getReusedCredentials() {
        return currentVault().stream()
            .filter(c -> !c.trashed() && isPasswordReused(c))
            .toList();
    }

    private boolean isPasswordReused(Credential target) {
        if (target.password() == null || target.password().isBlank()) return false;
        long count = currentVault().stream()
            .filter(c -> !c.trashed() && target.password().equals(c.password()))
            .count();
        return count > 1;
    }
    
    private String evaluatePasswordHealth(String pw) {
    if (pw == null || pw.length() < 8) return "Weak";
    boolean hasUpper = pw.chars().anyMatch(Character::isUpperCase);
    boolean hasLower = pw.chars().anyMatch(Character::isLowerCase);
    boolean hasDigit = pw.chars().anyMatch(Character::isDigit);
    boolean hasSymbol = pw.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));
    int score = (hasUpper ? 1 : 0) + (hasLower ? 1 : 0) + (hasDigit ? 1 : 0) + (hasSymbol ? 1 : 0);
    if (pw.length() >= 12 && score >= 3) return "Strong";
    if (score >= 2) return "Fair";
    return "Weak";
}  
    private StackPane createWebsiteIconBadge() {
        StackPane badge = new StackPane();
        badge.setPrefSize(40, 40);
        badge.setMinSize(40, 40);
        badge.setMaxSize(40, 40);
        badge.setStyle("-fx-background-color: #243046; -fx-background-radius: 8;");

        var stream = getClass().getResourceAsStream("/images/globe.png");
        if (stream != null) {
            ImageView view = new ImageView(new Image(stream));
            view.setFitWidth(20);
            view.setFitHeight(20);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            badge.getChildren().add(view);
        } else {
            Label fallback = new Label("🌐");
            fallback.setStyle("-fx-text-fill: #A5B4FC; -fx-font-size: 16px;");
            badge.getChildren().add(fallback);
        }
        return badge;
    }


    private ImageView createLogoView(double size) {
        var stream = getClass().getResourceAsStream("/images/logo.png");
        if (stream == null) {
            return null;
        }
    ImageView view = new ImageView(new Image(stream));
    view.setFitWidth(size);
    view.setFitHeight(size);
    view.setPreserveRatio(true);
    view.setSmooth(true);
    return view;
    }

    private Stage createModal(String title, int w, int h) {
        Stage d = new Stage();
        d.initOwner(stage);
        d.initModality(Modality.APPLICATION_MODAL);
        d.setTitle(title);
        d.setWidth(w);
        d.setHeight(h);
        return d;
    }

    private VBox detailRow(String label, Control field) {
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: " + MUTED + "; -fx-font-size: 11px;");
        return new VBox(3, l, field);
    }

    private ScrollPane wrapScroll(Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: " + BACKGROUND + "; -fx-background-color: " + BACKGROUND + ";");
        return sp;
    }

    private Label pageTitle(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 24px; -fx-font-weight: bold;");
        return l;
    }

    private Label pageSubtitle(String s) {
        Label l = new Label(s);
        l.setStyle("-fx-text-fill: " + MUTED + ";");
        return l;
    }

    private Label sectionTitle(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill: " + WHITE + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        return l;
    }

    private TextField styledInput(String prompt, String val) {
        TextField tf = new TextField(val);
        tf.setPromptText(prompt);
        styleField(tf);
        return tf;
    }

    private void styleField(TextInputControl tf) {
        tf.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + WHITE + "; -fx-prompt-text-fill: " + MUTED + "; -fx-background-radius: 6; -fx-padding: 8 10 8 10;");
    }

    private CheckBox check(String text, boolean selected) {
        CheckBox cb = new CheckBox(text);
        cb.setSelected(selected);
        cb.setStyle("-fx-text-fill: " + WHITE + ";");
        return cb;
    }

    private Button primaryButton(String text) {
        Button b = new Button(text);
        b.setCursor(javafx.scene.Cursor.HAND);
        b.setStyle("-fx-background-color: " + PURPLE + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 14 8 14;");
        return b;
    }

    private Button secondaryButton(String text) {
        Button b = new Button(text);
        b.setCursor(javafx.scene.Cursor.HAND);
        b.setStyle("-fx-background-color: " + INPUT + "; -fx-text-fill: " + WHITE + "; -fx-background-radius: 6; -fx-padding: 8 12 8 12;");
        return b;
    }

    private Button dangerButton(String text) {
        Button b = new Button(text);
        b.setCursor(javafx.scene.Cursor.HAND);
        b.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 14 8 14;");
        return b;
    }

    private Button createOnOffButton(boolean initialOn) {
        Button btn = new Button(initialOn ? "ON" : "OFF");
        btn.setCursor(javafx.scene.Cursor.HAND);
        styleOnOffButton(btn, initialOn);
        btn.setOnAction(e -> {
            boolean next = "OFF".equals(btn.getText());
            btn.setText(next ? "ON" : "OFF");
            styleOnOffButton(btn, next);
        });
        return btn;
    }

    private void styleOnOffButton(Button btn, boolean isOn) {
        btn.setStyle(isOn
            ? "-fx-background-color: #14532D; -fx-text-fill: #22C55E; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 3 12 3 12;"
            : "-fx-background-color: #334155; -fx-text-fill: #CBD5E1; -fx-font-weight: bold; -fx-background-radius: 12; -fx-padding: 3 12 3 12;");
    }

    private String generateRandomPassword(int len, boolean up, boolean lo, boolean num, boolean sym) {
        StringBuilder pool = new StringBuilder();
        if (up) pool.append("ABCDEFGHIJKLMNOPQRSTUVWXYZ");
        if (lo) pool.append("abcdefghijklmnopqrstuvwxyz");
        if (num) pool.append("0123456789");
        if (sym) pool.append("!@#$%^&*()-_=+");
        if (pool.isEmpty()) pool.append("abcdefghijklmnopqrstuvwxyz0123456789");

        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(pool.charAt(rnd.nextInt(pool.length())));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
