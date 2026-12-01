package treeviz.model;

/**
 * Nút của cây nhị phân: có con trái, con phải và tham chiếu tới cha
 * (cha cần cho việc tìm kế cận sau/trước và cho phép xoay của cây đỏ‑đen).
 * <p>
 * Các setter để ở mức truy cập <b>mặc định</b> (không ghi {@code public}/{@code private}):
 * chỉ các lớp cùng package {@code model} (các loại cây) được nối/gỡ nút; code bên ngoài
 * chỉ đọc được qua getter, nên không thể làm hỏng cấu trúc cây.
 * <p>
 * Kỹ thuật OOP minh hoạ: kế thừa, {@code super(...)}, ghi đè, chỉ định truy cập mặc định (package).
 *
 * @param <T> kiểu nhãn/khoá
 */
public class BinaryNode<T> extends TreeNode<T> {

    private BinaryNode<T> left;
    private BinaryNode<T> right;
    private BinaryNode<T> parent;

    /**
     * @param label nhãn/khoá của nút
     */
    public BinaryNode(T label) {
        super(label);
    }

    public BinaryNode<T> getLeft() {
        return left;
    }

    public BinaryNode<T> getRight() {
        return right;
    }

    public BinaryNode<T> getParent() {
        return parent;
    }

    /** @return {@code true} nếu có con trái */
    public boolean hasLeft() {
        return left != null;
    }

    /** @return {@code true} nếu có con phải */
    public boolean hasRight() {
        return right != null;
    }

    @Override
    public boolean isLeaf() {
        return left == null && right == null;
    }

    /**
     * Đặt con trái và đồng thời cập nhật cha của nút con (giữ hai chiều liên kết khớp nhau).
     *
     * @param child con trái mới, có thể {@code null}
     */
    void setLeft(BinaryNode<T> child) {
        left = child;
        if (child != null) {
            child.parent = this;
        }
    }

    /**
     * Đặt con phải và đồng thời cập nhật cha của nút con.
     *
     * @param child con phải mới, có thể {@code null}
     */
    void setRight(BinaryNode<T> child) {
        right = child;
        if (child != null) {
            child.parent = this;
        }
    }

    /**
     * Đặt cha (dùng khi nút trở thành gốc, hoặc khi xoay cây).
     *
     * @param parent cha mới, có thể {@code null}
     */
    void setParent(BinaryNode<T> parent) {
        this.parent = parent;
    }
}
