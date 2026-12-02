package treeviz.trace;

// Lớp trừu tượng đại diện ảnh chụp bất biến dữ liệu tại một bước mô phỏng.
public abstract class Snapshot {

    // Trả về chuỗi mô tả ngắn gọn nội dung ảnh chụp.
    public abstract String describe();

    // Chuyển ảnh chụp thành chuỗi bằng cách gọi describe.
    @Override
    public String toString() {
        // Uỷ quyền mô tả chuỗi cho lớp con.
        return describe();
    }
}
