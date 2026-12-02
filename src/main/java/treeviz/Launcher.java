package treeviz;

import javafx.application.Application;

// Điểm vào khởi chạy ứng dụng JavaFX khi không dùng module-info.
public class Launcher {

    // Khởi động ứng dụng JavaFX bằng lớp TreeVizApp.
    public static void main(String[] args) {
        // Gọi JavaFX khởi tạo và chạy ứng dụng.
        Application.launch(TreeVizApp.class, args);
    }
}
