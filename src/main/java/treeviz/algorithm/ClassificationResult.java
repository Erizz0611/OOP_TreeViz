package treeviz.algorithm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Kết quả kiểm tra một tính chất của cây nhị phân (đầy đủ / hoàn chỉnh / cân đối):
 * có thoả không, lời giải thích tiếng Việt, và id các nút vi phạm (để tô sáng trên hình).
 */
public class ClassificationResult {

    private final boolean satisfied;
    private final String explanation;
    private final List<Integer> violatingIds;

    /** @param violatingIds id các nút vi phạm (được sao chép) */
    public ClassificationResult(boolean satisfied, String explanation, List<Integer> violatingIds) {
        this.satisfied = satisfied;
        this.explanation = explanation;
        this.violatingIds = Collections.unmodifiableList(new ArrayList<Integer>(violatingIds));
    }

    public boolean isSatisfied() {
        return satisfied;
    }

    public String getExplanation() {
        return explanation;
    }

    /** @return id các nút vi phạm (chỉ đọc; rỗng nếu thoả) */
    public List<Integer> getViolatingIds() {
        return violatingIds;
    }

    @Override
    public String toString() {
        return (satisfied ? "Có" : "Không") + " – " + explanation;
    }
}