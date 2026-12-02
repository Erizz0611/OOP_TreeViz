package treeviz.view;

import treeviz.trace.AlgorithmTrace;

// Giao diện lắng nghe sự kiện đổi bước và đổi trạng thái chạy từ StepPlayer.
public interface StepPlayerListener {

    // Được gọi mỗi khi bước hiện tại thay đổi hoặc khi nạp dãy bước mới.
    void stepChanged(AlgorithmTrace trace, int index);

    // Được gọi khi bộ phát bắt đầu hoặc dừng chế độ tự chạy.
    void playingChanged(boolean playing);
}
