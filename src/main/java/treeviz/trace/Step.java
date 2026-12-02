package treeviz.trace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// Bước mô phỏng bất biến lưu trạng thái cây, thông điệp và dòng giả mã.
public class Step {

    // Hằng đánh dấu bước không gắn với dòng giả mã nào.
    public static final int NO_LINE = 0;

    // Loại hành động của bước mô phỏng.
    private final StepType type;
    // Thông điệp giải thích bước đang diễn ra.
    private final String message;
    // Số thứ tự dòng giả mã đang chạy (từ 1) hoặc NO_LINE.
    private final int pseudoLine;
    // Tập chỉ đọc chứa id các nút cần tô sáng.
    private final Set<Integer> highlightIds;
    // Ảnh chụp trạng thái dữ liệu tại bước này.
    private final Snapshot snapshot;
    // Danh sách chỉ đọc chứa kết quả tích luỹ tới bước này.
    private final List<String> output;

    // Tạo bước mô phỏng đầy đủ mọi thông tin và khoá các tập hợp chỉ đọc.
    // pseudoLine: số dòng giả mã đang chạy (NO_LINE nếu không gắn); highlightIds: tập id nút tô sáng; output: kết quả tích luỹ.
    public Step(StepType type, String message, int pseudoLine, Collection<Integer> highlightIds,
                Snapshot snapshot, List<String> output) {
        // Gán thông tin cơ bản và sao chép phòng thủ tập tô sáng, danh sách kết quả.
        this.type = type;
        this.message = message;
        this.pseudoLine = pseudoLine;
        this.highlightIds = Collections.unmodifiableSet(new LinkedHashSet<Integer>(highlightIds));
        this.snapshot = snapshot;
        this.output = Collections.unmodifiableList(new ArrayList<String>(output));
    }

    // Tạo bước có tô sáng nút nhưng chưa có dãy kết quả đầu ra.
    public Step(StepType type, String message, int pseudoLine, Collection<Integer> highlightIds,
                Snapshot snapshot) {
        // Uỷ quyền cho constructor đầy đủ với danh sách kết quả rỗng.
        this(type, message, pseudoLine, highlightIds, snapshot, new ArrayList<String>());
    }

    // Tạo bước có ảnh chụp nhưng không tô sáng nút nào.
    public Step(StepType type, String message, int pseudoLine, Snapshot snapshot) {
        // Uỷ quyền với tập id tô sáng rỗng.
        this(type, message, pseudoLine, new ArrayList<Integer>(), snapshot);
    }

    // Tạo bước chỉ chứa loại và thông điệp, không kèm dòng giả mã hay ảnh chụp.
    public Step(StepType type, String message) {
        // Uỷ quyền với dòng giả mã NO_LINE và ảnh chụp null.
        this(type, message, NO_LINE, null);
    }

    // Lấy loại hành động của bước.
    public StepType getType() {
        // Trả về loại bước đã lưu.
        return type;
    }

    // Lấy thông điệp mô tả của bước.
    public String getMessage() {
        // Trả về chuỗi thông điệp.
        return message;
    }

    // Lấy số dòng giả mã tương ứng với bước.
    public int getPseudoLine() {
        // Trả về số dòng giả mã hoặc NO_LINE.
        return pseudoLine;
    }

    // Lấy tập id các nút cần tô sáng ở dạng chỉ đọc.
    public Set<Integer> getHighlightIds() {
        // Trả về tập id tô sáng bất biến.
        return highlightIds;
    }

    // Lấy ảnh chụp dữ liệu gắn với bước.
    public Snapshot getSnapshot() {
        // Trả về ảnh chụp hoặc null nếu không có.
        return snapshot;
    }

    // Lấy danh sách kết quả tích luỹ ở dạng chỉ đọc.
    public List<String> getOutput() {
        // Trả về danh sách kết quả bất biến.
        return output;
    }

    // Trả về chuỗi tóm tắt gồm loại bước và thông điệp.
    @Override
    public String toString() {
        // Ghép tên loại bước và nội dung thông điệp.
        return type + ": " + message;
    }
}
