package treeviz.algorithm;

import java.util.ArrayList;
import java.util.List;

import treeviz.model.BinaryNode;
import treeviz.model.RBNode;
import treeviz.model.RedBlackTree;

// Kiểm tra 5 tính chất đỏ-đen, thứ tự BST, con trỏ cha và kích thước cây.
public final class RedBlackValidator {

    // Giá trị đánh dấu hai nhánh có chiều cao đen không bằng nhau.
    public static final int INCONSISTENT = -1;

    // Chặn khởi tạo đối tượng vì chỉ dùng các phương thức tĩnh.
    private RedBlackValidator() {
    }

    // Kiểm tra toàn bộ cây đỏ-đen và trả về danh sách các vi phạm.
    public static <K extends Comparable<K>> List<String> validate(RedBlackTree<K> tree) {
        // problems: danh sách mô tả mọi vi phạm phát hiện được; root: nút gốc của cây.
        List<String> problems = new ArrayList<String>();
        BinaryNode<K> root = tree.getRoot();
        // Trường hợp cây rỗng: kiểm tra kích thước phải bằng 0.
        if (root == null) {
            if (tree.size() != 0) {
                problems.add("Cây không có gốc nhưng size() = " + tree.size());
            }
            return problems;
        }
        // Kiểm tra tính chất 2: gốc phải màu đen.
        if (!isBlack(root)) {
            problems.add("Tính chất 2: gốc " + root.getLabel() + " phải màu đen");
        }
        // Kiểm tra con trỏ cha của gốc phải là NIL.
        if (!isNil(root.getParent())) {
            problems.add("Cha của gốc " + root.getLabel() + " phải là NIL");
        }
        // Đệ quy kiểm tra tính chất 1, 3, 4, 5 và con trỏ cha cho mọi nút.
        checkNode(root, problems);
        // keys: danh sách các khoá thu được khi duyệt giữa để kiểm tra số lượng và thứ tự tăng dần.
        List<K> keys = new ArrayList<K>();
        collectInorder(root, keys);
        if (keys.size() != tree.size()) {
            problems.add("Cây có " + keys.size() + " nút nhưng size() = " + tree.size());
        }
        // i: chỉ số so sánh từng cặp khoá liền kề (i - 1 và i) để kiểm tra tính chất BST tăng ngặt.
        for (int i = 1; i < keys.size(); i++) {
            if (keys.get(i - 1).compareTo(keys.get(i)) >= 0) {
                problems.add("Tính chất cây tìm kiếm: khoá " + keys.get(i - 1) + " đứng trước "
                        + keys.get(i) + " khi duyệt giữa");
            }
        }
        return problems;
    }

    // Trả về true nếu cây đỏ-đen không có vi phạm nào.
    public static <K extends Comparable<K>> boolean isValid(RedBlackTree<K> tree) {
        // Hợp lệ khi danh sách vi phạm rỗng.
        return validate(tree).isEmpty();
    }

    // Tính chiều cao đen từ gốc của cây đỏ-đen.
    public static int blackHeight(RedBlackTree<?> tree) {
        // Uỷ quyền tính chiều cao đen bắt đầu từ nút gốc.
        return blackHeight(tree.getRoot());
    }

    // Tính chiều cao đen của một nút (NIL = 0, lệch nhau trả về INCONSISTENT).
    public static int blackHeight(BinaryNode<?> node) {
        // Nút NIL có chiều cao đen bằng 0.
        if (isNil(node)) {
            return 0;
        }
        // left, right: số nút đen đi qua nhánh con trái và nhánh con phải (có tính chính nút con).
        int left = viaChild(node.getLeft());
        int right = viaChild(node.getRight());
        // Nếu một nhánh lỗi hoặc hai nhánh lệch nhau thì báo không nhất quán.
        if (left == INCONSISTENT || right == INCONSISTENT || left != right) {
            return INCONSISTENT;
        }
        return left;
    }

    // Tính số nút đen từ nút con child trở xuống (có tính chính child).
    private static int viaChild(BinaryNode<?> child) {
        // below: chiều cao đen tính từ phía dưới child xuống NIL (chưa tính bản thân child).
        int below = blackHeight(child);
        if (below == INCONSISTENT) {
            return INCONSISTENT;
        }
        // Cộng thêm 1 nếu bản thân child là nút đen.
        if (isBlack(child)) {
            return below + 1;
        }
        return below;
    }

    // Kiểm tra tính chất 1, 3, 4, 5 và con trỏ cha tại cây con gốc node.
    private static <K> void checkNode(BinaryNode<K> node, List<String> problems) {
        // Báo lỗi nếu nút trong cây không phải kiểu RBNode.
        if (!(node instanceof RBNode)) {
            problems.add("Nút " + node.getLabel() + " không phải nút đỏ‑đen");
            return;
        }
        // rbNode: nút hiện tại sau khi ép kiểu sang RBNode để đọc màu.
        // Kiểm tra tính chất 1: mỗi nút phải được gán màu đỏ hoặc đen.
        RBNode<K> rbNode = (RBNode<K>) node;
        if (rbNode.getColor() == null) {
            problems.add("Tính chất 1: nút " + node.getLabel() + " chưa có màu");
        }
        // Kiểm tra liên kết và màu của hai con trái, phải.
        checkChild(rbNode, node.getLeft(), problems);
        checkChild(rbNode, node.getRight(), problems);
        // left, right: số nút đen từ con trái và con phải của node xuống các lá NIL.
        // Kiểm tra tính chất 5: số nút đen trên hai nhánh con phải bằng nhau.
        int left = viaChild(node.getLeft());
        int right = viaChild(node.getRight());
        if (left != INCONSISTENT && right != INCONSISTENT && left != right) {
            problems.add("Tính chất 5: tại nút " + node.getLabel() + ", nhánh trái có " + left
                    + " nút đen, nhánh phải có " + right + " nút đen");
        }
    }

    // Kiểm tra một nút con của parent rồi đệ quy xuống cây con đó.
    private static <K> void checkChild(RBNode<K> parent, BinaryNode<K> child, List<String> problems) {
        // Tính chất 3: con rỗng phải trỏ tới NIL chứ không phải null.
        if (child == null) {
            problems.add("Tính chất 3: con trỏ rỗng của nút " + parent.getLabel() + " phải nối tới NIL");
            return;
        }
        // Tính chất 3: mọi nút lá NIL đều phải có màu đen.
        if (isNil(child)) {
            if (!isBlack(child)) {
                problems.add("Tính chất 3: NIL phải màu đen");
            }
            return;
        }
        // Kiểm tra con trỏ cha của nút con trỏ ngược đúng về parent.
        if (child.getParent() != parent) {
            problems.add("Con trỏ cha của nút " + child.getLabel() + " không trỏ về nút " + parent.getLabel());
        }
        // Tính chất 4: nút đỏ không được có con màu đỏ.
        if (parent.isRed() && !isBlack(child)) {
            problems.add("Tính chất 4: nút đỏ " + parent.getLabel() + " có con đỏ " + child.getLabel());
        }
        // Đệ quy kiểm tra tiếp cây con gốc child.
        checkNode(child, problems);
    }

    // Thu thập danh sách khoá theo thứ tự duyệt giữa, bỏ qua nút NIL.
    private static <K> void collectInorder(BinaryNode<K> node, List<K> keys) {
        // Dừng khi gặp nút NIL.
        if (isNil(node)) {
            return;
        }
        // Duyệt trái, thêm khoá hiện tại rồi duyệt phải.
        collectInorder(node.getLeft(), keys);
        keys.add(node.getLabel());
        collectInorder(node.getRight(), keys);
    }

    // Kiểm tra nút có phải ô rỗng (null hoặc nút NIL) hay không.
    private static boolean isNil(BinaryNode<?> node) {
        // Trả về true nếu là null.
        if (node == null) {
            return true;
        }
        // Kiểm tra cờ NIL nếu nút là RBNode.
        if (node instanceof RBNode) {
            RBNode<?> rbNode = (RBNode<?>) node;
            return rbNode.isNil();
        }
        return false;
    }

    // Kiểm tra nút có màu đen không (ô rỗng và NIL được coi là đen).
    private static boolean isBlack(BinaryNode<?> node) {
        // Nút NIL luôn có màu đen.
        if (isNil(node)) {
            return true;
        }
        // Kiểm tra màu đen trực tiếp nếu nút là RBNode.
        if (node instanceof RBNode) {
            RBNode<?> rbNode = (RBNode<?>) node;
            return rbNode.isBlack();
        }
        return false;
    }
}