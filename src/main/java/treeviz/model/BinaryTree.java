package treeviz.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import treeviz.exception.InvalidTreeStructureException;
import treeviz.trace.NodeSnapshot;

/**
 * Cây nhị phân tổng quát (không có thứ tự khoá): mỗi nút có tối đa con trái và con phải.
 * Dựng cây bằng {@link #createRoot(Object)}, {@link #addLeft} và {@link #addRight}
 * (bộ đọc chuỗi {@code TreeTextParser} dùng các phương thức này).
 * <p>
 * Nút mới luôn được tạo qua {@link #createNode(Object)} – <i>factory method</i>: lớp con
 * (ví dụ cây đỏ‑đen) ghi đè để tạo loại nút riêng mà không phải sửa code ở đây.
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa, hợp thành (cây sở hữu các {@link BinaryNode}),
 * {@code protected}, ghi đè, mẫu Factory Method, lớp tổng quát.
 *
 * @param <T> kiểu nhãn/khoá
 */
public class BinaryTree<T> extends AbstractTree<T> {

    private BinaryNode<T> root;

    /** Tạo cây nhị phân rỗng. */
    public BinaryTree() {
        root = null;
    }

    /** @return gốc, hoặc {@code null} nếu cây rỗng */
    public BinaryNode<T> getRoot() {
        return root;
    }

    /**
     * Đổi gốc. {@code protected} vì chỉ lớp con (cây tìm kiếm, cây đỏ‑đen) cần đổi gốc
     * khi chèn vào cây rỗng, xoá gốc hoặc xoay tại gốc.
     *
     * @param newRoot gốc mới, có thể {@code null}
     */
    protected void setRoot(BinaryNode<T> newRoot) {
        root = newRoot;
        if (newRoot != null) {
            newRoot.setParent(null);
        }
    }

    /**
     * Ô "rỗng" (không có nút). Ở cây nhị phân thường là {@code null}; cây đỏ‑đen dùng nút lính canh
     * NIL nên ghi đè phương thức này. Mọi chỗ trong lớp này (chiều cao, ảnh chụp, tìm theo id) đều
     * hỏi qua đây, nhờ đó lớp con dùng lại được mà không phải viết lại.
     * {@code protected} vì chỉ cây và lớp con cần biết cách biểu diễn ô rỗng.
     *
     * @param node nút cần kiểm tra
     * @return {@code true} nếu {@code node} là ô rỗng
     */
    protected boolean isNil(BinaryNode<T> node) {
        return node == null;
    }

    /**
     * Factory method: tạo một nút mới cho cây này.
     *
     * @param key nhãn/khoá của nút
     * @return nút mới
     */
    protected BinaryNode<T> createNode(T key) {
        return new BinaryNode<T>(key);
    }

    /**
     * Bỏ cây cũ, tạo cây mới chỉ có gốc.
     *
     * @param label nhãn của gốc
     * @return nút gốc
     */
    public BinaryNode<T> createRoot(T label) {
        setRoot(createNode(label));
        setSize(1);
        return root;
    }

    /**
     * Thêm con trái cho {@code parent}.
     *
     * @param parent nút cha (thuộc cây này)
     * @param label  nhãn của con mới
     * @return nút con vừa tạo
     * @throws InvalidTreeStructureException nếu {@code parent} đã có con trái
     */
    public BinaryNode<T> addLeft(BinaryNode<T> parent, T label) throws InvalidTreeStructureException {
        if (parent.hasLeft()) {
            throw new InvalidTreeStructureException("Nút " + parent.getLabel() + " đã có con trái");
        }
        BinaryNode<T> child = createNode(label);
        parent.setLeft(child);
        setSize(size() + 1);
        return child;
    }

    /**
     * Thêm con phải cho {@code parent}.
     *
     * @param parent nút cha (thuộc cây này)
     * @param label  nhãn của con mới
     * @return nút con vừa tạo
     * @throws InvalidTreeStructureException nếu {@code parent} đã có con phải
     */
    public BinaryNode<T> addRight(BinaryNode<T> parent, T label) throws InvalidTreeStructureException {
        if (parent.hasRight()) {
            throw new InvalidTreeStructureException("Nút " + parent.getLabel() + " đã có con phải");
        }
        BinaryNode<T> child = createNode(label);
        parent.setRight(child);
        setSize(size() + 1);
        return child;
    }

    /**
     * Tìm nút theo id.
     *
     * @param id id của nút
     * @return nút tìm được, hoặc {@code null}
     */
    public BinaryNode<T> findById(int id) {
        return findById(root, id);
    }

    /**
     * Chiều cao của cây con gốc {@code node}: ô rỗng → 0, lá → 1.
     *
     * @param node gốc cây con, có thể {@code null}
     * @return chiều cao
     */
    public int getHeight(BinaryNode<T> node) {
        if (isNil(node)) {
            return 0;
        }
        return 1 + Math.max(getHeight(node.getLeft()), getHeight(node.getRight()));
    }

    @Override
    public int height() {
        return getHeight(root);
    }

    @Override
    public void clear() {
        root = null;
        setSize(0);
    }

    @Override
    protected void collectNodes(Map<Integer, NodeSnapshot> nodes) {
        collectNodes(root, nodes);
    }

    @Override
    protected int getRootId() {
        return idOf(root);
    }

    @Override
    protected boolean isBinary() {
        return true;
    }

    /**
     * Tạo ảnh chụp của một nút. {@code protected} để cây đỏ‑đen ghi đè (thêm màu, nút NIL).
     *
     * @param node nút cần chụp (khác {@code null})
     * @return ảnh chụp với {@code childIds = [id con trái, id con phải]}
     */
    protected NodeSnapshot snapshotOf(BinaryNode<T> node) {
        List<Integer> childIds = new ArrayList<Integer>();
        childIds.add(idOf(node.getLeft()));
        childIds.add(idOf(node.getRight()));
        return new NodeSnapshot(node.getId(), String.valueOf(node.getLabel()),
                idOf(node.getParent()), childIds);
    }

    // ----- Các phương thức phụ trợ (private) -----

    /** Thứ tự trước: chụp nút rồi đệ quy sang trái, sang phải. */
    private void collectNodes(BinaryNode<T> node, Map<Integer, NodeSnapshot> nodes) {
        if (isNil(node)) {
            return;
        }
        nodes.put(node.getId(), snapshotOf(node));
        collectNodes(node.getLeft(), nodes);
        collectNodes(node.getRight(), nodes);
    }

    private BinaryNode<T> findById(BinaryNode<T> node, int id) {
        if (isNil(node)) {
            return null;
        }
        if (node.getId() == id) {
            return node;
        }
        BinaryNode<T> found = findById(node.getLeft(), id);
        if (found != null) {
            return found;
        }
        return findById(node.getRight(), id);
    }

    /** @return id của nút, hoặc {@link NodeSnapshot#NO_NODE} nếu là ô rỗng */
    private int idOf(BinaryNode<T> node) {
        if (isNil(node)) {
            return NodeSnapshot.NO_NODE;
        }
        return node.getId();
    }
}
