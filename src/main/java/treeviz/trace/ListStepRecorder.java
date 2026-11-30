package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bộ ghi bước lưu mọi bước vào một {@code ArrayList}, sau đó đóng gói thành
 * {@link AlgorithmTrace} để giao diện phát lại.
 * <p>
 * Kỹ thuật OOP minh hoạ: thực thi giao diện ({@code implements}), ghi đè, hợp thành (chứa danh sách).
 */
public class ListStepRecorder implements StepRecorder {

    private final List<Step> steps = new ArrayList<Step>();

    @Override
    public void record(Step step) {
        steps.add(step);
    }

    /** @return các bước đã ghi (chỉ đọc) */
    public List<Step> getSteps() {
        return Collections.unmodifiableList(steps);
    }

    /** @return số bước đã ghi */
    public int size() {
        return steps.size();
    }

    /** Xoá hết các bước đã ghi để dùng lại bộ ghi. */
    public void clear() {
        steps.clear();
    }

    /**
     * Đóng gói các bước đã ghi thành một lần chạy thuật toán.
     *
     * @param title         tên lần chạy (ví dụ "Chèn 32")
     * @param pseudocodeKey khoá tra giả mã tương ứng
     * @return đối tượng {@link AlgorithmTrace} mới (chứa bản sao danh sách bước)
     */
    public AlgorithmTrace toTrace(String title, String pseudocodeKey) {
        return new AlgorithmTrace(title, pseudocodeKey, steps);
    }
}
