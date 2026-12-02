package treeviz.model;

// Mở rộng nút nhị phân với màu và cờ nhận biết nút lính canh NIL.
public class RBNode<K> extends BinaryNode<K> {

    // Màu hiện tại của nút.
    private NodeColor color;
    // Cờ đánh dấu nút lính canh dùng cho vị trí trống.
    private final boolean nil;

    // Tạo nút thường màu đỏ mang khoá mới.
    public RBNode(K key) {
        // Dùng màu đỏ và tắt cờ NIL.
        this(key, NodeColor.RED, false);
    }

    // Khởi tạo nút với khoá, màu và trạng thái lính canh.
    private RBNode(K key, NodeColor color, boolean nil) {
        // Lưu khoá qua lớp cha rồi gán màu và cờ NIL.
        super(key);
        this.color = color;
        this.nil = nil;
    }

    // Tạo nút NIL màu đen.
    static <K> RBNode<K> createNil() {
        // Đặt khoá trống và bật cờ lính canh.
        return new RBNode<K>(null, NodeColor.BLACK, true);
    }

    // Lấy màu hiện tại của nút.
    public NodeColor getColor() {
        // Trả về giá trị màu đang lưu.
        return color;
    }

    // Kiểm tra nút có màu đỏ.
    public boolean isRed() {
        // So sánh với màu đỏ trong bảng màu.
        return color == NodeColor.RED;
    }

    // Kiểm tra nút có màu đen.
    public boolean isBlack() {
        // So sánh với màu đen trong bảng màu.
        return color == NodeColor.BLACK;
    }

    // Kiểm tra nút có phải lính canh.
    public boolean isNil() {
        // Đọc cờ NIL đã gán khi tạo nút.
        return nil;
    }

    // Đổi màu cho nút thường.
    void setColor(NodeColor newColor) {
        // Chỉ gán màu mới khi nút khác NIL.
        if (!nil) {
            color = newColor;
        }
    }

    // Đảo giữa màu đỏ và màu đen.
    void flipColor() {
        // Nút đỏ chuyển thành đen.
        if (isRed()) {
            setColor(NodeColor.BLACK);
        } else {
            // Nút đen thường chuyển thành đỏ, còn NIL vẫn đen.
            setColor(NodeColor.RED);
        }
    }

    // Kiểm tra con trái có phải nút thật.
    @Override
    public boolean hasLeft() {
        // Loại vị trí null và nút lính canh.
        return !isNilNode(getLeft());
    }

    // Kiểm tra con phải có phải nút thật.
    @Override
    public boolean hasRight() {
        // Loại vị trí null và nút lính canh.
        return !isNilNode(getRight());
    }

    // Nhận biết nút lá trong cây đỏ-đen.
    @Override
    public boolean isLeaf() {
        // Hai phía đều thiếu con thật thì nút là lá.
        return !hasLeft() && !hasRight();
    }

    // Gắn con trái và bảo toàn liên kết cha của NIL.
    @Override
    void setLeft(BinaryNode<K> child) {
        // keepParent: lưu tạm cha cũ của nút NIL dùng chung để khôi phục sau khi gắn con trái.
        BinaryNode<K> keepParent = parentIfNil(child);
        super.setLeft(child);
        restoreParentIfNil(child, keepParent);
    }

    // Gắn con phải và bảo toàn liên kết cha của NIL.
    @Override
    void setRight(BinaryNode<K> child) {
        // keepParent: lưu tạm cha cũ của nút NIL dùng chung để khôi phục sau khi gắn con phải.
        BinaryNode<K> keepParent = parentIfNil(child);
        super.setRight(child);
        restoreParentIfNil(child, keepParent);
    }

    // Lấy cha hiện tại nếu con là nút lính canh.
    private BinaryNode<K> parentIfNil(BinaryNode<K> child) {
        // Lưu liên kết cha riêng của NIL trước khi đổi liên kết con.
        if (child != null && isNilNode(child)) {
            return child.getParent();
        }
        // Các nút khác không cần lưu cha.
        return null;
    }

    // Khôi phục cha cũ sau khi gắn NIL làm con.
    private void restoreParentIfNil(BinaryNode<K> child, BinaryNode<K> keepParent) {
        // Chỉ đặt lại cha khi con là nút lính canh.
        if (child != null && isNilNode(child)) {
            child.setParent(keepParent);
        }
    }

    // Nhận diện một liên kết trống trong cây đỏ-đen.
    private static boolean isNilNode(BinaryNode<?> node) {
        // Liên kết null cũng biểu diễn vị trí trống.
        if (node == null) {
            return true;
        }
        // rbNode: biến ép kiểu từ node sang RBNode để đọc cờ NIL.
        if (node instanceof RBNode) {
            RBNode<?> rbNode = (RBNode<?>) node;
            return rbNode.isNil();
        }
        // Nút nhị phân thường ở đây là một nút thật.
        return false;
    }

    // Tạo chuỗi hiển thị tên nút và màu.
    @Override
    public String toString() {
        // Dùng tên NIL riêng cho nút lính canh.
        if (nil) {
            return "NIL";
        }
        // Thêm chữ đỏ vào nhãn của nút đỏ.
        if (isRed()) {
            return super.toString() + "(đỏ)";
        }
        // Các nút thường còn lại mang nhãn màu đen.
        return super.toString() + "(đen)";
    }
}
