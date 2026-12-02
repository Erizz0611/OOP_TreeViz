package treeviz.view;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

// Tập trung toàn bộ bảng màu, phông chữ, kích thước và hàm định dạng giao diện.
public final class Theme {

    // Màu nền chính của cửa sổ.
    public static final Color GROUND = Color.web("#F3F6F1");
    // Màu nền trắng của các panel.
    public static final Color SURFACE = Color.web("#FFFFFF");
    // Màu viền mảnh của các panel.
    public static final Color BORDER = Color.web("#DCE5D8");
    // Màu đường kẻ phân cách và rãnh thanh trượt.
    public static final Color RULE = Color.web("#EBF0E8");
    // Màu viền ô nhập và nút phụ.
    public static final Color CONTROL = Color.web("#B9C8B4");
    // Màu chữ chính.
    public static final Color INK = Color.web("#17251B");
    // Màu chữ phụ, mô tả và nhãn nhóm.
    public static final Color MUTED = Color.web("#4D5C51");
    // Màu số dòng giả mã và chữ gợi ý.
    public static final Color FAINT = Color.web("#5F6E63");
    // Màu chủ đạo cho nút chính, loại đang chọn và viền nút cây.
    public static final Color FOREST = Color.web("#2F6B3F");
    // Màu nút cây đã thăm, tìm thấy hoặc đã đưa ra.
    public static final Color LEAF = Color.web("#3A7D4A");
    // Màu nền nút cây ở trạng thái bình thường.
    public static final Color LEAF_PALE = Color.web("#EEF5EC");
    // Màu cạnh nối giữa các nút cây.
    public static final Color BARK = Color.web("#8B6F4E");
    // Màu nút đang xét và viền dòng giả mã hiện tại.
    public static final Color SUN = Color.web("#F2B33D");
    // Màu cạnh trên đường đang xét và viền nút đang xét.
    public static final Color SUN_DEEP = Color.web("#C98A10");
    // Màu nút đã đi qua, nền dòng giả mã và nhãn trường hợp.
    public static final Color SUN_PALE = Color.web("#FFF3D1");
    // Màu nút đỏ của cây đỏ-đen.
    public static final Color RB_RED = Color.web("#C62828");
    // Màu nút đen và ô NIL của cây đỏ-đen.
    public static final Color RB_BLACK = Color.web("#1F2421");
    // Màu báo lỗi và viền nút sắp bị xoá.
    public static final Color ERROR = Color.web("#B3261E");
    // Màu chữ trên nền SUN_PALE cho nhãn trường hợp.
    public static final Color SUN_INK = Color.web("#7A5300");
    // Màu chữ trắng trên nền đậm.
    public static final Color WHITE = Color.WHITE;

    // Họ phông chữ giao diện chính.
    public static final String FONT_FAMILY = "Segoe UI";
    // Họ phông chữ đậm vừa trên Windows.
    public static final String SEMIBOLD_FAMILY = "Segoe UI Semibold";
    // Họ phông chữ đơn cách cho giả mã.
    public static final String MONO_FAMILY = "Consolas";
    // Cỡ chữ nhỏ cho nhãn và chú thích.
    public static final double SIZE_SMALL = 12;
    // Cỡ chữ chuẩn cho nội dung và nút bấm.
    public static final double SIZE_BODY = 14;
    // Cỡ chữ cho thông điệp mô tả bước.
    public static final double SIZE_STEP = 16;
    // Cỡ chữ cho tiêu đề cửa sổ.
    public static final double SIZE_TITLE = 20;
    // Cỡ chữ cho vùng hiển thị giả mã.
    public static final double SIZE_CODE = 12.5;

    // Bán kính cơ bản của mỗi nút cây.
    public static final double NODE_RADIUS = 19;
    // Khoảng cách ngang chuẩn giữa hai cột nút liền kề.
    public static final double NODE_GAP_X = 50;
    // Khoảng cách dọc giữa hai mức liên tiếp của cây.
    public static final double LEVEL_GAP_Y = 70;
    // Lề trống bao quanh hình vẽ cây.
    public static final double CANVAS_MARGIN = 40;
    // Chiều rộng cố định của cột phải.
    public static final double RIGHT_WIDTH = 400;
    // Chiều cao chuẩn của nút bấm và ô nhập.
    public static final double CONTROL_HEIGHT = 32;
    // Khoảng cách giữa các panel.
    public static final double GAP = 12;
    // Lề ngang của vùng nội dung giữa.
    public static final double PAGE_PADDING = 24;
    // Đường kính viên tròn trong dải kết quả.
    public static final double BUBBLE_SIZE = 26;

    // Chặn khởi tạo đối tượng cho lớp tiện ích.
    private Theme() {
        // Không cần khởi tạo gì.
    }

    // Chuyển đối tượng Color sang chuỗi mã màu #RRGGBB cho CSS.
    public static String css(Color c) {
        // c: màu JavaFX đầu vào; r, g, b: ba kênh đỏ, lục, lam quy đổi về 0..255.
        int r = (int) Math.round(c.getRed() * 255);
        int g = (int) Math.round(c.getGreen() * 255);
        int b = (int) Math.round(c.getBlue() * 255);
        // Định dạng thành chuỗi thập lục phân 6 ký tự.
        return String.format("#%02X%02X%02X", r, g, b);
    }

    // Tạo phông chữ giao diện nét thường theo cỡ chỉ định.
    public static Font font(double size) {
        // Trả về phông chữ chính với độ đậm bình thường.
        return Font.font(FONT_FAMILY, FontWeight.NORMAL, size);
    }

    // Tạo phông chữ giao diện, chọn nét đậm vừa khi cần in đậm.
    public static Font font(double size, boolean bold) {
        // Không in đậm thì dùng phông thường.
        if (!bold) {
            return font(size);
        }
        // Ưu tiên họ Semibold nếu hệ thống có sẵn, ngược lại dùng BOLD.
        if (Font.getFamilies().contains(SEMIBOLD_FAMILY)) {
            return Font.font(SEMIBOLD_FAMILY, size);
        }
        return Font.font(FONT_FAMILY, FontWeight.BOLD, size);
    }

    // Tạo phông chữ đậm cho nhãn bên trong nút cây.
    public static Font nodeFont() {
        // Trả về phông chính in đậm cỡ chuẩn.
        return Font.font(FONT_FAMILY, FontWeight.BOLD, SIZE_BODY);
    }

    // Tạo phông chữ đơn cách cho dòng giả mã.
    public static Font monoFont() {
        // Trả về phông Consolas cỡ giả mã.
        return Font.font(MONO_FAMILY, SIZE_CODE);
    }

    // Trả về chuỗi CSS nền của cửa sổ chính.
    public static String groundStyle() {
        // Ghép màu nền GROUND vào thuộc tính CSS.
        return "-fx-background-color: " + css(GROUND) + ";";
    }

    // Trả về chuỗi CSS cho một panel trắng có viền và bo góc.
    public static String panelStyle() {
        // Ghép nền trắng, viền 1px, bo góc 8px và đệm 16px.
        return "-fx-background-color: " + css(SURFACE) + ";"
                + "-fx-border-color: " + css(BORDER) + ";"
                + "-fx-border-width: 1;"
                + "-fx-border-radius: 8;"
                + "-fx-background-radius: 8;"
                + "-fx-padding: 16;";
    }

    // Áp dụng kiểu panel chuẩn cho một vùng bố cục.
    public static void stylePanel(Region region) {
        // Gán chuỗi CSS panel cho vùng truyền vào.
        region.setStyle(panelStyle());
    }

    // Định dạng nút bấm chính với nền màu chủ đạo và chữ trắng.
    public static void stylePrimary(Button button) {
        // Đặt phông đậm, chiều cao chuẩn và style nền FOREST.
        button.setFont(font(SIZE_BODY, true));
        button.setMinHeight(CONTROL_HEIGHT);
        button.setPrefHeight(CONTROL_HEIGHT);
        button.setStyle("-fx-background-color: " + css(FOREST) + ";"
                + "-fx-text-fill: white;"
                + "-fx-background-radius: 6;"
                + "-fx-border-radius: 6;"
                + "-fx-padding: 0 14 0 14;"
                + "-fx-cursor: hand;");
    }

    // Định dạng nút bấm phụ với nền trắng và viền CONTROL.
    public static void styleSecondary(Button button) {
        // Đặt phông thường, chiều cao chuẩn và style nền trắng có viền.
        button.setFont(font(SIZE_BODY));
        button.setMinHeight(CONTROL_HEIGHT);
        button.setPrefHeight(CONTROL_HEIGHT);
        button.setStyle("-fx-background-color: " + css(SURFACE) + ";"
                + "-fx-text-fill: " + css(INK) + ";"
                + "-fx-border-color: " + css(CONTROL) + ";"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 6;"
                + "-fx-border-radius: 6;"
                + "-fx-padding: 0 12 0 12;"
                + "-fx-cursor: hand;");
    }

    // Định dạng ô nhập văn bản theo chiều rộng và chiều cao chuẩn.
    public static void styleField(TextField field, double width) {
        // Đặt phông, kích thước và viền bo góc cho ô nhập.
        field.setFont(font(SIZE_BODY));
        field.setPrefWidth(width);
        field.setMinHeight(CONTROL_HEIGHT);
        field.setPrefHeight(CONTROL_HEIGHT);
        field.setStyle("-fx-background-color: " + css(SURFACE) + ";"
                + "-fx-text-fill: " + css(INK) + ";"
                + "-fx-border-color: " + css(CONTROL) + ";"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 6;"
                + "-fx-border-radius: 6;");
    }

    // Định dạng ô chọn thả xuống đồng bộ với ô nhập.
    public static void styleCombo(ComboBox<?> combo, double width) {
        // Đặt kích thước, viền bo góc và phông chữ cho ComboBox.
        combo.setPrefWidth(width);
        combo.setMinHeight(CONTROL_HEIGHT);
        combo.setPrefHeight(CONTROL_HEIGHT);
        combo.setStyle("-fx-background-color: " + css(SURFACE) + ";"
                + "-fx-border-color: " + css(CONTROL) + ";"
                + "-fx-border-width: 1;"
                + "-fx-background-radius: 6;"
                + "-fx-border-radius: 6;"
                + "-fx-font-family: '" + FONT_FAMILY + "';"
                + "-fx-font-size: " + SIZE_BODY + "px;");
    }

    // Tạo nhãn chữ với cỡ, độ đậm và màu chữ chỉ định.
    public static Label label(String text, double size, boolean bold, Color color) {
        // label: nhãn JavaFX vừa tạo với nội dung text, phông chữ và màu chữ chỉ định.
        Label label = new Label(text);
        label.setFont(font(size, bold));
        label.setTextFill(color);
        return label;
    }

    // Định dạng nhãn trạng thái dạng viên bo tròn nền nắng nhạt.
    public static void styleBadge(Label badge) {
        // Đặt phông nhỏ đậm, màu chữ tương phản và nền bo tròn.
        badge.setFont(font(SIZE_SMALL, true));
        badge.setTextFill(SUN_INK);
        badge.setStyle("-fx-background-color: " + css(SUN_PALE) + ";"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 2 9 2 9;");
    }
}
