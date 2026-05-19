package tour.system.util;

import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StyleKit {

    public static final String BG_DARK      = "#0a0e1a";
    public static final String BG_CARD      = "#111827";
    public static final String BG_SURFACE   = "#1c2537";
    public static final String ACCENT       = "#3b82f6";
    public static final String ACCENT_HOVER = "#2563eb";
    public static final String SUCCESS      = "#10b981";
    public static final String SUCCESS_H    = "#059669";
    public static final String DANGER       = "#ef4444";
    public static final String DANGER_H     = "#dc2626";
    public static final String WARNING      = "#f59e0b";
    public static final String TEXT_PRIMARY = "#f1f5f9";
    public static final String TEXT_MUTED   = "#64748b";
    public static final String BORDER       = "#1e293b";

    public static final String GRADIENT_BG =
        "linear-gradient(to bottom right, #0a0e1a, #0f172a, #0a0e1a)";

    public static String rootStyle() {
        return "-fx-background-color: " + GRADIENT_BG + ";";
    }

    public static String cardStyle() {
        return "-fx-background-color: " + BG_CARD + ";" +
               "-fx-background-radius: 16;" +
               "-fx-border-color: #1e293b;" +
               "-fx-border-radius: 16;" +
               "-fx-border-width: 1;" +
               "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 20, 0, 0, 4);";
    }

    public static String surfaceStyle() {
        return "-fx-background-color: " + BG_SURFACE + ";" +
               "-fx-background-radius: 10;";
    }

    public static Button primaryBtn(String text) {
        return styledBtn(text, ACCENT, ACCENT_HOVER, TEXT_PRIMARY);
    }

    public static Button successBtn(String text) {
        return styledBtn(text, SUCCESS, SUCCESS_H, TEXT_PRIMARY);
    }

    public static Button dangerBtn(String text) {
        return styledBtn(text, DANGER, DANGER_H, TEXT_PRIMARY);
    }

    public static Button ghostBtn(String text) {
        return styledBtn(text, "#1e293b", "#263347", TEXT_PRIMARY);
    }

    public static Button warningBtn(String text) {
        return styledBtn(text, "#92400e", "#b45309", "#fbbf24");
    }

    private static Button styledBtn(String text, String bg, String hoverBg, String fg) {
        Button btn = new Button(text);
        btn.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        btn.setTextFill(Color.web(fg));
        btn.setPrefHeight(36);
        String ns = String.format(
            "-fx-background-color:%s;-fx-background-radius:9;-fx-cursor:hand;-fx-padding:0 16;", bg);
        String hs = String.format(
            "-fx-background-color:%s;-fx-background-radius:9;-fx-cursor:hand;-fx-padding:0 16;" +
            "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.4),8,0,0,2);", hoverBg);
        btn.setStyle(ns);
        btn.setOnMouseEntered(e -> btn.setStyle(hs));
        btn.setOnMouseExited(e -> btn.setStyle(ns));
        return btn;
    }

    public static String inputStyle() {
        return "-fx-background-color: #0f172a;" +
               "-fx-text-fill: " + TEXT_PRIMARY + ";" +
               "-fx-prompt-text-fill: " + TEXT_MUTED + ";" +
               "-fx-background-radius: 9;" +
               "-fx-border-color: #1e293b;" +
               "-fx-border-radius: 9;" +
               "-fx-border-width: 1;" +
               "-fx-padding: 8 12;";
    }

    public static void styleInput(TextField tf) {
        tf.setStyle(inputStyle());
        tf.setPrefHeight(38);
        tf.setFont(Font.font("Arial", 13));
    }

    public static void styleCombo(ComboBox<?> cb) {
        cb.setStyle("-fx-background-color: #0f172a;" +
                    "-fx-border-color: #1e293b; -fx-border-radius: 9;" +
                    "-fx-background-radius: 9;");
        cb.setPrefHeight(38);
    }

    public static void styleTable(TableView<?> table) {
        table.setStyle(
            "-fx-background-color: " + BG_CARD + ";" +
            "-fx-control-inner-background: " + BG_CARD + ";" +
            "-fx-control-inner-background-alt: #131c2e;" +
            "-fx-table-cell-border-color: " + BORDER + ";" +
            "-fx-table-header-border-color: " + BORDER + ";" +
            "-fx-selection-bar: #1e3a5f;" +
            "-fx-selection-bar-non-focused: #172035;");
    }

    // ── Labels ────────────────────────────────────────────────
    public static String labelMuted() {
        return "-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12;";
    }

    public static String tagStyle(String color) {
        return String.format(
            "-fx-background-color: %s22; -fx-text-fill: %s; " +
            "-fx-background-radius: 5; -fx-padding: 2 8; -fx-font-size: 11;", color, color);
    }
}
