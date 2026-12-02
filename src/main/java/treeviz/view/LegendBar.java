package treeviz.view;

import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

// Thanh chú thích trạng thái màu nút ở góc dưới trái vùng vẽ.
public class LegendBar {

    // Bán kính chấm tròn biểu diễn nút thu nhỏ.
    private static final double DOT = 6;

    // Khung ngang chứa danh sách các mục chú thích.
    private final HBox root = new HBox(14);

    // Tạo thanh chú thích rỗng không chặn thao tác chuột.
    public LegendBar() {
        // Căn giữa dọc, cho chuột đi xuyên qua và giữ kích thước gọn.
        root.setAlignment(Pos.CENTER_LEFT);
        root.setMouseTransparent(true);
        root.setMaxHeight(HBox.USE_PREF_SIZE);
        root.setMaxWidth(HBox.USE_PREF_SIZE);
        // Tô nền khớp vùng vẽ và đệm nhẹ xung quanh.
        root.setStyle("-fx-background-color: " + Theme.css(Theme.SURFACE) + "; -fx-padding: 4 6 4 6;");
    }

    // Trả về nút gốc của thanh chú thích.
    public Node getRoot() {
        // Trả về HBox chứa các mục chú thích.
        return root;
    }

    // Cập nhật chú thích cho các trạng thái nút thông thường.
    public void setStates(List<NodeState> states, List<String> labels) {
        // Xoá mục cũ rồi lần lượt thêm từng cặp trạng thái và nhãn.
        root.getChildren().clear();
        for (int i = 0; i < states.size(); i++) {
            root.getChildren().add(item(states.get(i), labels.get(i)));
        }
    }

    // Cập nhật chú thích riêng cho cây đỏ-đen.
    public void setRedBlack() {
        // Xoá mục cũ và thêm ba mục: nút đỏ, nút đen, đang xét.
        root.getChildren().clear();
        root.getChildren().add(item("RED", "Nút đỏ", false));
        root.getChildren().add(item("BLACK", "Nút đen", false));
        root.getChildren().add(item("BLACK", "Đang xét", true));
    }

    // Tạo một mục chú thích cho trạng thái nút thường.
    private static HBox item(NodeState state, String text) {
        // dot: chấm tròn thu nhỏ tô đúng màu trạng thái từ TreeCanvasView.
        Circle dot = new Circle(DOT);
        TreeCanvasView.paint(dot, state, null);
        dot.setStrokeWidth(1.5);
        // Ghép chấm tròn với nhãn văn bản.
        return box(new Group(dot), text);
    }

    // Tạo một mục chú thích cho nút đỏ-đen, có thể kèm vòng nổi bật.
    private static HBox item(String rbColor, String text, boolean ring) {
        // dot: chấm tròn màu đỏ hoặc đen; symbol: nhóm đồ hoạ chứa dot (và vòng ngoài nếu có).
        Circle dot = new Circle(DOT);
        TreeCanvasView.paint(dot, NodeState.NORMAL, rbColor);
        Group symbol = new Group(dot);
        // outer: vòng tròn viền màu nắng bao ngoài khi đánh dấu nút đang xét.
        if (ring) {
            Circle outer = new Circle(DOT + 3);
            outer.setFill(Color.TRANSPARENT);
            outer.setStroke(Theme.SUN);
            outer.setStrokeWidth(2);
            symbol.getChildren().add(outer);
        }
        // Ghép ký hiệu với nhãn văn bản.
        return box(symbol, text);
    }

    // Ghép ký hiệu hình vẽ và nhãn chữ thành một ô ngang.
    private static HBox box(Node symbol, String text) {
        // label: nhãn chữ mô tả trạng thái; box: khung ngang chứa cặp ký hiệu và nhãn.
        Label label = Theme.label(text, Theme.SIZE_SMALL, false, Theme.MUTED);
        HBox box = new HBox(5, symbol, label);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }
}
