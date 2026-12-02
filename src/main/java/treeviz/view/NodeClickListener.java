package treeviz.view;

// Giao diện lắng nghe sự kiện nhấp chuột vào một nút trên vùng vẽ cây.
public interface NodeClickListener {

    // Nhận thông báo khi người dùng nhấp vào nút có id tương ứng.
    void nodeClicked(int nodeId);
}
