package treeviz.trace;

// Giao diện tiếp nhận từng bước mô phỏng do thuật toán phát ra.
public interface StepRecorder {

    // Ghi nhận một bước vừa xảy ra trong quá trình chạy thuật toán.
    void record(Step step);
}
