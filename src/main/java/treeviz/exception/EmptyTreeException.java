package treeviz.exception;

// Ngoại lệ báo lỗi khi thao tác yêu cầu cây khác rỗng.
public class EmptyTreeException extends TreeException {

    // Tạo ngoại lệ cây rỗng với thông điệp mô tả lỗi.
    public EmptyTreeException(String message) {
        // Chuyển thông điệp lên lớp cha TreeException.
        super(message);
    }
}
