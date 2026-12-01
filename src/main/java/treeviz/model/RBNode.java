package treeviz.model;

/**
 * Nút của cây đỏ‑đen: là một {@link BinaryNode} có thêm <b>màu</b>.
 * <p>
 * Cây đỏ‑đen dùng một nút lính canh <b>NIL</b> (luôn đen) thay cho mọi con trỏ rỗng.
 * NIL cũng là một {@code RBNode} nhưng có cờ {@code nil = true}; chỉ cây tạo được nó
 * qua {@link #createNil()} (mức package).
 * <p>
 * Lớp này ghi đè {@code hasLeft/hasRight/isLeaf} để coi con NIL là "không có con", và ghi đè
 * {@code setLeft/setRight} để khi gắn NIL làm con thì <b>không</b> đổi cha của NIL – giống dòng
 * "if y.left != T.nil then y.left.parent = x" trong phép xoay. Cha của NIL chỉ được đặt có chủ đích
 * khi xoá (để bước sửa cây biết x.parent dù x là NIL).
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa, {@code super(...)}, constructor {@code private} + phương thức
 * tạo đối tượng {@code static}, ghi đè (cả phương thức mức package), {@code instanceof} và ép kiểu xuống.
 *
 * @param <K> kiểu khoá
 */
public class RBNode<K> extends BinaryNode<K> {

    private NodeColor color;
    /** {@code true} nếu đây là nút lính canh NIL. */
    private final boolean nil;

    /**
     * Tạo nút thường; nút mới chèn luôn màu đỏ.
     *
     * @param key khoá của nút
     */
    public RBNode(K key) {
        this(key, NodeColor.RED, false);
    }

    /** Constructor đầy đủ, {@code private}: bên ngoài chỉ tạo được nút thường (đỏ). */
    private RBNode(K key, NodeColor color, boolean nil) {
        super(key);
        this.color = color;
        this.nil = nil;
    }

    /**
     * Tạo nút lính canh NIL (màu đen, không có khoá). Mỗi cây đỏ‑đen tạo đúng một NIL và dùng chung
     * cho mọi chỗ trống của cây đó.
     *
     * @param <K> kiểu khoá của cây
     * @return nút NIL mới
     */
    static <K> RBNode<K> createNil() {
        return new RBNode<K>(null, NodeColor.BLACK, true);
    }

    public NodeColor getColor() {
        return color;
    }

    /** @return {@code true} nếu nút đỏ */
    public boolean isRed() {
        return color == NodeColor.RED;
    }

    /** @return {@code true} nếu nút đen (NIL luôn đen) */
    public boolean isBlack() {
        return color == NodeColor.BLACK;
    }

    /** @return {@code true} nếu là nút lính canh NIL */
    public boolean isNil() {
        return nil;
    }

    /**
     * Đổi màu. Mức package: chỉ cây đỏ‑đen được tô màu, code bên ngoài không làm hỏng tính chất cây.
     * Tô NIL thành đỏ bị bỏ qua (NIL luôn đen); tô NIL thành đen thì không đổi gì – nhờ vậy
     * dòng cuối "x.color = BLACK" của giả mã xoá chạy đúng cả khi x là NIL.
     *
     * @param newColor màu mới
     */
    void setColor(NodeColor newColor) {
        if (!nil) {
            color = newColor;
        }
    }

    /** Đảo màu: đỏ ↔ đen. */
    void flipColor() {
        if (isRed()) {
            setColor(NodeColor.BLACK);
        } else {
            setColor(NodeColor.RED);
        }
    }

    @Override
    public boolean hasLeft() {
        return !isNilNode(getLeft());
    }

    @Override
    public boolean hasRight() {
        return !isNilNode(getRight());
    }

    @Override
    public boolean isLeaf() {
        return !hasLeft() && !hasRight();
    }

    /** Gắn con trái; nếu con là NIL thì giữ nguyên cha của NIL. */
    @Override
    void setLeft(BinaryNode<K> child) {
        BinaryNode<K> keepParent = parentIfNil(child);
        super.setLeft(child);
        restoreParentIfNil(child, keepParent);
    }

    /** Gắn con phải; nếu con là NIL thì giữ nguyên cha của NIL. */
    @Override
    void setRight(BinaryNode<K> child) {
        BinaryNode<K> keepParent = parentIfNil(child);
        super.setRight(child);
        restoreParentIfNil(child, keepParent);
    }

    private BinaryNode<K> parentIfNil(BinaryNode<K> child) {
        if (child != null && isNilNode(child)) {
            return child.getParent();
        }
        return null;
    }

    private void restoreParentIfNil(BinaryNode<K> child, BinaryNode<K> keepParent) {
        if (child != null && isNilNode(child)) {
            child.setParent(keepParent);
        }
    }

    /**
     * Ô rỗng của cây đỏ‑đen: {@code null} hoặc nút NIL.
     * Dùng {@code instanceof} rồi ép kiểu xuống ({@code downcasting}) để hỏi cờ {@code nil}.
     */
    private static boolean isNilNode(BinaryNode<?> node) {
        if (node == null) {
            return true;
        }
        if (node instanceof RBNode) {
            RBNode<?> rbNode = (RBNode<?>) node;
            return rbNode.isNil();
        }
        return false;
    }

    /** @return khoá kèm màu, ví dụ {@code 13(đen)}, {@code 8(đỏ)}; nút lính canh ghi là {@code NIL} */
    @Override
    public String toString() {
        if (nil) {
            return "NIL";
        }
        if (isRed()) {
            return super.toString() + "(đỏ)";
        }
        return super.toString() + "(đen)";
    }
}
