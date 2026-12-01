package treeviz.model;

/**
 * Lớp cha trừu tượng của mọi loại nút cây: giữ <b>id</b> duy nhất và <b>nhãn</b> (khoá).
 * <p>
 * Id được cấp tự động từ bộ đếm {@code nextId} dùng chung cho cả lớp, nhờ đó mỗi nút
 * (kể cả hai nút cùng nhãn) phân biệt được với nhau khi vẽ và khi tô sáng.
 * <p>
 * Kỹ thuật OOP minh hoạ: lớp trừu tượng, đóng gói (private + getter), thành viên lớp
 * ({@code static}), lớp tổng quát {@code <T>}, ghi đè {@code toString}.
 *
 * @param <T> kiểu của nhãn (ví dụ {@code String}, {@code Integer})
 */
public abstract class TreeNode<T> {

    /** Bộ đếm id dùng chung cho mọi nút (thành viên lớp – trạng thái tĩnh duy nhất được phép thay đổi). */
    private static int nextId = 1;

    private final int id;
    private T label;

    /**
     * Tạo nút mới với nhãn cho trước; id lấy từ bộ đếm rồi tăng bộ đếm lên 1.
     *
     * @param label nhãn của nút
     */
    protected TreeNode(T label) {
        this.id = nextId;
        nextId++;
        this.label = label;
    }

    public int getId() {
        return id;
    }

    public T getLabel() {
        return label;
    }

    /**
     * Đổi nhãn (dùng khi xoá nút 2 con trong cây nhị phân tìm kiếm: thay khoá bằng khoá kế cận sau).
     *
     * @param label nhãn mới
     */
    public void setLabel(T label) {
        this.label = label;
    }

    /**
     * Nút có phải là lá (không có con) hay không. Mỗi loại nút tự trả lời theo cách lưu con của mình.
     *
     * @return {@code true} nếu là lá
     */
    public abstract boolean isLeaf();

    /**
     * Đặt lại bộ đếm id về 1. Hiện giao diện không gọi; giữ để có thể đánh số lại từ đầu khi cần.
     */
    public static void resetIdCounter() {
        nextId = 1;
    }

    @Override
    public String toString() {
        return String.valueOf(label);
    }
}
