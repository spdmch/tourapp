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

import java.time.LocalDate;
import java.util.*;

public class ClientMenu {
    private final Stage stage;
    private final User user;
    private List<TourPackage> allTours = new ArrayList<>();

    public ClientMenu(Stage stage, User user) { this.stage = stage; this.user = user; }

    public void show() {
        stage.setWidth(1100);
        stage.setHeight(720);
        stage.setResizable(true);

        BorderPane root = new BorderPane();
        root.setStyle(StyleKit.rootStyle());

        HBox topBar = new HBox();
        topBar.setPadding(new Insets(14, 24, 14, 24));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color:#0d1117;-fx-border-color:#1e293b;-fx-border-width:0 0 1 0;");

        Label greeting = new Label("✈  Вітаємо, " + user.getName() + "!");
        greeting.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        greeting.setTextFill(Color.web(StyleKit.ACCENT));

        Region sp = new Region(); HBox.setHgrow(sp, Priority.ALWAYS);
        Button logoutBtn = StyleKit.ghostBtn("⬅ Вийти");
        logoutBtn.setOnAction(e -> { stage.setWidth(780); stage.setHeight(520); stage.setResizable(false); new MainMenu(stage).show(); });
        topBar.getChildren().addAll(greeting, sp, logoutBtn);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.setStyle("-fx-background-color:transparent;");

        Tab catalogTab   = new Tab("🌍  Каталог турів");
        Tab recommendTab = new Tab("⭐  Підбір туру");
        Tab bookingsTab  = new Tab("📋  Мої бронювання");

        catalogTab.setContent(buildCatalogPanel());
        recommendTab.setContent(buildRecommendPanel());
        bookingsTab.setContent(buildBookingsPanel());

        tabs.getTabs().addAll(catalogTab, recommendTab, bookingsTab);

        root.setTop(topBar);
        root.setCenter(tabs);
        stage.setScene(new Scene(root));
    }

    private VBox buildCatalogPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(14));
        panel.setStyle(StyleKit.rootStyle());

        VBox filterBox = new VBox(10);
        filterBox.setPadding(new Insets(12));
        filterBox.setStyle(StyleKit.surfaceStyle() + "-fx-padding:14;");

        HBox row1 = new HBox(10); row1.setAlignment(Pos.CENTER_LEFT);
        TextField searchTF = new TextField(); searchTF.setPromptText("🔍 Пошук за назвою, країною, містом...");
        searchTF.setPrefWidth(300); StyleKit.styleInput(searchTF);
        ComboBox<String> typeCB = new ComboBox<>(FXCollections.observableArrayList(
            "","REST","EXCURSION","MEDICAL","SHOPPING","CRUISE"));
        typeCB.setPromptText("Тип туру"); StyleKit.styleCombo(typeCB); typeCB.setPrefWidth(130);
        ComboBox<String> transCB = new ComboBox<>(FXCollections.observableArrayList("","PLANE","BUS","TRAIN","SHIP"));
        transCB.setPromptText("Транспорт"); StyleKit.styleCombo(transCB); transCB.setPrefWidth(120);
        ComboBox<String> foodCB = new ComboBox<>(FXCollections.observableArrayList("","ALL_INCLUSIVE","BREAKFAST","NONE"));
        foodCB.setPromptText("Харчування"); StyleKit.styleCombo(foodCB); foodCB.setPrefWidth(130);
        row1.getChildren().addAll(searchTF, typeCB, transCB, foodCB);

        HBox row2 = new HBox(10); row2.setAlignment(Pos.CENTER_LEFT);
        TextField minPriceTF = inp("Мін. $", 75); TextField maxPriceTF = inp("Макс. $", 75);
        TextField minDaysTF  = inp("Мін. днів", 70); TextField maxDaysTF = inp("Макс. днів", 70);
        ComboBox<String> sortCB = new ComboBox<>(FXCollections.observableArrayList(
            "Ціна ↑","Ціна ↓","Рейтинг ↓","Тривалість ↑","Назва ↑"));
        sortCB.setPromptText("Сортування"); StyleKit.styleCombo(sortCB); sortCB.setPrefWidth(130);
        Button searchBtn = StyleKit.primaryBtn("🔍 Знайти");
        Button resetBtn  = StyleKit.ghostBtn("✕ Скинути");
        row2.getChildren().addAll(
            lbl("Ціна $:"), minPriceTF, lbl("—"), maxPriceTF,
            lbl("Днів:"), minDaysTF, lbl("—"), maxDaysTF,
            sortCB, searchBtn, resetBtn);

        filterBox.getChildren().addAll(row1, row2);

        TableView<TourPackage> table = new TableView<>();
        StyleKit.styleTable(table);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
            tourCol("Назва", "name", 160),
            tourCol("Тип", "tourType", 90),
            tourCol("Країна", "country", 100),
            tourCol("Місто", "city", 90),
            tourCol("Днів", "days", 55),
            priceCol(),
            tourCol("Транспорт","transport",95),
            tourCol("Харчування","food",105),
            tourCol("Рейтинг","rating",70)
        );

        loadToursAsync(tours -> {
            allTours = tours;
            table.setItems(FXCollections.observableArrayList(tours));
        });

        HBox detailBar = new HBox(16);
        detailBar.setPadding(new Insets(10, 14, 10, 14));
        detailBar.setAlignment(Pos.CENTER_LEFT);
        detailBar.setStyle(StyleKit.surfaceStyle() + "-fx-padding:10 14;");

        Label detailLbl = new Label("Оберіть тур щоб переглянути деталі та забронювати");
        detailLbl.setTextFill(Color.web(StyleKit.TEXT_MUTED));
        detailLbl.setFont(Font.font("Arial", 13));
        detailLbl.setWrapText(true);

        Button bookBtn = StyleKit.successBtn("📅 Забронювати");
        bookBtn.setVisible(false);

        final TourPackage[] selected = {null};
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                selected[0] = sel;
                double total = sel.calculateTotalPrice();
                detailLbl.setText(String.format(
                    "%s · %s · %s · %d днів · %s · %s · Загальна вартість: $%.0f · ⭐%.1f",
                    sel.getName(), TourFilter.tourTypeLabel(sel.getTourType()),
                    sel.getCountry(), sel.getDays(),
                    sel.getTransportLabel(), sel.getFoodLabel(), total, sel.getRating()));
                detailLbl.setTextFill(Color.web(StyleKit.TEXT_PRIMARY));
                bookBtn.setVisible(true);
            }
        });

        bookBtn.setOnAction(e -> {
            if (selected[0] == null) return;
            TourPackage t = selected[0];
            String bid = "bk-" + UUID.randomUUID().toString().substring(0,8);
            Booking bk = new Booking(bid, user.getUid(), t.getId(), t.getName(),
                LocalDate.now().toString(), "Очікує", t.calculateTotalPrice());
            Thread th = new Thread(() -> {
                try {
                    FirebaseDB.saveBooking(bk);
                    Platform.runLater(() -> {
                        Alert a = new Alert(Alert.AlertType.INFORMATION);
                        a.setTitle("Успіх"); a.setHeaderText(null);
                        a.setContentText("✅ Тур \"" + t.getName() + "\" заброньовано!\nЗагальна вартість: $" + String.format("%.0f", t.calculateTotalPrice()));
                        a.showAndWait();
                    });
                } catch (Exception ex) { Platform.runLater(() -> showErr(ex.getMessage())); }
            }); th.setDaemon(true); th.start();
        });

        searchBtn.setOnAction(e -> {
            double minP = parseDouble(minPriceTF.getText(), 0);
            double maxP = parseDouble(maxPriceTF.getText(), 999999);
            int minD = parseInt(minDaysTF.getText(), 0);
            int maxD = parseInt(maxDaysTF.getText(), 9999);
            String type = typeCB.getValue() == null ? "" : typeCB.getValue();
            String trans = transCB.getValue() == null ? "" : transCB.getValue();
            String food  = foodCB.getValue() == null ? "" : foodCB.getValue();

            List<TourPackage> filtered = TourFilter.filter(allTours,
                searchTF.getText(), minP, maxP, minD, maxD, trans, food, type);

            // Sort
            if (sortCB.getValue() != null) {
                filtered = switch (sortCB.getValue()) {
                    case "Ціна ↑"       -> TourFilter.sort(filtered, TourFilter.SortBy.PRICE, true);
                    case "Ціна ↓"       -> TourFilter.sort(filtered, TourFilter.SortBy.PRICE, false);
                    case "Рейтинг ↓"    -> TourFilter.sort(filtered, TourFilter.SortBy.RATING, false);
                    case "Тривалість ↑" -> TourFilter.sort(filtered, TourFilter.SortBy.DAYS, true);
                    case "Назва ↑"      -> TourFilter.sort(filtered, TourFilter.SortBy.NAME, true);
                    default -> filtered;
                };
            }
            table.setItems(FXCollections.observableArrayList(filtered));
        });

        resetBtn.setOnAction(e -> {
            searchTF.clear(); typeCB.setValue(null); transCB.setValue(null); foodCB.setValue(null);
            minPriceTF.clear(); maxPriceTF.clear(); minDaysTF.clear(); maxDaysTF.clear(); sortCB.setValue(null);
            table.setItems(FXCollections.observableArrayList(allTours));
        });

        Region bsp = new Region(); HBox.setHgrow(bsp, Priority.ALWAYS);
        detailBar.getChildren().addAll(detailLbl, bsp, bookBtn);

        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(filterBox, table, detailBar);
        return panel;
    }

    private VBox buildRecommendPanel() {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(24));
        panel.setStyle(StyleKit.rootStyle());
        panel.setMaxWidth(700);

        Label title = new Label("⭐ Підбір туру за вашими критеріями");
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(StyleKit.TEXT_PRIMARY));

        VBox form = new VBox(12);
        form.setStyle(StyleKit.cardStyle() + "-fx-padding:24;");
        form.setMaxWidth(600);

        TextField budgetTF  = inp("Бюджет ($)", 200);
        TextField daysTF    = inp("Бажана кількість днів", 200);
        ComboBox<String> transCB = new ComboBox<>(FXCollections.observableArrayList("","PLANE","BUS","TRAIN","SHIP"));
        transCB.setPromptText("Бажаний транспорт (будь-який)"); StyleKit.styleCombo(transCB); transCB.setPrefWidth(300);
        ComboBox<String> foodCB = new ComboBox<>(FXCollections.observableArrayList("","ALL_INCLUSIVE","BREAKFAST","NONE"));
        foodCB.setPromptText("Тип харчування (будь-який)"); StyleKit.styleCombo(foodCB); foodCB.setPrefWidth(300);

        Button findBtn = StyleKit.successBtn("🔍 Підібрати тури");

        ListView<String> resultList = new ListView<>();
        resultList.setPrefHeight(220);
        resultList.setStyle("-fx-background-color:#111827;-fx-control-inner-background:#111827;-fx-text-fill:white;");

        findBtn.setOnAction(e -> {
            double budget = parseDouble(budgetTF.getText(), 999999);
            int days = parseInt(daysTF.getText(), 7);
            String trans = transCB.getValue() == null ? "" : transCB.getValue();
            String food  = foodCB.getValue() == null ? "" : foodCB.getValue();

            List<TourPackage> recs = TourFilter.recommend(allTours, budget, days, trans, food);
            if (recs.isEmpty()) {
                resultList.setItems(FXCollections.observableArrayList("Не знайдено турів за вашими критеріями. Спробуйте змінити параметри."));
            } else {
                List<String> items = new ArrayList<>();
                for (TourPackage t : recs) {
                    items.add(String.format("⭐%.1f  %s · %s · %d днів · %s · %s · $%.0f",
                        t.getRating(), t.getName(), t.getCountry(), t.getDays(),
                        t.getTransportLabel(), t.getFoodLabel(), t.calculateTotalPrice()));
                }
                resultList.setItems(FXCollections.observableArrayList(items));
            }
        });

        form.getChildren().addAll(
            fldLbl("Бюджет ($):"), budgetTF,
            fldLbl("Бажана кількість днів:"), daysTF,
            fldLbl("Транспорт:"), transCB,
            fldLbl("Харчування:"), foodCB,
            findBtn);

        panel.getChildren().addAll(title, form, fldLbl("Результати підбору:"), resultList);
        return panel;
    }

    private VBox buildBookingsPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(14));
        panel.setStyle(StyleKit.rootStyle());

        TableView<Booking> table = new TableView<>();
        StyleKit.styleTable(table);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().addAll(
            bkCol("Тур","tourName",200), bkCol("Дата","date",120),
            bkCol("Статус","status",110), bkCol("Сума $","totalPrice",100));

        Runnable refresh = () -> {
            Thread t = new Thread(() -> {
                try {
                    List<Booking> all = FirebaseDB.loadBookings();
                    List<Booking> mine = all.stream()
                        .filter(b -> user.getUid().equals(b.getUserUid())).toList();
                    Platform.runLater(() -> table.setItems(FXCollections.observableArrayList(mine)));
                } catch (Exception e) { Platform.runLater(() -> table.setItems(FXCollections.observableArrayList())); }
            }); t.setDaemon(true); t.start();
        };
        refresh.run();

        HBox bottomBar = new HBox(10);
        bottomBar.setPadding(new Insets(10));
        bottomBar.setAlignment(Pos.CENTER_LEFT);
        bottomBar.setStyle(StyleKit.surfaceStyle() + "-fx-padding:10;");

        Button cancelBtn  = StyleKit.dangerBtn("✕ Скасувати бронювання");
        Button refreshBtn = StyleKit.ghostBtn("🔄 Оновити");

        cancelBtn.setOnAction(e -> {
            Booking sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showErr("Оберіть бронювання"); return; }
            if ("Підтверджено".equals(sel.getStatus())) { showErr("Неможливо скасувати підтверджене бронювання"); return; }
            sel.setStatus("Скасовано");
            Thread t = new Thread(() -> {
                try { FirebaseDB.saveBooking(sel); Platform.runLater(refresh); }
                catch (Exception ex) { Platform.runLater(() -> showErr(ex.getMessage())); }
            }); t.setDaemon(true); t.start();
        });
        refreshBtn.setOnAction(e -> refresh.run());

        bottomBar.getChildren().addAll(cancelBtn, refreshBtn);
        VBox.setVgrow(table, Priority.ALWAYS);
        panel.getChildren().addAll(table, bottomBar);
        return panel;
    }

    private void loadToursAsync(java.util.function.Consumer<List<TourPackage>> onDone) {
        Thread t = new Thread(() -> {
            try { List<TourPackage> data = FirebaseDB.loadTours(); Platform.runLater(() -> onDone.accept(data)); }
            catch (Exception e) { Platform.runLater(() -> onDone.accept(new ArrayList<>())); }
        }); t.setDaemon(true); t.start();
    }

    private <T> TableColumn<T,?> tourCol(String title, String prop, double w) {
        TableColumn<T,Object> c = new TableColumn<>(title);
        c.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>(prop));
        c.setPrefWidth(w); return c;
    }

    private TableColumn<TourPackage,String> priceCol() {
        TableColumn<TourPackage,String> c = new TableColumn<>("Ціна $");
        c.setCellValueFactory(cd ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.0f", cd.getValue().calculateTotalPrice())));
        c.setPrefWidth(80); return c;
    }

    private <T> TableColumn<T,?> bkCol(String title, String prop, double w) {
        return tourCol(title, prop, w);
    }

    private TextField inp(String p, double w) {
        TextField tf = new TextField(); tf.setPromptText(p);
        StyleKit.styleInput(tf); tf.setPrefWidth(w); tf.setPrefHeight(36);
        return tf;
    }

    private Label lbl(String text) {
        Label l = new Label(text); l.setTextFill(Color.web(StyleKit.TEXT_MUTED));
        l.setFont(Font.font("Arial", 12)); return l;
    }

    private Label fldLbl(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        l.setTextFill(Color.web(StyleKit.TEXT_MUTED)); return l;
    }

    private double parseDouble(String s, double def) { try { return Double.parseDouble(s); } catch (Exception e) { return def; } }
    private int parseInt(String s, int def) { try { return Integer.parseInt(s); } catch (Exception e) { return def; } }

    private void showErr(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle("Помилка");
        a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
