package treeviz.exception;

/**
 * Ném ra khi dữ liệu không tạo thành một cây hợp lệ (vị trí con đã có nút, cha không thuộc cây…).
 * <p>
 * Kỹ thuật OOP minh hoạ: ngoại lệ tự định nghĩa, kế thừa, gọi constructor lớp cha bằng {@code super(...)}.
 */
public class InvalidTreeStructureException extends TreeException {

    /**
     * @param message thông điệp tiếng Việt cho người dùng
     */
    public InvalidTreeStructureException(String message) {
        super(message);
    }
}
