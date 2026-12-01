package treeviz.model;

// Lưu mã và nhãn chung cho các loại nút trong cây.
public abstract class TreeNode<T> {

    // Mã sẽ cấp cho nút được tạo tiếp theo.
    private static int nextId = 1;

    // Mã định danh cố định của nút.
    private final int id;
    // Giá trị hiển thị trên nút.
    private T label;

    // Cấp mã mới và lưu nhãn ban đầu cho nút.
    protected TreeNode(T label) {
        // Lấy mã hiện tại rồi tăng bộ đếm cho lần tạo sau.
        this.id = nextId;
        nextId++;
        // Lưu giá trị người gọi truyền vào.
        this.label = label;
    }

    // Lấy mã định danh của nút.
    public int getId() {
        // Trả về mã đã cấp khi tạo nút.
        return id;
    }

    // Đọc nhãn hiện tại của nút.
    public T getLabel() {
        // Trả về giá trị lưu trên nút.
        return label;
    }

    // Thay nhãn của nút.
    public void setLabel(T label) {
        // Gán nhãn mới, giữ nguyên mã định danh.
        this.label = label;
    }

    // Yêu cầu từng loại nút xác định điều kiện nút lá.
    public abstract boolean isLeaf();

    // Đặt lại bộ đếm mã nút.
    public static void resetIdCounter() {
        // Bắt đầu cấp mã từ 1 cho các nút tạo sau.
        nextId = 1;
    }

    // Chuyển nhãn nút thành chuỗi để hiển thị.
    @Override
    public String toString() {
        // Dùng cách biểu diễn chuỗi của giá trị nhãn.
        return String.valueOf(label);
    }
}
