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

// Panel hiển thị số bước, nhãn loại bước và thông điệp của bước hiện tại.
public class StepCard implements StepPlayerListener {

    // Khung dọc chính của thẻ bước.
    private final VBox root = new VBox(10);
    // Nhãn hiển thị số thứ tự bước.
    private final Label title = Theme.label("Bước 0", Theme.SIZE_BODY, true, Theme.INK);
    // Nhãn nhỏ hiển thị loại bước hoặc tên trường hợp.
    private final Label badge = new Label();
    // Nhãn hiển thị nội dung mô tả bước hiện tại.
    private final Label message = Theme.label("Chọn số nút, loại cây rồi nhập cây để bắt đầu.",
            Theme.SIZE_STEP, false, Theme.INK);

    // Khởi tạo thẻ bước ở trạng thái ban đầu.
    public StepCard() {
        // Định dạng nhãn loại bước và ẩn đi khi chưa chạy.
        Theme.styleBadge(badge);
        badge.setVisible(false);
        // spacer: vùng trống tự giãn ngang để đẩy nhãn loại bước sang sát lề phải.
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        // header: hàng tiêu đề gồm số bước bên trái, khoảng trống ở giữa và nhãn loại bước bên phải.
        HBox header = new HBox(8, title, spacer, badge);
        header.setAlignment(Pos.CENTER_LEFT);
        // Cho phép nội dung bước tự xuống dòng và gắn vào panel.
        message.setWrapText(true);
        message.setMinHeight(Region.USE_PREF_SIZE);
        root.getChildren().addAll(header, message);
        Theme.stylePanel(root);
    }

    // Trả về nút gốc của thẻ bước.
    public Node getRoot() {
        // Trả về khung dọc chính.
        return root;
    }

    // Cập nhật số bước, thông điệp và nhãn khi chuyển bước.
    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        // step: bước thuật toán tại chỉ số index hiện tại.
        Step step = trace.getStep(index);
        title.setText("Bước " + (index + 1));
        message.setText(step.getMessage());
        // text: chuỗi nhãn loại bước cần hiện trên badge (null nếu không có nhãn).
        String text = badgeText(step);
        badge.setText(text);
        badge.setVisible(text != null);
    }

    // Bỏ qua sự kiện đổi trạng thái tự chạy vì thẻ bước không thay đổi.
    @Override
    public void playingChanged(boolean playing) {
        // Không cần xử lý khi bắt đầu hoặc dừng tự chạy.
    }

    // Xác định chữ hiển thị trên nhãn loại bước hoặc tên trường hợp.
    private static String badgeText(Step step) {
        // type: loại bước của step dùng để suy ra chữ tiếng Việt trên badge.
        StepType type = step.getType();
        if (type == StepType.CASE) {
            // m: nội dung mô tả bước; colon: vị trí dấu ':' để cắt tên trường hợp ngắn gọn.
            String m = step.getMessage();
            int colon = m.indexOf(':');
            return colon > 0 && colon <= 24 ? m.substring(0, colon) : "Trường hợp";
        }
        // Ánh xạ các loại bước còn lại sang tên tiếng Việt tương ứng.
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
