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
import treeviz.util.Pseudocode;

// Panel hiển thị giả mã thuật toán và tô sáng dòng đang thực thi.
public class PseudocodePanel implements StepPlayerListener {

    // Chiều cao cố định của mỗi dòng giả mã.
    private static final double LINE_HEIGHT = 22;
    // Số dòng tối đa hiện trực tiếp trước khi phải cuộn.
    private static final int MAX_VISIBLE_LINES = 15;

    // Khung dọc gốc chứa tiêu đề và danh sách dòng giả mã.
    private final VBox root = new VBox(8);
    // Danh sách hiển thị từng dòng giả mã.
    private final ListView<String> list = new ListView<String>();
    // Khoá giả mã đang được nạp trong panel.
    private String currentKey;
    // Số dòng đang chạy (tính từ 1), bằng 0 khi không tô dòng nào.
    private int currentLine;

    // Tạo panel giả mã rỗng và gắn bộ vẽ từng ô dòng.
    public PseudocodePanel() {
        // Thêm tiêu đề và danh sách, cho danh sách giãn theo chiều dọc.
        root.getChildren().addAll(Theme.label("Giả mã", Theme.SIZE_BODY, true, Theme.INK), list);
        VBox.setVgrow(list, Priority.ALWAYS);
        Theme.stylePanel(root);
        // Cấu hình chiều cao dòng, tắt nhận focus và xoá nền mặc định.
        list.setFixedCellSize(LINE_HEIGHT);
        list.setFocusTraversable(false);
        list.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-padding: 0;");
        // Cài factory tạo ô hiển thị có số dòng và viền tô sáng.
        list.setCellFactory(new Callback<ListView<String>, ListCell<String>>() {
            // Tạo một ô hiển thị dòng giả mã cho ListView.
            @Override
            public ListCell<String> call(ListView<String> view) {
                // Uỷ quyền tạo ô tuỳ biến cho phương thức createCell.
                return createCell();
            }
        });
        // Khởi tạo trạng thái chưa có giả mã.
        setCode(null);
    }

    // Trả về nút gốc của panel giả mã.
    public Node getRoot() {
        // Trả về VBox gốc.
        return root;
    }

    // Nạp nội dung giả mã mới theo khoá và chỉnh chiều cao danh sách.
    public void setCode(String key) {
        // Cập nhật khoá hiện tại, bỏ tô dòng và xoá các dòng cũ.
        currentKey = key;
        currentLine = 0;
        list.getItems().clear();
        // Nạp các dòng giả mã nếu khoá hợp lệ, ngược lại hiện thông báo trống.
        if (Pseudocode.contains(key)) {
            // lines: mảng các dòng giả mã ứng với key; line: từng dòng đưa vào danh sách.
            String[] lines = Pseudocode.get(key);
            for (String line : lines) {
                list.getItems().add(line);
            }
        } else {
            list.getItems().add("(Thao tác này không có giả mã)");
        }
        // Cuộn về đầu; visible: số dòng hiển thị trực tiếp (tối đa MAX_VISIBLE_LINES).
        list.scrollTo(0);
        int visible = Math.min(list.getItems().size(), MAX_VISIBLE_LINES);
        list.setPrefHeight(visible * LINE_HEIGHT + 18);
        list.setMinHeight(visible * LINE_HEIGHT + 18);
    }

    // Tô sáng dòng đang chạy và cuộn để dòng đó nằm giữa vùng nhìn thấy.
    public void setCurrentLine(int line) {
        // Lưu dòng hiện tại và vẽ lại danh sách.
        currentLine = line;
        list.refresh();
        // Cuộn danh sách sao cho dòng đang chạy nằm khoảng giữa khung.
        if (line > 0 && line <= list.getItems().size()) {
            list.scrollTo(Math.max(0, line - 1 - MAX_VISIBLE_LINES / 2));
        }
    }

    // Đổi giả mã nếu cần và cập nhật dòng đang chạy theo bước hiện tại.
    @Override
    public void stepChanged(AlgorithmTrace trace, int index) {
        // key: khoá giả mã gắn với chuỗi bước trace; chỉ nạp lại khi khoá đổi.
        String key = trace.getPseudocodeKey();
        if (key == null ? currentKey != null : !key.equals(currentKey)) {
            setCode(key);
        }
        // Tô dòng giả mã tương ứng với bước tại vị trí index.
        setCurrentLine(trace.getStep(index).getPseudoLine());
    }

    // Bỏ qua sự kiện đổi trạng thái chạy/dừng vì giả mã không phụ thuộc.
    @Override
    public void playingChanged(boolean playing) {
        // Không cần cập nhật giao diện khi đổi trạng thái phát.
    }

    // Tạo ô ListCell vẽ số dòng, nội dung đơn cách và vạch tô dòng đang chạy.
    private ListCell<String> createCell() {
        // Trả về lớp con vô danh của ListCell để tuỳ biến hiển thị từng dòng.
        return new ListCell<String>() {
            // Cập nhật đồ hoạ và kiểu nền của ô theo dữ liệu và dòng đang chạy.
            @Override
            protected void updateItem(String item, boolean empty) {
                // Gọi lớp cha và tắt văn bản mặc định vì tự dựng đồ hoạ riêng.
                super.updateItem(item, empty);
                setText(null);
                // Ô trống thì xoá đồ hoạ và để nền trong suốt.
                if (empty || item == null) {
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }
                // lineNumber: số thứ tự dòng (từ 1); hasCode: có giả mã hay không; number: nhãn cột số dòng.
                int lineNumber = getIndex() + 1;
                boolean hasCode = Pseudocode.contains(currentKey);
                Label number = Theme.label(hasCode ? String.valueOf(lineNumber) : "", Theme.SIZE_SMALL,
                        false, Theme.FAINT);
                number.setFont(Theme.monoFont());
                number.setMinWidth(24);
                number.setAlignment(Pos.CENTER_RIGHT);
                // code: nhãn hiển thị nội dung dòng giả mã bằng phông đơn cách.
                Label code = new Label(item);
                code.setFont(Theme.monoFont());
                code.setTextFill(hasCode ? Theme.INK : Theme.MUTED);
                code.setMinWidth(Label.USE_PREF_SIZE);
                // row: khung ngang ghép số dòng và nội dung giả mã của một ô.
                HBox row = new HBox(12, number, code);
                row.setAlignment(Pos.CENTER_LEFT);
                setGraphic(row);
                // Tô nền vàng nhạt kèm vạch trái khi đúng dòng đang chạy.
                if (hasCode && lineNumber == currentLine) {
                    setStyle("-fx-background-color: " + Theme.css(Theme.SUN_PALE) + ";"
                            + "-fx-border-color: transparent transparent transparent " + Theme.css(Theme.SUN) + ";"
                            + "-fx-border-width: 0 0 0 3; -fx-padding: 0 0 0 1;");
                } else {
                    // Dòng thường để nền trong suốt và bù lề trái bằng độ dày vạch.
                    setStyle("-fx-background-color: transparent; -fx-padding: 0 0 0 4;");
                }
            }
        };
    }
}
