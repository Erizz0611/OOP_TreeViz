package treeviz.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import treeviz.trace.AlgorithmTrace;
import treeviz.trace.Step;
import treeviz.trace.StepType;

/**
 * Panel “Bước k” ở trên cùng cột phải: thông điệp của bước hiện tại (chữ 16px) và một nhãn nhỏ nền nắng
 * nhạt nói loại bước hoặc tên trường hợp của thuật toán (“Đi sang phải”, “Tình huống 4”, “NDK‑TH2”, “LR”…).
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện {@link StepPlayerListener}, {@code switch}–{@code case}
 * trên enum, phương thức tĩnh {@code private} dùng nội bộ, xử lý chuỗi ({@code indexOf}, {@code substring}).
 */
public class StepCard implements StepPlayerListener {

    private final VBox root = new VBox(10);
    private final Label title = Theme.label("Bước 0", Theme.SIZE_BODY, true, Theme.INK);
    private final Label badge = new Label();
    private final Label message = Theme.label("Chọn số nút, loại cây rồi nhập cây để bắt đầu.",
            Theme.SIZE_STEP, false, Theme.INK);

    /** Tạo panel rỗng. */
    public StepCard() {
        Theme.styleBadge(badge);
        badge.setVisible(false);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, title, spacer, badge);
        header.setAlignment(Pos.CENTER_LEFT);
        message.setWrapText(true);
        message.setMinHeight(Region.USE_PREF_SIZE);
        root.getChildren().addAll(header, message);
        Theme.stylePanel(root);
    }

    /** @return nút gốc của panel */
    public Node getRoot() {
        return root;
    }

    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        Step step = trace.getStep(index);
        title.setText("Bước " + (index + 1));
        message.setText(step.getMessage());
        String text = badgeText(step);
        badge.setText(text);
        badge.setVisible(text != null);
    }

    @Override
    public void playingChanged(boolean playing) {
        // Không cần làm gì.
    }

    /**
     * Chữ trên nhãn: với bước {@code CASE} là phần trước dấu “:” của thông điệp (tên trường hợp),
     * các loại khác dùng tên loại bước tiếng Việt.
     */
    private static String badgeText(Step step) {
        StepType type = step.getType();
        if (type == StepType.CASE) {
            String m = step.getMessage();
            int colon = m.indexOf(':');
            return colon > 0 && colon <= 24 ? m.substring(0, colon) : "Trường hợp";
        }
        switch (type) {
            case VISIT:
                return "Thăm";
            case COMPARE:
                return "So sánh";
            case MOVE_LEFT:
                return "Đi sang trái";
            case MOVE_RIGHT:
                return "Đi sang phải";
            case MOVE_UP:
                return "Đi lên";
            case FOUND:
                return "Tìm thấy";
            case NOT_FOUND:
                return "Không tìm thấy";
            case INSERT:
                return "Chèn";
            case DELETE:
                return "Xoá";
            case REPLACE:
                return "Thay khoá";
            case ROTATE_LEFT:
                return "Xoay trái";
            case ROTATE_RIGHT:
                return "Xoay phải";
            case RECOLOR:
                return "Đổi màu";
            case OUTPUT:
                return "Đưa ra";
            default:
                return null;
        }
    }
}
