package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import treeviz.algorithm.RedBlackValidator;
import treeviz.model.BinarySearchTree;
import treeviz.model.RedBlackTree;
import treeviz.util.TreeExamples;

// Công cụ trực quan hoá các thao tác trên cây đỏ-đen.
public class RedBlackTool extends SearchTreeTool {

    // Nút kiểm tra năm tính chất cây đỏ-đen.
    private Button validateButton;
    // Ô chọn bật hoặc tắt hiển thị các nút NIL.
    private CheckBox nilBox;

    // Tạo công cụ cây đỏ-đen với tiêu đề, mô tả và hướng dẫn nhập.
    public RedBlackTool(StepPlayer player, TreeCanvasView canvas) {
        // Gọi constructor lớp cha với thông tin hiển thị của cây đỏ-đen.
        super("Cây đỏ‑đen",
                "Cây nhị phân tìm kiếm tự cân bằng: mỗi nút đỏ hoặc đen, gốc và NIL đen, nút đỏ không có con đỏ, "
                        + "mọi đường từ một nút xuống NIL có cùng số nút đen.",
                "Dãy khoá số nguyên, cách nhau bởi dấu cách hoặc dấu phẩy. "
                        + "Cây được dựng bằng cách chèn lần lượt từ trái sang phải (có sửa màu, xoay).",
                player, canvas);
    }

    // Trả về dãy n khoá ví dụ cho cây đỏ-đen.
    @Override
    public String getExample(int n) {
        // Sinh dãy khoá mẫu từ TreeExamples.
        return TreeExamples.redBlackKeys(n);
    }

    // Tạo thực thể cây đỏ-đen mới cho công cụ tìm kiếm.
    @Override
    protected BinarySearchTree<Integer> createTree() {
        // Trả về RedBlackTree dưới kiểu lớp cha BinarySearchTree.
        return new RedBlackTree<Integer>();
    }

    // Trả về khoá giả mã cho phép chèn cây đỏ-đen.
    @Override
    protected String insertPseudocode() {
        // Dùng hằng khoá giả mã chèn của RedBlackTree.
        return RedBlackTree.PSEUDO_RB_INSERT;
    }

    // Trả về khoá giả mã cho phép xoá cây đỏ-đen.
    @Override
    protected String deletePseudocode() {
        // Dùng hằng khoá giả mã xoá của RedBlackTree.
        return RedBlackTree.PSEUDO_RB_DELETE;
    }

    // Tạo thêm nút kiểm tra tính chất và ô chọn hiện nút NIL.
    @Override
    protected List<Node> extraControls() {
        // Khởi tạo nút kiểm tra và hộp kiểm hiện nút NIL.
        validateButton = button("Kiểm tra tính chất", false);
        nilBox = new CheckBox("Hiện nút NIL");
        nilBox.setFont(Theme.font(Theme.SIZE_BODY));
        nilBox.setTextFill(Theme.INK);
        nilBox.setOnAction(getActionHandler());
        // list: danh sách các điều khiển riêng của cây đỏ-đen trả về cho thanh công cụ.
        List<Node> list = new ArrayList<Node>();
        list.add(validateButton);
        list.add(nilBox);
        return list;
    }

    // Xử lý sự kiện từ nút kiểm tra tính chất và ô chọn nút NIL.
    // source: nút bấm hoặc ô kiểm vừa phát sinh sự kiện.
    @Override
    protected void performExtra(Object source) {
        // Nhánh kiểm tra tính chất cây đỏ-đen.
        if (source == validateButton) {
            validate();
        } else if (source == nilBox) {
            // Nhánh bật/tắt hiển thị các nút NIL trên vùng vẽ.
            getCanvas().setShowNil(nilBox.isSelected());
        }
    }

    // Thiết lập thanh chú thích theo bảng màu riêng của cây đỏ-đen.
    @Override
    public void setupLegend(LegendBar legend) {
        // Chuyển thanh chú thích sang chế độ nút đỏ, nút đen, đang xét.
        legend.setRedBlack();
    }

    // Đồng bộ trạng thái hiện nút NIL khi công cụ được kích hoạt.
    @Override
    public void onActivated() {
        // Thực hiện kích hoạt lớp cha rồi áp dụng trạng thái hộp kiểm NIL.
        super.onActivated();
        if (nilBox != null) {
            getCanvas().setShowNil(nilBox.isSelected());
        }
    }

    // Kiểm tra năm tính chất cây đỏ-đen và hiện kết quả trong hộp thoại.
    private void validate() {
        // tree: cây hiện tại ép về RedBlackTree; problems: danh sách lỗi vi phạm tính chất (rỗng nếu hợp lệ).
        RedBlackTree<Integer> tree = (RedBlackTree<Integer>) getTree();
        List<String> problems = RedBlackValidator.validate(tree);
        // sb: bộ ghép chuỗi tạo nội dung thông báo chi tiết; p: từng lỗi vi phạm trong problems.
        StringBuilder sb = new StringBuilder();
        if (problems.isEmpty()) {
            sb.append("Cây thoả cả 5 tính chất và tính chất cây nhị phân tìm kiếm.\n");
        } else {
            sb.append("Cây vi phạm:\n");
            for (String p : problems) {
                sb.append("• ").append(p).append('\n');
            }
        }
        // Bổ sung chiều cao đen, số nút, chiều cao rồi mở hộp thoại thông tin.
        sb.append("Chiều cao đen của gốc: ").append(RedBlackValidator.blackHeight(tree)).append(".\n");
        sb.append("Số nút: ").append(tree.size()).append(", chiều cao: ").append(tree.height()).append('.');
        showInfo(problems.isEmpty() ? "Cây đỏ‑đen hợp lệ" : "Cây đỏ‑đen không hợp lệ", sb.toString());
    }
}
