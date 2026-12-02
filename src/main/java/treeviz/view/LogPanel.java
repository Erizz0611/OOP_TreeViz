package treeviz.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import treeviz.trace.AlgorithmTrace;

// Panel nhật ký hiển thị thông điệp các bước theo thứ tự mới nhất trước.
public class LogPanel implements StepPlayerListener {

    // Khung dọc gốc chứa tiêu đề và vùng cuộn nhật ký.
    private final VBox root = new VBox(8);
    // Khung dọc chứa danh sách các dòng nhật ký.
    private final VBox lines = new VBox();
    // Vùng cuộn bao quanh danh sách dòng nhật ký.
    private final ScrollPane scroll = new ScrollPane(lines);

    // Tạo panel nhật ký rỗng và cấu hình giao diện.
    public LogPanel() {
        // Bật giãn theo chiều rộng và xoá nền mặc định của ScrollPane.
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: " + Theme.css(Theme.SURFACE) + ";"
                + "-fx-padding: 0;");
        // Thêm tiêu đề và vùng cuộn, cho vùng cuộn chiếm toàn bộ chiều cao dư.
        root.getChildren().addAll(Theme.label("Nhật ký", Theme.SIZE_BODY, true, Theme.INK), scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        Theme.stylePanel(root);
    }

    // Trả về nút gốc của panel nhật ký.
    public Node getRoot() {
        // Trả về VBox gốc.
        return root;
    }

    // Dựng lại danh sách dòng nhật ký từ bước đầu tới bước hiện tại.
    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        // Xoá các dòng cũ rồi duyệt ngược i từ bước hiện tại (index) về bước đầu (0).
        lines.getChildren().clear();
        for (int i = index; i >= 0; i--) {
            lines.getChildren().add(row(i + 1, trace.getStep(i).getMessage()));
        }
        // Cuộn lên đỉnh để luôn thấy bước mới nhất.
        scroll.setVvalue(0);
    }

    // Bỏ qua sự kiện đổi trạng thái chạy/dừng vì nhật ký không phụ thuộc.
    @Override
    public void playingChanged(boolean playing) {
        // Không cần cập nhật giao diện khi đổi trạng thái phát.
    }

    // Tạo một dòng nhật ký gồm số thứ tự bước và nội dung thông điệp.
    private static HBox row(int number, String message) {
        // n: nhãn số thứ tự bước in đậm; text: nhãn nội dung thông điệp tự xuống dòng.
        Label n = Theme.label(String.valueOf(number), Theme.SIZE_SMALL, true, Theme.INK);
        n.setMinWidth(22);
        Label text = Theme.label(message, Theme.SIZE_SMALL, false, Theme.MUTED);
        text.setWrapText(true);
        // row: khung ngang chứa cặp số thứ tự và nội dung, có đường kẻ phân cách phía dưới.
        HBox row = new HBox(6, n, text);
        row.setAlignment(Pos.TOP_LEFT);
        row.setStyle("-fx-padding: 7 0 7 0; -fx-border-color: transparent transparent "
                + Theme.css(Theme.RULE) + " transparent; -fx-border-width: 0 0 1 0;");
        return row;
    }
}
