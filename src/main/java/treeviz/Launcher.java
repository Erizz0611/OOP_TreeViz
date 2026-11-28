package treeviz;

import javafx.application.Application;

/**
 * Điểm vào của chương trình: phương thức {@code main} chỉ gọi {@link Application#launch}.
 * <p>
 * Tách riêng lớp này (không kế thừa {@code Application}) để chạy được JavaFX
 * khi dự án không khai báo module ({@code module-info.java}).
 * <p>
 * Kỹ thuật OOP minh hoạ: lớp, phương thức tĩnh {@code main}.
 */
public class Launcher {

    /**
     * Khởi động ứng dụng JavaFX.
     *
     * @param args tham số dòng lệnh (không dùng)
     */
    public static void main(String[] args) {
        Application.launch(TreeVizApp.class, args);
    }
}
