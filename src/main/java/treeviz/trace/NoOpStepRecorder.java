package treeviz.trace;

// Bộ ghi bước rỗng dùng khi chạy thuật toán mà không cần lưu lịch sử.
public final class NoOpStepRecorder implements StepRecorder {

    // Thực thể dùng chung duy nhất tránh tạo lại nhiều lần.
    public static final NoOpStepRecorder INSTANCE = new NoOpStepRecorder();

    // Ngăn bên ngoài khởi tạo trực tiếp để buộc dùng INSTANCE.
    private NoOpStepRecorder() {
        // Không cần khởi tạo trạng thái nào.
    }

    // Bỏ qua bước mô phỏng nhận vào mà không lưu lại.
    @Override
    public void record(Step step) {
        // Cố ý để trống để bỏ qua mọi bước.
    }
}
