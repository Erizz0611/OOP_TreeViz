package treeviz.trace;

/**
 * Nơi thuật toán gửi từng bước mô phỏng tới.
 * <p>
 * Thuật toán chỉ biết "có ai đó nhận bước", không cần biết bước được lưu lại
 * ({@link ListStepRecorder}) hay bị bỏ qua ({@link NoOpStepRecorder}).
 * <p>
 * Kỹ thuật OOP minh hoạ: giao diện (interface), trừu tượng hoá, đa hình.
 */
public interface StepRecorder {

    /**
     * Ghi nhận một bước.
     *
     * @param step bước vừa xảy ra
     */
    void record(Step step);
}
