package treeviz.view;

import treeviz.trace.AlgorithmTrace;

/**
 * Đối tượng muốn biết khi {@link StepPlayer} đổi bước hoặc bắt đầu/dừng tự chạy (vùng vẽ, panel giả mã,
 * nhật ký, thanh điều khiển…). Đăng ký bằng {@link StepPlayer#addListener}.
 * <p>
 * Kỹ thuật OOP minh hoạ: giao diện, mẫu Observer (một bên phát thông báo, nhiều bên lắng nghe mà
 * bên phát không cần biết lớp cụ thể của chúng), đa hình.
 */
public interface StepPlayerListener {

    /**
     * Gọi mỗi khi bước hiện tại thay đổi (kể cả khi nạp dãy bước mới).
     *
     * @param trace dãy bước đang phát
     * @param index chỉ số bước hiện tại (từ 0)
     */
    void stepChanged(AlgorithmTrace trace, int index);

    /**
     * Gọi khi bắt đầu hoặc dừng tự chạy.
     *
     * @param playing {@code true} nếu đang tự chạy
     */
    void playingChanged(boolean playing);
}
