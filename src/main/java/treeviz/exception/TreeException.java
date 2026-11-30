package treeviz.exception;

/**
 * Lớp gốc của mọi ngoại lệ trong TreeViz.
 * <p>
 * Là ngoại lệ <b>được kiểm tra</b> (checked, vì kế thừa {@link Exception} chứ không phải
 * {@link RuntimeException}): phương thức nào có thể ném nó phải khai báo {@code throws},
 * và nơi gọi buộc phải bắt ({@code try/catch}) hoặc ném tiếp.
 * <p>
 * Kỹ thuật OOP minh hoạ: ngoại lệ tự định nghĩa, kế thừa, {@code super(...)}, chuỗi ngoại lệ (cause).
 */
public class TreeException extends Exception {

    /**
     * @param message thông điệp tiếng Việt cho người dùng
     */
    public TreeException(String message) {
        super(message);
    }

    /**
     * @param message thông điệp tiếng Việt cho người dùng
     * @param cause   ngoại lệ gốc gây ra lỗi này (giữ lại để biết nguyên nhân sâu xa)
     */
    public TreeException(String message, Throwable cause) {
        super(message, cause);
    }
}
