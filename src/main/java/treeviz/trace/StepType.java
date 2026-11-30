package treeviz.trace;

/**
 * Loại của một bước mô phỏng: cho giao diện biết bước này là so sánh, đi sang trái,
 * thăm nút, xoay cây… để chọn cách hiển thị phù hợp.
 * <p>
 * Kỹ thuật OOP minh hoạ: kiểu liệt kê (enum).
 */
// [Cú pháp nâng cao] enum: kiểu có tập giá trị cố định, mỗi giá trị là một đối tượng hằng.
// Cách viết tương đương theo kiểu đã học: một lớp có các hằng
//   public static final int VISIT = 0; public static final int COMPARE = 1; ...
// nhưng enum an toàn hơn vì trình biên dịch không cho truyền một số nguyên bất kỳ.
public enum StepType {
    /** Thăm một nút (ví dụ khi duyệt cây). */
    VISIT,
    /** So sánh khoá cần tìm với khoá của nút. */
    COMPARE,
    /** Đi xuống con trái. */
    MOVE_LEFT,
    /** Đi xuống con phải. */
    MOVE_RIGHT,
    /** Đi lên nút cha. */
    MOVE_UP,
    /** Tìm thấy. */
    FOUND,
    /** Không tìm thấy. */
    NOT_FOUND,
    /** Chèn nút mới. */
    INSERT,
    /** Xoá nút. */
    DELETE,
    /** Thay khoá của nút (ví dụ bằng khoá của kế cận sau). */
    REPLACE,
    /** Xoay trái. */
    ROTATE_LEFT,
    /** Xoay phải. */
    ROTATE_RIGHT,
    /** Đổi màu nút. */
    RECOLOR,
    /** Xác định trường hợp của thuật toán (ví dụ LL, LR, Tình huống 4). */
    CASE,
    /** Đưa một nút ra dãy kết quả. */
    OUTPUT,
    /** Thông tin chung. */
    INFO
}
