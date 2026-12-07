package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import treeviz.algorithm.BinaryTreeClassifier;
import treeviz.algorithm.ClassificationResult;
import treeviz.algorithm.TreeMetrics;
import treeviz.exception.InvalidInputException;
import treeviz.exception.KeyNotFoundException;
import treeviz.exception.TreeException;
import treeviz.model.BinaryNode;
import treeviz.model.BinaryTree;
import treeviz.trace.ListStepRecorder;
import treeviz.trace.Step;
import treeviz.trace.StepType;
import treeviz.trace.TreeSnapshot;
import treeviz.util.TreeExamples;
import treeviz.util.TreeTextParser;

// Công cụ trực quan hoá các thao tác trên cây nhị phân.
public class BinaryTreeTool extends TreeTool {

    // Dòng giả mã kiểm tra tính chất đầy đủ.
    private static final int C_FULL = 3;
    // Dòng giả mã kiểm tra tính chất hoàn chỉnh.
    private static final int C_COMPLETE = 5;
    // Dòng giả mã kiểm tra tính chất cân đối.
    private static final int C_BALANCED = 7;
    // Dòng giả mã trả về kết quả phân loại.
    private static final int C_RESULT = 9;

    // Cây nhị phân đang làm việc.
    private BinaryTree<String> tree;
    // Nút chạy duyệt thứ tự trước.
    private Button preorderButton;
    // Nút chạy duyệt thứ tự giữa.
    private Button inorderButton;
    // Nút chạy duyệt thứ tự sau.
    private Button postorderButton;
    // Ô nhập nhãn nút cần đo chiều cao hoặc độ sâu.
    private TextField nodeField;
    // Nút tính chiều cao của nút.
    private Button heightButton;
    // Nút tính độ sâu của nút.
    private Button depthButton;
    // Nút phân loại cây đầy đủ, hoàn chỉnh, cân đối.
    private Button classifyButton;

    // Tạo công cụ cây nhị phân với tiêu đề, mô tả và hướng dẫn nhập.
    public BinaryTreeTool(StepPlayer player, TreeCanvasView canvas) {
        // Gọi constructor lớp cha với thông tin hiển thị của cây nhị phân.
        super("Cây nhị phân",
                "Mỗi nút có tối đa 2 con: con trái và con phải.",
                "Theo mức: liệt kê nút từ trên xuống, trái qua phải, # là chỗ trống, ví dụ A B C D # E F. "
                        + "Hoặc dạng ngoặc nhãn(trái, phải), ví dụ 1(2, 3(#, 4)).",
                player, canvas);
    }

    // Trả về chuỗi ví dụ cây nhị phân có n nút.
    @Override
    public String getExample(int n) {
        // Sinh dữ liệu mẫu theo mức từ TreeExamples.
        return TreeExamples.binaryTree(n);
    }

    // Dựng thanh công cụ gồm các nút duyệt, đo đạc và phân loại.
    @Override
    protected Node buildToolbar() {
        // Khởi tạo các nút thao tác và ô nhập nhãn nút.
        preorderButton = button("Duyệt trước", false);
        inorderButton = button("Duyệt giữa", false);
        postorderButton = button("Duyệt sau", false);
        nodeField = field("Nút", 60);
        heightButton = button("Chiều cao", false);
        depthButton = button("Độ sâu", false);
        classifyButton = button("Phân loại", false);
        // Xếp tất cả điều khiển thành một hàng.
        return row(preorderButton, inorderButton, postorderButton, nodeField, heightButton, depthButton,
                classifyButton);
    }

    // Phân tích chuỗi đầu vào để dựng cây nhị phân và hiển thị tĩnh.
    @Override
    protected void buildTree(String text) throws TreeException {
        // t: cây nhị phân mới đọc từ chuỗi (có dấu ngoặc thì đọc dạng ngoặc, ngược lại đọc theo mức).
        BinaryTree<String> t = text.indexOf('(') >= 0
                ? TreeTextParser.parseBinaryTree(text) : TreeTextParser.parseLevelOrder(text);
        // Kiểm tra giới hạn số nút rồi lưu cây mới.
        checkNodeCount(t.size());
        tree = t;
        // Hiển thị ảnh chụp tĩnh kèm thông tin tổng quan.
        showStatic(tree.snapshot(), "Đã dựng cây nhị phân " + tree.size() + " nút, chiều cao " + tree.height()
                + ". Chọn một chức năng ở trên.", null);
    }

    // Xoá tham chiếu cây hiện tại.
    @Override
    public void clearTree() {
        // Đặt cây về null khi xoá dữ liệu.
        tree = null;
    }

    // Xử lý sự kiện nhấn nút hoặc Enter trên thanh công cụ.
    // source: nút bấm hoặc ô nhập vừa phát sinh sự kiện.
    @Override
    protected void perform(Object source) throws TreeException {
        // Nhánh duyệt trước, giữa, sau.
        if (source == preorderButton) {
            runTraversal(0, tree);
        } else if (source == inorderButton) {
            runTraversal(1, tree);
        } else if (source == postorderButton) {
            runTraversal(2, tree);
        } else if (source == heightButton || source == nodeField) {
            // node: nút cần đo chiều cao; r: bộ ghi từng bước thuật toán.
            BinaryNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.height(tree, node, r);
            play(r, "Chiều cao của " + node.getLabel(), "HEIGHT_BINARY");
        } else if (source == depthButton) {
            // node: nút cần đo độ sâu từ gốc; r: bộ ghi từng bước thuật toán.
            BinaryNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.depth(tree, node.getLabel(), r);
            play(r, "Độ sâu của " + node.getLabel(), "DEPTH_BINARY");
        } else if (source == classifyButton) {
            // Nhánh chạy bộ phân loại cây nhị phân.
            classify();
        }
    }

    // Bật hiển thị thước mức khi công cụ được kích hoạt.
    @Override
    public void onActivated() {
        // Thực hiện kích hoạt mặc định rồi bật hiển thị các mức.
        super.onActivated();
        getCanvas().setShowLevels(true);
    }

    // Điền nhãn nút vừa nhấp trên hình vẽ vào ô nhập.
    @Override
    public void onNodeClicked(int nodeId) {
        // node: nút trong cây ứng với mã nodeId vừa nhấp (null nếu chưa có cây).
        BinaryNode<String> node = tree == null ? null : tree.findById(nodeId);
        // Cập nhật ô nhập khi tìm thấy nút và ô nhập đã tạo.
        if (node != null && nodeField != null) {
            nodeField.setText(node.getLabel());
        }
    }

    // Chạy kiểm tra đầy đủ, hoàn chỉnh, cân đối và phát kết quả.
    private void classify() {
        // snap: ảnh chụp cây dùng chung cho các bước; r: bộ ghi bước; output: danh sách kết luận ngắn.
        TreeSnapshot snap = tree.snapshot();
        ListStepRecorder r = new ListStepRecorder();
        List<String> output = new ArrayList<String>();
        // Ghi từng bước kiểm tra cho ba tính chất.
        addCheck(r, snap, output, "Đầy đủ", BinaryTreeClassifier.checkFull(tree), C_FULL);
        addCheck(r, snap, output, "Hoàn chỉnh", BinaryTreeClassifier.checkComplete(tree), C_COMPLETE);
        addCheck(r, snap, output, "Cân đối", BinaryTreeClassifier.checkBalanced(tree), C_BALANCED);
        // Ghi bước kết luận tổng hợp rồi phát toàn bộ dãy bước.
        r.record(new Step(StepType.INFO, "Kết luận: " + String.join("; ", output)
                + ". Nhớ rằng: đầy đủ ⇒ hoàn chỉnh ⇒ cân đối.", C_RESULT, new ArrayList<Integer>(), snap, output));
        play(r, "Phân loại cây nhị phân", "CLASSIFY_BINARY");
    }

    // Ghi một bước kiểm tra tính chất kèm danh sách nút vi phạm.
    private static void addCheck(ListStepRecorder r, TreeSnapshot snap, List<String> output, String name,
                                 ClassificationResult result, int line) {
        // verdict: chuỗi kết luận ngắn dạng "<tên tính chất>: có/không".
        String verdict = name + (result.isSatisfied() ? ": có" : ": không");
        output.add(verdict);
        // Ghi bước với giải thích chi tiết và các nút vi phạm.
        r.record(new Step(StepType.CASE, verdict + ". " + result.getExplanation(), line,
                result.getViolatingIds(), snap, output));
    }

    // Lấy nút theo nhãn trong ô nhập hoặc ném ngoại lệ nếu thiếu.
    private BinaryNode<String> requireNode() throws TreeException {
        // label: nhãn nút người dùng nhập sau khi bỏ khoảng trắng hai đầu.
        String label = nodeField.getText().trim();
        if (label.isEmpty()) {
            throw new InvalidInputException("Hãy nhấp chọn một nút hoặc gõ nhãn của nút");
        }
        // node: nút tìm được trong cây theo label, báo lỗi nếu không tồn tại.
        BinaryNode<String> node = find(tree.getRoot(), label);
        if (node == null) {
            throw new KeyNotFoundException("Cây không có nút mang nhãn " + label);
        }
        return node;
    }

    // Tìm nút có nhãn khớp bằng đệ quy duyệt trước.
    // p: nút hiện tại đang xét trong nhánh đệ quy; label: nhãn cần tìm.
    private static BinaryNode<String> find(BinaryNode<String> p, String label) {
        // Trả về null khi đi hết nhánh.
        if (p == null) {
            return null;
        }
        // Trả về ngay nếu nhãn nút hiện tại khớp.
        if (p.getLabel().equals(label)) {
            return p;
        }
        // left: kết quả tìm trong cây con trái; không thấy mới tìm sang cây con phải.
        BinaryNode<String> left = find(p.getLeft(), label);
        return left != null ? left : find(p.getRight(), label);
    }
}
