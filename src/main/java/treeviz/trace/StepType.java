package treeviz.trace;

// Liệt kê các loại hành động của bước mô phỏng để giao diện hiển thị phù hợp.
public enum StepType {
    // Thăm một nút trong quá trình duyệt cây.
    VISIT,
    // So sánh khoá cần tìm với khoá tại nút hiện tại.
    COMPARE,
    // Di chuyển xuống nút con trái.
    MOVE_LEFT,
    // Di chuyển xuống nút con phải.
    MOVE_RIGHT,
    // Di chuyển ngược lên nút cha.
    MOVE_UP,
    // Tìm thấy nút thoả mãn yêu cầu.
    FOUND,
    // Không tìm thấy khoá hoặc nút cần tìm.
    NOT_FOUND,
    // Chèn một nút mới vào cây.
    INSERT,
    // Xoá một nút khỏi cây.
    DELETE,
    // Thay thế khoá của nút bằng khoá khác.
    REPLACE,
    // Thực hiện phép xoay trái để cân bằng cây.
    ROTATE_LEFT,
    // Thực hiện phép xoay phải để cân bằng cây.
    ROTATE_RIGHT,
    // Đổi màu nút trong cây đỏ-đen.
    RECOLOR,
    // Xác định nhánh trường hợp đặc biệt của thuật toán.
    CASE,
    // Đưa giá trị nút vào dãy kết quả đầu ra.
    OUTPUT,
    // Thông báo thông tin chung của thuật toán.
    INFO
}
