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

import java.util.UUID;

public class RegistrationMenu {
    private final Stage stage;
    public RegistrationMenu(Stage stage) { this.stage = stage; }

    public void show() {
        VBox root = new VBox();
        root.setStyle(StyleKit.rootStyle());
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));

        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(420);
        card.setPadding(new Insets(36));
        card.setStyle(StyleKit.cardStyle());

        Label title = new Label("📝  Реєстрація");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        title.setTextFill(Color.web(StyleKit.TEXT_PRIMARY));

        VBox form = new VBox(8);

        TextField nameTF  = inp("Ваше ім'я");
        TextField emailTF = inp("Email");
        TextField loginTF = inp("Логін");
        PasswordField p1  = pass("Пароль");
        PasswordField p2  = pass("Підтвердіть пароль");

        Label err = new Label();
        err.setStyle("-fx-text-fill:#ef4444;-fx-font-size:13;");
        err.setWrapText(true);

        Button regBtn  = StyleKit.successBtn("✔ Зареєструватись");
        Button backBtn = StyleKit.ghostBtn("← Назад");
        regBtn.setPrefWidth(190); backBtn.setPrefWidth(110);

        regBtn.setOnAction(e -> {
            String name=nameTF.getText().trim(), email=emailTF.getText().trim(),
                   login=loginTF.getText().trim(), pass=p1.getText().trim(), pass2=p2.getText().trim();
            if (name.isEmpty()||email.isEmpty()||login.isEmpty()||pass.isEmpty()) {
                err.setText("⚠ Заповніть усі поля"); return; }
            if (!pass.equals(pass2)) { err.setText("✗ Паролі не співпадають"); return; }
            try {
                if (FirebaseDB.loginExists(login)) { err.setText("✗ Логін вже зайнятий"); return; }
                String uid = "user-" + UUID.randomUUID().toString().substring(0,8);
                FirebaseDB.saveUser(new User(uid, login, pass, name, email, "CLIENT"));
                Alert a = new Alert(Alert.AlertType.INFORMATION);
                a.setTitle("Успіх"); a.setHeaderText(null);
                a.setContentText("✅ Реєстрація успішна! Тепер увійдіть.");
                a.showAndWait();
                new LoginMenu(stage).show();
            } catch (Exception ex) { err.setText("⚠ Помилка: " + ex.getMessage()); }
        });
        backBtn.setOnAction(e -> new MainMenu(stage).show());

        HBox btns = new HBox(12, backBtn, regBtn); btns.setAlignment(Pos.CENTER);

        form.getChildren().addAll(
            LoginMenu.fieldLabel("Ім'я"), nameTF,
            LoginMenu.fieldLabel("Email"), emailTF,
            LoginMenu.fieldLabel("Логін"), loginTF,
            LoginMenu.fieldLabel("Пароль"), p1,
            LoginMenu.fieldLabel("Підтвердження"), p2);

        card.getChildren().addAll(title, form, err, btns);
        root.getChildren().add(card);
        stage.setScene(new Scene(root, 780, 560));
    }

    private TextField inp(String p) { TextField tf=new TextField(); tf.setPromptText(p); StyleKit.styleInput(tf); return tf; }
    private PasswordField pass(String p) { PasswordField pf=new PasswordField(); pf.setPromptText(p); StyleKit.styleInput(pf); return pf; }
}
