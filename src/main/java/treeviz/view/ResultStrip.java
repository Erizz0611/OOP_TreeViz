package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import treeviz.trace.AlgorithmTrace;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.Snapshot;
import treeviz.trace.Step;
import treeviz.trace.StepType;
import treeviz.trace.TreeSnapshot;

// Dải kết quả dưới vùng vẽ, hiển thị dãy đưa ra hoặc đường đi qua các nút.
public class ResultStrip implements StepPlayerListener {

    // Khung ngang chứa tiêu đề và dãy viên kết quả.
    private final HBox root = new HBox(12);
    // Nhãn tiêu đề bên trái dải kết quả.
    private final Label title = Theme.label("Kết quả", Theme.SIZE_BODY, false, Theme.MUTED);
    // Vùng tự xuống dòng chứa các viên tròn kết quả.
    private final FlowPane bubbles = new FlowPane(6, 6);

    // Khởi tạo dải kết quả rỗng.
    public ResultStrip() {
        // Căn chỉnh tiêu đề, vùng viên kết quả và chiều cao tối thiểu.
        title.setMinWidth(Label.USE_PREF_SIZE);
        bubbles.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(bubbles, Priority.ALWAYS);
        bubbles.setMaxWidth(Double.MAX_VALUE);
        root.getChildren().addAll(title, bubbles);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setMinHeight(Theme.BUBBLE_SIZE + 8);
    }

    // Trả về nút gốc của dải kết quả.
    public Node getRoot() {
        // Trả về khung ngang chính.
        return root;
    }

    // Cập nhật tiêu đề hiển thị ở đầu dải kết quả.
    public void setTitle(String text) {
        // Gán chữ mới cho nhãn tiêu đề.
        title.setText(text);
    }

    // Cập nhật dải viên kết quả khi chuyển sang bước mới.
    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        // Xoá các viên cũ và lấy bước hiện tại.
        bubbles.getChildren().clear();
        // step: bước thuật toán ứng với chỉ số index hiện tại.
        Step step = trace.getStep(index);
        // Nếu bước có dãy đầu ra thì vẽ từng phần tử, tô nổi phần tử mới xuất.
        if (!step.getOutput().isEmpty()) {
            // output: danh sách giá trị đã xuất (thường dùng khi duyệt cây).
            List<String> output = step.getOutput();
            for (int i = 0; i < output.size(); i++) {
                // newest: true nếu phần tử cuối vừa được xuất ngay tại bước OUTPUT này.
                boolean newest = i == output.size() - 1 && step.getType() == StepType.OUTPUT;
                addBubble(output.get(i), newest ? Theme.SUN : Theme.LEAF, newest ? Theme.INK : Theme.WHITE, false);
            }
            return;
        }
        // Không có đầu ra thì vẽ đường đi các nút đã qua, tô nổi nút cuối.
        // path: danh sách nhãn các nút trên đường đi tính tới bước hiện tại.
        List<String> path = pathLabels(trace, index, step.getSnapshot());
        for (int i = 0; i < path.size(); i++) {
            // last: true nếu là nút cuối cùng trên đường đi để tô màu nổi bật hơn.
            boolean last = i == path.size() - 1;
            addBubble(path.get(i), last ? Theme.SUN : Theme.SUN_PALE, Theme.INK, i > 0);
        }
    }

    // Bỏ qua sự kiện đổi trạng thái tự chạy vì dải kết quả không đổi.
    @Override
    public void playingChanged(boolean playing) {
        // Không cần xử lý khi bắt đầu hoặc dừng tự chạy.
    }

    // Lấy danh sách nhãn các nút trên đường đi tính tới bước hiện tại.
    private static List<String> pathLabels(AlgorithmTrace trace, int index, Snapshot snapshot) {
        // labels: danh sách nhãn chữ của các nút trên đường đi sẽ trả về.
        List<String> labels = new ArrayList<String>();
        // Chỉ trích xuất nhãn khi ảnh chụp là ảnh chụp cây.
        if (snapshot instanceof TreeSnapshot) {
            // tree: ảnh chụp cây sau khi ép kiểu từ snapshot tổng quát.
            TreeSnapshot tree = (TreeSnapshot) snapshot;
            // Duyệt theo thứ tự thăm lần đầu và lấy nhãn của từng nút còn tồn tại.
            // id: mã nút theo thứ tự thăm; node: ảnh chụp của nút ứng với id (null nếu đã xoá).
            for (Integer id : StepHighlighter.visitOrder(trace, index)) {
                NodeSnapshot node = tree.getNode(id);
                if (node != null) {
                    labels.add(node.getLabel());
                }
            }
        }
        return labels;
    }

    // Thêm một viên tròn vào dải kết quả, kèm mũi tên phía trước nếu cần.
    private void addBubble(String text, Color fill, Color textColor, boolean arrow) {
        // Chèn dấu mũi tên ngăn cách khi hiển thị đường đi.
        if (arrow) {
            bubbles.getChildren().add(Theme.label("›", Theme.SIZE_BODY, false, Theme.FAINT));
        }
        // bubble: nhãn bo tròn hiển thị một phần tử kết quả hoặc một nút trên đường đi.
        Label bubble = Theme.label(text, Theme.SIZE_BODY, true, textColor);
        bubble.setMinHeight(Theme.BUBBLE_SIZE);
        bubble.setMinWidth(Theme.BUBBLE_SIZE);
        bubble.setAlignment(Pos.CENTER);
        bubble.setStyle("-fx-background-color: " + Theme.css(fill) + ";"
                + "-fx-background-radius: " + Theme.BUBBLE_SIZE / 2 + ";"
                + "-fx-padding: 0 9 0 9;");
        // Đưa viên tròn vào vùng hiển thị.
        bubbles.getChildren().add(bubble);
    }
}
