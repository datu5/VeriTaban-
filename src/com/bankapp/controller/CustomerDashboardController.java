package com.bankapp.controller;

import com.bankapp.model.BankAccount;
import com.bankapp.model.CardLimitRequest;
import com.bankapp.model.FavoriteContact;
import com.bankapp.model.LoanRequest;
import com.bankapp.model.ServiceProvider;
import com.bankapp.model.TransactionRecord;
import com.bankapp.model.TxType;
import com.bankapp.model.User;
import com.bankapp.model.VirtualCard;
import com.bankapp.ui.ThemeManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.List;

public class CustomerDashboardController {

    private final AppContext ctx;
    private final Runnable onLogout;
    private final User currentUser;

    private final ObservableList<BankAccount> accounts = FXCollections.observableArrayList();
    private final ObservableList<VirtualCard> cards = FXCollections.observableArrayList();
    private final ObservableList<FavoriteContact> contacts = FXCollections.observableArrayList();
    private final ObservableList<ServiceProvider> providers = FXCollections.observableArrayList();
    private final ObservableList<TransactionRecord> transactions = FXCollections.observableArrayList();
    private final ObservableList<LoanRequest> loans = FXCollections.observableArrayList();
    private final ObservableList<CardLimitRequest> limitRequests = FXCollections.observableArrayList();

    private ComboBox<BankAccount> activeAccountCombo;
    private Label heroCardNameLabel;
    private Label heroBalanceLabel;

    private StackPane bodyStack;
    private Node mainView;
    private Node profileView;
    private Button mainNavBtn;
    private Button profileNavBtn;

    public CustomerDashboardController(AppContext ctx, Runnable onLogout) {
        this.ctx = ctx;
        this.onLogout = onLogout;
        this.currentUser = ctx.getCurrentUser();
    }

    public Parent buildView() {
        BorderPane root = new BorderPane();
        root.setTop(buildTopBar());

        bodyStack = new StackPane();
        bodyStack.setPadding(new Insets(20));

        mainView = buildMainView();
        profileView = buildProfileView();
        bodyStack.getChildren().setAll(mainView);

        root.setCenter(bodyStack);
        refreshAll();
        return root;
    }

    private HBox buildTopBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("topbar");

        mainNavBtn = new Button("Main");
        mainNavBtn.getStyleClass().add("nav-pill-active");

        profileNavBtn = new Button("Profil");
        profileNavBtn.getStyleClass().add("nav-pill");

        mainNavBtn.setOnAction(e -> {
            bodyStack.getChildren().setAll(mainView);
            setActiveNav(mainNavBtn);
            refreshAll();
        });

        profileNavBtn.setOnAction(e -> {
            bodyStack.getChildren().setAll(profileView);
            setActiveNav(profileNavBtn);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        activeAccountCombo = new ComboBox<>(accounts);
        activeAccountCombo.setPrefWidth(260);
        activeAccountCombo.setOnAction(e -> refreshAccountScopedData());

        Button logoutBtn = new Button("Çıkış");
        logoutBtn.getStyleClass().add("btn-danger");
        logoutBtn.setOnAction(e -> {
            ctx.setCurrentUser(null);
            if (onLogout != null) {
                onLogout.run();
            }
        });

        bar.getChildren().addAll(mainNavBtn, profileNavBtn, spacer, activeAccountCombo, logoutBtn);
        return bar;
    }

    private void setActiveNav(Button active) {
        mainNavBtn.getStyleClass().removeAll("nav-pill", "nav-pill-active");
        profileNavBtn.getStyleClass().removeAll("nav-pill", "nav-pill-active");

        if (active == mainNavBtn) {
            mainNavBtn.getStyleClass().add("nav-pill-active");
            profileNavBtn.getStyleClass().add("nav-pill");
        } else {
            profileNavBtn.getStyleClass().add("nav-pill-active");
            mainNavBtn.getStyleClass().add("nav-pill");
        }
    }

    private VBox buildMainView() {
        VBox container = new VBox(18);
        container.setMaxWidth(1020);

        String fullName = currentUser != null ? currentUser.getFullName() : "Müşteri";
        Label welcome = new Label("Hoş geldin, " + fullName);
        welcome.getStyleClass().add("welcome-title");

        HBox heroCard = new HBox();
        heroCard.setAlignment(Pos.CENTER_LEFT);
        heroCard.getStyleClass().add("hero-card");

        heroCardNameLabel = new Label("Kart adı");
        heroCardNameLabel.getStyleClass().add("hero-card-name");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        heroBalanceLabel = new Label("0.00 TRY");
        heroBalanceLabel.getStyleClass().add("hero-balance");

        heroCard.getChildren().addAll(heroCardNameLabel, spacer, heroBalanceLabel);
        heroCard.setOnMouseClicked(e -> showAccountAndCardDetails());

        GridPane actionGrid = new GridPane();
        actionGrid.setHgap(14);
        actionGrid.setVgap(14);
        actionGrid.getStyleClass().add("action-panel");

        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.33);
            actionGrid.getColumnConstraints().add(cc);
        }

        Button openAccBtn = makeActionBtn("Hesap aç");
        openAccBtn.setOnAction(e -> openAccountDialog());

        Button cardsBtn = makeActionBtn("Kartlar");
        cardsBtn.setOnAction(e -> openCardsDialog());

        Button transferBtn = makeActionBtn("Transfer");
        transferBtn.setOnAction(e -> openTransferAndContactsDialog());

        Button loanBtn = makeActionBtn("Kredi");
        loanBtn.setOnAction(e -> openLoanDialog());

        Button limitReqBtn = makeActionBtn("Talep");
        limitReqBtn.setOnAction(e -> openLimitRequestDialog());

        Button historyBtn = makeActionBtn("İşlem Geçmişi");
        historyBtn.setOnAction(e -> openHistoryDialog());

        Button paymentBtn = makeActionBtn("Ödeme");
        paymentBtn.setOnAction(e -> openPaymentDialog());

        actionGrid.add(openAccBtn, 0, 0);
        actionGrid.add(cardsBtn, 1, 0);
        actionGrid.add(transferBtn, 2, 0);

        actionGrid.add(loanBtn, 0, 1);
        actionGrid.add(limitReqBtn, 1, 1);
        actionGrid.add(historyBtn, 2, 1);

        actionGrid.add(paymentBtn, 0, 2);

        container.getChildren().addAll(welcome, heroCard, actionGrid);
        return container;
    }

    private Button makeActionBtn(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("action-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private VBox buildProfileView() {
        VBox box = new VBox(14);
        box.setMaxWidth(640);

        VBox card = new VBox(12);
        card.getStyleClass().add("surface-card");

        Label title = new Label("Profil Bilgileri");
        title.getStyleClass().add("section-title");

        Label nameLbl = new Label("Ad Soyad: " + (currentUser != null ? currentUser.getFullName() : "-"));
        Label emailLbl = new Label("E-posta (Gmail): " + (currentUser != null ? currentUser.getEmail() : "-"));
        Label phoneLbl = new Label("Telefon: " + (currentUser != null ? currentUser.getPhone() : "-"));
        Label roleLbl = new Label("Rol: " + (currentUser != null && currentUser.getRole() != null ? currentUser.getRole().name() : "-"));

        card.getChildren().addAll(title, nameLbl, emailLbl, phoneLbl, roleLbl);
        box.getChildren().add(card);
        return box;
    }

    private void showAccountAndCardDetails() {
        BankAccount acc = getSelectedAccount();
        if (acc == null) return;

        VirtualCard matchingCard = findCardForAccount(acc);
        StringBuilder sb = new StringBuilder();
        sb.append("Hesap Adı: ").append(acc.getTitle()).append("\n");
        sb.append("Hesap Numarası: ").append(acc.getAccountNumber()).append("\n");
        sb.append("Bakiye: ").append(acc.getBalance()).append(" ").append(acc.getCurrency()).append("\n\n");

        if (matchingCard != null) {
            sb.append("Kart Adı: ").append(matchingCard.getCardName()).append("\n");
            sb.append("Kart Numarası: ").append(matchingCard.getMaskedNumber()).append("\n");
            sb.append("Kart Limiti: ").append(matchingCard.getSpendingLimit());
        } else {
            sb.append("Bu hesaba bağlı sanal kart bulunmuyor.");
        }
        ThemeManager.showInfo("Hesap ve Kart Detayı", sb.toString());
    }

    private void openAccountDialog() {
        if (currentUser == null) return;
        Stage dialog = new Stage();
        dialog.setTitle("Yeni Hesap Aç");

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("surface-card");

        TextField nameField = new TextField();
        nameField.setPromptText("Hesap ve kart adı (örn. Günlük)");

        ComboBox<String> currencyBox = new ComboBox<>(FXCollections.observableArrayList("TRY", "USD", "EUR"));
        currencyBox.getSelectionModel().selectFirst();

        TextField initialLimitField = new TextField();
        initialLimitField.setPromptText("Sanal kart limiti (örn. 5000)");

        Button saveBtn = new Button("Hesap ve Kart Oluştur");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> {
            try {
                String title = nameField.getText().trim();
                if (title.isEmpty()) {
                    ThemeManager.showInfo("Uyarı", "Hesap adı girin.");
                    return;
                }
                long newAccountId = ctx.bankingService.openAccount(currentUser, title, currencyBox.getValue());
                refreshAll();

                BankAccount created = accounts.stream()
                        .filter(a -> a.getId() == newAccountId)
                        .findFirst()
                        .orElse(accounts.isEmpty() ? null : accounts.get(accounts.size() - 1));

                if (created != null) {
                    activeAccountCombo.setValue(created);
                    String limitText = initialLimitField.getText().trim();
                    if (!limitText.isEmpty()) {
                        ctx.bankingService.createVirtualCard(created.getId(), title, new BigDecimal(limitText));
                    }
                }
                refreshAll();
                dialog.close();
                ThemeManager.showInfo("Başarılı", "Hesap oluşturuldu.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        root.getChildren().addAll(new Label("Yeni Hesap"), nameField, currencyBox, initialLimitField, saveBtn);
        Scene scene = new Scene(root, 380, 270);
        ThemeManager.applyTheme(scene);
        dialog.setScene(scene);
        dialog.show();
    }

    private void openCardsDialog() {
        BankAccount acc = getSelectedAccount();
        if (acc == null) return;

        Stage dialog = new Stage();
        dialog.setTitle("Kartlar — " + acc.getTitle());

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("surface-card");

        TextField limitField = new TextField();
        limitField.setPromptText("Limit (örn. 5000)");

        Button createBtn = new Button("Bu Hesap Adıyla Sanal Kart Aç");
        createBtn.getStyleClass().add("btn-primary");
        createBtn.setOnAction(e -> {
            try {
                BigDecimal limit = new BigDecimal(limitField.getText().trim());
                ctx.bankingService.createVirtualCard(acc.getId(), acc.getTitle(), limit);
                refreshAccountScopedData();
                limitField.clear();
            } catch (Exception ex) {
                showError(ex);
            }
        });

        TableView<VirtualCard> table = new TableView<>(cards);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        TableColumn<VirtualCard, String> cName = new TableColumn<>("Kart Adı");
        cName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCardName()));
        TableColumn<VirtualCard, String> cNum = new TableColumn<>("Numara");
        cNum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMaskedNumber()));
        TableColumn<VirtualCard, String> cLim = new TableColumn<>("Limit");
        cLim.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSpendingLimit().toPlainString()));
        table.getColumns().addAll(cName, cNum, cLim);

        root.getChildren().addAll(new HBox(10, limitField, createBtn), table);
        Scene scene = new Scene(root, 540, 360);
        ThemeManager.applyTheme(scene);
        dialog.setScene(scene);
        dialog.show();
    }

    private void openTransferAndContactsDialog() {
        BankAccount src = getSelectedAccount();
        if (src == null || currentUser == null) return;

        Stage dialog = new Stage();
        dialog.setTitle("Transfer & Rehber");

        VBox root = new VBox(14);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("surface-card");

        ComboBox<FavoriteContact> contactCombo = new ComboBox<>(contacts);
        contactCombo.setPromptText("Rehberden kişi seç");

        TextField targetField = new TextField();
        targetField.setPromptText("Alıcı Telefon veya Hesap No (MB...)");
        contactCombo.setOnAction(e -> {
            FavoriteContact c = contactCombo.getValue();
            if (c != null) {
                String accNo = c.getTargetAccountNumber();
                targetField.setText((accNo != null && !accNo.isBlank()) ? accNo : c.getTargetPhone());
            }
        });

        TextField amountField = new TextField();
        amountField.setPromptText("Tutar");
        TextField descField = new TextField();
        descField.setPromptText("Açıklama");

        Button sendBtn = new Button("Transfer Yap");
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setOnAction(e -> {
            try {
                ctx.bankingService.instantTransfer(
                        src.getId(),
                        targetField.getText().trim(),
                        new BigDecimal(amountField.getText().trim()),
                        descField.getText().trim()
                );
                refreshAll();
                dialog.close();
                ThemeManager.showInfo("Başarılı", "Transfer tamamlandı.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        Label contactTitle = new Label("Rehbere Kişi Ekle");
        contactTitle.getStyleClass().add("section-title");

        TextField aliasField = new TextField();
        aliasField.setPromptText("Takma ad");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Telefon");
        TextField accField = new TextField();
        accField.setPromptText("Hesap No (MB...)");

        Button addContactBtn = new Button("Rehbere Kaydet");
        addContactBtn.getStyleClass().add("btn-primary");
        addContactBtn.setOnAction(e -> {
            try {
                FavoriteContact fc = new FavoriteContact();
                fc.setAlias(aliasField.getText().trim());
                fc.setTargetPhone(phoneField.getText().trim());
                fc.setTargetAccountNumber(accField.getText().trim());

                ctx.bankingService.addContact(fc);
                contacts.setAll(ctx.bankingService.listContacts(currentUser.getId(), null));
                aliasField.clear();
                phoneField.clear();
                accField.clear();
                ThemeManager.showInfo("Başarılı", "Kişi rehbere eklendi.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        root.getChildren().addAll(
                new Label("Para Transferi"), contactCombo, targetField, amountField, descField, sendBtn,
                contactTitle, new HBox(8, aliasField, phoneField, accField, addContactBtn)
        );

        Scene scene = new Scene(root, 600, 420);
        ThemeManager.applyTheme(scene);
        dialog.setScene(scene);
        dialog.show();
    }

    private void openPaymentDialog() {
        BankAccount src = getSelectedAccount();
        if (src == null) return;

        Stage dialog = new Stage();
        dialog.setTitle("Fatura & Operatör Ödemesi");

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("surface-card");

        ComboBox<ServiceProvider> providerCombo = new ComboBox<>(providers);
        TextField subField = new TextField();
        subField.setPromptText("Abone No veya GSM");
        TextField amountField = new TextField();
        amountField.setPromptText("Tutar");

        Button payBtn = new Button("Ödeme Yap");
        payBtn.getStyleClass().add("btn-primary");
        payBtn.setOnAction(e -> {
            try {
                ServiceProvider p = providerCombo.getValue();
                if (p == null) return;
                TxType type = "MOBILE_OPERATOR".equalsIgnoreCase(p.getCategory()) ? TxType.TOPUP : TxType.BILL;
                ctx.bankingService.payService(
                        src.getId(),
                        p.getId(),
                        type,
                        new BigDecimal(amountField.getText().trim()),
                        subField.getText().trim()
                );
                refreshAll();
                dialog.close();
                ThemeManager.showInfo("Başarılı", "Ödeme tamamlandı.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        root.getChildren().addAll(new Label("Ödeme"), providerCombo, subField, amountField, payBtn);
        Scene scene = new Scene(root, 400, 260);
        ThemeManager.applyTheme(scene);
        dialog.setScene(scene);
        dialog.show();
    }

    private void openLoanDialog() {
        BankAccount acc = getSelectedAccount();
        if (acc == null || currentUser == null) return;

        Stage dialog = new Stage();
        dialog.setTitle("Kredi Talebi");

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("surface-card");

        TextField amtField = new TextField();
        amtField.setPromptText("Tutar");
        TextField termField = new TextField();
        termField.setPromptText("Vade (ay)");

        Button sendBtn = new Button("Talep Gönder");
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setOnAction(e -> {
            try {
                ctx.bankingService.submitLoanRequest(
                        currentUser,
                        acc.getId(),
                        new BigDecimal(amtField.getText().trim()),
                        Integer.parseInt(termField.getText().trim())
                );
                refreshAll();
                dialog.close();
                ThemeManager.showInfo("Başarılı", "Kredi talebi onay bekliyor.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        TableView<LoanRequest> table = new TableView<>(loans);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        TableColumn<LoanRequest, String> cAmt = new TableColumn<>("Tutar");
        cAmt.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAmount().toPlainString()));
        TableColumn<LoanRequest, String> cSt = new TableColumn<>("Durum");
        cSt.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().name()));
        table.getColumns().addAll(cAmt, cSt);

        root.getChildren().addAll(amtField, termField, sendBtn, table);
        Scene scene = new Scene(root, 440, 340);
        ThemeManager.applyTheme(scene);
        dialog.setScene(scene);
        dialog.show();
    }

    private void openLimitRequestDialog() {
        ComboBox<VirtualCard> cardCombo = new ComboBox<>(cards);
        TextField limitField = new TextField();
        limitField.setPromptText("Yeni limit");

        Stage dialog = new Stage();
        dialog.setTitle("Kart Limit Talebi");

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("surface-card");

        Button sendBtn = new Button("Limit Talebi Gönder");
        sendBtn.getStyleClass().add("btn-primary");
        sendBtn.setOnAction(e -> {
            try {
                VirtualCard c = cardCombo.getValue();
                if (c == null) return;
                ctx.bankingService.submitCardLimitRequest(c.getId(), new BigDecimal(limitField.getText().trim()));
                refreshAll();
                dialog.close();
                ThemeManager.showInfo("Başarılı", "Limit talebi onay bekliyor.");
            } catch (Exception ex) {
                showError(ex);
            }
        });

        TableView<CardLimitRequest> table = new TableView<>(limitRequests);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        TableColumn<CardLimitRequest, String> cLim = new TableColumn<>("Talep");
        cLim.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRequestedLimit().toPlainString()));
        TableColumn<CardLimitRequest, String> cSt = new TableColumn<>("Durum");
        cSt.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus().name()));
        table.getColumns().addAll(cLim, cSt);

        root.getChildren().addAll(cardCombo, limitField, sendBtn, table);
        Scene scene = new Scene(root, 440, 340);
        ThemeManager.applyTheme(scene);
        dialog.setScene(scene);
        dialog.show();
    }

    private void openHistoryDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("İşlem Geçmişi");

        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getStyleClass().add("surface-card");

        TableView<TransactionRecord> table = new TableView<>(transactions);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        TableColumn<TransactionRecord, String> cType = new TableColumn<>("Tür");
        cType.setCellValueFactory(d -> new SimpleStringProperty(extractTxType(d.getValue())));
        TableColumn<TransactionRecord, String> cAmt = new TableColumn<>("Tutar");
        cAmt.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAmount().toPlainString()));
        TableColumn<TransactionRecord, String> cDesc = new TableColumn<>("Açıklama");
        cDesc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescription()));
        table.getColumns().addAll(cType, cAmt, cDesc);

        root.getChildren().add(table);
        Scene scene = new Scene(root, 560, 360);
        ThemeManager.applyTheme(scene);
        dialog.setScene(scene);
        dialog.show();
    }

    private String extractTxType(TransactionRecord rec) {
        if (rec == null) return "-";
        for (String name : new String[]{"getTxType", "getType", "getTx_type"}) {
            try {
                Method m = rec.getClass().getMethod(name);
                Object val = m.invoke(rec);
                if (val != null) return val.toString();
            } catch (Exception ignored) {
            }
        }
        return "-";
    }

    private VirtualCard findCardForAccount(BankAccount acc) {
        for (VirtualCard c : cards) {
            if (c.getCardName() != null && c.getCardName().equalsIgnoreCase(acc.getTitle())) {
                return c;
            }
        }
        return cards.isEmpty() ? null : cards.get(0);
    }

    private BankAccount getSelectedAccount() {
        BankAccount acc = activeAccountCombo.getValue();
        if (acc == null) {
            ThemeManager.showInfo("Uyarı", "Önce bir hesap seçin veya oluşturun.");
        }
        return acc;
    }

    private void refreshAll() {
        if (currentUser == null) return;
        try {
            BankAccount prev = activeAccountCombo.getValue();
            List<BankAccount> list = ctx.bankingService.getUserAccounts(currentUser.getId());
            accounts.setAll(list);
            if (!list.isEmpty()) {
                if (prev != null) {
                    list.stream().filter(a -> a.getId() == prev.getId()).findFirst()
                            .ifPresentOrElse(activeAccountCombo::setValue, () -> activeAccountCombo.setValue(list.get(0)));
                } else {
                    activeAccountCombo.setValue(list.get(0));
                }
            }
            contacts.setAll(ctx.bankingService.listContacts(currentUser.getId(), null));
            providers.setAll(ctx.bankingService.listProviders(null));
            refreshAccountScopedData();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void refreshAccountScopedData() {
        BankAccount acc = activeAccountCombo.getValue();
        if (acc == null) {
            heroCardNameLabel.setText("Hesap yok");
            heroBalanceLabel.setText("0.00 TRY");
            cards.clear();
            transactions.clear();
            return;
        }
        try {
            cards.setAll(ctx.bankingService.getCards(acc.getId()));
            transactions.setAll(ctx.bankingService.getAccountHistory(acc.getId()));

            VirtualCard c = findCardForAccount(acc);
            heroCardNameLabel.setText(c != null ? c.getCardName() : acc.getTitle());
            heroBalanceLabel.setText(acc.getBalance() + " " + acc.getCurrency());
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        ex.printStackTrace();
        String msg = ex.getMessage();
        if (msg == null || msg.isBlank()) msg = ex.toString();
        ThemeManager.showError("Hata", msg);
    }
}