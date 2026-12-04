package treeviz.view;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import treeviz.trace.AlgorithmTrace;
import treeviz.trace.NodeSnapshot;
import treeviz.trace.Step;
import treeviz.trace.StepType;
import treeviz.trace.Snapshot;
import treeviz.trace.TreeSnapshot;

// Suy ra trạng thái tô màu và thứ tự thăm nút tại một bước bất kỳ.
public final class StepHighlighter {

    // Chặn khởi tạo đối tượng cho lớp tiện ích.
    private StepHighlighter() {
        // Không cần khởi tạo gì.
    }

    // Tính bảng trạng thái hiển thị của từng nút tới bước hiện tại.
    public static Map<Integer, NodeState> compute(AlgorithmTrace trace, int index) {
        // states: bảng ánh xạ id nút sang trạng thái tô màu mạnh nhất tính tới bước index.
        Map<Integer, NodeState> states = new LinkedHashMap<Integer, NodeState>();
        // deleting: cờ cho biết dãy bước hiện tại có phải thao tác xoá không.
        boolean deleting = isDeleteTrace(trace);
        // Quét từ bước đầu tới bước hiện tại và giữ trạng thái mạnh hơn cho mỗi nút.
        // i: chỉ số bước đang duyệt; step: bước thứ i; state: trạng thái bước i gán cho nút.
        for (int i = 0; i <= index && i < trace.size(); i++) {
            Step step = trace.getStep(i);
            NodeState state = stateOf(trace, i, i == index, deleting);
            // id: mã định danh của từng nút được tô sáng trong bước step.
            for (Integer id : step.getHighlightIds()) {
                states.put(id, state.stronger(states.get(id)));
            }
        }
        return states;
    }

    // Trả về danh sách id nút theo thứ tự được tô sáng lần đầu tới bước hiện tại.
    public static List<Integer> visitOrder(AlgorithmTrace trace, int index) {
        // order: danh sách id nút theo thứ tự được tô sáng lần đầu, không trùng lặp.
        List<Integer> order = new ArrayList<Integer>();
        // Gom các id được tô sáng qua từng bước từ đầu tới bước hiện tại.
        // i: chỉ số bước đang quét; id: mã nút được tô sáng ở bước i.
        for (int i = 0; i <= index && i < trace.size(); i++) {
            for (Integer id : trace.getStep(i).getHighlightIds()) {
                if (!order.contains(id)) {
                    order.add(id);
                }
            }
        }
        return order;
    }

    // Xác định trạng thái mà một bước gán cho các nút được tô sáng.
    private static NodeState stateOf(AlgorithmTrace trace, int stepIndex, boolean isCurrent, boolean deleting) {
        // type: loại bước của step dùng để quyết định trạng thái màu tương ứng.
        Step step = trace.getStep(stepIndex);
        StepType type = step.getType();
        switch (type) {
            // Nút ở bước hiện tại luôn có vòng sáng; bước cũ đã hoàn tất.
            case OUTPUT:
            case FOUND:
            case INSERT:
                return isCurrent ? NodeState.CURRENT : NodeState.DONE;
            case CASE:
                // CASE chỉ làm nổi bật nút đang xét; không suy diễn mọi CASE là nút bị xoá.
                break;
            default:
                break;
        }
        // Các bước còn lại: bước hiện tại là đang xét, bước cũ là đã đi qua.
        return isCurrent ? NodeState.CURRENT : NodeState.PASSED;
    }

    // Kiểm tra dãy bước có phải thao tác xoá dựa vào khoá giả mã.
    private static boolean isDeleteTrace(AlgorithmTrace trace) {
        // key: khoá định danh bộ giả mã của dãy bước (ví dụ kết thúc bằng "_DELETE").
        String key = trace.getPseudocodeKey();
        return key != null && key.endsWith("_DELETE");
    }
}
