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

public class LoginMenu {


    private final Stage stage;
    public LoginMenu(Stage stage) { this.stage = stage; }

    public void show() {
        VBox root = new VBox(0);
        root.setStyle(StyleKit.rootStyle());
        root.setAlignment(Pos.CENTER);

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(400);
        card.setPadding(new Insets(40));
        card.setStyle(StyleKit.cardStyle());

        Label title = new Label("👤  Вхід для клієнта");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setTextFill(Color.web(StyleKit.TEXT_PRIMARY));

        VBox form = new VBox(10);
        form.setAlignment(Pos.CENTER_LEFT);

        TextField loginTF = new TextField(); loginTF.setPromptText("Логін");
        PasswordField passTF = new PasswordField(); passTF.setPromptText("Пароль");
        StyleKit.styleInput(loginTF);
        StyleKit.styleInput(passTF);
        loginTF.setMaxWidth(Double.MAX_VALUE);
        passTF.setMaxWidth(Double.MAX_VALUE);

        Label err = new Label(); err.setStyle("-fx-text-fill:#ef4444;-fx-font-size:13;");

        Button loginBtn = StyleKit.primaryBtn("  Увійти  ");
        Button backBtn  = StyleKit.ghostBtn("← Назад");
        loginBtn.setPrefWidth(150); backBtn.setPrefWidth(110);

        loginBtn.setOnAction(e -> {
            String l = loginTF.getText().trim(), p = passTF.getText().trim();
            if (l.isEmpty() || p.isEmpty()) { err.setText("⚠ Заповніть усі поля"); return; }
            try {
                User u = FirebaseDB.findUserByLogin(l, p);
                if (u != null && "CLIENT".equals(u.getRole())) new ClientMenu(stage, u).show();
                else err.setText("✗ Невірний логін або пароль");
            } catch (Exception ex) { err.setText("⚠ Помилка з'єднання: " + ex.getMessage()); }
        });
        backBtn.setOnAction(e -> new MainMenu(stage).show());

        HBox btns = new HBox(12, backBtn, loginBtn); btns.setAlignment(Pos.CENTER);

        form.getChildren().addAll(fieldLabel("Логін"), loginTF, fieldLabel("Пароль"), passTF);
        card.getChildren().addAll(title, form, err, btns);
        root.getChildren().add(card);
        root.setPadding(new Insets(60));
        stage.setScene(new Scene(root, 780, 520));
    }

    static Label fieldLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        l.setTextFill(Color.web(StyleKit.TEXT_MUTED));
        return l;
    }
}
