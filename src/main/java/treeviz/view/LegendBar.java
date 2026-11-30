package treeviz.view;

import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Chú thích ở góc dưới‑trái vùng vẽ: chỉ gồm các trạng thái mà loại cây đang chọn dùng tới; ký hiệu
 * chính là nút cây thu nhỏ (đường kính 12px) tô đúng như trên hình vẽ.
 * <p>
 * Kỹ thuật OOP minh hoạ: dùng lại phương thức mức package {@code TreeCanvasView.paint} (một nơi quyết định
 * màu nút), {@code List}, layout pane {@code HBox}, chồng phương thức ({@code item(...)}).
 */
public class LegendBar {

    private static final double DOT = 6;

    private final HBox root = new HBox(14);

    /** Tạo chú thích rỗng. */
    public LegendBar() {
        root.setAlignment(Pos.CENTER_LEFT);
        root.setMouseTransparent(true);
        root.setMaxHeight(HBox.USE_PREF_SIZE);
        root.setMaxWidth(HBox.USE_PREF_SIZE);
        root.setStyle("-fx-background-color: " + Theme.css(Theme.SURFACE) + "; -fx-padding: 4 6 4 6;");
    }

    /** @return nút gốc */
    public Node getRoot() {
        return root;
    }

    /**
     * Hiện các trạng thái nút thường.
     *
     * @param states trạng thái cần chú thích, theo thứ tự
     * @param labels nhãn tương ứng (cùng độ dài với {@code states})
     */
    public void setStates(List<NodeState> states, List<String> labels) {
        root.getChildren().clear();
        for (int i = 0; i < states.size(); i++) {
            root.getChildren().add(item(states.get(i), labels.get(i)));
        }
    }

    /** Chú thích cho cây đỏ‑đen: nút đỏ, nút đen, đang xét (vòng ngoài màu nắng). */
    public void setRedBlack() {
        root.getChildren().clear();
        root.getChildren().add(item("RED", "Nút đỏ", false));
        root.getChildren().add(item("BLACK", "Nút đen", false));
        root.getChildren().add(item("BLACK", "Đang xét", true));
    }

    /** Ẩn chú thích (hiện không dùng tới, để dành). */
    public void hide() {
        root.getChildren().clear();
    }

    private static HBox item(NodeState state, String text) {
        Circle dot = new Circle(DOT);
        TreeCanvasView.paint(dot, state, null);
        dot.setStrokeWidth(1.5);
        return box(new Group(dot), text);
    }

    private static HBox item(String rbColor, String text, boolean ring) {
        Circle dot = new Circle(DOT);
        TreeCanvasView.paint(dot, NodeState.NORMAL, rbColor);
        Group symbol = new Group(dot);
        if (ring) {
            Circle outer = new Circle(DOT + 3);
            outer.setFill(Color.TRANSPARENT);
            outer.setStroke(Theme.SUN);
            outer.setStrokeWidth(2);
            symbol.getChildren().add(outer);
        }
        return box(symbol, text);
    }

    private static HBox box(Node symbol, String text) {
        Label label = Theme.label(text, Theme.SIZE_SMALL, false, Theme.MUTED);
        HBox box = new HBox(5, symbol, label);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }
}
