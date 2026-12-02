package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Bộ ghi bước lưu toàn bộ tiến trình thuật toán vào danh sách để phát lại.
public class ListStepRecorder implements StepRecorder {

    // Danh sách lưu các bước theo đúng thứ tự ghi nhận.
    private final List<Step> steps = new ArrayList<Step>();

    // Thêm một bước mô phỏng mới vào cuối danh sách.
    // step: bước mô phỏng vừa được thuật toán tạo ra.
    @Override
    public void record(Step step) {
        // Lưu bước vừa nhận vào bộ nhớ đệm.
        steps.add(step);
    }

    // Lấy danh sách các bước đã ghi ở dạng chỉ đọc.
    public List<Step> getSteps() {
        // Bọc danh sách để ngăn bên ngoài thay đổi trực tiếp.
        return Collections.unmodifiableList(steps);
    }

    // Đếm số lượng bước hiện đã ghi nhận.
    public int size() {
        // Trả về kích thước danh sách bước.
        return steps.size();
    }

    // Xoá toàn bộ bước đã ghi để tái sử dụng bộ ghi.
    public void clear() {
        // Làm rỗng danh sách bước hiện tại.
        steps.clear();
    }

    // Đóng gói các bước đã ghi thành đối tượng AlgorithmTrace bất biến.
    // title: tiêu đề hiển thị của lần chạy; pseudocodeKey: khoá tra giả mã tương ứng.
    public AlgorithmTrace toTrace(String title, String pseudocodeKey) {
        // Khởi tạo đối tượng kết quả chứa bản sao danh sách bước.
        return new AlgorithmTrace(title, pseudocodeKey, steps);
    }
}
