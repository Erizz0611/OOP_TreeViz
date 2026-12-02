package treeviz.util;

import treeviz.exception.InvalidInputException;

// Bộ đọc chuỗi từng ký tự kèm vị trí phục vụ phân tích cú pháp cây.
class TextScanner {

    // Ký tự đánh dấu đã đọc đến cuối chuỗi.
    static final char END = '\0';

    // Tập ký tự phép toán được chấp nhận làm nhãn nút.
    private static final String OPERATORS = "+-*/^%";

    // Chuỗi văn bản đầu vào cần quét.
    private final String text;
    // Vị trí con trỏ đọc hiện tại (bắt đầu từ 0).
    private int pos;

    // Khởi tạo bộ đọc tại vị trí đầu của chuỗi đầu vào.
    TextScanner(String text) {
        // Lưu chuỗi gốc và đặt con trỏ về 0.
        this.text = text;
        this.pos = 0;
    }

    // Trả về vị trí đọc hiện tại trong chuỗi.
    int position() {
        // Trả về chỉ số con trỏ hiện hành.
        return pos;
    }

    // Bỏ qua mọi ký tự khoảng trắng liên tiếp từ vị trí hiện tại.
    void skipSpaces() {
        // Tăng con trỏ chừng nào còn gặp khoảng trắng.
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    // Bỏ qua mọi dấu phân cách (khoảng trắng và dấu phẩy) liên tiếp.
    void skipSeparators() {
        // Tăng con trỏ chừng nào còn gặp khoảng trắng hoặc dấu phẩy.
        while (pos < text.length() && isSeparator(text.charAt(pos))) {
            pos++;
        }
    }

    // Kiểm tra đã đọc hết chuỗi sau khi bỏ qua khoảng trắng chưa.
    boolean atEnd() {
        // Bỏ khoảng trắng rồi so sánh con trỏ với độ dài chuỗi.
        skipSpaces();
        return pos >= text.length();
    }

    // Xem trước ký tự khác khoảng trắng tiếp theo mà không dịch con trỏ.
    char peek() {
        // Bỏ khoảng trắng; trả về END nếu đã hết chuỗi.
        skipSpaces();
        if (pos >= text.length()) {
            return END;
        }
        return text.charAt(pos);
    }

    // Dịch con trỏ tiến lên đúng một ký tự.
    void advance() {
        // Tăng vị trí đọc thêm 1.
        pos++;
    }

    // Kiểm tra ký tự tiếp theo phải khớp expected rồi tiêu thụ nó.
    void expect(char expected) throws InvalidInputException {
        // Báo lỗi tại vị trí hiện tại nếu ký tự không khớp.
        if (peek() != expected) {
            throw new InvalidInputException("Cần dấu '" + expected + "' nhưng gặp " + describeCurrent(), pos);
        }
        pos++;
    }

    // Đọc nhãn nút gồm chữ/số (tối đa maxLength) hoặc một ký tự phép toán.
    // maxLength: độ dài tối đa cho phép đối với nhãn chữ/số.
    String readLabel(int maxLength) throws InvalidInputException {
        // c: ký tự khác khoảng trắng đầu tiên đang xem trước; start: vị trí bắt đầu nhãn trong text.
        char c = peek();
        int start = pos;
        // Trường hợp nhãn là một ký tự phép toán đơn.
        if (OPERATORS.indexOf(c) >= 0 && c != END) {
            pos++;
            return String.valueOf(c);
        }
        // Đọc liên tiếp các ký tự chữ hoặc số tạo thành nhãn.
        while (pos < text.length() && Character.isLetterOrDigit(text.charAt(pos))) {
            pos++;
        }
        // Báo lỗi nếu không đọc được ký tự nhãn hợp lệ nào.
        if (pos == start) {
            throw new InvalidInputException("Cần một nhãn nút nhưng gặp " + describeCurrent(), start);
        }
        // Báo lỗi nếu độ dài nhãn vượt quá giới hạn cho phép.
        if (pos - start > maxLength) {
            throw new InvalidInputException("Nhãn \"" + text.substring(start, pos) + "\" dài quá "
                    + maxLength + " ký tự", start);
        }
        return text.substring(start, pos);
    }

    // Bỏ qua dấu phân cách rồi đọc token cho đến dấu phân cách tiếp theo.
    String readToken() {
        // Dịch tới đầu token rồi quét đến khi gặp khoảng trắng hoặc dấu phẩy.
        // start: vị trí ký tự đầu tiên của token cần cắt.
        skipSeparators();
        int start = pos;
        while (pos < text.length() && !isSeparator(text.charAt(pos))) {
            pos++;
        }
        return text.substring(start, pos);
    }

    // Mô tả ký tự hiện tại (hoặc cuối chuỗi) để ghép vào thông báo lỗi.
    private String describeCurrent() {
        // Nếu đã vượt cuối chuỗi thì trả về mô tả cuối chuỗi.
        if (pos >= text.length()) {
            return "cuối chuỗi";
        }
        return "'" + text.charAt(pos) + "'";
    }

    // Kiểm tra ký tự có phải dấu phân cách (khoảng trắng hoặc dấu phẩy) không.
    // c: ký tự cần kiểm tra.
    private static boolean isSeparator(char c) {
        // Trả về true nếu là khoảng trắng hoặc dấu phẩy.
        return Character.isWhitespace(c) || c == ',';
    }
}