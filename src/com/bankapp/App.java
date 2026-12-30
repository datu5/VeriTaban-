package com.bankapp;

import com.bankapp.controller.AdminDashboardController;
import com.bankapp.controller.AppContext;
import com.bankapp.controller.CustomerDashboardController;
import com.bankapp.controller.LoginController;
import com.bankapp.model.Role;
import com.bankapp.model.User;
import com.bankapp.ui.ThemeManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    private Stage stage;
    private AppContext context;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.context = new AppContext();

        stage.setTitle("MBANK — İnternet ve Mobil Bankacılık");
        showLogin();
        stage.show();
    }

    private void showLogin() {
        LoginController login = new LoginController(context, this::showDashboard);
        Scene scene = new Scene(login.buildView(), 980, 640);
        ThemeManager.applyTheme(scene);
        stage.setScene(scene);
    }

    private void showDashboard(User user) {
        Scene scene = user.getRole() == Role.ADMIN
                ? new Scene(new AdminDashboardController(context, this::showLogin).buildView(), 1120, 720)
                : new Scene(new CustomerDashboardController(context, this::showLogin).buildView(), 1120, 720);
        ThemeManager.applyTheme(scene);
        stage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}