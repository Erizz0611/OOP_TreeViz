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

/**
 * Lớp cha của 4 “công cụ” theo loại cây (cây thường, cây nhị phân, cây nhị phân tìm kiếm, cây đỏ‑đen). Mỗi
 * công cụ giữ cây người dùng vừa dựng, tự dựng thanh chức năng riêng, chạy thuật toán với một
 * {@link ListStepRecorder} rồi đưa dãy bước cho {@link StepPlayer} phát lại. {@link WorkspaceWindow} chỉ làm
 * việc với kiểu {@code TreeTool} (đa hình).
 * <p>
 * Mọi nút bấm của công cụ dùng chung <b>một</b> bộ xử lý sự kiện: bộ xử lý hỏi {@code event.getSource()} để
 * biết nút nào được bấm rồi gọi {@link #perform(Object)} trong khối {@code try/catch/finally} – lỗi nhập liệu
 * hay lỗi thuật toán (ngoại lệ tự định nghĩa ném lên từ {@code TreeTextParser}, cây…) đều được bắt ở đây và hiện
 * bằng hộp thoại {@link Alert} tiếng Việt.
 * <p>
 * Kỹ thuật OOP minh hoạ: lớp trừu tượng, phương thức trừu tượng, phương thức {@code final} khung (Template
 * Method: {@link #getToolbar()} → {@link #buildToolbar()}, {@link #build(String)} → {@link #buildTree(String)}),
 * kết tập ({@link StepPlayer}, {@link TreeCanvasView}), {@code protected}, nhiều khối {@code catch} +
 * {@code finally}, ủy nhiệm ngoại lệ bằng {@code throws}, lớp vô danh {@code EventHandler<ActionEvent>}, đa hình
 * với {@code List<TreeTraversal>}, chồng phương thức ({@code runTraversal}).
 */
public abstract class TreeTool {

    /** Số nút ít nhất của cây nhập vào. */
    public static final int MIN_NODES = 1;
    /** Số nút nhiều nhất của cây nhập vào (để hình rõ, dễ theo dõi). */
    public static final int MAX_NODES = 10;

    private final String title;
    private final String description;
    private final String inputHint;
    private final StepPlayer player;
    private final TreeCanvasView canvas;
    /** Số nút người dùng đã chọn (1–10); cây nhập vào phải có đúng chừng ấy nút. */
    private int nodeCount = MAX_NODES;
    /** Thanh chức năng dựng một lần, lần sau dùng lại. */
    private Node toolbar;
    /** Ba cách duyệt dùng chung cho mọi loại cây (thứ tự trước, giữa, sau). */
    private final List<TreeTraversal> traversals = new ArrayList<TreeTraversal>();

    /** Một bộ xử lý dùng chung cho mọi nút bấm/ô nhập của công cụ. */
    private final EventHandler<ActionEvent> actionHandler = new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            runAction(event.getSource());
        }
    };

    /**
     * @param title       tên loại cây (hiện trên nút chọn loại và tiêu đề thanh chức năng)
     * @param description một câu mô tả loại cây
     * @param inputHint   gợi ý cú pháp nhập
     * @param player      bộ phát lại dùng chung
     * @param canvas      vùng vẽ cây dùng chung
     */
    protected TreeTool(String title, String description, String inputHint, StepPlayer player,
                       TreeCanvasView canvas) {
        this.title = title;
        this.description = description;
        this.inputHint = inputHint;
        this.player = player;
        this.canvas = canvas;
        // Upcasting: ba lớp duyệt khác nhau cùng nằm trong danh sách kiểu giao diện TreeTraversal.
        traversals.add(new PreorderTraversal());
        traversals.add(new InorderTraversal());
        traversals.add(new PostorderTraversal());
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    /** @return gợi ý cú pháp nhập cây của loại này */
    public String getInputHint() {
        return inputHint;
    }

    /**
     * Sinh một ví dụ có đúng {@code n} nút để điền vào ô nhập (lớp con gọi {@code util.TreeExamples}).
     *
     * @param n số nút (1–10)
     * @return chuỗi ví dụ
     */
    public abstract String getExample(int n);

    /** @return số nút đã chọn */
    public int getNodeCount() {
        return nodeCount;
    }

    /**
     * Đặt số nút mà cây nhập vào phải có (kẹp vào khoảng {@link #MIN_NODES}..{@link #MAX_NODES}).
     *
     * @param nodeCount số nút
     */
    public void setNodeCount(int nodeCount) {
        this.nodeCount = Math.max(MIN_NODES, Math.min(MAX_NODES, nodeCount));
    }

    /** Bộ phát lại – chỉ lớp con dùng. */
    protected StepPlayer getPlayer() {
        return player;
    }

    /** Vùng vẽ cây – lớp con dùng để bật nhãn mức, ô NIL. */
    protected TreeCanvasView getCanvas() {
        return canvas;
    }

    // ===================== Phần lớp con phải cài =====================

    /**
     * Đọc chuỗi nhập, dựng cây mới và hiện lên vùng vẽ (cây cũ bị thay).
     *
     * @param text chuỗi người dùng nhập
     * @throws TreeException nếu sai cú pháp, trùng khoá hoặc số nút khác số đã chọn
     */
    protected abstract void buildTree(String text) throws TreeException;

    /** @return {@code true} nếu đã dựng được cây (khi đó mới hiện các chức năng) */
    public abstract boolean hasTree();

    /** Bỏ cây hiện tại (khi người dùng đổi loại cây). */
    public abstract void clearTree();

    /** Dựng thanh chức năng riêng (ô nhập, các nút thao tác). Chỉ gọi một lần. */
    protected abstract Node buildToolbar();

    /**
     * Thực hiện thao tác ứng với điều khiển {@code source} vừa được bấm.
     *
     * @param source nút bấm/ô nhập/ô chọn phát ra sự kiện
     * @throws TreeException khi dữ liệu nhập sai hoặc thao tác không hợp lệ
     */
    protected abstract void perform(Object source) throws TreeException;

    // ===================== Điểm móc: lớp con ghi đè khi cần =====================

    /** @return {@code true} nếu loại cây này hiện panel giả mã */
    public boolean usesPseudocode() {
        return true;
    }

    /** @return tiêu đề dải kết quả dưới vùng vẽ */
    public String getResultTitle() {
        return "Kết quả";
    }

    /** Hiện chú thích phù hợp; mặc định 4 trạng thái chưa xét/đã đi qua/đang xét/đã thăm. */
    public void setupLegend(LegendBar legend) {
        List<NodeState> states = new ArrayList<NodeState>();
        states.add(NodeState.NORMAL);
        states.add(NodeState.PASSED);
        states.add(NodeState.CURRENT);
        states.add(NodeState.DONE);
        List<String> labels = new ArrayList<String>();
        for (NodeState s : states) {
            labels.add(s.getLabel());
        }
        legend.setStates(states, labels);
    }

    /** Gọi khi loại cây được chọn: đặt lại tuỳ chọn vùng vẽ. Lớp con ghi đè để bật thêm. */
    public void onActivated() {
        canvas.setShowLevels(false);
        canvas.setShowNil(false);
    }

    /**
     * Người dùng nhấp vào một nút trên hình. Mặc định không làm gì.
     *
     * @param nodeId id nút
     */
    public void onNodeClicked(int nodeId) {
        // Lớp con ghi đè khi cần.
    }

    // ===================== Khung chung (final) =====================

    /** @return thanh chức năng (dựng lần đầu khi cần) */
    public final Node getToolbar() {
        if (toolbar == null) {
            toolbar = buildToolbar();
        }
        return toolbar;
    }

    /**
     * Dựng cây từ chuỗi nhập, bắt mọi lỗi và báo bằng hộp thoại tiếng Việt.
     *
     * @param text chuỗi nhập
     * @return {@code true} nếu dựng thành công
     */
    public final boolean build(String text) {
        try {
            buildTree(text);
            return true;
        } catch (InvalidInputException e) {
            showError("Dữ liệu nhập chưa đúng", e);
        } catch (TreeException e) {
            showError("Không dựng được cây", e);
        }
        return false;
    }

    /** Bỏ cây hiện tại và hiện vùng vẽ trống kèm lời nhắc nhập cây. */
    public final void reset() {
        clearTree();
        showStatic(new BinaryTree<String>().snapshot(),
                "Chưa có cây. Nhập " + title.toLowerCase() + " rồi bấm “Dựng cây”.", null);
    }

    /** Chạy thao tác của một nút bấm: nhiều khối catch (lớp con trước lớp cha) và finally. */
    private void runAction(Object source) {
        setToolbarDisabled(true);
        try {
            perform(source);
        } catch (InvalidInputException e) {
            showError("Dữ liệu nhập chưa đúng", e);
        } catch (TreeException e) {
            showError("Không thực hiện được thao tác", e);
        } catch (RuntimeException e) {
            showError("Lỗi không mong đợi", e);
        } finally {
            setToolbarDisabled(false);
        }
    }

    private void setToolbarDisabled(boolean disabled) {
        if (toolbar != null) {
            toolbar.setDisable(disabled);
        }
    }

    // ===================== Tiện ích cho lớp con =====================

    /**
     * Kiểm tra cây nhập vào có đúng số nút đã chọn.
     *
     * @param count số nút của cây vừa đọc
     * @throws InvalidInputException nếu khác số nút đã chọn
     */
    protected void checkNodeCount(int count) throws InvalidInputException {
        if (count != nodeCount) {
            throw new InvalidInputException("Bạn đã chọn " + nodeCount + " nút nhưng cây vừa nhập có "
                    + count + " nút");
        }
    }

    /** @return ba cách duyệt trước / giữa / sau */
    protected List<TreeTraversal> getTraversals() {
        return traversals;
    }

    /**
     * Chạy cách duyệt thứ {@code index} (0 = trước, 1 = giữa, 2 = sau) trên cây thường và phát lại.
     *
     * @param index chỉ số cách duyệt
     * @param tree  cây thường
     */
    protected void runTraversal(int index, GeneralTree<?> tree) {
        TreeTraversal t = traversals.get(index);
        ListStepRecorder r = new ListStepRecorder();
        t.traverse(tree, r);
        play(r, t.getName(), t.getPseudocodeKey(false));
    }

    /**
     * Chồng phương thức: cùng tên với bản trên nhưng nhận cây nhị phân (cả cây nhị phân tìm kiếm và cây
     * đỏ‑đen, vì chúng là lớp con của {@link BinaryTree}).
     *
     * @param index chỉ số cách duyệt
     * @param tree  cây nhị phân
     */
    protected void runTraversal(int index, BinaryTree<?> tree) {
        TreeTraversal t = traversals.get(index);
        ListStepRecorder r = new ListStepRecorder();
        t.traverse(tree, r);
        play(r, t.getName(), t.getPseudocodeKey(true));
    }

    /** Tạo nút bấm đã gắn bộ xử lý chung; {@code primary} = nút chính (chỉ một nút mỗi thanh). */
    protected Button button(String text, boolean primary) {
        Button b = new Button(text);
        if (primary) {
            Theme.stylePrimary(b);
        } else {
            Theme.styleSecondary(b);
        }
        b.setOnAction(actionHandler);
        return b;
    }

    /** Tạo ô nhập; nhấn Enter trong ô cũng phát sự kiện (nguồn là chính ô nhập). */
    protected TextField field(String prompt, double width) {
        TextField f = new TextField();
        f.setPromptText(prompt);
        Theme.styleField(f, width);
        f.setOnAction(actionHandler);
        return f;
    }

    /** @return bộ xử lý chung, để gắn vào ô chọn/ô đánh dấu */
    protected EventHandler<ActionEvent> getActionHandler() {
        return actionHandler;
    }

    /** Xếp các điều khiển thành một hàng, tự xuống dòng khi hẹp. */
    protected static FlowPane row(Node... nodes) {
        FlowPane pane = new FlowPane(8, 8);
        pane.setAlignment(Pos.CENTER_LEFT);
        pane.getChildren().addAll(nodes);
        return pane;
    }

    /** Nạp dãy bước vừa ghi vào bộ phát (đứng ở bước đầu). */
    protected void play(ListStepRecorder recorder, String traceTitle, String pseudocodeKey) {
        player.load(recorder.toTrace(traceTitle, pseudocodeKey));
    }

    /** Hiện một ảnh chụp tĩnh (một bước duy nhất), ví dụ ngay sau khi dựng cây. */
    protected void showStatic(Snapshot snapshot, String message, String pseudocodeKey) {
        List<Step> steps = new ArrayList<Step>();
        steps.add(new Step(StepType.INFO, message, Step.NO_LINE, snapshot));
        player.load(new AlgorithmTrace(message, pseudocodeKey, steps));
    }

    /**
     * Đọc đúng một khoá số nguyên từ ô nhập (ủy nhiệm lỗi của {@link TreeTextParser} lên người gọi).
     *
     * @param text chuỗi nhập
     * @return khoá
     * @throws InvalidInputException nếu rỗng, sai cú pháp, ngoài phạm vi hoặc có nhiều hơn một số
     */
    protected static int parseKey(String text) throws InvalidInputException {
        List<Integer> keys = TreeTextParser.parseKeyList(text);
        if (keys.size() != 1) {
            throw new InvalidInputException("Hãy nhập đúng một khoá số nguyên (đang có " + keys.size() + ")");
        }
        return keys.get(0);
    }

    /** Hộp thoại lỗi tiếng Việt. */
    protected static void showError(String header, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("TreeViz");
        alert.setHeaderText(header);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }

    /** Hộp thoại thông tin. */
    protected static void showInfo(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("TreeViz");
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
