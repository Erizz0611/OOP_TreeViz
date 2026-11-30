package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import treeviz.trace.AlgorithmTrace;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.Snapshot;
import treeviz.trace.Step;
import treeviz.trace.StepType;
import treeviz.trace.TreeSnapshot;

/**
 * Dải kết quả dưới vùng vẽ: dãy viên tròn lần lượt sáng lên theo từng bước – dãy đưa ra khi duyệt
 * (lấy từ {@link Step#getOutput()}) hoặc đường đi qua các nút khi tìm/chèn/xoá.
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện {@link StepPlayerListener}, {@code instanceof} + ép kiểu xuống,
 * {@code FlowPane} (tự xuống dòng), {@code List<String>}.
 */
public class ResultStrip implements StepPlayerListener {

    private final HBox root = new HBox(12);
    private final Label title = Theme.label("Kết quả", Theme.SIZE_BODY, false, Theme.MUTED);
    private final FlowPane bubbles = new FlowPane(6, 6);

    /** Tạo dải rỗng. */
    public ResultStrip() {
        title.setMinWidth(Label.USE_PREF_SIZE);
        bubbles.setAlignment(Pos.CENTER_LEFT);
        root.getChildren().addAll(title, bubbles);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setMinHeight(Theme.BUBBLE_SIZE + 8);
    }

    /** @return nút gốc */
    public Node getRoot() {
        return root;
    }

    /** Đổi tiêu đề dải (ví dụ “Đường đi”, “Thứ tự duyệt”). */
    public void setTitle(String text) {
        title.setText(text);
    }

    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        bubbles.getChildren().clear();
        Step step = trace.getStep(index);
        if (!step.getOutput().isEmpty()) {
            List<String> output = step.getOutput();
            for (int i = 0; i < output.size(); i++) {
                boolean newest = i == output.size() - 1 && step.getType() == StepType.OUTPUT;
                addBubble(output.get(i), newest ? Theme.SUN : Theme.LEAF, newest ? Theme.INK : Theme.WHITE, false);
            }
            return;
        }
        List<String> path = pathLabels(trace, index, step.getSnapshot());
        for (int i = 0; i < path.size(); i++) {
            boolean last = i == path.size() - 1;
            addBubble(path.get(i), last ? Theme.SUN : Theme.SUN_PALE, Theme.INK, i > 0);
        }
    }

    @Override
    public void playingChanged(boolean playing) {
        // Không cần làm gì.
    }

    /** Nhãn các nút trên đường đi tính tới bước {@code index}. */
    private static List<String> pathLabels(AlgorithmTrace trace, int index, Snapshot snapshot) {
        List<String> labels = new ArrayList<String>();
        if (snapshot instanceof TreeSnapshot) {
            TreeSnapshot tree = (TreeSnapshot) snapshot;
            for (Integer id : StepHighlighter.visitOrder(trace, index)) {
                NodeSnapshot node = tree.getNode(id);
                if (node != null) {
                    labels.add(node.getLabel());
                }
            }
        }
        return labels;
    }

    /** Thêm một viên tròn (có dấu “›” phía trước nếu là đường đi). */
    private void addBubble(String text, Color fill, Color textColor, boolean arrow) {
        if (arrow) {
            bubbles.getChildren().add(Theme.label("›", Theme.SIZE_BODY, false, Theme.FAINT));
        }
        Label bubble = Theme.label(text, Theme.SIZE_BODY, true, textColor);
        bubble.setMinHeight(Theme.BUBBLE_SIZE);
        bubble.setMinWidth(Theme.BUBBLE_SIZE);
        bubble.setAlignment(Pos.CENTER);
        bubble.setStyle("-fx-background-color: " + Theme.css(fill) + ";"
                + "-fx-background-radius: " + Theme.BUBBLE_SIZE / 2 + ";"
                + "-fx-padding: 0 9 0 9;");
        bubbles.getChildren().add(bubble);
    }
}
