package com.bankapp.controller;

import com.bankapp.model.*;
import com.bankapp.ui.ThemeManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.Map;

public class AdminDashboardController {
    private final AppContext ctx;
    private final Runnable onLogout;

    private final TableView<LoanRequest> loanTable = new TableView<>();
    private final TableView<CardLimitRequest> limitTable = new TableView<>();
    private final TableView<ServiceProvider> providerTable = new TableView<>();
    private final PieChart paymentChart = new PieChart();

    public AdminDashboardController(AppContext ctx, Runnable onLogout) {
        this.ctx = ctx;
        this.onLogout = onLogout;
    }

    public Parent buildView() {
        Label title = new Label("Yönetici Paneli — " + ctx.getCurrentUser().getFullName());
        title.getStyleClass().add("title-lg");

        Button logoutBtn = new Button("Çıkış");
        logoutBtn.getStyleClass().add("btn-danger");
        logoutBtn.setOnAction(e -> {
            ctx.setCurrentUser(null);
            onLogout.run();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(12, title, spacer, logoutBtn);
        top.setPadding(new Insets(12));

        TabPane tabs = new TabPane(
                new Tab("Onay Bekleyen Talepler", buildApprovalsTab()),
                new Tab("Hizmet Kurumları", buildProvidersTab()),
                new Tab("Raporlar", buildReportsTab())
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setCenter(tabs);

        refreshAll();
        return root;
    }

    private Parent buildApprovalsTab() {
        TableColumn<LoanRequest, String> lId = new TableColumn<>("ID");
        lId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<LoanRequest, String> lAmt = new TableColumn<>("Tutar");
        lAmt.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAmount().toPlainString()));
        TableColumn<LoanRequest, String> lTerm = new TableColumn<>("Vade");
        lTerm.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTermMonths() + " ay"));
        loanTable.getColumns().setAll(lId, lAmt, lTerm);

        Button approveLoan = new Button("Krediyi Onayla");
        approveLoan.getStyleClass().add("btn-success");
        approveLoan.setOnAction(e -> reviewLoan(RequestStatus.APPROVED));

        Button rejectLoan = new Button("Reddet");
        rejectLoan.getStyleClass().add("btn-danger");
        rejectLoan.setOnAction(e -> reviewLoan(RequestStatus.REJECTED));

        TableColumn<CardLimitRequest, String> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        TableColumn<CardLimitRequest, String> cLim = new TableColumn<>("Talep Limit");
        cLim.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRequestedLimit().toPlainString()));
        limitTable.getColumns().setAll(cId, cLim);

        Button approveLimit = new Button("Limiti Onayla");
        approveLimit.getStyleClass().add("btn-success");
        approveLimit.setOnAction(e -> reviewLimit(RequestStatus.APPROVED));

        Button rejectLimit = new Button("Reddet");
        rejectLimit.getStyleClass().add("btn-danger");
        rejectLimit.setOnAction(e -> reviewLimit(RequestStatus.REJECTED));

        VBox left = new VBox(8, new Label("Kredi Talepleri"), loanTable, new HBox(8, approveLoan, rejectLoan));
        left.getStyleClass().add("card");
        VBox right = new VBox(8, new Label("Kart Limit Talepleri"), limitTable, new HBox(8, approveLimit, rejectLimit));
        right.getStyleClass().add("card");

        HBox row = new HBox(12, left, right);
        row.setPadding(new Insets(12));
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        return row;
    }

    private Parent buildProvidersTab() {
        TextField name = new TextField();
        name.setPromptText("Kurum adı");
        ComboBox<String> cat = new ComboBox<>(FXCollections.observableArrayList("ELECTRICITY", "WATER", "INTERNET", "MOBILE_OPERATOR"));
        cat.setValue("ELECTRICITY");

        Button addBtn = new Button("Kurum Ekle");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> {
            try {
                ServiceProvider sp = new ServiceProvider();
                sp.setName(name.getText());
                sp.setCategory(cat.getValue());
                sp.setActive(true);
                ctx.bankingService.addProvider(ctx.getCurrentUser(), sp);
                name.clear();
                refreshProviders();
            } catch (Exception ex) {
                ThemeManager.showError("Hata", ex.getMessage());
            }
        });

        Button delBtn = new Button("Sil");
        delBtn.getStyleClass().add("btn-danger");
        delBtn.setOnAction(e -> {
            ServiceProvider sel = providerTable.getSelectionModel().getSelectedItem();
            if (sel == null) return;
            try {
                ctx.bankingService.deleteProvider(ctx.getCurrentUser(), sel.getId());
                refreshProviders();
            } catch (Exception ex) {
                ThemeManager.showError("Hata", ex.getMessage());
            }
        });

        TableColumn<ServiceProvider, String> pName = new TableColumn<>("Kurum");
        pName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        TableColumn<ServiceProvider, String> pCat = new TableColumn<>("Kategori");
        pCat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategory()));
        providerTable.getColumns().setAll(pName, pCat);

        VBox box = new VBox(12, new HBox(8, name, cat, addBtn, delBtn), providerTable);
        box.setPadding(new Insets(12));
        return box;
    }

    private Parent buildReportsTab() {
        Button refreshBtn = new Button("Raporu Yenile");
        refreshBtn.getStyleClass().add("btn-primary");
        refreshBtn.setOnAction(e -> refreshChart());

        paymentChart.setTitle("Hizmet Kategorilerine Göre Ödeme Dağılımı");
        VBox box = new VBox(12, refreshBtn, paymentChart);
        box.getStyleClass().add("card");
        box.setPadding(new Insets(12));
        return box;
    }

    private void reviewLoan(RequestStatus decision) {
        LoanRequest sel = loanTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            ctx.bankingService.reviewLoan(ctx.getCurrentUser(), sel.getId(), decision);
            refreshAll();
        } catch (Exception ex) {
            ThemeManager.showError("Hata", ex.getMessage());
        }
    }

    private void reviewLimit(RequestStatus decision) {
        CardLimitRequest sel = limitTable.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try {
            ctx.bankingService.reviewCardLimit(ctx.getCurrentUser(), sel.getId(), decision);
            refreshAll();
        } catch (Exception ex) {
            ThemeManager.showError("Hata", ex.getMessage());
        }
    }

    private void refreshAll() {
        try {
            loanTable.setItems(FXCollections.observableArrayList(ctx.bankingService.getPendingLoans()));
            limitTable.setItems(FXCollections.observableArrayList(ctx.bankingService.getPendingCardLimitRequests()));
            refreshProviders();
            refreshChart();
        } catch (Exception ex) {
            ThemeManager.showError("Yükleme Hatası", ex.getMessage());
        }
    }

    private void refreshProviders() {
        try {
            providerTable.setItems(FXCollections.observableArrayList(ctx.bankingService.listProviders("ALL")));
        } catch (Exception ex) {
            ThemeManager.showError("Kurum Hatası", ex.getMessage());
        }
    }

    private void refreshChart() {
        try {
            Map<String, BigDecimal> data = ctx.bankingService.getPaymentDistributionByCategory();
            paymentChart.getData().clear();
            data.forEach((cat, total) -> paymentChart.getData().add(new PieChart.Data(cat + " (" + total + ")", total.doubleValue())));
        } catch (Exception ex) {
            ThemeManager.showError("Rapor Hatası", ex.getMessage());
        }
    }
}