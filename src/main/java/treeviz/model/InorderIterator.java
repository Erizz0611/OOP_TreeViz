package treeviz.model;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.NoSuchElementException;

// Duyệt BST theo thứ tự tăng dần bằng một ngăn xếp.
public class InorderIterator<K extends Comparable<K>> implements Iterator<K> {

    // Cây đang được duyệt.
    private final BinarySearchTree<K> tree;
    // Ngăn xếp giữ các nút còn chờ tới lượt.
    private final LinkedList<BinaryNode<K>> stack = new LinkedList<BinaryNode<K>>();

    // Khởi tạo lượt duyệt giữa từ gốc.
    public InorderIterator(BinarySearchTree<K> tree) {
        // Lưu cây và nạp đường đi bên trái đầu tiên.
        this.tree = tree;
        pushLeftPath(tree.getRoot());
    }

    // Đẩy các nút trên đường đi về bên trái vào ngăn xếp.
    // node: con trỏ nút đang đi dần xuống nhánh trái.
    private void pushLeftPath(BinaryNode<K> node) {
        // Dừng trước vị trí rỗng để đỉnh ngăn xếp là nút nhỏ nhất còn chờ.
        while (!tree.isNil(node)) {
            stack.push(node);
            node = node.getLeft();
        }
    }

    // Kiểm tra còn khoá nào chưa trả về.
    @Override
    public boolean hasNext() {
        // Ngăn xếp còn phần tử nghĩa là còn nút để duyệt.
        return !stack.isEmpty();
    }

    // Lấy khoá kế tiếp theo thứ tự tăng dần.
    @Override
    public K next() {
        // Báo lỗi nếu đã duyệt hết cây.
        if (!hasNext()) {
            throw new NoSuchElementException("Đã duyệt hết cây");
        }
        // node: nút nhỏ nhất tiếp theo vừa lấy ra từ đỉnh ngăn xếp; sau đó nạp nhánh trái của con phải.
        BinaryNode<K> node = stack.pop();
        pushLeftPath(node.getRight());
        // Trả về khoá của nút vừa lấy.
        return node.getLabel();
    }
}
