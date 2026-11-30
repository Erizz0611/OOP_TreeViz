package treeviz.trace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Một bước mô phỏng (bất biến): loại bước, thông điệp tiếng Việt, số dòng giả mã đang chạy,
 * các nút được tô sáng, ảnh chụp dữ liệu và dãy kết quả tích luỹ tới thời điểm đó.
 * <p>
 * Kỹ thuật OOP minh hoạ: constructor nạp chồng, gọi constructor khác bằng {@code this(...)},
 * đối tượng bất biến, kết hợp với {@link Snapshot}.
 */
public class Step {

    /** Số dòng giả mã khi bước không gắn với dòng nào. */
    public static final int NO_LINE = 0;

    private final StepType type;
    private final String message;
    private final int pseudoLine;
    private final Set<Integer> highlightIds;
    private final Snapshot snapshot;
    private final List<String> output;

    /**
     * Constructor đầy đủ; mọi constructor khác đều gọi về đây.
     *
     * @param type         loại bước
     * @param message      thông điệp tiếng Việt
     * @param pseudoLine   dòng giả mã đang chạy (đánh số từ 1), {@link #NO_LINE} nếu không có
     * @param highlightIds id các nút cần tô sáng
     * @param snapshot     ảnh chụp dữ liệu (có thể {@code null})
     * @param output       dãy kết quả tích luỹ (ví dụ thứ tự duyệt)
     */
    public Step(StepType type, String message, int pseudoLine, Collection<Integer> highlightIds,
                Snapshot snapshot, List<String> output) {
        this.type = type;
        this.message = message;
        this.pseudoLine = pseudoLine;
        this.highlightIds = Collections.unmodifiableSet(new LinkedHashSet<Integer>(highlightIds));
        this.snapshot = snapshot;
        this.output = Collections.unmodifiableList(new ArrayList<String>(output));
    }

    /** Bước có tô sáng nhưng chưa có dãy kết quả. */
    public Step(StepType type, String message, int pseudoLine, Collection<Integer> highlightIds,
                Snapshot snapshot) {
        this(type, message, pseudoLine, highlightIds, snapshot, new ArrayList<String>());
    }

    /** Bước không tô sáng nút nào. */
    public Step(StepType type, String message, int pseudoLine, Snapshot snapshot) {
        this(type, message, pseudoLine, new ArrayList<Integer>(), snapshot);
    }

    /** Bước chỉ có thông điệp (không ảnh chụp, không dòng giả mã). */
    public Step(StepType type, String message) {
        this(type, message, NO_LINE, null);
    }

    public StepType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public int getPseudoLine() {
        return pseudoLine;
    }

    /** @return tập id được tô sáng (chỉ đọc) */
    public Set<Integer> getHighlightIds() {
        return highlightIds;
    }

    public Snapshot getSnapshot() {
        return snapshot;
    }

    /** @return dãy kết quả tích luỹ (chỉ đọc) */
    public List<String> getOutput() {
        return output;
    }

    @Override
    public String toString() {
        return type + ": " + message;
    }
}
