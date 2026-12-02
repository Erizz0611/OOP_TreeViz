package treeviz.exception;

// Ngoại lệ báo lỗi khi không tìm thấy khoá hoặc nhãn trong cây.
public class KeyNotFoundException extends TreeException {

    // Tạo ngoại lệ không tìm thấy khoá với thông điệp mô tả lỗi.
    public KeyNotFoundException(String message) {
        // Chuyển thông điệp lên lớp cha TreeException.
        super(message);
    }
}
