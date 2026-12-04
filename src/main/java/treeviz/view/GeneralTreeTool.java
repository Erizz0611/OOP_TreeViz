package treeviz.view;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import treeviz.algorithm.TreeMetrics;
import treeviz.exception.InvalidInputException;
import treeviz.exception.KeyNotFoundException;
import treeviz.exception.TreeException;
import treeviz.model.GeneralTree;
import treeviz.model.GeneralTreeNode;
import treeviz.trace.ListStepRecorder;
import treeviz.util.TreeExamples;
import treeviz.util.TreeTextParser;

// Công cụ trực quan hoá các thao tác trên cây tổng quát.
public class GeneralTreeTool extends TreeTool {

    // Cây tổng quát đang làm việc.
    private GeneralTree<String> tree;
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

    // Tạo công cụ cây thường với tiêu đề, mô tả và hướng dẫn nhập.
    public GeneralTreeTool(StepPlayer player, TreeCanvasView canvas) {
        // Gọi constructor lớp cha với thông tin hiển thị của cây thường.
        super("Cây thường",
                "Mỗi nút có thể có nhiều con. Thứ tự trước: gốc rồi các cây con; thứ tự sau: các cây con rồi gốc; "
                        + "thứ tự giữa: cây con đầu, gốc, rồi các cây con còn lại.",
                "Dạng ngoặc: nhãn(con1, con2, …), ví dụ a(b(e, f), c, d(g)). Nhãn tối đa 3 ký tự.",
                player, canvas);
    }

    // Trả về chuỗi ví dụ cây thường dạng ngoặc có n nút.
    @Override
    public String getExample(int n) {
        // Sinh dữ liệu mẫu dạng ngoặc từ TreeExamples.
        return TreeExamples.generalTree(n);
    }

    // Dựng thanh công cụ gồm các nút duyệt và đo chiều cao, độ sâu.
    @Override
    protected Node buildToolbar() {
        // Khởi tạo các nút thao tác và ô nhập nhãn nút.
        preorderButton = button("Duyệt trước", false);
        inorderButton = button("Duyệt giữa", false);
        postorderButton = button("Duyệt sau", false);
        nodeField = field("Nút", 60);
        heightButton = button("Chiều cao", false);
        depthButton = button("Độ sâu", false);
        // Xếp tất cả điều khiển thành một hàng.
        return row(preorderButton, inorderButton, postorderButton, nodeField, heightButton, depthButton);
    }

    // Phân tích chuỗi dạng ngoặc để dựng cây thường và hiển thị tĩnh.
    @Override
    protected void buildTree(String text) throws TreeException {
        // t: cây tổng quát mới phân tích từ chuỗi dạng ngoặc.
        GeneralTree<String> t = TreeTextParser.parseGeneralTree(text);
        checkNodeCount(t.size());
        tree = t;
        // Hiển thị ảnh chụp tĩnh kèm thông tin tổng quan.
        showStatic(tree.snapshot(), "Đã dựng cây thường " + tree.size() + " nút, chiều cao " + tree.height()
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
            GeneralTreeNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.height(tree, node, r);
            play(r, "Chiều cao của " + node.getLabel(), "HEIGHT");
        } else if (source == depthButton) {
            // node: nút cần đo độ sâu từ gốc; r: bộ ghi từng bước thuật toán.
            GeneralTreeNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.depth(tree, node.getLabel(), r);
            play(r, "Độ sâu của " + node.getLabel(), "DEPTH");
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
        GeneralTreeNode<String> node = tree == null ? null : tree.findById(nodeId);
        // Cập nhật ô nhập khi tìm thấy nút và ô nhập đã tạo.
        if (node != null && nodeField != null) {
            nodeField.setText(node.getLabel());
        }
    }

    // Lấy nút theo nhãn trong ô nhập hoặc ném ngoại lệ nếu thiếu.
    private GeneralTreeNode<String> requireNode() throws TreeException {
        // label: nhãn nút người dùng nhập sau khi bỏ khoảng trắng hai đầu.
        String label = nodeField.getText().trim();
        if (label.isEmpty()) {
            throw new InvalidInputException("Hãy nhấp chọn một nút hoặc gõ nhãn của nút");
        }
        // node: nút tìm được trong cây theo label, báo lỗi nếu không tồn tại.
        GeneralTreeNode<String> node = tree.findByLabel(label);
        if (node == null) {
            throw new KeyNotFoundException("Cây không có nút mang nhãn " + label);
        }
        return node;
    }
}
