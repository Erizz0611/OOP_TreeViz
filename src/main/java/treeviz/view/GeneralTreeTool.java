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

/**
 * Bộ công cụ cho <b>cây thường</b> (cây tổng quát): nhập dạng ngoặc, rồi duyệt trước / giữa / sau và tính
 * chiều cao, độ sâu của một nút (nhấp nút để chọn).
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa lớp trừu tượng, ghi đè, đa hình qua {@code TreeTraversal}, chồng phương
 * thức ({@code traverse(GeneralTree<?>)}).
 */
public class GeneralTreeTool extends TreeTool {

    private GeneralTree<String> tree;
    private Button preorderButton;
    private Button inorderButton;
    private Button postorderButton;
    private TextField nodeField;
    private Button heightButton;
    private Button depthButton;

    public GeneralTreeTool(StepPlayer player, TreeCanvasView canvas) {
        super("Cây thường",
                "Mỗi nút có thể có nhiều con. Thứ tự trước: gốc rồi các cây con; thứ tự sau: các cây con rồi gốc; "
                        + "thứ tự giữa: cây con đầu, gốc, rồi các cây con còn lại.",
                "Dạng ngoặc: nhãn(con1, con2, …), ví dụ a(b(e, f), c, d(g)). Nhãn tối đa 3 ký tự.",
                player, canvas);
    }

    /** @return cây thường dạng ngoặc có đúng {@code n} nút */
    @Override
    public String getExample(int n) {
        return TreeExamples.generalTree(n);
    }

    @Override
    protected Node buildToolbar() {
        preorderButton = button("Duyệt trước", true);
        inorderButton = button("Duyệt giữa", false);
        postorderButton = button("Duyệt sau", false);
        nodeField = field("Nút", 60);
        heightButton = button("Chiều cao", false);
        depthButton = button("Độ sâu", false);
        return row(preorderButton, inorderButton, postorderButton, nodeField, heightButton, depthButton);
    }

    @Override
    protected void buildTree(String text) throws TreeException {
        GeneralTree<String> t = TreeTextParser.parseGeneralTree(text);
        checkNodeCount(t.size());
        tree = t;
        showStatic(tree.snapshot(), "Đã dựng cây thường " + tree.size() + " nút, chiều cao " + tree.height()
                + ". Chọn một chức năng ở trên.", null);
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
        if (source == preorderButton) {
            runTraversal(0, tree);
        } else if (source == inorderButton) {
            runTraversal(1, tree);
        } else if (source == postorderButton) {
            runTraversal(2, tree);
        } else if (source == heightButton || source == nodeField) {
            GeneralTreeNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.height(tree, node, r);
            play(r, "Chiều cao của " + node.getLabel(), "HEIGHT");
        } else if (source == depthButton) {
            GeneralTreeNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.depth(tree, node.getLabel(), r);
            play(r, "Độ sâu của " + node.getLabel(), "DEPTH");
        }
    }

    @Override
    public void onActivated() {
        super.onActivated();
        getCanvas().setShowLevels(true);
    }

    @Override
    public void onNodeClicked(int nodeId) {
        GeneralTreeNode<String> node = tree == null ? null : tree.findById(nodeId);
        if (node != null && nodeField != null) {
            nodeField.setText(node.getLabel());
        }
    }

    private GeneralTreeNode<String> requireNode() throws TreeException {
        String label = nodeField.getText().trim();
        if (label.isEmpty()) {
            throw new InvalidInputException("Hãy nhấp chọn một nút hoặc gõ nhãn của nút");
        }
        GeneralTreeNode<String> node = tree.findByLabel(label);
        if (node == null) {
            throw new KeyNotFoundException("Cây không có nút mang nhãn " + label);
        }
        return node;
    }
}
