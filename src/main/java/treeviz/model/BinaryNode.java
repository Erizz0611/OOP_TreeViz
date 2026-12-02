package treeviz.model;

// Biểu diễn nút nhị phân có cha và hai vị trí con.
public class BinaryNode<T> extends TreeNode<T> {

    // Nút con ở bên trái.
    private BinaryNode<T> left;
    // Nút con ở bên phải.
    private BinaryNode<T> right;
    // Nút cha của nút hiện tại.
    private BinaryNode<T> parent;

    // Tạo một nút nhị phân mang nhãn cho trước.
    public BinaryNode(T label) {
        // Giao việc cấp mã và lưu nhãn cho lớp cha.
        super(label);
    }

    // Lấy con trái của nút.
    public BinaryNode<T> getLeft() {
        // Trả về liên kết bên trái.
        return left;
    }

    // Lấy con phải của nút.
    public BinaryNode<T> getRight() {
        // Trả về liên kết bên phải.
        return right;
    }

    // Lấy cha của nút.
    public BinaryNode<T> getParent() {
        // Trả về liên kết tới nút cha.
        return parent;
    }

    // Kiểm tra nút có con trái.
    public boolean hasLeft() {
        // Vị trí trái có con khi liên kết khác null.
        return left != null;
    }

    // Kiểm tra nút có con phải.
    public boolean hasRight() {
        // Vị trí phải có con khi liên kết khác null.
        return right != null;
    }

    // Xác định nút có phải lá hay không.
    @Override
    public boolean isLeaf() {
        // Nút lá có cả hai vị trí con đều trống.
        return left == null && right == null;
    }

    // Gắn con trái và cập nhật liên kết ngược về cha.
    // child: nút con mới sẽ gắn bên trái (có thể là null để gỡ con).
    void setLeft(BinaryNode<T> child) {
        // Thay liên kết bên trái, kể cả khi cần gỡ con.
        left = child;
        // Nếu có con mới, cho con trỏ ngược về nút này.
        if (child != null) {
            child.parent = this;
        }
    }

    // Gắn con phải và cập nhật liên kết ngược về cha.
    // child: nút con mới sẽ gắn bên phải (có thể là null để gỡ con).
    void setRight(BinaryNode<T> child) {
        // Thay liên kết bên phải, kể cả khi cần gỡ con.
        right = child;
        // Nếu có con mới, cho con trỏ ngược về nút này.
        if (child != null) {
            child.parent = this;
        }
    }

    // Thay liên kết tới cha.
    void setParent(BinaryNode<T> parent) {
        // Lưu cha mới của nút.
        this.parent = parent;
    }
}
