package treeviz.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import treeviz.trace.AlgorithmTrace;
import treeviz.trace.Step;
import treeviz.util.Pseudocode;

/**
 * Panel “Giả mã”: hiện các dòng giả mã của thao tác đang phát (lấy từ {@link Pseudocode} theo khoá của
 * dãy bước), đánh số dòng màu nhạt và tô dòng đang chạy (nền nắng nhạt + vạch trái màu nắng).
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện {@link StepPlayerListener}, lớp vô danh kế thừa lớp có sẵn
 * ({@code new ListCell<String>() { ... }} ghi đè {@code updateItem}), lớp vô danh cài {@code Callback},
 * gọi {@code super.updateItem(...)}.
 */
public class PseudocodePanel implements StepPlayerListener {

    private static final double LINE_HEIGHT = 22;
    /** Số dòng hiện tối đa; giả mã dài hơn thì cuộn. */
    private static final int MAX_VISIBLE_LINES = 15;

    private final VBox root = new VBox(8);
    private final ListView<String> list = new ListView<String>();
    private String currentKey;
    /** Dòng đang chạy (từ 1), 0 = không tô dòng nào. */
    private int currentLine;

    /** Tạo panel rỗng. */
    public PseudocodePanel() {
        root.getChildren().addAll(Theme.label("Giả mã", Theme.SIZE_BODY, true, Theme.INK), list);
        VBox.setVgrow(list, Priority.ALWAYS);
        Theme.stylePanel(root);
        list.setFixedCellSize(LINE_HEIGHT);
        list.setFocusTraversable(false);
        list.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        list.setCellFactory(new Callback<ListView<String>, ListCell<String>>() {
            @Override
            public ListCell<String> call(ListView<String> view) {
                return createCell();
            }
        });
        setCode(null);
    }

    /** @return nút gốc của panel */
    public Node getRoot() {
        return root;
    }

    /**
     * Đổi giả mã đang hiện.
     *
     * @param key khoá giả mã, hoặc {@code null}/khoá không có nếu thao tác không có giả mã
     */
    public void setCode(String key) {
        currentKey = key;
        currentLine = 0;
        list.getItems().clear();
        if (Pseudocode.contains(key)) {
            String[] lines = Pseudocode.get(key);
            for (String line : lines) {
                list.getItems().add(line);
            }
        } else {
            list.getItems().add("(Thao tác này không có giả mã)");
        }
        list.scrollTo(0);
        int visible = Math.min(list.getItems().size(), MAX_VISIBLE_LINES);
        // Cao vừa đủ số dòng (+ chỗ cho thanh cuộn ngang) để phần còn lại của cột dành cho nhật ký.
        list.setPrefHeight(visible * LINE_HEIGHT + 18);
        list.setMinHeight(visible * LINE_HEIGHT + 18);
    }

    /**
     * Tô dòng đang chạy và cuộn tới dòng đó.
     *
     * @param line số dòng (từ 1), {@link Step#NO_LINE} để bỏ tô
     */
    public void setCurrentLine(int line) {
        currentLine = line;
        list.refresh();
        if (line > 0 && line <= list.getItems().size()) {
            // Cuộn để dòng đang chạy nằm khoảng giữa vùng nhìn thấy.
            list.scrollTo(Math.max(0, line - 1 - MAX_VISIBLE_LINES / 2));
        }
    }

    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        String key = trace.getPseudocodeKey();
        if (key == null ? currentKey != null : !key.equals(currentKey)) {
            setCode(key);
        }
        setCurrentLine(trace.getStep(index).getPseudoLine());
    }

    @Override
    public void playingChanged(boolean playing) {
        // Không cần làm gì.
    }

    /** Ô hiển thị một dòng: số dòng + nội dung; dòng đang chạy có nền và vạch trái riêng. */
    private ListCell<String> createCell() {
        return new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(null);
                if (empty || item == null) {
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }
                int lineNumber = getIndex() + 1;
                boolean hasCode = Pseudocode.contains(currentKey);
                Label number = Theme.label(hasCode ? String.valueOf(lineNumber) : "", Theme.SIZE_SMALL,
                        false, Theme.FAINT);
                number.setFont(Theme.monoFont());
                number.setMinWidth(24);
                number.setAlignment(Pos.CENTER_RIGHT);
                Label code = new Label(item);
                code.setFont(Theme.monoFont());
                code.setTextFill(hasCode ? Theme.INK : Theme.MUTED);
                code.setMinWidth(Label.USE_PREF_SIZE);
                HBox row = new HBox(12, number, code);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
                if (hasCode && lineNumber == currentLine) {
                    setStyle("-fx-background-color: " + Theme.css(Theme.SUN_PALE) + ";"
                            + "-fx-border-color: transparent transparent transparent " + Theme.css(Theme.SUN) + ";"
                            + "-fx-border-width: 0 0 0 3; -fx-padding: 0 0 0 1;");
                } else {
                    setStyle("-fx-background-color: transparent; -fx-padding: 0 0 0 4;");
                }
            }
        };
    }
}
