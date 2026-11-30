package treeviz.util;

import treeviz.exception.InvalidInputException;

// Đọc chuỗi từng ký tự, lưu vị trí để báo lỗi chính xác.
// Chỉ dùng trong package util và được TreeTextParser sử dụng.
class TextScanner {

    // Ký tự báo hết chuỗi.
    static final char END = '\0';

    // Các phép toán dùng làm nhãn nút.
    private static final String OPERATORS = "+-*/^%";

    private final String text;
    private int pos;

    // Tạo bộ đọc cho chuỗi đầu vào.
    TextScanner(String text) {
        this.text = text;
        this.pos = 0;
    }

    // Trả về vị trí đọc, bắt đầu từ 0.
    int position() {
        return pos;
    }

    // Bỏ qua khoảng trắng.
    void skipSpaces() {
        while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
            pos++;
        }
    }

    // Bỏ qua khoảng trắng và dấu phẩy.
    void skipSeparators() {
        while (pos < text.length() && isSeparator(text.charAt(pos))) {
            pos++;
        }
    }

    // Kiểm tra đã hết chuỗi sau khi bỏ khoảng trắng.
    boolean atEnd() {
        skipSpaces();
        return pos >= text.length();
    }

    // Trả về ký tự tiếp theo không tính khoảng trắng mà không tiêu thụ nó.
    char peek() {
        skipSpaces();
        if (pos >= text.length()) {
            return END;
        }
        return text.charAt(pos);
    }

    // Tiến qua một ký tự.
    void advance() {
        pos++;
    }

    // Kiểm tra ký tự tiếp theo và báo lỗi nếu không khớp.
    void expect(char expected) throws InvalidInputException {
        if (peek() != expected) {
            throw new InvalidInputException("Cần dấu '" + expected + "' nhưng gặp " + describeCurrent(), pos);
        }
        pos++;
    }

    // Đọc nhãn nút: 1 đến maxLength chữ/số hoặc một ký tự phép toán.
    String readLabel(int maxLength) throws InvalidInputException {
        char c = peek();
        int start = pos;
        if (OPERATORS.indexOf(c) >= 0 && c != END) {
            pos++;
            return String.valueOf(c);
        }
        while (pos < text.length() && Character.isLetterOrDigit(text.charAt(pos))) {
            pos++;
        }
        if (pos == start) {
            throw new InvalidInputException("Cần một nhãn nút nhưng gặp " + describeCurrent(), start);
        }
        if (pos - start > maxLength) {
            throw new InvalidInputException("Nhãn \"" + text.substring(start, pos) + "\" dài quá "
                    + maxLength + " ký tự", start);
        }
        return text.substring(start, pos);
    }

    // Bỏ qua dấu phân cách rồi đọc token đến khoảng trắng hoặc dấu phẩy.
    String readToken() {
        skipSeparators();
        int start = pos;
        while (pos < text.length() && !isSeparator(text.charAt(pos))) {
            pos++;
        }
        return text.substring(start, pos);
    }

    // Mô tả ký tự hiện tại cho thông báo lỗi.
    private String describeCurrent() {
        if (pos >= text.length()) {
            return "cuối chuỗi";
        }
        return "'" + text.charAt(pos) + "'";
    }

    private static boolean isSeparator(char c) {
        return Character.isWhitespace(c) || c == ',';
    }
}