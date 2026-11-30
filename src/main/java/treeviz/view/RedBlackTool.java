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

/**
 * Bộ công cụ cho <b>cây đỏ‑đen</b>: giống cây nhị phân tìm kiếm (nhập dãy khoá, chèn lần lượt theo đúng thứ
 * tự), nhưng mỗi lần chèn/xoá có thêm bước sửa màu và phép xoay; thêm nút “Kiểm tra tính chất” và ô “Hiện
 * nút NIL”.
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa nhiều tầng, ghi đè Factory Method ({@link #createTree()} trả về
 * {@link RedBlackTree} – upcasting về {@link BinarySearchTree}), ghi đè hook ({@link #extraControls()},
 * {@link #performExtra(Object)}), gọi {@code super.onActivated()}.
 */
public class RedBlackTool extends SearchTreeTool {

    private Button validateButton;
    private CheckBox nilBox;

    public RedBlackTool(StepPlayer player, TreeCanvasView canvas) {
        super("Cây đỏ‑đen",
                "Cây nhị phân tìm kiếm tự cân bằng: mỗi nút đỏ hoặc đen, gốc và NIL đen, nút đỏ không có con đỏ, "
                        + "mọi đường từ một nút xuống NIL có cùng số nút đen.",
                "Dãy khoá số nguyên, cách nhau bởi dấu cách hoặc dấu phẩy. "
                        + "Cây được dựng bằng cách chèn lần lượt từ trái sang phải (có sửa màu, xoay).",
                player, canvas);
    }

    /** @return dãy {@code n} khoá ví dụ (có đoạn tăng dần để thấy phép xoay) */
    @Override
    public String getExample(int n) {
        return TreeExamples.redBlackKeys(n);
    }

    @Override
    protected BinarySearchTree<Integer> createTree() {
        // Upcasting: cây đỏ‑đen là một cây nhị phân tìm kiếm.
        return new RedBlackTree<Integer>();
    }

    @Override
    protected String insertPseudocode() {
        return RedBlackTree.PSEUDO_RB_INSERT;
    }

    @Override
    protected String deletePseudocode() {
        return RedBlackTree.PSEUDO_RB_DELETE;
    }

    @Override
    protected List<Node> extraControls() {
        validateButton = button("Kiểm tra tính chất", false);
        nilBox = new CheckBox("Hiện nút NIL");
        nilBox.setFont(Theme.font(Theme.SIZE_BODY));
        nilBox.setTextFill(Theme.INK);
        nilBox.setOnAction(getActionHandler());
        List<Node> list = new ArrayList<Node>();
        list.add(validateButton);
        list.add(nilBox);
        return list;
    }

    @Override
    protected void performExtra(Object source) {
        if (source == validateButton) {
            validate();
        } else if (source == nilBox) {
            getCanvas().setShowNil(nilBox.isSelected());
        }
    }

    @Override
    public void setupLegend(LegendBar legend) {
        legend.setRedBlack();
    }

    @Override
    public void onActivated() {
        super.onActivated();
        if (nilBox != null) {
            getCanvas().setShowNil(nilBox.isSelected());
        }
    }

    /** Chạy bộ kiểm tra 5 tính chất và báo kết quả bằng hộp thoại. */
    private void validate() {
        // Ép kiểu xuống (downcasting): cây tạo bởi createTree() của lớp này chắc chắn là RedBlackTree.
        RedBlackTree<Integer> tree = (RedBlackTree<Integer>) getTree();
        List<String> problems = RedBlackValidator.validate(tree);
        StringBuilder sb = new StringBuilder();
        if (problems.isEmpty()) {
            sb.append("Cây thoả cả 5 tính chất và tính chất cây nhị phân tìm kiếm.\n");
        } else {
            sb.append("Cây vi phạm:\n");
            for (String p : problems) {
                sb.append("• ").append(p).append('\n');
            }
        }
        sb.append("Chiều cao đen của gốc: ").append(RedBlackValidator.blackHeight(tree)).append(".\n");
        sb.append("Số nút: ").append(tree.size()).append(", chiều cao: ").append(tree.height()).append('.');
        showInfo(problems.isEmpty() ? "Cây đỏ‑đen hợp lệ" : "Cây đỏ‑đen không hợp lệ", sb.toString());
    }
}
