package tour.system.menu;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import tour.system.db.FirebaseDB;
import tour.system.entity.*;
import tour.system.util.StyleKit;
import tour.system.util.TourFilter;

import java.util.*;

public class AdminMenu {
    private final Stage stage;

    public AdminMenu(Stage stage) { this.stage = stage; }

    public void show() {
        stage.setWidth(1100);
        stage.setHeight(700);
        stage.setResizable(true);

        BorderPane root = new BorderPane();
        root.setStyle(StyleKit.rootStyle());

        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(200);
        sidebar.setPadding(new Insets(20, 12, 20, 12));
        sidebar.setStyle("-fx-background-color:#0d1117; -fx-border-color:#1e293b; -fx-border-width:0 1 0 0;");

        Label brand = new Label("✈ TourAdmin");
        brand.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
        brand.setTextFill(Color.web(StyleKit.ACCENT));
        brand.setPadding(new Insets(0, 0, 20, 8));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color:transparent;");

        Tab toursTab    = styledTab("🗺", "Тури");
        Tab usersTab    = styledTab("👥", "Користувачі");
        Tab bookingsTab = styledTab("📋", "Бронювання");

        toursTab.setContent(buildToursPanel());
        usersTab.setContent(buildUsersPanel());
        bookingsTab.setContent(buildBookingsPanel());

        tabs.getTabs().addAll(toursTab, usersTab, bookingsTab);

        HBox topBar = new HBox();
        topBar.setPadding(new Insets(12, 20, 12, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color:#0d1117;-fx-border-color:#1e293b;-fx-border-width:0 0 1 0;");

        Label topTitle = new Label("🔐 Панель адміністратора");
        topTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        topTitle.setTextFill(Color.web("#a78bfa"));

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);

        Button logoutBtn = StyleKit.ghostBtn("⬅ Вийти");
        logoutBtn.setOnAction(e -> { stage.setWidth(780); stage.setHeight(520); stage.setResizable(false); new MainMenu(stage).show(); });

        topBar.getChildren().addAll(topTitle, sp, logoutBtn);

        root.setTop(topBar);
        root.setCenter(tabs);
        stage.setScene(new Scene(root));
    }

    private Tab styledTab(String icon, String name) {
        Tab t = new Tab(icon + "  " + name);
        t.setStyle("-fx-font-size:13;");
        return t;
    }

    private VBox buildToursPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle(StyleKit.rootStyle());

        TableView<TourPackage> table = new TableView<>();
        StyleKit.styleTable(table);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        table.getColumns().addAll(
            col("Назва", "name", 180),
            col("Тип", "tourType", 90),
            col("Країна", "country", 100),
            col("Місто", "city", 100),
            col("Днів", "days", 55),
            col("$/день", "pricePerDay", 70),
            col("Транспорт", "transport", 100),
            col("Харчування", "food", 110),
            col("Рейтинг", "rating", 70)
        );

        Runnable refresh = () -> loadAsync(() -> {
            try { return FirebaseDB.loadTours(); } catch (Exception e) { return new ArrayList<>(); }
        }, tours -> table.setItems(FXCollections.observableArrayList(tours)));

        refresh.run();

        HBox form = new HBox(8);
        form.setPadding(new Insets(10));
        form.setAlignment(Pos.CENTER_LEFT);
        form.setStyle(StyleKit.surfaceStyle() + "-fx-padding:12;");

        TextField nameTF    = adminTF("Назва", 130);
        ComboBox<String> typeCB = typeCombo();
        TextField countryTF = adminTF("Країна", 90);
        TextField cityTF    = adminTF("Місто", 90);
        TextField daysTF    = adminTF("Днів", 45);
        TextField priceTF   = adminTF("$/день", 60);
        ComboBox<String> transCB = transCombo();
        ComboBox<String> foodCB  = foodCombo();
        TextField ratingTF  = adminTF("Рейтинг", 55);
        TextField descTF    = adminTF("Опис", 150);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                nameTF.setText(sel.getName()); typeCB.setValue(sel.getTourType());
                countryTF.setText(sel.getCountry()); cityTF.setText(sel.getCity());
                daysTF.setText(String.valueOf(sel.getDays())); priceTF.setText(String.valueOf(sel.getPricePerDay()));
                transCB.setValue(sel.getTransport()); foodCB.setValue(sel.getFood());
                ratingTF.setText(String.valueOf(sel.getRating())); descTF.setText(sel.getDescription());
            }
        });

        Button addBtn  = StyleKit.successBtn("＋");
        Button editBtn = StyleKit.primaryBtn("✎");
        Button delBtn  = StyleKit.dangerBtn("✕");

        addBtn.setOnAction(e -> {
            try {
                String id = "tour-" + UUID.randomUUID().toString().substring(0,8);
                TourPackage t = makeTour(id, nameTF, typeCB, countryTF, cityTF, daysTF, priceTF, transCB, foodCB, ratingTF, descTF);
                FirebaseDB.saveTour(t); refresh.run();
            } catch (Exception ex) { showErr(ex.getMessage()); }
        });
        editBtn.setOnAction(e -> {
            TourPackage sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showErr("Оберіть тур"); return; }
            try {
                TourPackage t = makeTour(sel.getId(), nameTF, typeCB, countryTF, cityTF, daysTF, priceTF, transCB, foodCB, ratingTF, descTF);
                FirebaseDB.saveTour(t); refresh.run();
            } catch (Exception ex) { showErr(ex.getMessage()); }
        });
        delBtn.setOnAction(e -> {
            TourPackage sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showErr("Оберіть тур"); return; }
            try { FirebaseDB.deleteTour(sel.getId()); refresh.run(); }
            catch (Exception ex) { showErr(ex.getMessage()); }
        });

        form.getChildren().addAll(nameTF, typeCB, countryTF, cityTF, daysTF, priceTF, transCB, foodCB, ratingTF, descTF, addBtn, editBtn, delBtn);

        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(table, form);
        return panel;
    }

    private VBox buildUsersPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle(StyleKit.rootStyle());

        TableView<User> table = new TableView<>();
        StyleKit.styleTable(table);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
            col("Логін","login",130), col("Ім'я","name",160),
            col("Email","email",200), col("Роль","role",80));

        Runnable refresh = () -> loadAsync(() -> {
            try { return FirebaseDB.loadUsers(); } catch (Exception e) { return new ArrayList<>(); }
        }, users -> table.setItems(FXCollections.observableArrayList(users)));
        refresh.run();

        HBox form = new HBox(8);
        form.setPadding(new Insets(10)); form.setAlignment(Pos.CENTER_LEFT);
        form.setStyle(StyleKit.surfaceStyle() + "-fx-padding:12;");

        TextField nameTF  = adminTF("Нове ім'я", 160);
        TextField emailTF = adminTF("Новий email", 180);

        Button editBtn = StyleKit.primaryBtn("✎ Змінити");
        Button delBtn  = StyleKit.dangerBtn("✕ Видалити");

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) { nameTF.setText(sel.getName()); emailTF.setText(sel.getEmail()); }
        });

        editBtn.setOnAction(e -> {
            User sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showErr("Оберіть користувача"); return; }
            sel.setName(nameTF.getText()); sel.setEmail(emailTF.getText());
            try { FirebaseDB.saveUser(sel); refresh.run(); }
            catch (Exception ex) { showErr(ex.getMessage()); }
        });
        delBtn.setOnAction(e -> {
            User sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showErr("Оберіть користувача"); return; }
            try { FirebaseDB.deleteUser(sel.getUid()); refresh.run(); }
            catch (Exception ex) { showErr(ex.getMessage()); }
        });

        form.getChildren().addAll(nameTF, emailTF, editBtn, delBtn);
        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(table, form);
        return panel;
    }

    private VBox buildBookingsPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle(StyleKit.rootStyle());

        TableView<Booking> table = new TableView<>();
        StyleKit.styleTable(table);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
            col("Тур","tourName",200), col("Користувач","userUid",140),
            col("Дата","date",120), col("Статус","status",110),
            col("Сума $","totalPrice",90));

        Runnable refresh = () -> loadAsync(() -> {
            try { return FirebaseDB.loadBookings(); } catch (Exception e) { return new ArrayList<>(); }
        }, bks -> table.setItems(FXCollections.observableArrayList(bks)));
        refresh.run();

        HBox form = new HBox(8);
        form.setPadding(new Insets(10)); form.setAlignment(Pos.CENTER_LEFT);
        form.setStyle(StyleKit.surfaceStyle() + "-fx-padding:12;");

        ComboBox<String> statusCB = new ComboBox<>(FXCollections.observableArrayList("Очікує","Підтверджено","Скасовано"));
        statusCB.setPromptText("Статус"); StyleKit.styleCombo(statusCB); statusCB.setPrefWidth(150);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) statusCB.setValue(sel.getStatus());
        });

        Button editBtn = StyleKit.primaryBtn("✎ Статус");
        Button delBtn  = StyleKit.dangerBtn("✕ Видалити");

        editBtn.setOnAction(e -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null || statusCB.getValue() == null) { showErr("Оберіть бронювання та статус"); return; }
            sel.setStatus(statusCB.getValue());
            try { FirebaseDB.saveBooking(sel); refresh.run(); }
            catch (Exception ex) { showErr(ex.getMessage()); }
        });
        delBtn.setOnAction(e -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showErr("Оберіть бронювання"); return; }
            try { FirebaseDB.deleteBooking(sel.getId()); refresh.run(); }
            catch (Exception ex) { showErr(ex.getMessage()); }
        });

        form.getChildren().addAll(statusCB, editBtn, delBtn);
        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(table, form);
        return panel;
    }

    private <T> TableColumn<T,?> col(String title, String prop, double w) {
        TableColumn<T,Object> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        c.setStyle("-fx-text-fill:white;-fx-alignment:CENTER-LEFT;");
        return c;
    }

    private TextField adminTF(String p, double w) {
        TextField tf = new TextField(); tf.setPromptText(p);
        StyleKit.styleInput(tf); tf.setPrefWidth(w); tf.setPrefHeight(34);
        return tf;
    }

    private ComboBox<String> typeCombo() {
        ComboBox<String> cb = new ComboBox<>(FXCollections.observableArrayList("REST","EXCURSION","MEDICAL","SHOPPING","CRUISE"));
        cb.setPromptText("Тип"); StyleKit.styleCombo(cb); cb.setPrefWidth(110); return cb;
    }
    private ComboBox<String> transCombo() {
        ComboBox<String> cb = new ComboBox<>(FXCollections.observableArrayList("PLANE","BUS","TRAIN","SHIP"));
        cb.setPromptText("Транспорт"); StyleKit.styleCombo(cb); cb.setPrefWidth(100); return cb;
    }
    private ComboBox<String> foodCombo() {
        ComboBox<String> cb = new ComboBox<>(FXCollections.observableArrayList("ALL_INCLUSIVE","BREAKFAST","NONE"));
        cb.setPromptText("Харчування"); StyleKit.styleCombo(cb); cb.setPrefWidth(120); return cb;
    }

    private TourPackage makeTour(String id, TextField n, ComboBox<String> type,
            TextField cnt, TextField city, TextField days, TextField price,
            ComboBox<String> trans, ComboBox<String> food, TextField rating, TextField desc) {
        String tp = type.getValue() == null ? "REST" : type.getValue();
        int d = Integer.parseInt(days.getText()); double ppd = Double.parseDouble(price.getText());
        double r = Double.parseDouble(rating.getText());
        return switch (tp) {
            case "EXCURSION" -> new ExcursionTour(id,n.getText(),cnt.getText(),city.getText(),d,ppd,trans.getValue(),food.getValue(),r,desc.getText(),5);
            case "MEDICAL"   -> new MedicalTour(id,n.getText(),cnt.getText(),city.getText(),d,ppd,trans.getValue(),food.getValue(),r,desc.getText(),"");
            case "SHOPPING"  -> new ShoppingTour(id,n.getText(),cnt.getText(),city.getText(),d,ppd,trans.getValue(),food.getValue(),r,desc.getText(),"");
            case "CRUISE"    -> new CruiseTour(id,n.getText(),cnt.getText(),city.getText(),d,ppd,trans.getValue(),food.getValue(),r,desc.getText(),"",0);
            default          -> new RestTour(id,n.getText(),cnt.getText(),city.getText(),d,ppd,trans.getValue(),food.getValue(),r,desc.getText(),"SANDY");
        };
    }

    private <T> void loadAsync(java.util.concurrent.Callable<List<T>> loader, java.util.function.Consumer<List<T>> onDone) {
        Thread t = new Thread(() -> {
            try { List<T> data = loader.call(); Platform.runLater(() -> onDone.accept(data)); }
            catch (Exception e) { Platform.runLater(() -> onDone.accept(new ArrayList<>())); }
        }); t.setDaemon(true); t.start();
    }

    private void showErr(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle("Помилка");
        a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
