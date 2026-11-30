package treeviz.exception;

/**
 * Ném ra khi chèn một khoá đã có sẵn trong cây nhị phân tìm kiếm hoặc cây đỏ‑đen.
 * <p>
 * Kỹ thuật OOP minh hoạ: ngoại lệ tự định nghĩa, kế thừa, gọi constructor lớp cha bằng {@code super(...)}.
 */
public class DuplicateKeyException extends TreeException {

    /**
     * @param message thông điệp tiếng Việt cho người dùng
     */
    public DuplicateKeyException(String message) {
        super(message);
    }
}
