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
import tour.system.util.StyleKit;

public class MainMenu {
    private final Stage stage;

    public MainMenu(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setWidth(780);
        stage.setHeight(520);
        stage.setResizable(false);

        VBox root = new VBox();
        root.setStyle(StyleKit.rootStyle());

        VBox hero = new VBox(12);
        hero.setAlignment(Pos.CENTER);
        hero.setPadding(new Insets(70, 40, 50, 40));

        Label icon = new Label("✈");
        icon.setFont(Font.font("Arial", 52));
        icon.setTextFill(Color.web(StyleKit.ACCENT));

        Label title = new Label("ТУРИСТИЧНА АГЕНЦІЯ");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 30));
        title.setTextFill(Color.web(StyleKit.TEXT_PRIMARY));

        Label sub = new Label("Знайдіть тур своєї мрії");
        sub.setFont(Font.font("Arial", 14));
        sub.setTextFill(Color.web(StyleKit.TEXT_MUTED));

        hero.getChildren().addAll(icon, title, sub);

        HBox cards = new HBox(20);
        cards.setAlignment(Pos.CENTER);
        cards.setPadding(new Insets(0, 50, 60, 50));

        VBox clientCard = menuCard("👤", "Клієнт",
            "Переглядайте тури,\nбронюйте та керуйте\nсвоїми подорожfми",
            StyleKit.ACCENT, StyleKit.ACCENT_HOVER);

        VBox adminCard = menuCard("🔐", "Адміністратор",
            "Управляйте турами,\nкористувачами та\nбронюваннями",
            "#7c3aed", "#6d28d9");

        VBox regCard = menuCard("📝", "Реєстрація",
            "Створіть акаунт\nщоб бронювати тури\nта отримати знижки",
            StyleKit.SUCCESS, StyleKit.SUCCESS_H);

        clientCard.setOnMouseClicked(e -> new LoginMenu(stage).show());
        adminCard.setOnMouseClicked(e -> new AdminLoginMenu(stage).show());
        regCard.setOnMouseClicked(e -> new RegistrationMenu(stage).show());

        cards.getChildren().addAll(clientCard, adminCard, regCard);

        Label footer = new Label("© 2025 Туристична Агенція · Firebase Realtime Database");
        footer.setStyle(StyleKit.labelMuted());
        footer.setPadding(new Insets(0, 0, 16, 0));

        VBox.setVgrow(hero, Priority.ALWAYS);
        root.getChildren().addAll(hero, cards, footer);
        VBox.setMargin(footer, new Insets(0, 0, 0, 0));
        root.setAlignment(Pos.TOP_CENTER);

        stage.setScene(new Scene(root));
    }

    private VBox menuCard(String icon, String title, String desc, String color, String hoverColor) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(195);
        card.setPrefHeight(200);
        card.setPadding(new Insets(24));

        String base = String.format(
            "-fx-background-color: #111827; -fx-background-radius: 16;" +
            "-fx-border-color: #1e293b; -fx-border-radius: 16; -fx-border-width: 1;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.4),15,0,0,3);");
        String hover = String.format(
            "-fx-background-color: #131f35; -fx-background-radius: 16;" +
            "-fx-border-color: %s; -fx-border-radius: 16; -fx-border-width: 1;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian,%s55,20,0,0,5);", color, color);

        card.setStyle(base);
        card.setOnMouseEntered(e -> card.setStyle(hover));
        card.setOnMouseExited(e -> card.setStyle(base));

        Label ico = new Label(icon);
        ico.setFont(Font.font("Arial", 36));

        Label ttl = new Label(title);
        ttl.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        ttl.setTextFill(Color.web(color));

        Label dsc = new Label(desc);
        dsc.setFont(Font.font("Arial", 12));
        dsc.setTextFill(Color.web(StyleKit.TEXT_MUTED));
        dsc.setWrapText(true);
        dsc.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        card.getChildren().addAll(ico, ttl, dsc);
        return card;
    }
}
