package treeviz.algorithm;

import java.util.ArrayList;
import java.util.List;

import treeviz.model.BinaryNode;
import treeviz.model.RBNode;
import treeviz.model.RedBlackTree;

/**
 * Bộ kiểm tra cây đỏ‑đen: kiểm tra 5 tính chất, tính chất cây tìm kiếm (khoá tăng dần theo thứ tự giữa),
 * con trỏ cha nhất quán và số nút khớp {@code size()}. Trả về danh sách vi phạm bằng tiếng Việt
 * (rỗng nghĩa là cây hợp lệ).
 * <p>
 * Chiều cao đen (black‑height) của một nút: số nút đen trên đường đi từ nút đó xuống NIL,
 * <b>không</b> tính chính nó, <b>có</b> tính NIL.
 * <p>
 * Tính chất cây tìm kiếm được kiểm tra bằng {@code compareTo} (thứ tự tự nhiên của khoá).
 */
public final class RedBlackValidator {

    /** Giá trị trả về của {@link #blackHeight(BinaryNode)} khi hai nhánh có số nút đen khác nhau. */
    public static final int INCONSISTENT = -1;

    private RedBlackValidator() {
    }

    /** @return danh sách vi phạm (rỗng nếu cây hợp lệ) */
    public static <K extends Comparable<K>> List<String> validate(RedBlackTree<K> tree) {
        List<String> problems = new ArrayList<String>();
        BinaryNode<K> root = tree.getRoot();
        if (root == null) {
            if (tree.size() != 0) {
                problems.add("Cây không có gốc nhưng size() = " + tree.size());
            }
            return problems;
        }
        if (!isBlack(root)) {
            problems.add("Tính chất 2: gốc " + root.getLabel() + " phải màu đen");
        }
        if (!isNil(root.getParent())) {
            problems.add("Cha của gốc " + root.getLabel() + " phải là NIL");
        }
        checkNode(root, problems);
        List<K> keys = new ArrayList<K>();
        collectInorder(root, keys);
        if (keys.size() != tree.size()) {
            problems.add("Cây có " + keys.size() + " nút nhưng size() = " + tree.size());
        }
        for (int i = 1; i < keys.size(); i++) {
            if (keys.get(i - 1).compareTo(keys.get(i)) >= 0) {
                problems.add("Tính chất cây tìm kiếm: khoá " + keys.get(i - 1) + " đứng trước "
                        + keys.get(i) + " khi duyệt giữa");
            }
        }
        return problems;
    }

    public static <K extends Comparable<K>> boolean isValid(RedBlackTree<K> tree) {
        return validate(tree).isEmpty();
    }

    /** Chiều cao đen của gốc (cây rỗng → 0; trả về {@link #INCONSISTENT} nếu vi phạm tính chất 5). */
    public static int blackHeight(RedBlackTree<?> tree) {
        return blackHeight(tree.getRoot());
    }

    /** Chiều cao đen của một nút (NIL → 0; trả về {@link #INCONSISTENT} nếu hai nhánh không bằng nhau). */
    public static int blackHeight(BinaryNode<?> node) {
        if (isNil(node)) {
            return 0;
        }
        int left = viaChild(node.getLeft());
        int right = viaChild(node.getRight());
        if (left == INCONSISTENT || right == INCONSISTENT || left != right) {
            return INCONSISTENT;
        }
        return left;
    }

    /** Số nút đen tính từ con {@code child} trở xuống (có tính chính {@code child}). */
    private static int viaChild(BinaryNode<?> child) {
        int below = blackHeight(child);
        if (below == INCONSISTENT) {
            return INCONSISTENT;
        }
        if (isBlack(child)) {
            return below + 1;
        }
        return below;
    }

    /** Kiểm tra tính chất 1, 3, 4, 5 và con trỏ cha tại mọi nút của cây con gốc {@code node}. */
    private static <K> void checkNode(BinaryNode<K> node, List<String> problems) {
        if (!(node instanceof RBNode)) {
            problems.add("Nút " + node.getLabel() + " không phải nút đỏ‑đen");
            return;
        }
        RBNode<K> rbNode = (RBNode<K>) node;
        if (rbNode.getColor() == null) {
            problems.add("Tính chất 1: nút " + node.getLabel() + " chưa có màu");
        }
        checkChild(rbNode, node.getLeft(), problems);
        checkChild(rbNode, node.getRight(), problems);
        int left = viaChild(node.getLeft());
        int right = viaChild(node.getRight());
        if (left != INCONSISTENT && right != INCONSISTENT && left != right) {
            problems.add("Tính chất 5: tại nút " + node.getLabel() + ", nhánh trái có " + left
                    + " nút đen, nhánh phải có " + right + " nút đen");
        }
    }

    /** Kiểm tra một con của {@code parent} rồi đệ quy xuống con đó. */
    private static <K> void checkChild(RBNode<K> parent, BinaryNode<K> child, List<String> problems) {
        if (child == null) {
            problems.add("Tính chất 3: con trỏ rỗng của nút " + parent.getLabel() + " phải nối tới NIL");
            return;
        }
        if (isNil(child)) {
            if (!isBlack(child)) {
                problems.add("Tính chất 3: NIL phải màu đen");
            }
            return;
        }
        if (child.getParent() != parent) {
            problems.add("Con trỏ cha của nút " + child.getLabel() + " không trỏ về nút " + parent.getLabel());
        }
        if (parent.isRed() && !isBlack(child)) {
            problems.add("Tính chất 4: nút đỏ " + parent.getLabel() + " có con đỏ " + child.getLabel());
        }
        checkNode(child, problems);
    }

    private static <K> void collectInorder(BinaryNode<K> node, List<K> keys) {
        if (isNil(node)) {
            return;
        }
        collectInorder(node.getLeft(), keys);
        keys.add(node.getLabel());
        collectInorder(node.getRight(), keys);
    }

    /** Ô rỗng của cây đỏ‑đen: {@code null} hoặc nút NIL. */
    private static boolean isNil(BinaryNode<?> node) {
        if (node == null) {
            return true;
        }
        if (node instanceof RBNode) {
            RBNode<?> rbNode = (RBNode<?>) node;
            return rbNode.isNil();
        }
        return false;
    }

    /** Ô rỗng coi như đen; nút không phải {@link RBNode} coi như không đen. */
    private static boolean isBlack(BinaryNode<?> node) {
        if (isNil(node)) {
            return true;
        }
        if (node instanceof RBNode) {
            RBNode<?> rbNode = (RBNode<?>) node;
            return rbNode.isBlack();
        }
        return false;
    }
}