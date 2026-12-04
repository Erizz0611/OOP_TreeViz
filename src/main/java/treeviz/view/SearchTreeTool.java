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

// Bộ công cụ thao tác và minh hoạ cho cây nhị phân tìm kiếm.
public class SearchTreeTool extends TreeTool {

    // Cây nhị phân tìm kiếm hiện tại.
    private BinarySearchTree<Integer> tree;
    // Ô nhập khoá nguyên cho các thao tác.
    private TextField keyField;
    // Nút tìm kiếm khoá.
    private Button searchButton;
    // Nút thêm khoá mới.
    private Button insertButton;
    // Nút xoá khoá khỏi cây.
    private Button deleteButton;
    // Nút duyệt cây theo thứ tự trước.
    private Button preorderButton;
    // Nút duyệt cây theo thứ tự giữa.
    private Button inorderButton;
    // Nút duyệt cây theo thứ tự sau.
    private Button postorderButton;
    // Nút tìm khoá nhỏ nhất.
    private Button minButton;
    // Nút tìm khoá lớn nhất.
    private Button maxButton;
    // Nút tìm phần tử kế cận sau.
    private Button successorButton;
    // Nút tìm phần tử kế cận trước.
    private Button predecessorButton;

    // Tạo bộ công cụ cây nhị phân tìm kiếm với tiêu đề và gợi ý mặc định.
    public SearchTreeTool(StepPlayer player, TreeCanvasView canvas) {
        // Gọi constructor đầy đủ với mô tả của cây nhị phân tìm kiếm.
        this("Cây nhị phân tìm kiếm",
                "Khoá cây con trái nhỏ hơn, cây con phải lớn hơn khoá ở nút cha.",
                "Dãy khoá số nguyên, cách nhau bởi dấu cách hoặc dấu phẩy. "
                        + "Cây được dựng bằng cách chèn lần lượt từ trái sang phải.",
                player, canvas);
    }

    // Constructor cho lớp con truyền tên, mô tả và gợi ý nhập riêng.
    protected SearchTreeTool(String title, String description, String inputHint,
                             StepPlayer player, TreeCanvasView canvas) {
        // Khởi tạo phần chung của lớp cha.
        super(title, description, inputHint, player, canvas);
    }

    // Sinh chuỗi ví dụ gồm đúng n khoá nguyên.
    @Override
    public String getExample(int n) {
        // Lấy dãy khoá mẫu từ tiện ích ví dụ.
        return TreeExamples.searchTreeKeys(n);
    }

    // Tạo đối tượng cây rỗng để lớp con ghi đè khi cần.
    protected BinarySearchTree<Integer> createTree() {
        // Trả về cây nhị phân tìm kiếm rỗng.
        return new BinarySearchTree<Integer>();
    }

    // Trả về khoá giả mã cho thao tác chèn.
    protected String insertPseudocode() {
        // Dùng giả mã chèn của cây nhị phân tìm kiếm.
        return BinarySearchTree.PSEUDO_INSERT;
    }

    // Trả về khoá giả mã cho thao tác xoá.
    protected String deletePseudocode() {
        // Dùng giả mã xoá của cây nhị phân tìm kiếm.
        return BinarySearchTree.PSEUDO_DELETE;
    }

    // Tạo các nút chức năng bổ sung đặt cuối thanh công cụ.
    protected List<Node> extraControls() {
        // Khởi tạo các nút min, max và kế cận.
        minButton = button("Min", false);
        maxButton = button("Max", false);
        successorButton = button("Kế cận sau", false);
        predecessorButton = button("Kế cận trước", false);
        // list: danh sách các nút chức năng bổ sung để gắn vào cuối thanh công cụ.
        List<Node> list = new ArrayList<Node>();
        list.add(minButton);
        list.add(maxButton);
        list.add(successorButton);
        list.add(predecessorButton);
        return list;
    }

    // Xử lý sự kiện của các nút bổ sung riêng.
    protected void performExtra(Object source) throws TreeException {
        // r: bộ ghi lại từng bước thuật toán của thao tác đang chạy.
        ListStepRecorder r = new ListStepRecorder();
        // Phân nhánh theo nút min, max, kế cận sau hoặc kế cận trước.
        if (source == minButton) {
            tree.findMin(r);
            play(r, "Tìm khoá nhỏ nhất", BinarySearchTree.PSEUDO_MIN_MAX);
        } else if (source == maxButton) {
            tree.findMax(r);
            play(r, "Tìm khoá lớn nhất", BinarySearchTree.PSEUDO_MIN_MAX);
        } else if (source == successorButton) {
            // key: khoá số nguyên đọc từ ô nhập keyField.
            int key = parseKey(keyField.getText());
            tree.successor(key, r);
            play(r, "Kế cận sau của " + key, BinarySearchTree.PSEUDO_SUCCESSOR);
        } else if (source == predecessorButton) {
            // key: khoá số nguyên đọc từ ô nhập keyField.
            int key = parseKey(keyField.getText());
            tree.predecessor(key, r);
            play(r, "Kế cận trước của " + key, BinarySearchTree.PSEUDO_PREDECESSOR);
        }
    }

    // Trả về cây hiện tại để lớp con truy cập.
    protected BinarySearchTree<Integer> getTree() {
        // Trả về tham chiếu cây đang giữ.
        return tree;
    }

    // Dựng thanh công cụ gồm ô khoá, nút cơ bản và các nút bổ sung.
    @Override
    protected Node buildToolbar() {
        // Tạo ô nhập khoá và các nút tìm, thêm, xoá, duyệt.
        keyField = field("Khoá", 70);
        searchButton = button("Tìm", false);
        insertButton = button("Thêm", false);
        deleteButton = button("Xoá", false);
        preorderButton = button("Duyệt trước", false);
        inorderButton = button("Duyệt giữa", false);
        postorderButton = button("Duyệt sau", false);
        // pane: hàng FlowPane gom ô nhập khoá, các nút cơ bản và các nút bổ sung của lớp con.
        FlowPane pane = row(keyField, searchButton, insertButton, deleteButton, preorderButton, inorderButton,
                postorderButton);
        pane.getChildren().addAll(extraControls());
        return pane;
    }

    // Dựng cây bằng cách chèn lần lượt từng khoá và ghi lại toàn bộ bước.
    @Override
    protected void buildTree(String text) throws TreeException {
        // keys: danh sách khoá số nguyên tách từ chuỗi nhập text.
        List<Integer> keys = TreeTextParser.parseKeyList(text);
        checkNodeCount(keys.size());
        // t: cây tìm kiếm mới dựng tạm; r: bộ ghi lại toàn bộ các bước chèn.
        BinarySearchTree<Integer> t = createTree();
        ListStepRecorder r = new ListStepRecorder();
        // key: từng khoá trong keys được chèn lần lượt vào cây t.
        for (Integer key : keys) {
            // Gọi insert theo kiểu thực tế của cây để lớp con tự cân bằng nếu cần.
            t.insert(key, r);
        }
        // Lưu cây vừa dựng và nạp dãy bước ở vị trí bước cuối.
        tree = t;
        getPlayer().load(r.toTrace("Dựng cây: chèn lần lượt " + keys, insertPseudocode()), true);
    }

    // Xoá tham chiếu cây hiện tại khi đổi loại cây hoặc đặt lại.
    @Override
    public void clearTree() {
        // Đặt cây về rỗng.
        tree = null;
    }

    // Thực hiện thao tác tương ứng với nút bấm hoặc ô nhập vừa kích hoạt.
    @Override
    protected void perform(Object source) throws TreeException {
        // r: bộ ghi bước cho thao tác người dùng vừa bấm.
        ListStepRecorder r = new ListStepRecorder();
        // Xử lý tìm kiếm khi bấm nút Tìm hoặc nhấn Enter trong ô khoá.
        if (source == searchButton || source == keyField) {
            // key: khoá số nguyên cần tìm đọc từ keyField.
            int key = parseKey(keyField.getText());
            tree.search(key, r);
            play(r, "Tìm " + key, BinarySearchTree.PSEUDO_SEARCH);
        // Xử lý thêm khoá sau khi kiểm tra giới hạn số nút tối đa.
        } else if (source == insertButton) {
            // key: khoá số nguyên mới cần chèn vào cây.
            int key = parseKey(keyField.getText());
            if (tree.size() >= MAX_NODES) {
                throw new InvalidInputException("Cây đã có " + MAX_NODES + " nút (tối đa)");
            }
            tree.insert(key, r);
            play(r, "Thêm " + key, insertPseudocode());
        // Xử lý xoá khoá khỏi cây.
        } else if (source == deleteButton) {
            // key: khoá số nguyên cần xoá khỏi cây.
            int key = parseKey(keyField.getText());
            tree.delete(key, r);
            play(r, "Xoá " + key, deletePseudocode());
        // Xử lý ba thao tác duyệt cây.
        } else if (source == preorderButton) {
            runTraversal(0, tree);
        } else if (source == inorderButton) {
            runTraversal(1, tree);
        } else if (source == postorderButton) {
            runTraversal(2, tree);
        // Chuyển các nút còn lại cho phần xử lý mở rộng.
        } else {
            performExtra(source);
        }
    }

    // Trả về tiêu đề dải kết quả của cây tìm kiếm.
    @Override
    public String getResultTitle() {
        // Dùng tiêu đề đường đi cho các thao tác tìm, chèn, xoá.
        return "Đường đi";
    }

    // Thiết lập chú thích màu cho 5 trạng thái nút của cây tìm kiếm.
    @Override
    public void setupLegend(LegendBar legend) {
        // states: danh sách 5 trạng thái màu nút hiển thị trên thanh chú thích.
        List<NodeState> states = new ArrayList<NodeState>();
        states.add(NodeState.NORMAL);
        states.add(NodeState.PASSED);
        states.add(NodeState.CURRENT);
        states.add(NodeState.DONE);
        states.add(NodeState.DOOMED);
        // labels: danh sách nhãn tiếng Việt tương ứng với từng trạng thái trong states.
        List<String> labels = new ArrayList<String>();
        labels.add("Chưa xét");
        labels.add("Đã đi qua");
        labels.add("Đang xét");
        labels.add("Tìm thấy / đã thăm");
        labels.add("Sắp xoá");
        // Cập nhật thanh chú thích.
        legend.setStates(states, labels);
    }

    // Điền khoá của nút vừa nhấp vào ô nhập khoá.
    @Override
    public void onNodeClicked(int nodeId) {
        // node: nút tìm được trên cây theo mã nodeId vừa nhấp chuột.
        BinaryNode<Integer> node = tree == null ? null : tree.findById(nodeId);
        // Ghi nhãn khoá vào ô nhập nếu tìm thấy nút.
        if (node != null && keyField != null) {
            keyField.setText(String.valueOf(node.getLabel()));
        }
    }
}
