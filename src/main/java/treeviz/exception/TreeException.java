package treeviz.exception;

// Ngoại lệ checked gốc cho mọi lỗi nghiệp vụ trong TreeViz.
public class TreeException extends Exception {

    // Tạo ngoại lệ với thông điệp mô tả lỗi.
    public TreeException(String message) {
        // Chuyển thông điệp lên lớp cha Exception.
        super(message);
    }

    // Tạo ngoại lệ với thông điệp và ngoại lệ nguyên nhân gốc.
    public TreeException(String message, Throwable cause) {
        // Chuyển thông điệp và nguyên nhân gốc lên lớp cha Exception.
        super(message, cause);
    }
}
