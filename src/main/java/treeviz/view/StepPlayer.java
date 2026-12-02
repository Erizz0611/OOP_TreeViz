package treeviz.view;

import java.util.ArrayList;
import java.util.List;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.util.Duration;
import treeviz.trace.AlgorithmTrace;

// Bộ điều khiển phát lại dãy bước thuật toán và thông báo cho các listener.
public class StepPlayer {

    // Tốc độ phát chậm nhất theo số bước mỗi giây.
    public static final double MIN_SPEED = 0.25;
    // Tốc độ phát nhanh nhất theo số bước mỗi giây.
    public static final double MAX_SPEED = 4;

    // Danh sách các thành phần đăng ký lắng nghe thay đổi bước.
    private final List<StepPlayerListener> listeners = new ArrayList<StepPlayerListener>();
    // Bộ đếm thời gian phục vụ chế độ tự chạy từng bước.
    private final Timeline timeline;
    // Dãy bước thuật toán đang được nạp.
    private AlgorithmTrace trace;
    // Chỉ số bước hiện tại trong dãy bước.
    private int index;
    // Tốc độ tự chạy hiện tại theo số bước mỗi giây.
    private double speed = 1;

    // Tạo bộ phát rỗng và cấu hình nhịp tự chạy mỗi giây một bước.
    public StepPlayer() {
        // Tạo Timeline lặp vô hạn, mỗi nhịp gọi tick để chuyển bước.
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), new EventHandler<ActionEvent>() {
            // Xử lý mỗi nhịp đồng hồ khi đang tự chạy.
            @Override
            public void handle(ActionEvent event) {
                // Tiến sang bước kế tiếp.
                tick();
            }
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
    }

    // Đăng ký một đối tượng lắng nghe sự kiện phát bước.
    public void addListener(StepPlayerListener listener) {
        // Thêm listener vào danh sách thông báo.
        listeners.add(listener);
    }

    // Nạp dãy bước mới và đặt vị trí ở bước đầu tiên.
    public void load(AlgorithmTrace newTrace) {
        // Gọi bản nạp đầy đủ với vị trí bắt đầu ở bước đầu.
        load(newTrace, false);
    }

    // Nạp dãy bước mới, chọn đứng ở bước đầu hoặc bước cuối.
    public void load(AlgorithmTrace newTrace, boolean atEnd) {
        // newTrace: dãy bước mới cần nạp; atEnd: true để đứng ở bước cuối, false ở bước 0.
        pause();
        this.trace = newTrace;
        this.index = atEnd ? newTrace.size() - 1 : 0;
        fireStepChanged();
    }

    // Trả về chỉ số bước hiện tại.
    public int getIndex() {
        // Trả về chỉ số bước đang đứng.
        return index;
    }

    // Trả về tổng số bước của dãy hiện tại, 0 nếu chưa nạp.
    public int size() {
        // Kiểm tra trace rỗng trước khi lấy kích thước.
        return trace == null ? 0 : trace.size();
    }

    // Kiểm tra bộ phát có đang ở chế độ tự chạy không.
    public boolean isPlaying() {
        // So sánh trạng thái hiện tại của Timeline với RUNNING.
        return timeline.getStatus() == Animation.Status.RUNNING;
    }

    // Tiến sang bước kế tiếp nếu chưa ở cuối.
    public void next() {
        // Nhảy tới chỉ số hiện tại cộng 1.
        goTo(index + 1);
    }

    // Lùi về bước trước đó nếu chưa ở đầu.
    public void previous() {
        // Nhảy tới chỉ số hiện tại trừ 1.
        goTo(index - 1);
    }

    // Quay về bước đầu tiên của dãy bước.
    public void first() {
        // Nhảy tới chỉ số 0.
        goTo(0);
    }

    // Chuyển tới bước cuối cùng của dãy bước.
    public void last() {
        // Nhảy tới chỉ số cuối.
        goTo(size() - 1);
    }

    // Chuyển tới bước đích, tự kẹp chỉ số vào phạm vi hợp lệ.
    public void goTo(int target) {
        // Bỏ qua nếu chưa có dãy bước.
        if (trace == null) {
            return;
        }
        // clamped: chỉ số bước sau khi kẹp target vào đoạn hợp lệ [0, size() - 1].
        int clamped = Math.max(0, Math.min(size() - 1, target));
        if (clamped == index) {
            return;
        }
        // Cập nhật chỉ số bước và thông báo cho các listener.
        index = clamped;
        fireStepChanged();
    }

    // Bắt đầu tự chạy từ bước hiện tại hoặc chạy lại từ đầu nếu đang ở cuối.
    public void play() {
        // Không chạy nếu ít hơn 2 bước hoặc đang chạy sẵn.
        if (size() < 2 || isPlaying()) {
            return;
        }
        // Nếu đang ở bước cuối thì quay về đầu trước khi chạy.
        if (index == size() - 1) {
            first();
        }
        // Áp dụng tốc độ, bật Timeline và báo đổi trạng thái chạy.
        timeline.setRate(speed);
        timeline.play();
        firePlayingChanged();
    }

    // Dừng chế độ tự chạy nếu đang hoạt động.
    public void pause() {
        // Dừng Timeline và báo listener khi đang ở trạng thái chạy.
        if (isPlaying()) {
            timeline.stop();
            firePlayingChanged();
        }
    }

    // Chuyển đổi qua lại giữa trạng thái đang chạy và tạm dừng.
    public void togglePlay() {
        // Đang chạy thì dừng, ngược lại thì bắt đầu chạy.
        if (isPlaying()) {
            pause();
        } else {
            play();
        }
    }

    // Cập nhật tốc độ tự chạy, giới hạn trong khoảng cho phép.
    public void setSpeed(double stepsPerSecond) {
        // stepsPerSecond: tốc độ mong muốn (số bước/giây), được kẹp trong [MIN_SPEED, MAX_SPEED].
        speed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, stepsPerSecond));
        timeline.setRate(speed);
    }

    // Xử lý một nhịp tự chạy: tiến một bước và tự dừng khi chạm bước cuối.
    private void tick() {
        // Đã ở bước cuối thì dừng ngay.
        if (index >= size() - 1) {
            pause();
            return;
        }
        // Tiến một bước và dừng lại nếu vừa tới bước cuối.
        next();
        if (index >= size() - 1) {
            pause();
        }
    }

    // Thông báo bước hiện tại mới tới toàn bộ listener.
    private void fireStepChanged() {
        // listener: từng thành phần giao diện đã đăng ký nhận thông báo đổi bước.
        for (StepPlayerListener listener : listeners) {
            listener.stepChanged(trace, index);
        }
    }

    // Thông báo trạng thái tự chạy mới tới toàn bộ listener.
    private void firePlayingChanged() {
        // playing: trạng thái hiện tại của Timeline (true nếu đang tự chạy).
        boolean playing = isPlaying();
        for (StepPlayerListener listener : listeners) {
            listener.playingChanged(playing);
        }
    }
}
