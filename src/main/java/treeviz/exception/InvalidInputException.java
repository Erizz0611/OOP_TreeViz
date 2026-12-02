package treeviz.exception;

// Ngoại lệ báo lỗi cú pháp đầu vào kèm vị trí ký tự lỗi.
public class InvalidInputException extends TreeException {

    // Hằng đánh dấu không xác định được vị trí lỗi.
    public static final int UNKNOWN_POSITION = -1;

    // Vị trí ký tự gây lỗi trong chuỗi nhập (đếm từ 0).
    private final int position;

    // Tạo ngoại lệ với thông điệp, vị trí lỗi và nguyên nhân gốc.
    // position: chỉ số ký tự lỗi (đếm từ 0, hoặc UNKNOWN_POSITION); cause: ngoại lệ gốc gây ra lỗi (có thể null).
    public InvalidInputException(String message, int position, Throwable cause) {
        // Ghép vị trí vào thông điệp rồi lưu vị trí lỗi.
        super(buildMessage(message, position), cause);
        this.position = position;
    }

    // Tạo ngoại lệ có vị trí lỗi, không có nguyên nhân gốc.
    public InvalidInputException(String message, int position) {
        // Uỷ quyền cho constructor đầy đủ với nguyên nhân là null.
        this(message, position, null);
    }

    // Tạo ngoại lệ chỉ có thông điệp, không rõ vị trí lỗi.
    public InvalidInputException(String message) {
        // Uỷ quyền cho constructor đầy đủ với vị trí không xác định.
        this(message, UNKNOWN_POSITION, null);
    }

    // Lấy vị trí ký tự lỗi hoặc UNKNOWN_POSITION nếu không rõ.
    public int getPosition() {
        // Trả về chỉ số vị trí đã lưu.
        return position;
    }

    // Ghép thông tin vị trí ký tự lỗi vào cuối thông điệp.
    // message: nội dung lỗi ban đầu; position: chỉ số ký tự lỗi đếm từ 0.
    private static String buildMessage(String message, int position) {
        // Không rõ vị trí thì giữ nguyên thông điệp gốc.
        if (position == UNKNOWN_POSITION) {
            return message;
        }
        // Có vị trí thì đổi sang đếm từ 1 để người dùng dễ đọc.
        return message + " (tại ký tự thứ " + (position + 1) + ")";
    }
}
