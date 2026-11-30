package treeviz.exception;

/**
 * Ném ra khi thao tác cần một khoá/nhãn có trong cây nhưng không tìm thấy (xoá, tìm kế cận, thêm con…).
 * <p>
 * Kỹ thuật OOP minh hoạ: ngoại lệ tự định nghĩa, kế thừa, gọi constructor lớp cha bằng {@code super(...)}.
 */
public class KeyNotFoundException extends TreeException {

    /**
     * @param message thông điệp tiếng Việt cho người dùng
     */
    public KeyNotFoundException(String message) {
        super(message);
    }
}
