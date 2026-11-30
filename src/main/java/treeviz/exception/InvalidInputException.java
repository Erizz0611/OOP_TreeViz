package treeviz.exception;

/**
 * Ném ra khi chuỗi người dùng nhập sai cú pháp. Ghi lại vị trí ký tự lỗi (đếm từ 0)
 * và, nếu có, ngoại lệ gốc (ví dụ {@link NumberFormatException}) làm nguyên nhân.
 * <p>
 * Kỹ thuật OOP minh hoạ: ngoại lệ tự định nghĩa, constructor nạp chồng, {@code this(...)},
 * {@code super(...)}, chuỗi ngoại lệ (cause).
 */
public class InvalidInputException extends TreeException {

    /** Vị trí "không rõ". */
    public static final int UNKNOWN_POSITION = -1;

    private final int position;

    /**
     * Constructor đầy đủ.
     *
     * @param message  thông điệp tiếng Việt
     * @param position vị trí ký tự lỗi (từ 0), hoặc {@link #UNKNOWN_POSITION}
     * @param cause    ngoại lệ gốc, có thể {@code null}
     */
    public InvalidInputException(String message, int position, Throwable cause) {
        super(buildMessage(message, position), cause);
        this.position = position;
    }

    /** Lỗi có vị trí, không có ngoại lệ gốc. */
    public InvalidInputException(String message, int position) {
        this(message, position, null);
    }

    /** Lỗi không rõ vị trí. */
    public InvalidInputException(String message) {
        this(message, UNKNOWN_POSITION, null);
    }

    /** @return vị trí ký tự lỗi (từ 0), hoặc {@link #UNKNOWN_POSITION} */
    public int getPosition() {
        return position;
    }

    /**
     * Ghép vị trí vào thông điệp. Phải là {@code static} vì được gọi trong {@code super(...)},
     * lúc đối tượng chưa khởi tạo xong nên chưa dùng được phương thức của đối tượng.
     */
    private static String buildMessage(String message, int position) {
        if (position == UNKNOWN_POSITION) {
            return message;
        }
        return message + " (tại ký tự thứ " + (position + 1) + ")";
    }
}
