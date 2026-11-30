package treeviz.view;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Toàn bộ màu, cỡ chữ, kích thước và chuỗi style của giao diện (chủ đề “Vườn cây”: nút là lá xanh,
 * cạnh là cành nâu, bước đang chạy là nắng vàng). Không lớp nào khác được viết mã màu trực tiếp:
 * muốn đổi giao diện chỉ cần sửa lớp này.
 * <p>
 * Hằng {@link Color} dùng khi vẽ hình ({@code Circle}, {@code Line}…); các phương thức
 * {@code styleXxx(...)} gọi {@code setStyle(...)} kiểu CSS lên control, nhờ đó không cần file CSS.
 * <p>
 * Kỹ thuật OOP minh hoạ: lớp tiện ích {@code final} (constructor {@code private}), hằng
 * {@code public static final}, phương thức tĩnh, chồng phương thức ({@code font(double)} /
 * {@code font(double, boolean)}), đóng gói chi tiết trình bày.
 */
public final class Theme {

    // ===================== Bảng màu =====================

    /** Nền cửa sổ (trắng ngả lá). */
    public static final Color GROUND = Color.web("#F3F6F1");
    /** Nền các panel. */
    public static final Color SURFACE = Color.web("#FFFFFF");
    /** Viền 1px của panel. */
    public static final Color BORDER = Color.web("#DCE5D8");
    /** Kẻ giữa các dòng nhật ký, rãnh thanh trượt. */
    public static final Color RULE = Color.web("#EBF0E8");
    /** Viền ô nhập, nút phụ. */
    public static final Color CONTROL = Color.web("#B9C8B4");
    /** Chữ chính. */
    public static final Color INK = Color.web("#17251B");
    /** Chữ phụ, mô tả, nhãn nhóm. */
    public static final Color MUTED = Color.web("#4D5C51");
    /** Số dòng giả mã, chữ gợi ý. */
    public static final Color FAINT = Color.web("#5F6E63");
    /** Màu chủ đạo: nút bấm chính, loại cây đang chọn, viền nút cây. */
    public static final Color FOREST = Color.web("#2F6B3F");
    /** Nút cây đã thăm / tìm thấy / đã đưa ra. */
    public static final Color LEAF = Color.web("#3A7D4A");
    /** Nền nút cây bình thường. */
    public static final Color LEAF_PALE = Color.web("#EEF5EC");
    /** Cạnh (cành) của cây. */
    public static final Color BARK = Color.web("#8B6F4E");
    /** Nút đang xét, viền dòng giả mã đang chạy. */
    public static final Color SUN = Color.web("#F2B33D");
    /** Cạnh trên đường đang xét, viền nút đang xét. */
    public static final Color SUN_DEEP = Color.web("#C98A10");
    /** Nút đã đi qua, nền dòng giả mã đang chạy, nhãn trường hợp. */
    public static final Color SUN_PALE = Color.web("#FFF3D1");
    /** Nút đỏ của cây đỏ‑đen. */
    public static final Color RB_RED = Color.web("#C62828");
    /** Nút đen và NIL của cây đỏ‑đen. */
    public static final Color RB_BLACK = Color.web("#1F2421");
    /** Thông báo lỗi, viền nút sắp bị xoá. */
    public static final Color ERROR = Color.web("#B3261E");
    /** Chữ trên nền {@link #SUN_PALE} (nhãn trường hợp), đủ tương phản. */
    public static final Color SUN_INK = Color.web("#7A5300");
    /** Chữ trắng trên nền đậm. */
    public static final Color WHITE = Color.WHITE;

    // ===================== Chữ =====================

    /** Họ chữ giao diện (có sẵn trên Windows, hiển thị tốt tiếng Việt). */
    public static final String FONT_FAMILY = "Segoe UI";
    /** Họ chữ đậm vừa (600) đi kèm {@link #FONT_FAMILY}. */
    public static final String SEMIBOLD_FAMILY = "Segoe UI Semibold";
    /** Họ chữ giả mã. */
    public static final String MONO_FAMILY = "Consolas";
    /** Cỡ nhãn, chú thích. */
    public static final double SIZE_SMALL = 12;
    /** Cỡ chữ thường, nút bấm. */
    public static final double SIZE_BODY = 14;
    /** Cỡ thông điệp bước. */
    public static final double SIZE_STEP = 16;
    /** Cỡ tiêu đề cửa sổ. */
    public static final double SIZE_TITLE = 20;
    /** Cỡ chữ giả mã. */
    public static final double SIZE_CODE = 12.5;

    // ===================== Kích thước =====================

    /** Bán kính nút cây. */
    public static final double NODE_RADIUS = 19;
    /** Khoảng cách ngang giữa hai nút liền nhau trong duyệt giữa. */
    public static final double NODE_GAP_X = 50;
    /** Khoảng cách giữa hai mức. */
    public static final double LEVEL_GAP_Y = 70;
    /** Lề quanh hình vẽ. */
    public static final double CANVAS_MARGIN = 40;
    /** Chiều rộng cột phải. */
    public static final double RIGHT_WIDTH = 400;
    /** Chiều cao nút bấm, ô nhập. */
    public static final double CONTROL_HEIGHT = 32;
    /** Khoảng cách giữa các panel. */
    public static final double GAP = 12;
    /** Lề vùng giữa. */
    public static final double PAGE_PADDING = 24;
    /** Đường kính viên kết quả trong dải kết quả. */
    public static final double BUBBLE_SIZE = 26;

    private Theme() {
        // Lớp tiện ích: không cho tạo đối tượng.
    }

    // ===================== Hàm tiện ích =====================

    /**
     * Đổi màu sang dạng {@code #RRGGBB} để ghép vào chuỗi style.
     *
     * @param c màu
     * @return chuỗi mã màu
     */
    public static String css(Color c) {
        int r = (int) Math.round(c.getRed() * 255);
        int g = (int) Math.round(c.getGreen() * 255);
        int b = (int) Math.round(c.getBlue() * 255);
        // String.format giống printf của C: %02X in số nguyên dạng hệ 16, 2 chữ số, thêm 0 ở đầu.
        return String.format("#%02X%02X%02X", r, g, b);
    }

    /** Phông chữ giao diện thường. */
    public static Font font(double size) {
        return Font.font(FONT_FAMILY, FontWeight.NORMAL, size);
    }

    /**
     * Phông chữ giao diện, đậm vừa (600) nếu {@code bold}. Chồng phương thức với {@link #font(double)}.
     * Trên Windows độ đậm 600 là một họ chữ riêng ("Segoe UI Semibold"); máy không có họ đó thì dùng đậm thường.
     */
    public static Font font(double size, boolean bold) {
        if (!bold) {
            return font(size);
        }
        if (Font.getFamilies().contains(SEMIBOLD_FAMILY)) {
            return Font.font(SEMIBOLD_FAMILY, size);
        }
        return Font.font(FONT_FAMILY, FontWeight.BOLD, size);
    }

    /** Phông chữ đậm cho số trong nút cây. */
    public static Font nodeFont() {
        return Font.font(FONT_FAMILY, FontWeight.BOLD, SIZE_BODY);
    }

    /** Phông chữ giả mã. */
    public static Font monoFont() {
        return Font.font(MONO_FAMILY, SIZE_CODE);
    }

    /** Style nền cửa sổ. */
    public static String groundStyle() {
        return "-fx-background-color: " + css(GROUND) + ";";
    }

    /** Style một panel trắng: viền 1px, bo 8px, đệm 16px. */
    public static String panelStyle() {
        return "-fx-background-color: " + css(SURFACE) + ";"
                + "-fx-border-color: " + css(BORDER) + ";"
                + "-fx-border-width: 1;"
                + "-fx-border-radius: 8;"
                + "-fx-background-radius: 8;"
                + "-fx-padding: 16;";
    }

    /** Đặt style panel cho một vùng bố cục. */
    public static void stylePanel(Region region) {
        region.setStyle(panelStyle());
    }

    /** Nút chính (mỗi thanh công cụ đúng một nút): nền {@link #FOREST}, chữ trắng. */
    public static void stylePrimary(Button button) {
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

    /** Nút phụ: nền trắng, viền {@link #CONTROL}. */
    public static void styleSecondary(Button button) {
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

    /** Ô nhập: cao 32px, viền {@link #CONTROL}, bo 6px. */
    public static void styleField(TextField field, double width) {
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

    /** Ô chọn (số nút…): giống ô nhập. */
    public static void styleCombo(ComboBox<?> combo, double width) {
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

    /** Nhãn chữ thường màu {@code color}. */
    public static Label label(String text, double size, boolean bold, Color color) {
        Label label = new Label(text);
        label.setFont(font(size, bold));
        label.setTextFill(color);
        return label;
    }

    /** Nhãn trường hợp/loại bước: nền {@link #SUN_PALE}, bo tròn, chữ nhỏ đậm. */
    public static void styleBadge(Label badge) {
        badge.setFont(font(SIZE_SMALL, true));
        badge.setTextFill(SUN_INK);
        badge.setStyle("-fx-background-color: " + css(SUN_PALE) + ";"
                + "-fx-background-radius: 10;"
                + "-fx-padding: 2 9 2 9;");
    }
}
