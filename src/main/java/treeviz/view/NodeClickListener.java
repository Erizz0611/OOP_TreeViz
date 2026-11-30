package treeviz.view;

/**
 * Nhận thông báo khi người dùng nhấp chuột vào một nút trên hình vẽ cây.
 * {@link TreeCanvasView} gọi phương thức này; {@link WorkspaceWindow} chuyển tiếp cho công cụ ({@link TreeTool}) đang chọn.
 * <p>
 * Kỹ thuật OOP minh hoạ: giao diện một phương thức (gọi lại – callback), mẫu Observer đơn giản.
 */
public interface NodeClickListener {

    /**
     * @param nodeId id của nút vừa được nhấp
     */
    void nodeClicked(int nodeId);
}
