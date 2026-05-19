package tour.system.menu;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import tour.system.db.FirebaseDB;
import tour.system.entity.User;
import tour.system.util.StyleKit;

public class AdminLoginMenu {
    private final Stage stage;
    public AdminLoginMenu(Stage stage) { this.stage = stage; }

    public void show() {
        VBox root = new VBox();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0a0a1a, #12071f, #0a0a1a);");
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(60));

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(380);
        card.setPadding(new Insets(40));
        card.setStyle("-fx-background-color:#0f0a1e;-fx-background-radius:16;" +
                      "-fx-border-color:#2d1b69;-fx-border-radius:16;-fx-border-width:1;" +
                      "-fx-effect:dropshadow(gaussian,rgba(109,40,217,0.3),25,0,0,6);");

        Label title = new Label("🔐  Адміністратор");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#a78bfa"));

        VBox form = new VBox(10); form.setAlignment(Pos.CENTER_LEFT);

        TextField loginTF = new TextField(); loginTF.setPromptText("Логін");
        PasswordField passTF = new PasswordField(); passTF.setPromptText("Пароль");
        loginTF.setStyle("-fx-background-color:#13082a;-fx-text-fill:white;-fx-prompt-text-fill:#6b4fa0;" +
                         "-fx-background-radius:9;-fx-border-color:#2d1b69;-fx-border-radius:9;-fx-padding:8 12;");
        passTF.setStyle(loginTF.getStyle());
        loginTF.setPrefHeight(38); passTF.setPrefHeight(38);

        Label err = new Label(); err.setStyle("-fx-text-fill:#f87171;-fx-font-size:13;");

        Button loginBtn = new Button("  Увійти  ");
        loginBtn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        loginBtn.setTextFill(Color.web("#a78bfa"));
        loginBtn.setPrefWidth(140); loginBtn.setPrefHeight(38);
        String btnStyle = "-fx-background-color:#2d1b69;-fx-background-radius:9;-fx-cursor:hand;";
        String btnHover = "-fx-background-color:#3d2490;-fx-background-radius:9;-fx-cursor:hand;";
        loginBtn.setStyle(btnStyle);
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(btnHover));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(btnStyle));

        Button backBtn = StyleKit.ghostBtn("← Назад");
        backBtn.setPrefWidth(110);

        loginBtn.setOnAction(e -> {
            String l=loginTF.getText().trim(), p=passTF.getText().trim();
            if (l.isEmpty()||p.isEmpty()) { err.setText("⚠ Заповніть усі поля"); return; }
            try {
                User u = FirebaseDB.findUserByLogin(l, p);
                if (u != null && "ADMIN".equals(u.getRole())) new AdminMenu(stage).show();
                else err.setText("✗ Невірний логін або пароль");
            } catch (Exception ex) { err.setText("⚠ Помилка: " + ex.getMessage()); }
        });
        backBtn.setOnAction(e -> new MainMenu(stage).show());

        HBox btns = new HBox(12, backBtn, loginBtn); btns.setAlignment(Pos.CENTER);

        Label hint = new Label("Логін: admin  /  Пароль: admin123");
        hint.setStyle("-fx-text-fill:#4b3a7a;-fx-font-size:11;");

        form.getChildren().addAll(
            LoginMenu.fieldLabel("Логін"), loginTF,
            LoginMenu.fieldLabel("Пароль"), passTF);
        card.getChildren().addAll(title, form, err, btns, hint);
        root.getChildren().add(card);
        stage.setScene(new Scene(root, 780, 520));
    }
}
