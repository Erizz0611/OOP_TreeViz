package treeviz.trace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Kết quả bất biến của một lần chạy thuật toán gồm tiêu đề, giả mã và các bước.
public class AlgorithmTrace {

    // Tiêu đề hiển thị cho lần chạy thuật toán.
    private final String title;
    // Khoá dùng để tra cứu giả mã tương ứng.
    private final String pseudocodeKey;
    // Danh sách bước mô phỏng chỉ đọc theo thứ tự thực thi.
    private final List<Step> steps;

    // Tạo đối tượng kết quả chạy thuật toán từ tiêu đề, khoá giả mã và danh sách bước.
    // title: tiêu đề hiển thị; pseudocodeKey: khoá tra giả mã; steps: danh sách bước nguồn.
    public AlgorithmTrace(String title, String pseudocodeKey, List<Step> steps) {
        // Gán tiêu đề, khoá giả mã và sao chép phòng thủ danh sách bước.
        this.title = title;
        this.pseudocodeKey = pseudocodeKey;
        this.steps = Collections.unmodifiableList(new ArrayList<Step>(steps));
    }

    // Lấy tiêu đề của lần chạy thuật toán.
    public String getTitle() {
        // Trả về tiêu đề đã lưu.
        return title;
    }

    // Lấy khoá tra cứu giả mã của thuật toán.
    public String getPseudocodeKey() {
        // Trả về khoá giả mã đã lưu.
        return pseudocodeKey;
    }

    // Lấy danh sách tất cả các bước ở dạng chỉ đọc.
    public List<Step> getSteps() {
        // Trả về danh sách bước bất biến.
        return steps;
    }

    // Đếm tổng số bước đã ghi trong lần chạy.
    public int size() {
        // Trả về kích thước danh sách bước.
        return steps.size();
    }

    // Lấy bước mô phỏng tại vị trí chỉ định.
    // index: chỉ số bước cần lấy, đếm từ 0.
    public Step getStep(int index) {
        // Truy xuất phần tử theo chỉ số từ 0.
        return steps.get(index);
    }

    // Lấy bước cuối cùng hoặc null nếu chưa có bước nào.
    public Step getLastStep() {
        // Danh sách rỗng thì không có bước cuối.
        if (steps.isEmpty()) {
            return null;
        }
        // Trả về phần tử ở cuối danh sách.
        return steps.get(steps.size() - 1);
    }
}
