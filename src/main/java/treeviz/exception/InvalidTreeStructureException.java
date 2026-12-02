package treeviz.exception;

// Ngoại lệ báo lỗi khi dữ liệu tạo thành cấu trúc cây không hợp lệ.
public class InvalidTreeStructureException extends TreeException {

    // Tạo ngoại lệ cấu trúc cây sai với thông điệp mô tả lỗi.
    public InvalidTreeStructureException(String message) {
        // Chuyển thông điệp lên lớp cha TreeException.
        super(message);
    }
}
