package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import treeviz.algorithm.InorderTraversal;
import treeviz.algorithm.PostorderTraversal;
import treeviz.algorithm.PreorderTraversal;
import treeviz.algorithm.TreeTraversal;
import treeviz.exception.InvalidInputException;
import treeviz.exception.TreeException;
import treeviz.model.BinaryTree;
import treeviz.model.GeneralTree;
import treeviz.trace.AlgorithmTrace;
import treeviz.trace.ListStepRecorder;
import treeviz.trace.Snapshot;
import treeviz.trace.Step;
import treeviz.trace.StepType;
import treeviz.util.TreeTextParser;

// Lớp trừu tượng khung cho các bộ công cụ thao tác theo từng loại cây.
public abstract class TreeTool {

    // Số nút tối thiểu cho phép nhập.
    public static final int MIN_NODES = 1;
    // Số nút tối đa cho phép nhập để hình vẽ rõ ràng.
    public static final int MAX_NODES = 10;

    // Tên loại cây hiển thị trên giao diện.
    private final String title;
    // Câu mô tả ngắn về loại cây.
    private final String description;
    // Gợi ý cú pháp nhập cây.
    private final String inputHint;
    // Bộ phát lại dãy bước dùng chung.
    private final StepPlayer player;
    // Vùng vẽ cây dùng chung.
    private final TreeCanvasView canvas;
    // Số nút yêu cầu cho cây nhập vào.
    private int nodeCount = MAX_NODES;
    // Thanh chức năng riêng được dựng một lần và tái sử dụng.
    private Node toolbar;
    // Danh sách các nút chức năng trên thanh công cụ để đồng bộ trạng thái đang chọn.
    private final List<Button> actionButtons = new ArrayList<Button>();
    // Danh sách ba thuật toán duyệt trước, giữa, sau dùng chung.
    private final List<TreeTraversal> traversals = new ArrayList<TreeTraversal>();

    // Bộ xử lý sự kiện dùng chung cho mọi nút bấm và ô nhập của công cụ.
    private final EventHandler<ActionEvent> actionHandler = new EventHandler<ActionEvent>() {
        // Chuyển điều khiển phát sinh sự kiện cho runAction xử lý an toàn.
        @Override
        public void handle(ActionEvent event) {
            runAction(event.getSource());
        }
    };

    // Khởi tạo thông tin mô tả, bộ phát, vùng vẽ và ba thuật toán duyệt.
    protected TreeTool(String title, String description, String inputHint, StepPlayer player,
                       TreeCanvasView canvas) {
        // Gán các thuộc tính cơ bản của công cụ.
        this.title = title;
        this.description = description;
        this.inputHint = inputHint;
        this.player = player;
        this.canvas = canvas;
        // Đăng ký ba thuật toán duyệt theo thứ tự trước, giữa, sau.
        traversals.add(new PreorderTraversal());
        traversals.add(new InorderTraversal());
        traversals.add(new PostorderTraversal());
    }

    // Trả về tên loại cây.
    public String getTitle() {
        // Trả về tiêu đề đã lưu.
        return title;
    }

    // Trả về mô tả ngắn của loại cây.
    public String getDescription() {
        // Trả về chuỗi mô tả.
        return description;
    }

    // Trả về gợi ý cú pháp nhập cây.
    public String getInputHint() {
        // Trả về chuỗi gợi ý nhập.
        return inputHint;
    }

    // Sinh chuỗi ví dụ có đúng n nút phù hợp với loại cây.
    public abstract String getExample(int n);

    // Cập nhật số nút bắt buộc của cây, kẹp trong khoảng hợp lệ.
    public void setNodeCount(int nodeCount) {
        // Giới hạn giá trị trong đoạn [MIN_NODES, MAX_NODES].
        this.nodeCount = Math.max(MIN_NODES, Math.min(MAX_NODES, nodeCount));
    }

    // Trả về bộ phát bước dùng chung cho lớp con.
    protected StepPlayer getPlayer() {
        // Trả về tham chiếu StepPlayer.
        return player;
    }

    // Trả về vùng vẽ cây dùng chung cho lớp con.
    protected TreeCanvasView getCanvas() {
        // Trả về tham chiếu TreeCanvasView.
        return canvas;
    }

    // Phân tích chuỗi nhập và dựng cây mới lên vùng vẽ.
    protected abstract void buildTree(String text) throws TreeException;

    // Xoá cây hiện tại khi chuyển loại cây hoặc đặt lại.
    public abstract void clearTree();

    // Dựng thanh công cụ chức năng riêng cho từng loại cây.
    protected abstract Node buildToolbar();

    // Thực thi thao tác tương ứng với điều khiển vừa kích hoạt.
    protected abstract void perform(Object source) throws TreeException;

    // Cho biết loại cây này có hiển thị panel giả mã không.
    public boolean usesPseudocode() {
        // Mặc định bật panel giả mã.
        return true;
    }

    // Trả về tiêu đề hiển thị trên dải kết quả.
    public String getResultTitle() {
        // Dùng tiêu đề mặc định "Kết quả".
        return "Kết quả";
    }

    // Thiết lập thanh chú thích màu mặc định gồm 4 trạng thái cơ bản.
    public void setupLegend(LegendBar legend) {
        // states: danh sách 4 trạng thái màu nút mặc định.
        List<NodeState> states = new ArrayList<NodeState>();
        states.add(NodeState.NORMAL);
        states.add(NodeState.PASSED);
        states.add(NodeState.CURRENT);
        states.add(NodeState.DONE);
        // labels: danh sách nhãn tiếng Việt tương ứng với từng trạng thái s trong states.
        List<String> labels = new ArrayList<String>();
        for (NodeState s : states) {
            labels.add(s.getLabel());
        }
        // Cập nhật thanh chú thích.
        legend.setStates(states, labels);
    }

    // Đặt lại các tuỳ chọn vùng vẽ khi loại cây này được kích hoạt.
    public void onActivated() {
        // Tắt nhãn mức và ô NIL về trạng thái mặc định.
        canvas.setShowLevels(false);
        canvas.setShowNil(false);
    }

    // Xử lý khi người dùng nhấp vào một nút trên hình vẽ.
    public void onNodeClicked(int nodeId) {
        // Mặc định không làm gì, lớp con tự ghi đè nếu cần.
    }

    // Trả về thanh chức năng, dựng lần đầu khi chưa khởi tạo.
    public final Node getToolbar() {
        // Khởi tạo lười thanh công cụ một lần duy nhất.
        if (toolbar == null) {
            toolbar = buildToolbar();
        }
        return toolbar;
    }

    // Dựng cây từ chuỗi nhập, bắt lỗi và thông báo bằng hộp thoại tiếng Việt.
    public final boolean build(String text) {
        // Gọi buildTree của lớp con và phân loại ngoại lệ khi thất bại.
        try {
            buildTree(text);
            selectActionButton(null);
            return true;
        // Lỗi cú pháp hoặc số lượng nút không hợp lệ.
        } catch (InvalidInputException e) {
            showError("Dữ liệu nhập chưa đúng", e);
        // Lỗi nghiệp vụ khác trong quá trình dựng cây.
        } catch (TreeException e) {
            showError("Không dựng được cây", e);
        }
        return false;
    }

    // Xoá cây hiện tại và hiển thị vùng vẽ trống kèm hướng dẫn.
    public final void reset() {
        // Bỏ cây cũ rồi nạp một bước tĩnh với ảnh chụp rỗng.
        clearTree();
        selectActionButton(null);
        showStatic(new BinaryTree<String>().snapshot(),
                "Chưa có cây. Nhập " + title.toLowerCase() + " rồi bấm “Dựng cây”.", null);
    }

    // Chạy thao tác của thanh công cụ trong khung khoá nút và bắt lỗi tập trung.
    private void runAction(Object source) {
        // Đánh dấu màu xanh cho nút chức năng vừa được chọn.
        if (source instanceof Button) {
            selectActionButton((Button) source);
        }
        // Tạm khoá thanh công cụ trong lúc chạy thao tác.
        setToolbarDisabled(true);
        player.pause();
        try {
            perform(source);
        // Bắt lỗi dữ liệu nhập sai.
        } catch (InvalidInputException e) {
            showError("Dữ liệu nhập chưa đúng", e);
        // Bắt lỗi nghiệp vụ cây như không tìm thấy hay trùng khoá.
        } catch (TreeException e) {
            showError("Không thực hiện được thao tác", e);
        // Bắt các lỗi runtime ngoài dự kiến để giao diện không bị văng.
        } catch (RuntimeException e) {
            showError("Lỗi không mong đợi", e);
        // Luôn mở khoá lại thanh công cụ sau khi kết thúc.
        } finally {
            setToolbarDisabled(false);
        }
    }

    // Bật hoặc tắt trạng thái vô hiệu hoá của thanh chức năng.
    private void setToolbarDisabled(boolean disabled) {
        // Chỉ đổi trạng thái nếu thanh công cụ đã được dựng.
        if (toolbar != null) {
            toolbar.setDisable(disabled);
        }
    }

    // Kiểm tra số nút vừa đọc có khớp đúng số nút người dùng đã chọn.
    protected void checkNodeCount(int count) throws InvalidInputException {
        // Ném ngoại lệ nêu rõ số nút chọn và số nút thực tế khi không khớp.
        if (count != nodeCount) {
            throw new InvalidInputException("Bạn đã chọn " + nodeCount + " nút nhưng cây vừa nhập có "
                    + count + " nút");
        }
    }

    // Chạy thuật toán duyệt theo chỉ số trên cây thường rồi nạp vào bộ phát.
    protected void runTraversal(int index, GeneralTree<?> tree) {
        // t: thuật toán duyệt (0: trước, 1: giữa, 2: sau); r: bộ ghi các bước duyệt.
        TreeTraversal t = traversals.get(index);
        ListStepRecorder r = new ListStepRecorder();
        t.traverse(tree, r);
        play(r, t.getName(), t.getPseudocodeKey(false));
    }

    // Chạy thuật toán duyệt theo chỉ số trên cây nhị phân rồi nạp vào bộ phát.
    protected void runTraversal(int index, BinaryTree<?> tree) {
        // t: thuật toán duyệt (0: trước, 1: giữa, 2: sau); r: bộ ghi các bước duyệt.
        TreeTraversal t = traversals.get(index);
        ListStepRecorder r = new ListStepRecorder();
        t.traverse(tree, r);
        play(r, t.getName(), t.getPseudocodeKey(true));
    }

    // Tô nút chức năng đang chọn bằng kiểu chính và các nút khác bằng kiểu phụ.
    private void selectActionButton(Button selected) {
        for (Button b : actionButtons) {
            if (b == selected) {
                Theme.stylePrimary(b);
            } else {
                Theme.styleSecondary(b);
            }
        }
    }

    // Tạo nút bấm theo kiểu chính hoặc phụ và gắn bộ xử lý chung.
    protected Button button(String text, boolean primary) {
        // b: nút bấm mới tạo, định dạng theo kiểu chính/phụ và gắn actionHandler.
        Button b = new Button(text);
        if (primary) {
            Theme.stylePrimary(b);
        } else {
            Theme.styleSecondary(b);
        }
        b.setOnAction(actionHandler);
        actionButtons.add(b);
        return b;
    }

    // Tạo ô nhập văn bản theo độ rộng chỉ định và gắn sự kiện Enter.
    protected TextField field(String prompt, double width) {
        // f: ô nhập văn bản mới tạo với chữ gợi ý prompt và sự kiện Enter dùng chung.
        TextField f = new TextField();
        f.setPromptText(prompt);
        Theme.styleField(f, width);
        f.setOnAction(actionHandler);
        return f;
    }

    // Trả về bộ xử lý sự kiện chung để lớp con gắn cho điều khiển khác.
    protected EventHandler<ActionEvent> getActionHandler() {
        // Trả về actionHandler dùng chung.
        return actionHandler;
    }

    // Xếp danh sách điều khiển thành một hàng FlowPane tự xuống dòng.
    protected static FlowPane row(Node... nodes) {
        // pane: khung FlowPane xếp ngang các điều khiển và tự xuống dòng khi thiếu chỗ.
        FlowPane pane = new FlowPane(8, 8);
        pane.setAlignment(Pos.CENTER_LEFT);
        pane.getChildren().addAll(nodes);
        return pane;
    }

    // Nạp dãy bước vừa ghi vào bộ phát ở bước đầu tiên.
    protected void play(ListStepRecorder recorder, String traceTitle, String pseudocodeKey) {
        // Chuyển bản ghi sang AlgorithmTrace rồi giao cho StepPlayer.
        player.load(recorder.toTrace(traceTitle, pseudocodeKey));
    }

    // Nạp một trạng thái tĩnh duy nhất lên bộ phát để hiển thị ngay.
    protected void showStatic(Snapshot snapshot, String message, String pseudocodeKey) {
        // steps: danh sách chỉ gồm một bước INFO tĩnh để hiển thị ngay lên giao diện.
        List<Step> steps = new ArrayList<Step>();
        steps.add(new Step(StepType.INFO, message, Step.NO_LINE, snapshot));
        player.load(new AlgorithmTrace(message, pseudocodeKey, steps));
    }

    // Phân tích đúng một khoá số nguyên từ chuỗi nhập.
    protected static int parseKey(String text) throws InvalidInputException {
        // keys: danh sách số nguyên tách từ text (phải có đúng 1 phần tử).
        List<Integer> keys = TreeTextParser.parseKeyList(text);
        if (keys.size() != 1) {
            throw new InvalidInputException("Hãy nhập đúng một khoá số nguyên (đang có " + keys.size() + ")");
        }
        return keys.get(0);
    }

    // Hiển thị hộp thoại báo lỗi tiếng Việt từ ngoại lệ.
    protected static void showError(String header, Exception e) {
        // alert: hộp thoại báo lỗi JavaFX hiển thị tiêu đề và thông điệp của ngoại lệ e.
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TreeViz");
        alert.setHeaderText(header);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }

    // Hiển thị hộp thoại thông tin tiếng Việt.
    protected static void showInfo(String header, String content) {
        // alert: hộp thoại thông tin JavaFX hiển thị nội dung cho người dùng.
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("TreeViz");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
