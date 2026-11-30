package treeviz.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import treeviz.trace.AlgorithmTrace;

/**
 * Panel “Nhật ký”: liệt kê thông điệp của các bước từ đầu tới bước hiện tại, bước mới nhất ở trên,
 * các dòng cách nhau bởi một đường kẻ mảnh. Khi lùi bước, các dòng sau bước hiện tại biến mất.
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện {@link StepPlayerListener} (Observer), layout pane
 * {@code VBox}/{@code HBox}, {@code ScrollPane}, vòng lặp {@code for} đếm ngược.
 */
public class LogPanel implements StepPlayerListener {

    private final VBox root = new VBox(8);
    private final VBox lines = new VBox();
    private final ScrollPane scroll = new ScrollPane(lines);

    /** Tạo panel rỗng. */
    public LogPanel() {
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: " + Theme.css(Theme.SURFACE) + ";"
                + "-fx-padding: 0;");
        root.getChildren().addAll(Theme.label("Nhật ký", Theme.SIZE_BODY, true, Theme.INK), scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        Theme.stylePanel(root);
    }

    /** @return nút gốc của panel */
    public Node getRoot() {
        return root;
    }

    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        lines.getChildren().clear();
        for (int i = index; i >= 0; i--) {
            lines.getChildren().add(row(i + 1, trace.getStep(i).getMessage()));
        }
        scroll.setVvalue(0);
    }

    @Override
    public void playingChanged(boolean playing) {
        // Không cần làm gì.
    }

    /** Một dòng nhật ký: số bước đậm + thông điệp, kẻ dưới màu {@link Theme#RULE}. */
    private static HBox row(int number, String message) {
        Label n = Theme.label(String.valueOf(number), Theme.SIZE_SMALL, true, Theme.INK);
        n.setMinWidth(22);
        Label text = Theme.label(message, Theme.SIZE_SMALL, false, Theme.MUTED);
        text.setWrapText(true);
        HBox row = new HBox(6, n, text);
        row.setAlignment(Pos.TOP_LEFT);
        row.setStyle("-fx-padding: 7 0 7 0; -fx-border-color: transparent transparent "
                + Theme.css(Theme.RULE) + " transparent; -fx-border-width: 0 0 1 0;");
        return row;
    }
}
