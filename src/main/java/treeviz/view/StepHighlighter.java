package treeviz.view;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import treeviz.trace.AlgorithmTrace;
import treeviz.trace.Step;
import treeviz.trace.StepType;

/**
 * Suy ra trạng thái hiển thị của từng nút tại bước thứ {@code index} của một {@link AlgorithmTrace}:
 * <ul>
 *   <li>nút được tô sáng ở các bước <b>trước</b> → {@link NodeState#PASSED} (đã đi qua);</li>
 *   <li>nút được tô sáng ở bước {@code OUTPUT}/{@code FOUND}/{@code INSERT} → {@link NodeState#DONE};</li>
 *   <li>nút được tô sáng ở bước {@code CASE} của thao tác xoá → {@link NodeState#DOOMED} (sắp xoá);</li>
 *   <li>nút được tô sáng ở bước hiện tại → {@link NodeState#CURRENT} (trừ bước tìm thấy/vừa chèn).</li>
 * </ul>
 * Không cần JavaFX nên kiểm thử được bằng JUnit.
 * <p>
 * Kỹ thuật OOP minh hoạ: lớp tiện ích {@code final}, phương thức tĩnh, {@code LinkedHashMap},
 * cấu trúc rẽ nhánh {@code switch}–{@code case} trên enum.
 */
public final class StepHighlighter {

    private StepHighlighter() {
        // Lớp tiện ích: không cho tạo đối tượng.
    }

    /**
     * Tính trạng thái các nút tại một bước.
     *
     * @param trace dãy bước
     * @param index chỉ số bước (từ 0)
     * @return bảng id nút → trạng thái (nút không có trong bảng là {@link NodeState#NORMAL})
     */
    public static Map<Integer, NodeState> compute(AlgorithmTrace trace, int index) {
        Map<Integer, NodeState> states = new LinkedHashMap<Integer, NodeState>();
        boolean deleting = isDeleteTrace(trace);
        for (int i = 0; i <= index && i < trace.size(); i++) {
            Step step = trace.getStep(i);
            NodeState state = stateOf(step, i == index, deleting);
            for (Integer id : step.getHighlightIds()) {
                states.put(id, state.stronger(states.get(id)));
            }
        }
        return states;
    }

    /**
     * Thứ tự lần đầu mỗi nút được tô sáng, tính tới bước {@code index} – dùng để vẽ “đường đi”.
     *
     * @param trace dãy bước
     * @param index chỉ số bước (từ 0)
     * @return id các nút theo thứ tự gặp lần đầu
     */
    public static List<Integer> visitOrder(AlgorithmTrace trace, int index) {
        List<Integer> order = new ArrayList<Integer>();
        for (int i = 0; i <= index && i < trace.size(); i++) {
            for (Integer id : trace.getStep(i).getHighlightIds()) {
                if (!order.contains(id)) {
                    order.add(id);
                }
            }
        }
        return order;
    }

    /** Trạng thái mà một bước gán cho các nút nó tô sáng. */
    private static NodeState stateOf(Step step, boolean isCurrent, boolean deleting) {
        StepType type = step.getType();
        switch (type) {
            case OUTPUT:
            case FOUND:
            case INSERT:
                return isCurrent && type == StepType.OUTPUT ? NodeState.CURRENT : NodeState.DONE;
            case CASE:
                if (deleting) {
                    return NodeState.DOOMED;
                }
                break;
            default:
                break;
        }
        return isCurrent ? NodeState.CURRENT : NodeState.PASSED;
    }

    /** Dãy bước có phải của thao tác xoá không (dựa vào khoá giả mã). */
    private static boolean isDeleteTrace(AlgorithmTrace trace) {
        String key = trace.getPseudocodeKey();
        return key != null && key.endsWith("_DELETE");
    }
}
