# TreeViz

**TreeViz** là ứng dụng desktop viết bằng **Java 21** và **JavaFX 21**, hỗ trợ mô phỏng trực quan từng bước các cấu trúc dữ liệu cây và thuật toán cơ bản trên cây: **Cây thường**, **Cây nhị phân**, **Cây nhị phân tìm kiếm (BST)** và **Cây đỏ‑đen (Red‑Black Tree)**.

Dự án là **bài tập nhóm Lập trình hướng đối tượng (OOP)** do **Nhóm 26** (5 thành viên) thực hiện. Ứng dụng được xây dựng hoàn toàn bằng Java thuần (không sử dụng FXML hay tệp CSS rời), tách biệt phần cấu trúc dữ liệu/thuật toán khỏi giao diện đồ hoạ, và chạy trực tiếp bằng Maven Wrapper mà không cần cài đặt Maven sẵn trên máy.

---

## Mục lục

- [Nhóm thực hiện](#nhóm-thực-hiện)
- [Tính năng chính](#tính-năng-chính)
- [Yêu cầu hệ thống](#yêu-cầu-hệ-thống)
- [Cài đặt và mở ứng dụng](#cài-đặt-và-mở-ứng-dụng)
- [Hướng dẫn sử dụng](#hướng-dẫn-sử-dụng)
- [Quy ước thuật toán](#quy-ước-thuật-toán)
- [Cấu trúc mã nguồn](#cấu-trúc-mã-nguồn)
- [Xử lý sự cố thường gặp](#xử-lý-sự-cố-thường-gặp)

---

## Nhóm thực hiện

**Nhóm 26** gồm 5 thành viên:

| STT | Họ và tên | MSSV |
| :-: | :--- | :---: |
| 1 | Hoàng Quang Minh (Trưởng nhóm) | `202516423` |
| 2 | Đường Thị Mai Anh | `202516301` |
| 3 | Bùi Nhật Quang | `202516231` |
| 4 | Nguyễn Đức Lương | `202516161` |
| 5 | Trần Lê Minh Quân | `202516229` |

---

## Tính năng chính

### 1. Hỗ trợ 4 loại cây trên cùng một màn hình

| Loại cây | Thao tác hỗ trợ | Tính năng trực quan đi kèm |
|---|---|---|
| **Cây thường** *(General Tree)* | Duyệt trước, duyệt giữa, duyệt sau; tính **chiều cao** và **độ sâu** của một nút | Hiển thị thước mức ở cạnh trái vùng vẽ |
| **Cây nhị phân** *(Binary Tree)* | Duyệt trước, duyệt giữa, duyệt sau; tính **chiều cao**, **độ sâu**; **phân loại cây** *(đầy đủ, hoàn chỉnh, cân đối)* | Hiển thị thước mức; tô sáng các nút vi phạm và giải thích lý do khi phân loại |
| **Cây nhị phân tìm kiếm** *(BST)* | **Tìm**, **thêm**, **xoá** khoá (đầy đủ các trường hợp, kể cả nút có 2 con); duyệt 3 kiểu; tìm **Min**, **Max**, **Kế cận sau**, **Kế cận trước** | Hiển thị đường đi tìm kiếm/thao tác; tô nổi nút sắp xoá, nút đang xét, nút tìm thấy |
| **Cây đỏ‑đen** *(Red‑Black Tree)* | **Tìm**, **thêm**, **xoá** khoá (tự động đổi màu và xoay trái/phải theo các trường hợp LL/LR/RR/RL và NDK‑TH1..4); duyệt 3 kiểu; **kiểm tra 5 tính chất**; **hiện/ẩn nút NIL** | Phân biệt trực quan nút đỏ/đen, viền sáng cho nút đang xét, báo chiều cao đen và kết quả kiểm tra hợp lệ |

### 2. Mô phỏng từng bước & theo dõi đồng bộ

- **Điều khiển phát lại linh hoạt:** hỗ trợ *Về bước đầu*, *Lùi một bước*, *Tự chạy / Tạm dừng*, *Tiến một bước*, *Tới bước cuối* và thanh trượt chỉnh tốc độ từ `0.25×` đến `4×` (bước nhảy `0.25×`, mặc định `1×`).
- **Thẻ bước chi tiết (`StepCard`):** hiển thị số bước hiện tại, nhãn loại thao tác (*Thăm*, *So sánh*, *Đi sang trái/phải*, *Xoay trái/phải*, *Đổi màu*, *Đưa ra*, …) và câu giải thích bằng tiếng Việt.
- **Giả mã đồng bộ (`PseudocodePanel`):** hiển thị giả mã của thuật toán đang chạy (áp dụng cho cả duyệt, đo chiều cao/độ sâu, phân loại cây nhị phân, BST và cây đỏ‑đen), tự động tô sáng và cuộn tới đúng dòng đang thực thi.
- **Nhật ký thực thi (`LogPanel`):** lưu lại lịch sử các bước đã đi qua theo thứ tự mới nhất ở trên cùng.
- **Vùng vẽ tương tác (`TreeCanvasView`):**
  - Tự động căn giữa bố cục khi thay đổi kích thước cửa sổ, chuyển màu mượt khi đổi bước.
  - Chú thích màu trạng thái ở góc dưới trái và nhãn báo hoạt động đang chạy ở góc trên phải khi tự phát.
  - Dải kết quả / đường đi ngay dưới vùng vẽ hiển thị dãy phần tử đã xuất hoặc đường đi qua các nút.
  - **Nhấp trực tiếp vào nút trên hình vẽ** để điền nhanh nhãn/khoá vào ô nhập của thanh chức năng.
- **Dữ liệu ví dụ & kiểm tra đầu vào:** nút **Ví dụ** sinh nhanh bộ dữ liệu hợp lệ cho mọi kích thước từ 1 đến 10 nút; thông báo lỗi tiếng Việt rõ ràng khi sai cú pháp, sai số lượng nút, trùng khoá hoặc không tìm thấy khoá.

---

## Yêu cầu hệ thống

- **JDK 21 trở lên** (dự án biên dịch với `release 21` và sử dụng JavaFX `21.0.5`).
  - Cần cấu hình sẵn biến môi trường `JAVA_HOME` và có `java` trong `PATH`.
- **Không cần cài Maven riêng:** dự án đã tích hợp sẵn **Maven Wrapper** (`mvnw.cmd` trên Windows, `./mvnw` trên Linux/macOS).
- **Kết nối Internet ở lần chạy đầu tiên** để Maven tự tải các thư viện JavaFX và plugin cần thiết về bộ nhớ đệm cục bộ.

Kiểm tra nhanh phiên bản JDK trên máy:

```bash
java -version
```

---

## Cài đặt và mở ứng dụng

### Cách 1: Chạy bằng dòng lệnh (khuyến nghị)

1. Tải mã nguồn về máy và di chuyển vào thư mục dự án:

   ```bash
   git clone https://github.com/Erizz0611/OOP_TreeViz.git
   cd OOP_TreeViz
   ```

2. Khởi chạy ứng dụng theo hệ điều hành:

   - **Windows (PowerShell):**
     ```powershell
     .\mvnw.cmd clean javafx:run
     ```
   - **Windows (Command Prompt / CMD):**
     ```cmd
     mvnw.cmd clean javafx:run
     ```
   - **Linux / macOS:**
     ```bash
     chmod +x mvnw
     ./mvnw clean javafx:run
     ```

3. Nếu chỉ muốn biên dịch kiểm tra mã nguồn (không mở cửa sổ ứng dụng):

   ```powershell
   .\mvnw.cmd clean compile
   ```

### Cách 2: Mở và chạy bằng IDE

- **VS Code** (cài *Extension Pack for Java*) hoặc **IntelliJ IDEA**:
  1. Mở thư mục gốc chứa tệp `pom.xml` để IDE tự nhận diện dự án Maven và tải phụ thuộc.
  2. Chạy phương thức `main` của lớp **`treeviz.Launcher`** (hoặc chạy Maven goal `javafx:run`).
  > **Lưu ý:** Luôn chạy lớp `treeviz.Launcher` thay vì chạy trực tiếp `treeviz.TreeVizApp` để tránh lỗi thiếu JavaFX runtime trên classpath.

---

## Hướng dẫn sử dụng

Toàn bộ thao tác nằm gọn trên một màn hình chính (kích thước tối thiểu `1280×760`), thực hiện theo **4 bước từ trên xuống dưới**:

1. **Bước 1 – Chọn số nút:** chọn số lượng nút ban đầu từ `1` đến `10` (mặc định là `7`).
2. **Bước 2 – Chọn loại cây:** bấm chọn 1 trong 4 loại: `Cây thường`, `Cây nhị phân`, `Cây nhị phân tìm kiếm`, `Cây đỏ‑đen`.
3. **Bước 3 – Nhập cây và dựng cây:**
   - Nhập chuỗi mô tả cây sao cho **đúng số nút đã chọn ở bước 1**, hoặc bấm nút **Ví dụ** để ứng dụng điền sẵn dữ liệu mẫu tương ứng.
   - Bấm **Dựng cây** (hoặc nhấn `Enter`).
4. **Bước 4 – Chạy chức năng:** thanh chức năng riêng của loại cây sẽ mở ra ngay sau khi dựng cây thành công.

### Cú pháp nhập dữ liệu

| Loại cây | Cú pháp nhập | Ví dụ (7 nút) | Quy định & giới hạn |
|---|---|---|---|
| **Cây thường** | Dạng ngoặc `nhãn(con1, con2, ...)` | `a(b(e, f, g), c, d)` | Nhãn gồm chữ/số tối đa **3 ký tự**, hoặc 1 ký tự phép toán (`+ - * / ^ %`) |
| **Cây nhị phân** | **Theo mức** (trên xuống, trái sang phải, `#` là ô trống) *hoặc* **dạng ngoặc** `nhãn(trái, phải)` | `A B C D E F G` hoặc `A(B(D, E), C(F, G))` | Dạng ngoặc phải đủ 2 vị trí `trái, phải` (dùng `#` cho con rỗng); gốc không được là `#` |
| **Cây nhị phân tìm kiếm** | Dãy khoá số nguyên, cách nhau bởi dấu cách hoặc dấu phẩy | `50 30 70 20 40 60 80` | Khoá nguyên trong `[-999, 999]`, không trùng lặp; chèn lần lượt từ trái sang phải |
| **Cây đỏ‑đen** | Dãy khoá số nguyên như BST | `10 20 30 15 25 5 1` | Khoá nguyên trong `[-999, 999]`, không trùng lặp; chèn lần lượt kèm đổi màu và xoay |

### Mẹo thao tác nhanh

- **Xem lại quá trình dựng BST / Cây đỏ‑đen:** sau khi bấm **Dựng cây**, vùng vẽ đứng sẵn ở bước cuối cùng của quá trình chèn. Bấm nút **Về bước đầu** rồi bấm **Tự chạy** (hoặc **Tiến một bước**) để quan sát từng lần chèn, đổi màu và xoay cây.
- **Chọn nhanh nút trên hình:** nhấp chuột vào một nút bất kỳ trên vùng vẽ để điền nhãn/khoá của nút đó vào ô nhập ở bước 4.
- **Phím `Enter` ở ô nhập bước 4:**
  - Với *Cây thường* và *Cây nhị phân*: nhấn `Enter` trong ô **Nút** để tính nhanh **Chiều cao**.
  - Với *BST* và *Cây đỏ‑đen*: nhấn `Enter` trong ô **Khoá** để chạy nhanh thao tác **Tìm**.
- **Giới hạn số nút khi thêm mới:** trên BST và Cây đỏ‑đen, thao tác **Thêm** cho phép tối đa **10 nút** trên cây để hình vẽ luôn rõ ràng.

---

## Quy ước thuật toán

Các kết quả hiển thị trong ứng dụng tuân theo bộ quy ước thống nhất sau:

- **Chiều cao của nút:** nút lá có chiều cao bằng `1`; nhánh rỗng có chiều cao bằng `0`.
- **Độ sâu của nút:** nút gốc có độ sâu bằng `1`; con trực tiếp của nút có độ sâu `d` sẽ có độ sâu `d + 1`.
- **Duyệt giữa cây tổng quát:** nếu nút là lá thì đưa ra nút; ngược lại duyệt cây con trái nhất → đưa ra nút gốc → duyệt lần lượt các cây con còn lại từ trái sang phải.
- **Phân loại cây nhị phân:**
  - *Đầy đủ:* mọi nút trong có đúng 2 con và mọi nút lá có cùng độ sâu bằng chiều cao cây.
  - *Hoàn chỉnh:* khi duyệt theo mức từ trên xuống, trái sang phải không có nút nào xuất hiện sau một ô trống.
  - *Cân đối:* tại mọi nút, chênh lệch chiều cao giữa cây con trái và cây con phải không vượt quá `1`.
- **Xoá nút có 2 con (BST & Cây đỏ‑đen):** thay khoá của nút cần xoá bằng **kế cận sau** (khoá nhỏ nhất trong cây con phải), rồi xoá nút kế cận sau đó.
- **Chiều cao đen (Cây đỏ‑đen):** số nút đen trên đường đi từ một nút xuống bất kỳ nút `NIL` nào bên dưới (không tính chính nút xuất phát; `NIL` có chiều cao đen bằng `0`).

---

## Cấu trúc mã nguồn

```text
OOP_TreeViz/
├── pom.xml                           # Cấu hình Maven, Java 21 và JavaFX 21.0.5
├── mvnw / mvnw.cmd                   # Maven Wrapper cho Linux/macOS và Windows
└── src/main/java/treeviz/
    ├── Launcher.java                 # Điểm khởi chạy ứng dụng (main)
    ├── TreeVizApp.java               # Vòng đời ứng dụng JavaFX (Stage, Scene)
    ├── model/                        # Cấu trúc cây & nút (General, Binary, BST, Red-Black)
    ├── algorithm/                    # Duyệt cây, đo chiều cao/độ sâu, phân loại, kiểm tra đỏ-đen
    ├── trace/                        # Ghi nhận chuỗi bước (Step, AlgorithmTrace, TreeSnapshot)
    ├── exception/                    # Phân cấp ngoại lệ nghiệp vụ (TreeException và 5 lớp con)
    ├── util/                         # Phân tích chuỗi nhập, kho giả mã, sinh dữ liệu ví dụ
    └── view/                         # Toàn bộ giao diện JavaFX thuần, bộ vẽ và bộ phát bước
```

### Tóm tắt trách nhiệm các package

| Package | Vai trò chính |
|---|---|
| `treeviz` | Khởi động ứng dụng (`Launcher`) và quản lý cửa sổ/vòng đời JavaFX (`TreeVizApp`). |
| `treeviz.model` | Cài đặt phân cấp cây (`Tree`, `AbstractTree`, `GeneralTree`, `BinaryTree`, `BinarySearchTree`, `RedBlackTree`) và các loại nút (`TreeNode`, `GeneralTreeNode`, `BinaryNode`, `RBNode`, `NodeColor`, `InorderIterator`). |
| `treeviz.algorithm` | Cài đặt duyệt cây theo mẫu chiến lược/khung (`TreeTraversal`, `AbstractTraversal`, `PreorderTraversal`, `InorderTraversal`, `PostorderTraversal`), đo chiều cao/độ sâu (`TreeMetrics`), phân loại cây nhị phân (`BinaryTreeClassifier`, `ClassificationResult`) và kiểm tra cây đỏ‑đen (`RedBlackValidator`). |
| `treeviz.trace` | Ghi lại từng bước thực thi dưới dạng ảnh chụp bất biến (`TreeSnapshot`, `NodeSnapshot`, `Step`, `StepType`, `StepRecorder`, `ListStepRecorder`, `NoOpStepRecorder`, `AlgorithmTrace`). |
| `treeviz.exception` | Định nghĩa ngoại lệ gốc `TreeException` và các ngoại lệ cụ thể: `InvalidInputException`, `InvalidTreeStructureException`, `DuplicateKeyException`, `KeyNotFoundException`, `EmptyTreeException`. |
| `treeviz.util` | Phân tích cú pháp chuỗi đầu vào (`TreeTextParser`, `TextScanner`), lưu trữ bảng giả mã (`Pseudocode`) và sinh bộ ví dụ chuẩn (`TreeExamples`). |
| `treeviz.view` | Toàn bộ giao diện JavaFX (`WorkspaceWindow`, 4 công cụ kế thừa `TreeTool`, vùng vẽ `TreeCanvasView`, bộ tính toạ độ `TreeLayout`, bộ phát bước `StepPlayer`, `ControlBar`, `StepCard`, `PseudocodePanel`, `LogPanel`, `ResultStrip`, `LegendBar`, `Theme`). |

> **Tách biệt kiến trúc:** 5 package nghiệp vụ (`model`, `algorithm`, `trace`, `exception`, `util`) hoàn toàn **không phụ thuộc `javafx.*`**. Lớp `view` chỉ nhận chuỗi bước (`AlgorithmTrace`) và ảnh chụp (`TreeSnapshot`) để hiển thị.

---

## Xử lý sự cố thường gặp

- **PowerShell báo lỗi không nhận lệnh `mvnw.cmd`:** trên PowerShell cần thêm tiền tố `.\`, tức là chạy `.\mvnw.cmd clean javafx:run`.
- **Lỗi `release version 21 not supported` hoặc `JAVA_HOME not set`:** kiểm tra máy đã cài JDK 21 trở lên và biến môi trường `JAVA_HOME` đang trỏ đúng tới thư mục JDK đó.
- **Tiếng Việt trên cửa sổ dòng lệnh Windows bị biến thành dấu `?`:** chạy lệnh `chcp 65001` trước khi chạy `.\mvnw.cmd ...`.
- **Chạy từ IDE bị lỗi `JavaFX runtime components are missing`:** đảm bảo chạy đúng lớp **`treeviz.Launcher`** thay vì `treeviz.TreeVizApp`, hoặc chạy qua Maven goal `javafx:run`.
