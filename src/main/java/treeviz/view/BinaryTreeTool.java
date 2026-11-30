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

/**
 * Bộ công cụ cho <b>cây nhị phân</b>: nhập theo mức (từ trên xuống, trái qua phải, {@code #} là chỗ trống) hoặc
 * dạng ngoặc; rồi duyệt trước / giữa / sau, tính chiều cao, độ sâu và phân loại (đầy đủ, hoàn chỉnh, cân đối).
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa, ghi đè, chồng phương thức ({@code runTraversal(int, BinaryTree<?>)}),
 * đệ quy trên cấu trúc liên kết, đối tượng kết quả bất biến ({@link ClassificationResult}).
 */
public class BinaryTreeTool extends TreeTool {

    private BinaryTree<String> tree;
    private Button preorderButton;
    private Button inorderButton;
    private Button postorderButton;
    private TextField nodeField;
    private Button heightButton;
    private Button depthButton;
    private Button classifyButton;

    public BinaryTreeTool(StepPlayer player, TreeCanvasView canvas) {
        super("Cây nhị phân",
                "Mỗi nút có tối đa 2 con: con trái và con phải.",
                "Theo mức: liệt kê nút từ trên xuống, trái qua phải, # là chỗ trống, ví dụ A B C D # E F. "
                        + "Hoặc dạng ngoặc nhãn(trái, phải), ví dụ 1(2, 3(#, 4)).",
                player, canvas);
    }

    /** @return cây nhị phân theo mức có đúng {@code n} nút */
    @Override
    public String getExample(int n) {
        return TreeExamples.binaryTree(n);
    }

    @Override
    protected Node buildToolbar() {
        preorderButton = button("Duyệt trước", true);
        inorderButton = button("Duyệt giữa", false);
        postorderButton = button("Duyệt sau", false);
        nodeField = field("Nút", 60);
        heightButton = button("Chiều cao", false);
        depthButton = button("Độ sâu", false);
        classifyButton = button("Phân loại", false);
        return row(preorderButton, inorderButton, postorderButton, nodeField, heightButton, depthButton,
                classifyButton);
    }

    @Override
    protected void buildTree(String text) throws TreeException {
        // Có dấu ngoặc → dạng ngoặc; không có → theo mức.
        BinaryTree<String> t = text.indexOf('(') >= 0
                ? TreeTextParser.parseBinaryTree(text) : TreeTextParser.parseLevelOrder(text);
        checkNodeCount(t.size());
        tree = t;
        showStatic(tree.snapshot(), "Đã dựng cây nhị phân " + tree.size() + " nút, chiều cao " + tree.height()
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
            BinaryNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.height(tree, node, r);
            play(r, "Chiều cao của " + node.getLabel(), null);
        } else if (source == depthButton) {
            BinaryNode<String> node = requireNode();
            ListStepRecorder r = new ListStepRecorder();
            TreeMetrics.depth(tree, node.getLabel(), r);
            play(r, "Độ sâu của " + node.getLabel(), null);
        } else if (source == classifyButton) {
            classify();
        }
    }

    @Override
    public void onActivated() {
        super.onActivated();
        getCanvas().setShowLevels(true);
    }

    @Override
    public void onNodeClicked(int nodeId) {
        BinaryNode<String> node = tree == null ? null : tree.findById(nodeId);
        if (node != null && nodeField != null) {
            nodeField.setText(node.getLabel());
        }
    }

    /** Ba bước kiểm tra (đầy đủ, hoàn chỉnh, cân đối) + một bước kết luận. */
    private void classify() {
        TreeSnapshot snap = tree.snapshot();
        ListStepRecorder r = new ListStepRecorder();
        List<String> output = new ArrayList<String>();
        addCheck(r, snap, output, "Đầy đủ", BinaryTreeClassifier.checkFull(tree));
        addCheck(r, snap, output, "Hoàn chỉnh", BinaryTreeClassifier.checkComplete(tree));
        addCheck(r, snap, output, "Cân đối", BinaryTreeClassifier.checkBalanced(tree));
        // [Cú pháp nâng cao] String.join: nối các kết luận bằng "; " (tương đương vòng for + StringBuilder).
        r.record(new Step(StepType.INFO, "Kết luận: " + String.join("; ", output)
                + ". Nhớ rằng: đầy đủ ⇒ hoàn chỉnh ⇒ cân đối.", Step.NO_LINE, new ArrayList<Integer>(), snap, output));
        play(r, "Phân loại cây nhị phân", null);
    }

    private static void addCheck(ListStepRecorder r, TreeSnapshot snap, List<String> output, String name,
                                 ClassificationResult result) {
        String verdict = name + (result.isSatisfied() ? ": có" : ": không");
        output.add(verdict);
        r.record(new Step(StepType.CASE, verdict + ". " + result.getExplanation(), Step.NO_LINE,
                result.getViolatingIds(), snap, output));
    }

    private BinaryNode<String> requireNode() throws TreeException {
        String label = nodeField.getText().trim();
        if (label.isEmpty()) {
            throw new InvalidInputException("Hãy nhấp chọn một nút hoặc gõ nhãn của nút");
        }
        BinaryNode<String> node = find(tree.getRoot(), label);
        if (node == null) {
            throw new KeyNotFoundException("Cây không có nút mang nhãn " + label);
        }
        return node;
    }

    /** Tìm nút theo nhãn bằng đệ quy (trước, rồi cây con trái, rồi cây con phải). */
    private static BinaryNode<String> find(BinaryNode<String> p, String label) {
        if (p == null) {
            return null;
        }
        if (p.getLabel().equals(label)) {
            return p;
        }
        BinaryNode<String> left = find(p.getLeft(), label);
        return left != null ? left : find(p.getRight(), label);
    }
}
