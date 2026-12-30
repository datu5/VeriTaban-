package com.bankapp.controller;

import com.bankapp.model.Role;
import com.bankapp.model.User;
import com.bankapp.ui.ThemeManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class LoginController {
    private final AppContext ctx;
    private final Consumer<User> onLoginSuccess;

    public LoginController(AppContext ctx, Consumer<User> onLoginSuccess) {
        this.ctx = ctx;
        this.onLoginSuccess = onLoginSuccess;
    }

    public Parent buildView() {
        Label title = new Label("MBANK Dijital Bankacılık");
        title.getStyleClass().add("title-lg");

        Label subtitle = new Label("Telefon veya e-posta ile giriş yapın");
        subtitle.getStyleClass().add("muted");

        TextField idField = new TextField();
        idField.setPromptText("Telefon (+90...) veya E-posta");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Şifre");

        Button loginBtn = new Button("Giriş Yap");
        loginBtn.getStyleClass().add("btn-primary");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        Hyperlink registerLink = new Hyperlink("Yeni müşteri hesabı oluştur");
        registerLink.setStyle("-fx-text-fill: #60a5fa;");

        VBox loginCard = new VBox(12, title, subtitle, idField, passField, loginBtn, registerLink);
        loginCard.getStyleClass().add("card");
        loginCard.setMaxWidth(380);

        loginBtn.setOnAction(e -> {
            try {
                User user = ctx.authService.login(idField.getText(), passField.getText());
                ctx.setCurrentUser(user);
                onLoginSuccess.accept(user);
            } catch (Exception ex) {
                ThemeManager.showError("Giriş Hatası", ex.getMessage());
            }
        });

        registerLink.setOnAction(e -> showRegisterDialog());

        VBox root = new VBox(loginCard);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24));
        return root;
    }

    private void showRegisterDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Müşteri Kaydı");

        TextField name = new TextField();
        name.setPromptText("Ad Soyad");
        TextField phone = new TextField();
        phone.setPromptText("Telefon");
        TextField email = new TextField();
        email.setPromptText("E-posta");
        PasswordField pass = new PasswordField();
        pass.setPromptText("Şifre");

        VBox box = new VBox(8, name, phone, email, pass);
        box.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                try {
                    long id = ctx.authService.registerCustomer(name.getText(), phone.getText(), email.getText(), pass.getText());
                    ThemeManager.showInfo("Kayıt Başarılı", "Müşteri oluşturuldu (ID: " + id + "). Giriş yapabilirsiniz.");
                } catch (Exception ex) {
                    ThemeManager.showError("Kayıt Hatası", ex.getMessage());
                }
            }
        });
    }
}