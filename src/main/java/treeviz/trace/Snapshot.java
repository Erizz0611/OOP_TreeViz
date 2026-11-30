package treeviz.trace;

/**
 * Ảnh chụp bất biến của dữ liệu (hiện chỉ có cây) tại một thời điểm trong thuật toán.
 * <p>
 * Mỗi {@link Step} giữ một ảnh chụp, nhờ vậy giao diện có thể lùi về bước trước
 * mà không phải chạy lại thuật toán và không bao giờ chạm vào cây đang thay đổi.
 * <p>
 * Kỹ thuật OOP minh hoạ: lớp trừu tượng, phương thức trừu tượng, trừu tượng hoá.
 */
public abstract class Snapshot {

    /**
     * Mô tả ngắn gọn nội dung ảnh chụp (dùng khi gỡ lỗi).
     *
     * @return chuỗi mô tả tiếng Việt
     */
    public abstract String describe();

    @Override
    public String toString() {
        return describe();
    }
}
