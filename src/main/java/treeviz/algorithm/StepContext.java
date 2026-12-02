package treeviz.algorithm;

import java.util.ArrayList;
import java.util.List;

import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;
import treeviz.trace.TreeSnapshot;

// Giữ trạng thái của một lần chạy thuật toán duyệt hoặc đo cây.
class StepContext {

    // Bộ ghi các bước thực thi thuật toán.
    private final StepRecorder recorder;
    // Ảnh chụp cấu trúc cây dùng chung cho các bước ghi lại.
    private final TreeSnapshot snapshot;
    // Dãy nhãn kết quả tích luỹ dần trong quá trình chạy.
    private final List<String> output = new ArrayList<String>();

    // Tạo ngữ cảnh ghi bước mới từ bộ ghi và ảnh chụp cây.
    StepContext(StepRecorder recorder, TreeSnapshot snapshot) {
        // Lưu bộ ghi bước và ảnh chụp cây.
        this.recorder = recorder;
        this.snapshot = snapshot;
    }

    // Ghi một bước đang xét nút mà chưa đưa nhãn ra kết quả.
    void visit(int nodeId, String message, int line) {
        // Ghi bước loại VISIT tại dòng giả mã tương ứng.
        record(StepType.VISIT, nodeId, message, line);
    }

    // Thêm nhãn vào kết quả và ghi bước OUTPUT cho nút hiện tại.
    void emit(int nodeId, String label, int line) {
        // Bổ sung nhãn vào dãy kết quả rồi ghi bước OUTPUT.
        output.add(label);
        record(StepType.OUTPUT, nodeId, "Đưa ra " + label, line);
    }

    // Thêm nhãn vào dãy kết quả mà không tự ghi bước mới.
    void append(String label) {
        // Đưa nhãn vào cuối danh sách kết quả tích luỹ.
        output.add(label);
    }

    // Ghi một bước bất kỳ và tô sáng nút nếu nodeId không âm.
    // nodeId: id nút cần tô sáng (truyền -1 nếu không tô nút nào); line: số dòng giả mã (hoặc Step.NO_LINE).
    void record(StepType type, int nodeId, String message, int line) {
        // highlight: danh sách chứa tối đa một id nút cần tô sáng cho bước này.
        List<Integer> highlight = new ArrayList<Integer>();
        if (nodeId >= 0) {
            highlight.add(nodeId);
        }
        // Gửi bước mới kèm ảnh chụp và kết quả hiện tại vào bộ ghi.
        recorder.record(new Step(type, message, line, highlight, snapshot, output));
    }

    // Lấy danh sách nhãn kết quả đang tích luỹ.
    List<String> getOutput() {
        // Trả về danh sách kết quả hiện tại.
        return output;
    }
}