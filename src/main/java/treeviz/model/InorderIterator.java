package treeviz.model;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.NoSuchElementException;

/**
 * Bộ duyệt (iterator) đi qua các khoá của cây nhị phân tìm kiếm theo <b>thứ tự giữa</b>
 * (tức là tăng dần), không dùng đệ quy mà dùng một <b>ngăn xếp</b>.
 * <p>
 * Ý tưởng: ngăn xếp luôn chứa "đường đi sang trái" chưa xử lý. Mỗi lần {@link #next()}:
 * lấy nút trên đỉnh (nút nhỏ nhất còn lại), rồi đẩy đường đi sang trái của cây con phải của nó.
 * Nhờ lớp này, {@link BinarySearchTree} cài được {@code Iterable} và viết được
 * {@code for (Integer k : bst) { ... }}.
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện tổng quát {@code Iterator<K>}, mẫu Iterator,
 * Collections ({@code LinkedList} dùng làm ngăn xếp), ném ngoại lệ chuẩn của Java.
 *
 * @param <K> kiểu khoá
 */
public class InorderIterator<K extends Comparable<K>> implements Iterator<K> {

    private final BinarySearchTree<K> tree;
    /** Ngăn xếp các nút chưa đưa ra; đỉnh ngăn xếp là đầu danh sách. */
    private final LinkedList<BinaryNode<K>> stack = new LinkedList<BinaryNode<K>>();

    /**
     * @param tree cây cần duyệt (không được sửa cây trong lúc đang duyệt)
     */
    public InorderIterator(BinarySearchTree<K> tree) {
        this.tree = tree;
        pushLeftPath(tree.getRoot());
    }

    /** Đẩy {@code node} và lần lượt các con trái của nó vào ngăn xếp. */
    private void pushLeftPath(BinaryNode<K> node) {
        while (!tree.isNil(node)) {
            stack.push(node);
            node = node.getLeft();
        }
    }

    @Override
    public boolean hasNext() {
        return !stack.isEmpty();
    }

    /**
     * @return khoá kế tiếp theo thứ tự tăng dần
     * @throws NoSuchElementException nếu đã duyệt hết (quy ước của giao diện {@code Iterator})
     */
    @Override
    public K next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Đã duyệt hết cây");
        }
        BinaryNode<K> node = stack.pop();
        pushLeftPath(node.getRight());
        return node.getLabel();
    }
}
