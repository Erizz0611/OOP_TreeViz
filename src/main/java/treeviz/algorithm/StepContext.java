package treeviz.algorithm;

import java.util.ArrayList;
import java.util.List;

import treeviz.trace.Step;
import treeviz.trace.StepRecorder;
import treeviz.trace.StepType;
import treeviz.trace.TreeSnapshot;

/**
 * Trạng thái của <b>một lần</b> chạy thuật toán trên cây (duyệt, tính chiều cao/độ sâu): bộ ghi bước, ảnh chụp cây
 * và dãy kết quả tích luỹ.
 * <p>
 * Mỗi lần gọi {@code traverse(...)} tạo một đối tượng mới, nhờ vậy bản thân các đối tượng
 * duyệt cây không giữ trạng thái và dùng lại được nhiều lần.
 */
class StepContext {

    private final StepRecorder recorder;
    private final TreeSnapshot snapshot;
    private final List<String> output = new ArrayList<String>();

    StepContext(StepRecorder recorder, TreeSnapshot snapshot) {
        this.recorder = recorder;
        this.snapshot = snapshot;
    }

    /** Ghi một bước "đang xét nút" (chưa đưa ra). */
    void visit(int nodeId, String message, int line) {
        record(StepType.VISIT, nodeId, message, line);
    }

    /** Đưa nhãn vào dãy kết quả và ghi bước {@link StepType#OUTPUT}. */
    void emit(int nodeId, String label, int line) {
        output.add(label);
        record(StepType.OUTPUT, nodeId, "Đưa ra " + label, line);
    }

    /** Thêm nhãn vào dãy kết quả mà không ghi bước (bước do nơi gọi tự ghi). */
    void append(String label) {
        output.add(label);
    }

    /** Ghi một bước bất kỳ, tô sáng một nút (không tô nếu {@code nodeId < 0}). */
    void record(StepType type, int nodeId, String message, int line) {
        List<Integer> highlight = new ArrayList<Integer>();
        if (nodeId >= 0) {
            highlight.add(nodeId);
        }
        recorder.record(new Step(type, message, line, highlight, snapshot, output));
    }

    List<String> getOutput() {
        return output;
    }
}