package treeviz.algorithm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Lưu kết quả kiểm tra một tính chất phân loại của cây nhị phân.
public class ClassificationResult {

    // Cờ cho biết cây có thoả tính chất hay không.
    private final boolean satisfied;
    // Lời giải thích kết quả kiểm tra bằng tiếng Việt.
    private final String explanation;
    // Danh sách chỉ đọc chứa id các nút vi phạm.
    private final List<Integer> violatingIds;

    // Tạo đối tượng kết quả phân loại với bản sao danh sách nút vi phạm.
    public ClassificationResult(boolean satisfied, String explanation, List<Integer> violatingIds) {
        // Gán trạng thái, giải thích và khoá danh sách id vi phạm.
        this.satisfied = satisfied;
        this.explanation = explanation;
        this.violatingIds = Collections.unmodifiableList(new ArrayList<Integer>(violatingIds));
    }

    // Trả về true nếu cây thoả tính chất được kiểm tra.
    public boolean isSatisfied() {
        // Trả về cờ trạng thái thoả mãn.
        return satisfied;
    }

    // Lấy lời giải thích chi tiết kết quả kiểm tra.
    public String getExplanation() {
        // Trả về chuỗi giải thích.
        return explanation;
    }

    // Lấy danh sách id các nút vi phạm (rỗng nếu cây thoả).
    public List<Integer> getViolatingIds() {
        // Trả về danh sách chỉ đọc các id vi phạm.
        return violatingIds;
    }

    // Định dạng kết quả kiểm tra thành chuỗi ngắn gọn.
    @Override
    public String toString() {
        // Ghép trạng thái Có/Không với lời giải thích.
        return (satisfied ? "Có" : "Không") + " – " + explanation;
    }
}