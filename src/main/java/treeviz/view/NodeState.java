package treeviz.view;

// [Cú pháp nâng cao] enum: kiểu có tập giá trị cố định – tương đương các hằng public static final.
// Cách viết tương đương theo kiểu đã học: các hằng public static final int NORMAL = 0, PASSED = 1, …
// nhưng enum giúp trình biên dịch chặn giá trị lạ và mỗi hằng mang thêm được nhãn hiển thị.

/**
 * Trạng thái hiển thị của một nút trên hình vẽ tại một bước (bảng trạng thái của chủ đề “Vườn cây”).
 * Mỗi hằng mang nhãn tiếng Việt dùng trong chú thích và độ ưu tiên khi một nút thuộc nhiều trạng thái.
 * <p>
 * Kỹ thuật OOP minh hoạ: enum có thuộc tính, constructor và phương thức (đóng gói dữ liệu đi kèm hằng).
 */
public enum NodeState {
    /** Chưa xét. */
    NORMAL("Chưa xét", 0),
    /** Đã đi qua (trên đường so sánh). */
    PASSED("Đã đi qua", 1),
    /** Đã thăm / đã đưa ra / tìm thấy / vừa chèn. */
    DONE("Đã thăm", 2),
    /** Sắp bị xoá. */
    DOOMED("Sắp xoá", 3),
    /** Đang xét ở bước hiện tại. */
    CURRENT("Đang xét", 4);

    private final String label;
    private final int priority;

    NodeState(String label, int priority) {
        this.label = label;
        this.priority = priority;
    }

    /** @return nhãn mặc định dùng trong chú thích */
    public String getLabel() {
        return label;
    }

    /**
     * Khi một nút vừa thuộc trạng thái này vừa thuộc {@code other}, giữ trạng thái quan trọng hơn.
     *
     * @param other trạng thái còn lại (có thể {@code null})
     * @return trạng thái có độ ưu tiên cao hơn
     */
    public NodeState stronger(NodeState other) {
        if (other == null || priority >= other.priority) {
            return this;
        }
        return other;
    }
}
