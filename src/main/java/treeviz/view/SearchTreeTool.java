package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import treeviz.exception.InvalidInputException;
import treeviz.exception.TreeException;
import treeviz.model.BinaryNode;
import treeviz.model.BinarySearchTree;
import treeviz.trace.ListStepRecorder;
import treeviz.util.TreeExamples;
import treeviz.util.TreeTextParser;

/**
 * Bộ công cụ cho <b>cây nhị phân tìm kiếm</b>: nhập một dãy khoá, cây được dựng bằng cách <b>chèn lần lượt
 * từng khoá theo đúng thứ tự nhập</b> (xem lại được từng bước chèn). Sau đó: tìm, thêm, xoá, duyệt trước /
 * giữa / sau, min, max, kế cận sau / trước.
 * <p>
 * {@link RedBlackTool} kế thừa lớp này: chỉ cần ghi đè {@link #createTree()} (trả về cây đỏ‑đen), khoá giả mã
 * và các nút riêng – phần còn lại dùng chung.
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa nhiều tầng ({@code TreeTool → SearchTreeTool → RedBlackTool}),
 * Factory Method ({@link #createTree()}), Template Method ({@link #buildToolbar()} gọi
 * {@link #extraControls()}, {@link #perform(Object)} gọi {@link #performExtra(Object)}), liên kết động
 * ({@code tree.insert} chạy bản của lớp thật), {@code protected}.
 */
public class SearchTreeTool extends TreeTool {

    private BinarySearchTree<Integer> tree;
    private TextField keyField;
    private Button searchButton;
    private Button insertButton;
    private Button deleteButton;
    private Button preorderButton;
    private Button inorderButton;
    private Button postorderButton;
    private Button minButton;
    private Button maxButton;
    private Button successorButton;
    private Button predecessorButton;

    public SearchTreeTool(StepPlayer player, TreeCanvasView canvas) {
        this("Cây nhị phân tìm kiếm",
                "Khoá cây con trái nhỏ hơn, cây con phải lớn hơn khoá ở nút cha.",
                "Dãy khoá số nguyên, cách nhau bởi dấu cách hoặc dấu phẩy. "
                        + "Cây được dựng bằng cách chèn lần lượt từ trái sang phải.",
                player, canvas);
    }

    /** Constructor cho lớp con (cây đỏ‑đen) truyền tên, mô tả, gợi ý riêng. */
    protected SearchTreeTool(String title, String description, String inputHint,
                             StepPlayer player, TreeCanvasView canvas) {
        super(title, description, inputHint, player, canvas);
    }

    /** @return dãy {@code n} khoá ví dụ */
    @Override
    public String getExample(int n) {
        return TreeExamples.searchTreeKeys(n);
    }

    // ===================== Hook cho lớp con =====================

    /** Factory Method: tạo cây rỗng của loại này. Lớp con ghi đè để tạo cây đỏ‑đen. */
    protected BinarySearchTree<Integer> createTree() {
        return new BinarySearchTree<Integer>();
    }

    /** @return khoá giả mã của thao tác chèn */
    protected String insertPseudocode() {
        return BinarySearchTree.PSEUDO_INSERT;
    }

    /** @return khoá giả mã của thao tác xoá */
    protected String deletePseudocode() {
        return BinarySearchTree.PSEUDO_DELETE;
    }

    /** @return các điều khiển riêng đặt cuối thanh chức năng */
    protected List<Node> extraControls() {
        minButton = button("Min", false);
        maxButton = button("Max", false);
        successorButton = button("Kế cận sau", false);
        predecessorButton = button("Kế cận trước", false);
        List<Node> list = new ArrayList<Node>();
        list.add(minButton);
        list.add(maxButton);
        list.add(successorButton);
        list.add(predecessorButton);
        return list;
    }

    /**
     * Xử lý các điều khiển riêng.
     *
     * @param source điều khiển vừa được bấm
     * @throws TreeException khi thao tác không hợp lệ
     */
    protected void performExtra(Object source) throws TreeException {
        ListStepRecorder r = new ListStepRecorder();
        if (source == minButton) {
            tree.findMin(r);
            play(r, "Tìm khoá nhỏ nhất", BinarySearchTree.PSEUDO_MIN_MAX);
        } else if (source == maxButton) {
            tree.findMax(r);
            play(r, "Tìm khoá lớn nhất", BinarySearchTree.PSEUDO_MIN_MAX);
        } else if (source == successorButton) {
            int key = parseKey(keyField.getText());
            tree.successor(key, r);
            play(r, "Kế cận sau của " + key, BinarySearchTree.PSEUDO_SUCCESSOR);
        } else if (source == predecessorButton) {
            int key = parseKey(keyField.getText());
            tree.predecessor(key, r);
            play(r, "Kế cận trước của " + key, BinarySearchTree.PSEUDO_PREDECESSOR);
        }
    }

    /** @return cây hiện tại (lớp con đọc để kiểm tra tính chất) */
    protected BinarySearchTree<Integer> getTree() {
        return tree;
    }

    // ===================== Phần chung =====================

    @Override
    protected Node buildToolbar() {
        keyField = field("Khoá", 70);
        searchButton = button("Tìm", true);
        insertButton = button("Thêm", false);
        deleteButton = button("Xoá", false);
        preorderButton = button("Duyệt trước", false);
        inorderButton = button("Duyệt giữa", false);
        postorderButton = button("Duyệt sau", false);
        FlowPane pane = row(keyField, searchButton, insertButton, deleteButton, preorderButton, inorderButton,
                postorderButton);
        pane.getChildren().addAll(extraControls());
        return pane;
    }

    /**
     * Dựng cây bằng cách chèn lần lượt các khoá theo đúng thứ tự nhập; mọi bước chèn được ghi lại để phát lại.
     */
    @Override
    protected void buildTree(String text) throws TreeException {
        List<Integer> keys = TreeTextParser.parseKeyList(text);
        checkNodeCount(keys.size());
        BinarySearchTree<Integer> t = createTree();
        ListStepRecorder r = new ListStepRecorder();
        for (Integer key : keys) {
            // Liên kết động: nếu t là cây đỏ‑đen thì chạy bản insert có sửa màu/xoay.
            t.insert(key, r);
        }
        tree = t;
        // Đứng ở bước cuối (cây đã dựng xong); bấm “về đầu” trên thanh phát để xem lại từng lần chèn.
        getPlayer().load(r.toTrace("Dựng cây: chèn lần lượt " + keys, insertPseudocode()), true);
    }

    @Override
    public boolean hasTree() {
        return tree != null;
    }

    @Override
    public void clearTree() {
        tree = null;
    }

    @Override
    protected void perform(Object source) throws TreeException {
        ListStepRecorder r = new ListStepRecorder();
        if (source == searchButton || source == keyField) {
            int key = parseKey(keyField.getText());
            tree.search(key, r);
            play(r, "Tìm " + key, BinarySearchTree.PSEUDO_SEARCH);
        } else if (source == insertButton) {
            int key = parseKey(keyField.getText());
            if (tree.size() >= MAX_NODES) {
                throw new InvalidInputException("Cây đã có " + MAX_NODES + " nút (tối đa)");
            }
            tree.insert(key, r);
            play(r, "Thêm " + key, insertPseudocode());
        } else if (source == deleteButton) {
            int key = parseKey(keyField.getText());
            tree.delete(key, r);
            play(r, "Xoá " + key, deletePseudocode());
        } else if (source == preorderButton) {
            runTraversal(0, tree);
        } else if (source == inorderButton) {
            runTraversal(1, tree);
        } else if (source == postorderButton) {
            runTraversal(2, tree);
        } else {
            performExtra(source);
        }
    }

    @Override
    public String getResultTitle() {
        return "Đường đi";
    }

    @Override
    public void setupLegend(LegendBar legend) {
        List<NodeState> states = new ArrayList<NodeState>();
        states.add(NodeState.NORMAL);
        states.add(NodeState.PASSED);
        states.add(NodeState.CURRENT);
        states.add(NodeState.DONE);
        states.add(NodeState.DOOMED);
        List<String> labels = new ArrayList<String>();
        labels.add("Chưa xét");
        labels.add("Đã đi qua");
        labels.add("Đang xét");
        labels.add("Tìm thấy / đã thăm");
        labels.add("Sắp xoá");
        legend.setStates(states, labels);
    }

    @Override
    public void onNodeClicked(int nodeId) {
        BinaryNode<Integer> node = tree == null ? null : tree.findById(nodeId);
        if (node != null && keyField != null) {
            keyField.setText(String.valueOf(node.getLabel()));
        }
    }
}
