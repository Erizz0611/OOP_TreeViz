package treeviz.view;

// Trạng thái hiển thị của một nút trên hình vẽ kèm nhãn và độ ưu tiên.
public enum NodeState {
    // Nút ở trạng thái bình thường, chưa xét.
    NORMAL("Chưa xét", 0),
    // Nút đã đi qua trên đường tìm kiếm hoặc so sánh.
    PASSED("Đã đi qua", 1),
    // Nút đã thăm xong, tìm thấy hoặc vừa chèn.
    DONE("Đã thăm", 2),
    // Nút được đánh dấu sắp bị xoá.
    DOOMED("Sắp xoá", 3),
    // Nút đang được xét tại bước hiện tại.
    CURRENT("Đang xét", 4);

    // Nhãn tiếng Việt hiển thị trong thanh chú thích.
    private final String label;
    // Độ ưu tiên để chọn trạng thái mạnh hơn khi trùng nhau.
    private final int priority;

    // Gán nhãn hiển thị và độ ưu tiên cho mỗi hằng trạng thái.
    // label: chuỗi mô tả trong chú thích; priority: mức ưu tiên (số càng lớn càng mạnh).
    NodeState(String label, int priority) {
        // Lưu nhãn và độ ưu tiên.
        this.label = label;
        this.priority = priority;
    }

    // Trả về nhãn mặc định dùng trong chú thích.
    public String getLabel() {
        // Trả về chuỗi nhãn của trạng thái.
        return label;
    }

    // Chọn trạng thái có độ ưu tiên cao hơn giữa trạng thái này và other.
    // other: trạng thái cần so sánh cùng (có thể null).
    public NodeState stronger(NodeState other) {
        // Giữ trạng thái hiện tại nếu other null hoặc không ưu tiên hơn.
        if (other == null || priority >= other.priority) {
            return this;
        }
        // Ngược lại trả về trạng thái other.
        return other;
    }
}
