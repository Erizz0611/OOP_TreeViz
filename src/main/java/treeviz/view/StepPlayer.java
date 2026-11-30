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

/**
 * Bộ phát lại một {@link AlgorithmTrace}: giữ chỉ số bước hiện tại, cho tiến/lùi/về đầu/tới cuối và tự chạy
 * bằng {@link Timeline} (mỗi giây một bước nhân với tốc độ 0.25×–4×). Mỗi lần đổi bước, mọi
 * {@link StepPlayerListener} đã đăng ký đều được báo – bộ phát không biết ai đang nghe.
 * <p>
 * Thuật toán đã chạy xong <b>trước</b> khi phát (sinh ra dãy bước), nên giao diện không bao giờ bị treo
 * và lùi bước chỉ là giảm chỉ số.
 * <p>
 * Kỹ thuật OOP minh hoạ: đóng gói trạng thái (chỉ số, tốc độ là {@code private}), mẫu Observer
 * ({@code List<StepPlayerListener>}), lớp vô danh {@code EventHandler<ActionEvent>}, hằng {@code static final}.
 */
public class StepPlayer {

    /** Tốc độ chậm nhất (bước/giây). */
    public static final double MIN_SPEED = 0.25;
    /** Tốc độ nhanh nhất (bước/giây). */
    public static final double MAX_SPEED = 4;

    private final List<StepPlayerListener> listeners = new ArrayList<StepPlayerListener>();
    private final Timeline timeline;
    private AlgorithmTrace trace;
    private int index;
    private double speed = 1;

    /** Tạo bộ phát chưa có dãy bước. */
    public StepPlayer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(1), new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                tick();
            }
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
    }

    /** Đăng ký một đối tượng lắng nghe. */
    public void addListener(StepPlayerListener listener) {
        listeners.add(listener);
    }

    /** Nạp dãy bước mới và đứng ở bước đầu. */
    public void load(AlgorithmTrace newTrace) {
        load(newTrace, false);
    }

    /**
     * Nạp dãy bước mới.
     *
     * @param newTrace dãy bước
     * @param atEnd    {@code true} để đứng ngay ở bước cuối (ví dụ khi chỉ hiện kết quả)
     */
    public void load(AlgorithmTrace newTrace, boolean atEnd) {
        pause();
        this.trace = newTrace;
        this.index = atEnd ? newTrace.size() - 1 : 0;
        fireStepChanged();
    }

    public AlgorithmTrace getTrace() {
        return trace;
    }

    public int getIndex() {
        return index;
    }

    /** @return số bước của dãy hiện tại (0 nếu chưa có) */
    public int size() {
        return trace == null ? 0 : trace.size();
    }

    public boolean isPlaying() {
        return timeline.getStatus() == Animation.Status.RUNNING;
    }

    /** Tiến một bước (nếu chưa ở cuối). */
    public void next() {
        goTo(index + 1);
    }

    /** Lùi một bước (nếu chưa ở đầu). */
    public void previous() {
        goTo(index - 1);
    }

    /** Về bước đầu. */
    public void first() {
        goTo(0);
    }

    /** Tới bước cuối. */
    public void last() {
        goTo(size() - 1);
    }

    /**
     * Nhảy tới bước {@code target}; chỉ số ngoài phạm vi được kẹp về bước đầu/cuối.
     *
     * @param target chỉ số bước (từ 0)
     */
    public void goTo(int target) {
        if (trace == null) {
            return;
        }
        int clamped = Math.max(0, Math.min(size() - 1, target));
        if (clamped == index) {
            return;
        }
        index = clamped;
        fireStepChanged();
    }

    /** Bắt đầu tự chạy (nếu đang ở bước cuối thì chạy lại từ đầu). */
    public void play() {
        if (size() < 2 || isPlaying()) {
            return;
        }
        if (index == size() - 1) {
            first();
        }
        timeline.setRate(speed);
        timeline.play();
        firePlayingChanged();
    }

    /** Dừng tự chạy. */
    public void pause() {
        if (isPlaying()) {
            timeline.stop();
            firePlayingChanged();
        }
    }

    /** Đang chạy thì dừng, đang dừng thì chạy. */
    public void togglePlay() {
        if (isPlaying()) {
            pause();
        } else {
            play();
        }
    }

    public double getSpeed() {
        return speed;
    }

    /**
     * Đặt tốc độ tự chạy, tự giới hạn trong [{@link #MIN_SPEED}, {@link #MAX_SPEED}].
     *
     * @param stepsPerSecond số bước mỗi giây
     */
    public void setSpeed(double stepsPerSecond) {
        speed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, stepsPerSecond));
        timeline.setRate(speed);
    }

    /** Mỗi nhịp của Timeline: tiến một bước, tới cuối thì dừng. */
    private void tick() {
        if (index >= size() - 1) {
            pause();
            return;
        }
        next();
        if (index >= size() - 1) {
            pause();
        }
    }

    private void fireStepChanged() {
        for (StepPlayerListener listener : listeners) {
            listener.stepChanged(trace, index);
        }
    }

    private void firePlayingChanged() {
        boolean playing = isPlaying();
        for (StepPlayerListener listener : listeners) {
            listener.playingChanged(playing);
        }
    }
}
