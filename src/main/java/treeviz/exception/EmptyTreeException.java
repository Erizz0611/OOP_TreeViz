package treeviz.exception;

/**
 * Ném ra khi thao tác cần cây khác rỗng (ví dụ tìm min/max của cây rỗng).
 * <p>
 * Kỹ thuật OOP minh hoạ: ngoại lệ tự định nghĩa, kế thừa, gọi constructor lớp cha bằng {@code super(...)}.
 */
public class EmptyTreeException extends TreeException {

    /**
     * @param message thông điệp tiếng Việt cho người dùng
     */
    public EmptyTreeException(String message) {
        super(message);
    }
}
