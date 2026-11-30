package treeviz.trace;

/**
 * Bộ ghi bước "không làm gì": dùng khi chỉ cần kết quả thuật toán, không cần mô phỏng
 * (ví dụ bản không ghi bước của insert, delete…). Nhờ có nó, thuật toán không phải kiểm tra {@code recorder != null}.
 * <p>
 * Chỉ cần một đối tượng duy nhất nên constructor là {@code private} và có hằng {@link #INSTANCE}.
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện, thành viên lớp ({@code static final}),
 * constructor {@code private}, mẫu Null Object.
 */
public final class NoOpStepRecorder implements StepRecorder {

    /** Đối tượng dùng chung duy nhất. */
    public static final NoOpStepRecorder INSTANCE = new NoOpStepRecorder();

    private NoOpStepRecorder() {
        // private: bên ngoài không tạo thêm được, chỉ dùng INSTANCE.
    }

    @Override
    public void record(Step step) {
        // Cố ý để trống: bỏ qua mọi bước.
    }
}
