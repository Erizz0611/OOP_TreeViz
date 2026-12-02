package treeviz;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import treeviz.view.WorkspaceWindow;
import treeviz.view.Theme;

// Ứng dụng JavaFX chính tạo cửa sổ làm việc và quản lý vòng đời.
public class TreeVizApp extends Application {

    // Chiều rộng mặc định của cửa sổ (px).
    private static final double WIDTH = 1280;
    // Chiều cao mặc định của cửa sổ (px).
    private static final double HEIGHT = 760;

    // Cửa sổ giao diện chính của ứng dụng.
    private WorkspaceWindow window;

    // Chuẩn bị tài nguyên trước khi dựng giao diện.
    @Override
    public void init() {
        // Để trống vì ứng dụng không cần nạp tài nguyên trước.
    }

    // Khởi tạo cửa sổ chính, gắn cảnh và hiển thị lên màn hình.
    @Override
    public void start(Stage stage) {
        // Tạo giao diện gốc và cấu hình kích thước, màu nền.
        // stage: cửa sổ chính của ứng dụng do JavaFX truyền vào.
        window = new WorkspaceWindow();
        // scene: khung cảnh JavaFX bọc nút gốc của window với kích thước mặc định.
        Scene scene = new Scene(window.getRoot(), WIDTH, HEIGHT);
        scene.setFill(Theme.GROUND);
        // Thiết lập tiêu đề, kích thước tối thiểu rồi hiện cửa sổ.
        stage.setTitle("TreeViz – Mô phỏng cấu trúc cây");
        stage.setMinWidth(WIDTH);
        stage.setMinHeight(HEIGHT);
        stage.setScene(scene);
        stage.show();
    }

    // Dọn tài nguyên và dừng bộ hẹn giờ khi đóng ứng dụng.
    @Override
    public void stop() {
        // Chỉ gọi dọn dẹp nếu cửa sổ đã được khởi tạo.
        if (window != null) {
            window.shutdown();
        }
    }
}
