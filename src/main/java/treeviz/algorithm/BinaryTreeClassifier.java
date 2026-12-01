package treeviz.algorithm;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

import treeviz.model.BinaryNode;
import treeviz.model.BinaryTree;

/**
 * Phân loại cây nhị phân theo ba tính chất:
 * <ul>
 *   <li><b>đầy đủ</b>: mọi lá có cùng độ sâu và mọi nút trong có đúng 2 con;</li>
 *   <li><b>hoàn chỉnh</b>: bỏ mức cuối thì là cây đầy đủ, và các nút ở mức cuối dồn sang trái nhất
 *       (tương đương: duyệt theo mức, sau ô trống đầu tiên không còn nút nào);</li>
 *   <li><b>cân đối</b>: chiều cao hai cây con chênh nhau không quá 1, kiểm tra <b>tại mọi nút</b>.</li>
 * </ul>
 * Mỗi tính chất có bản trả {@code boolean} ({@code isFull}…) và bản trả {@link ClassificationResult}
 * kèm giải thích và nút vi phạm ({@code checkFull}…).
 */
public final class BinaryTreeClassifier {

    private BinaryTreeClassifier() {
    }

    /** @return {@code true} nếu cây đầy đủ */
    public static boolean isFull(BinaryTree<?> tree) {
        return checkFull(tree).isSatisfied();
    }

    /** @return {@code true} nếu cây hoàn chỉnh */
    public static boolean isComplete(BinaryTree<?> tree) {
        return checkComplete(tree).isSatisfied();
    }

    /** @return {@code true} nếu cây cân đối (tại mọi nút) */
    public static boolean isBalanced(BinaryTree<?> tree) {
        return checkBalanced(tree).isSatisfied();
    }

    /** Kiểm tra cây đầy đủ. Nút vi phạm: nút trong chỉ có 1 con, và lá không nằm ở mức sâu nhất. */
    public static ClassificationResult checkFull(BinaryTree<?> tree) {
        List<Integer> bad = new ArrayList<Integer>();
        if (tree.isEmpty()) {
            return new ClassificationResult(true, "Cây rỗng được coi là đầy đủ.", bad);
        }
        int h = TreeMetrics.height(tree.getRoot());
        List<String> oneChild = new ArrayList<String>();
        List<String> shallowLeaves = new ArrayList<String>();
        checkFull(tree.getRoot(), 1, h, bad, oneChild, shallowLeaves);
        if (bad.isEmpty()) {
            return new ClassificationResult(true, "Mọi nút trong có đúng 2 con và mọi lá cùng ở độ sâu "
                    + h + ".", bad);
        }
        StringBuilder sb = new StringBuilder("Không đầy đủ.");
        if (!oneChild.isEmpty()) {
            sb.append(" Nút trong chỉ có 1 con: ").append(String.join(", ", oneChild)).append(".");
        }
        if (!shallowLeaves.isEmpty()) {
            sb.append(" Lá không ở độ sâu ").append(h).append(": ")
                    .append(String.join(", ", shallowLeaves)).append(".");
        }
        return new ClassificationResult(false, sb.toString(), bad);
    }

    private static void checkFull(BinaryNode<?> node, int depth, int h, List<Integer> bad,
                                  List<String> oneChild, List<String> shallowLeaves) {
        if (node == null) {
            return;
        }
        if (node.isLeaf()) {
            if (depth != h) {
                bad.add(node.getId());
                shallowLeaves.add(node.getLabel() + " (độ sâu " + depth + ")");
            }
            return;
        }
        if (!node.hasLeft() || !node.hasRight()) {
            bad.add(node.getId());
            oneChild.add(String.valueOf(node.getLabel()));
        }
        checkFull(node.getLeft(), depth + 1, h, bad, oneChild, shallowLeaves);
        checkFull(node.getRight(), depth + 1, h, bad, oneChild, shallowLeaves);
    }

    /**
     * Kiểm tra cây hoàn chỉnh bằng duyệt theo mức (ô rỗng cũng được đưa vào hàng đợi).
     * Nút vi phạm: mọi nút xuất hiện <b>sau</b> ô trống đầu tiên.
     */
    public static ClassificationResult checkComplete(BinaryTree<?> tree) {
        List<Integer> bad = new ArrayList<Integer>();
        if (tree.isEmpty()) {
            return new ClassificationResult(true, "Cây rỗng được coi là hoàn chỉnh.", bad);
        }
        List<String> labels = new ArrayList<String>();
        // LinkedList cho phép phần tử null – dùng null để đánh dấu ô trống.
        Queue<BinaryNode<?>> queue = new LinkedList<BinaryNode<?>>();
        queue.add(tree.getRoot());
        boolean gapSeen = false;
        while (!queue.isEmpty()) {
            BinaryNode<?> node = queue.poll();
            if (node == null) {
                gapSeen = true;
                continue;
            }
            if (gapSeen) {
                bad.add(node.getId());
                labels.add(String.valueOf(node.getLabel()));
            }
            queue.add(node.getLeft());
            queue.add(node.getRight());
        }
        if (bad.isEmpty()) {
            return new ClassificationResult(true, "Các mức trên đều đủ nút và các nút ở mức cuối "
                    + "dồn sang trái nhất.", bad);
        }
        return new ClassificationResult(false, "Không hoàn chỉnh: duyệt theo mức thì các nút "
                + String.join(", ", labels) + " nằm sau một ô trống (chưa dồn sang trái).", bad);
    }

    /** Kiểm tra cây cân đối tại mọi nút. Nút vi phạm: nút có |cao(trái) − cao(phải)| &gt; 1. */
    public static ClassificationResult checkBalanced(BinaryTree<?> tree) {
        List<Integer> bad = new ArrayList<Integer>();
        List<String> details = new ArrayList<String>();
        heightAndCheck(tree.getRoot(), bad, details);
        if (bad.isEmpty()) {
            return new ClassificationResult(true, "Tại mọi nút, chiều cao cây con trái và cây con phải "
                    + "chênh nhau không quá 1.", bad);
        }
        return new ClassificationResult(false, "Không cân đối tại: " + String.join("; ", details) + ".", bad);
    }

    /** Tính chiều cao (lá = 1) đồng thời ghi lại các nút lệch quá 1. */
    private static int heightAndCheck(BinaryNode<?> node, List<Integer> bad, List<String> details) {
        if (node == null) {
            return 0;
        }
        int hl = heightAndCheck(node.getLeft(), bad, details);
        int hr = heightAndCheck(node.getRight(), bad, details);
        if (Math.abs(hl - hr) > 1) {
            bad.add(node.getId());
            details.add(node.getLabel() + " (trái cao " + hl + ", phải cao " + hr + ")");
        }
        return 1 + Math.max(hl, hr);
    }
}