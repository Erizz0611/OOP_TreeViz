package treeviz.exception;

// Ngoại lệ báo lỗi khi chèn khoá đã tồn tại trong cây.
public class DuplicateKeyException extends TreeException {

    // Tạo ngoại lệ trùng khoá với thông điệp mô tả lỗi.
    public DuplicateKeyException(String message) {
        // Chuyển thông điệp lên lớp cha TreeException.
        super(message);
    }
}
