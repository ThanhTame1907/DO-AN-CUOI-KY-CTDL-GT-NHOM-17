# ĐỒ ÁN CUỐI KỲ MÔN CTDL&GT - NHÓM 17 - LỚP 01

# Hệ thống Quản lý Điểm Sinh viên (CTDL & Giải thuật)
# Danh sách thành viên: Ngô Thành Tâm - 25162111 | Nguyễn Phước Nguyên - 25162086 | Trần Trung Hiếu - 25162035
                        

Dự án cài đặt hoàn toàn bằng **Java thuần** theo yêu cầu môn Cấu trúc dữ liệu & Giải thuật: tự xây dựng mảng động, bảng băm dây chuyền, thuật toán Merge Sort, tìm kiếm nhị phân và ngăn xếp (Stack) hoàn tác sửa điểm — **không dùng `ArrayList` hay `HashMap`** cho nghiệp vụ chính.
(Có tham khảo, sử dụng AI kết hợp với slides bài giảng của thầy Lê Quang Thái)

## 1. Cấu trúc thư mục dự án

```text
QuanLyDiemSinhVien/
├── data/
│   ├── sinhvien_mau.csv      # File dữ liệu mẫu (30-50 SV) để kiểm thử bằng mắt
│   └── baocao_thongke.csv    # File báo cáo xuất ra từ Menu số 10
├── src/
│   ├── SinhVien.java         # Đối tượng sinh viên (maSV, hoTen, lop, 3 đầu điểm, diemTB)
│   ├── DanhSachSinhVien.java # Mảng động tự cài đặt (tự nhân đôi kích thước) & đọc CSV
│   ├── BangBamSinhVien.java  # Bảng băm dây chuyền (cơ số 31, rehash khi alpha > 0.75)
│   ├── SapXepTron.java       # Merge Sort ổn định (4 tiêu chí) & tính hạng đồng hạng (1, 1, 3)
│   ├── TimKiemNhiPhan.java   # Tìm kiếm nhị phân nửa khoảng [lo, hi)
│   ├── LichSuSuaDiem.java    # Stack mảng động lưu lịch sử sửa điểm để Hoàn tác (Undo)
│   └── Main.java             # Menu điều khiển chính, thống kê & xuất CSV
└── README.md                 # Tài liệu hướng dẫn biên dịch, chạy và mô tả dữ liệu
```

## 2. Yêu cầu môi trường

- **JDK 8 trở lên** (khuyến nghị JDK 11, 17 hoặc 21).
- Kiểm tra cài đặt Java trên máy bằng terminal/Command Prompt:

```bash
java -version
javac -version
```

## 3. Hướng dẫn biên dịch và chạy chương trình

Mở **Terminal / PowerShell / Command Prompt** tại thư mục gốc `QuanLyDiemSinhVien/` (nơi chứa thư mục `src/` và `data/`).

### Cách 1: Chạy trên Windows (PowerShell / CMD)

```powershell
# (Tùy chọn) Bật UTF-8 để hiển thị tiếng Việt có dấu ổn định
chcp 65001

# Tạo thư mục chứa file .class (nếu chưa có)
mkdir out

# Biên dịch toàn bộ mã nguồn
javac -encoding UTF-8 -d out src/*.java

# Chạy chương trình
java -Dfile.encoding=UTF-8 -cp out Main
```

### Cách 2: Chạy trên macOS / Linux

```bash
mkdir -p out
javac -encoding UTF-8 -d out src/*.java
java -Dfile.encoding=UTF-8 -cp out Main
```

### Cách 3: Chạy trên IDE (VS Code / IntelliJ IDEA / Eclipse)

1. Mở thư mục `QuanLyDiemSinhVien/` bằng IDE.
2. Đảm bảo thư mục `src/` được đánh dấu là **Sources Root**.
3. Đảm bảo **Working Directory** của cấu hình chạy là thư mục gốc `QuanLyDiemSinhVien/` (để đường dẫn tương đối `data/sinhvien_mau.csv` hoạt động chính xác).
4. Mở `src/Main.java` và nhấn **Run**.

## 4. Định dạng file dữ liệu CSV

### 4.1. File đầu vào (`data/sinhvien_mau.csv`)

- Mã hóa: **UTF-8**.
- Dòng đầu tiên là **dòng tiêu đề** (header), chương trình sẽ tự bỏ qua khi đọc.
- Mỗi dòng dữ liệu gồm đúng **6 cột** phân tách bằng dấu phẩy `,` (không có dấu phẩy bên trong tên/lớp):

```csv
maSV,hoTen,lop,diemCTDL,diemCSDL,diemToan
SV000001,Nguyen Van An,CNTT01,8.5,7.0,9.0
SV000002,Tran Thi Binh,CNTT02,4.5,4.0,5.0
SV000003,Le Minh Chi,KTPM01,9.0,8.5,8.0
```

| Cột | Kiểu dữ liệu | Ràng buộc & Ghi chú |
| :--- | :--- | :--- |
| `maSV` | Chuỗi | Khóa định danh duy nhất (dùng làm khóa bảng băm & tìm kiếm nhị phân) |
| `hoTen` | Chuỗi | Họ và tên sinh viên |
| `lop` | Chuỗi | Mã lớp (ví dụ: `CNTT01`, `KTPM01`) |
| `diemCTDL` | Số thực | Điểm môn CTDL (`0.0` đến `10.0`, dùng dấu chấm `.` cho phần thập phân) |
| `diemCSDL` | Số thực | Điểm môn CSDL (`0.0` đến `10.0`) |
| `diemToan` | Số thực | Điểm môn Toán (`0.0` đến `10.0`) |

> Điểm trung bình (`diemTB = (diemCTDL + diemCSDL + diemToan) / 3.0`) được tính tự động trong `SinhVien`. Các dòng bị thiếu cột hoặc sai định dạng số sẽ tự động bị bỏ qua và báo số dòng lỗi sau khi nạp.

### 4.2. File báo cáo đầu ra (`data/baocao_thongke.csv`)

Được sinh từ **Menu số 10**, gồm 2 phần:
1. Bảng thống kê theo từng lớp: `Lop,SiSo,DTBLop,MinDTB,MaxDTB,SoSVCanhBao`
2. Danh sách sinh viên cảnh báo học vụ (`ĐTB < 5.0`): `MaSV,HoTen,Lop,DiemCTDL,DiemCSDL,DiemToan,DiemTB,TrangThai`

## 5. Hướng dẫn sử dụng các chức năng trong Menu

Khi khởi động, nếu file `data/sinhvien_mau.csv` đã tồn tại, chương trình sẽ tự động nạp sẵn để bạn kiểm thử ngay.

| Số | Chức năng | Lớp / Thuật toán sử dụng |
| :---: | :--- | :--- |
| **1** | Nạp dữ liệu từ file CSV (`data/sinhvien_mau.csv` hoặc đường dẫn tùy chọn). Tự động làm mới cả 3 cấu trúc dữ liệu. | `DanhSachSinhVien.docCSV()`, `BangBamSinhVien.napTuDanhSach()`, `LichSuSuaDiem.xoaHet()` |
| **2** | Hiển thị danh sách sinh viên theo số lượng tùy chọn. | `DanhSachSinhVien.inDanhSach()` |
| **3** | Thêm sinh viên mới (kiểm tra trùng `maSV` bằng bảng băm và kiểm tra điểm hợp lệ `[0..10]`). | `BangBamSinhVien.timTheoMa()`, `DanhSachSinhVien.them()`, `BangBamSinhVien.duaVao()` |
| **4** | Tìm kiếm theo `maSV`: Tìm kiếm nhị phân $\Theta(\log n)$ (trên bản sao đã sắp theo `maSV`) hoặc Bảng băm $O(1)$ kỳ vọng. | `TimKiemNhiPhan`, `BangBamSinhVien` |
| **5** | Sắp xếp Merge Sort theo 4 tiêu chí: (1) Lớp tăng -> Tổng điểm giảm ổn định, (2) Lớp tăng -> Tổng điểm giảm -> Mã SV tăng, (3) Mã SV tăng, (4) Tổng điểm giảm -> Mã SV tăng. | `SapXepTron.sapXep()` |
| **6** | Xếp hạng sinh viên toàn khóa theo chuẩn đồng hạng thi đấu (`1, 1, 3`). | `SapXepTron.DIEM_GIAM_MA`, `SapXepTron.tinhHang()` |
| **7** | Sửa điểm một môn (`CTDL`, `CSDL`, `TOAN`) và tự động đẩy bản ghi vào Stack khi sửa hợp lệ. | `BangBamSinhVien.timTheoMa()`, `LichSuSuaDiem.suaDiem()` |
| **8** | Hoàn tác thao tác sửa điểm gần nhất theo nguyên lý LIFO. | `LichSuSuaDiem.pop()`, `SinhVien.setDiem()` |
| **9** | Xem lịch sử các lần sửa điểm từ mới nhất đến cũ nhất. | `LichSuSuaDiem.inLichSu()` |
| **10** | Thống kê theo lớp, lọc sinh viên cảnh báo học vụ (`ĐTB < 5.0`) và xuất `data/baocao_thongke.csv`. | Mảng thuần tự mở rộng trong `Main.java` |
| **11** | Xem thông số kỹ thuật: kích thước/sức chứa mảng động, số bucket `m`, hệ số tải $\alpha$, chuỗi dài nhất trong bảng băm, số phần tử Stack. | `DanhSachSinhVien`, `BangBamSinhVien`, `LichSuSuaDiem` |
| **0** | Thoát chương trình. | — |

## 6. Kịch bản kiểm thử nhanh trước khi báo cáo / vấn đáp

1. Chọn **1** nạp `data/sinhvien_mau.csv` (khoảng 30–50 SV).
2. Chọn **4** thử tìm một `maSV` bằng cả Tìm kiếm nhị phân và Bảng băm.
3. Chọn **5** sắp xếp theo tiêu chí **1** (ổn định) để kiểm tra các sinh viên cùng lớp, cùng tổng điểm vẫn giữ đúng thứ tự ban đầu.
4. Chọn **6** xem bảng xếp hạng toàn khóa (kiểm tra trường hợp đồng điểm như `1, 1, 3`).
5. Chọn **7** sửa điểm 2 lần liên tiếp cho một sinh viên -> chọn **9** xem lịch sử -> chọn **8** hoàn tác 1 lần -> kiểm tra điểm quay về đúng giá trị trước đó.
6. Chọn **10** xem thống kê theo lớp và xuất `data/baocao_thongke.csv`.

## 7. Phân công file trong nhóm

| Thành viên | File phụ trách | Tỷ lệ |
| :--- | :--- | :---: |
| **Thành viên 1** | `data/sinhvien_mau.csv`, `src/SinhVien.java`, `src/DanhSachSinhVien.java`, `src/Main.java`, `README.md` | 34% |
| **Thành viên 2** | `src/SapXepTron.java`, `src/LichSuSuaDiem.java` | 33% |
| **Thành viên 3** | `src/TimKiemNhiPhan.java`, `src/BangBamSinhVien.java` | 33% |

## 8. Lỗi thường gặp & cách xử lý

- **`[Loi] Khong tim thay file: data/sinhvien_mau.csv`**: Kiểm tra bạn đang đứng đúng ở thư mục gốc `QuanLyDiemSinhVien/` khi chạy lệnh `java` (không đứng bên trong `src/`).
- **`error: cannot find symbol` khi biên dịch**: Cần biên dịch **tất cả** file `.java` cùng lúc (`javac -encoding UTF-8 -d out src/*.java`) vì `Main.java` và `TimKiemNhiPhan.java` tham chiếu chéo đến các lớp khác.
- **Lỗi font tiếng Việt trên Windows CMD**: Chạy `chcp 65001` trước khi chạy `java -Dfile.encoding=UTF-8 -cp out Main`.
- **File CSV đọc bị bỏ qua dòng**: Đảm bảo file dùng dấu phẩy `,` (không phải dấu chấm phẩy `;`), điểm dùng dấu chấm `.` (ví dụ `8.5`), và có đúng 6 cột.