package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kết quả một lần chạy thuật toán có ghi bước: tiêu đề, khoá giả mã và danh sách bước.
 * Giao diện chỉ đọc đối tượng này để phát lại (tiến/lùi/tự chạy).
 * <p>
 * Kỹ thuật OOP minh hoạ: đóng gói, che giấu dữ liệu (trả danh sách không sửa được).
 */
public class AlgorithmTrace {

    private final String title;
    private final String pseudocodeKey;
    private final List<Step> steps;

    /**
     * @param title         tiêu đề lần chạy
     * @param pseudocodeKey khoá tra giả mã
     * @param steps         danh sách bước (được sao chép)
     */
    public AlgorithmTrace(String title, String pseudocodeKey, List<Step> steps) {
        this.title = title;
        this.pseudocodeKey = pseudocodeKey;
        this.steps = Collections.unmodifiableList(new ArrayList<Step>(steps));
    }

    public String getTitle() {
        return title;
    }

    public String getPseudocodeKey() {
        return pseudocodeKey;
    }

    /** @return danh sách bước (chỉ đọc: gọi {@code add/remove} sẽ ném ngoại lệ) */
    public List<Step> getSteps() {
        return steps;
    }

    /** @return số bước */
    public int size() {
        return steps.size();
    }

    /**
     * @param index chỉ số bước, từ 0
     * @return bước tương ứng
     */
    public Step getStep(int index) {
        return steps.get(index);
    }

    /** @return bước cuối cùng, hoặc {@code null} nếu không có bước nào */
    public Step getLastStep() {
        if (steps.isEmpty()) {
            return null;
        }
        return steps.get(steps.size() - 1);
    }
}
