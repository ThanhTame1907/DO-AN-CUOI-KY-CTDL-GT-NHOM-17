public class SapXepTron {
    public static final int LOP_DIEM_ON_DINH = 1; // Lớp tăng -> Tổng điểm giảm 
    public static final int LOP_DIEM_MA = 2;      // Lớp tăng -> Tổng điểm giảm -> Mã SV tăng
    public static final int MA_TANG = 3;          // Mã SV tăng (TV3 dùng trước khi tìm nhị phân)
    public static final int DIEM_GIAM_MA = 4;     // Tổng điểm giảm -> Mã SV tăng (xếp hạng toàn khóa)

    private static int soSanh(SinhVien a, SinhVien b, int cheDo) {
        int kq;
        switch (cheDo) {
            case LOP_DIEM_ON_DINH:
                kq = a.getLop().compareTo(b.getLop());
                if (kq != 0) {
                    return kq;
                }
                // Đảo thứ tự (b, a) để xếp giảm dần; dùng số nguyên ×10 tránh sai số IEEE 754 và không dùng phép trừ
                return Integer.compare(b.getTongDiemNguyen(), a.getTongDiemNguyen());

            case LOP_DIEM_MA:
                kq = a.getLop().compareTo(b.getLop());
                if (kq != 0) {
                    return kq;
                }
                kq = Integer.compare(b.getTongDiemNguyen(), a.getTongDiemNguyen());
                if (kq != 0) {
                    return kq;
                }
                return a.getMaSV().compareTo(b.getMaSV());

            case MA_TANG:
                return a.getMaSV().compareTo(b.getMaSV());

            case DIEM_GIAM_MA:
                kq = Integer.compare(b.getTongDiemNguyen(), a.getTongDiemNguyen());
                if (kq != 0) {
                    return kq;
                }
                return a.getMaSV().compareTo(b.getMaSV());

            default:
                throw new IllegalArgumentException("Che do sap xep khong hop le: " + cheDo);
        }
    }

    // Hàm gọi chính: chỉ sắp xếp đoạn [0..n-1] (n = ds.kichThuoc()), KHÔNG dùng a.length để tránh đụng ô null
    public static void sapXep(SinhVien[] a, int n, int cheDo) {
        if (cheDo < LOP_DIEM_ON_DINH || cheDo > DIEM_GIAM_MA) {
            throw new IllegalArgumentException("Che do sap xep khong hop le: " + cheDo);
        }
        if (a == null || n <= 1) {
            return;
        }
        if (n > a.length) {
            throw new IllegalArgumentException("So phan tu n vuot qua do dai mang: " + n);
        }

        // Cấp phát mảng tạm đúng 1 lần ngoài đệ quy; chạy xong tự được GC thu hồi
        SinhVien[] tmp = new SinhVien[n];
        sapXepDeQuy(a, tmp, 0, n - 1, cheDo);
    }

    // Chia đôi mảng đệ quy trên đoạn đóng [l..r]
    private static void sapXepDeQuy(SinhVien[] a, SinhVien[] tmp, int l, int r, int cheDo) {
        if (l >= r) {
            return; // Đoạn có 0 hoặc 1 phần tử đã tự có thứ tự
        }

        // Dùng dịch bit không dấu >>> 1 để tránh tràn số khi l + r lớn
        int m = (l + r) >>> 1;
        sapXepDeQuy(a, tmp, l, m, cheDo);
        sapXepDeQuy(a, tmp, m + 1, r, cheDo);

        // Nếu phần tử cuối nửa trái <= đầu nửa phải thì hai nửa đã nối tiếp đúng thứ tự -> bỏ bước trộn
        // Nhờ tối ưu này, mảng đã sắp sẵn chỉ tốn O(n) và vẫn bảo toàn tính ổn định
        if (soSanh(a[m], a[m + 1], cheDo) <= 0) {
            return;
        }

        tron(a, tmp, l, m, r, cheDo);
    }

    // Trộn hai nửa đã sắp [l..m] và [m+1..r] trong thời gian O(r - l + 1)
    private static void tron(SinhVien[] a, SinhVien[] tmp, int l, int m, int r, int cheDo) {
        int i = l;     // Con trỏ duyệt nửa trái
        int j = m + 1; // Con trỏ duyệt nửa phải
        int k = l;     // Con trỏ ghi vào mảng tạm

        while (i <= m && j <= r) {
            if (soSanh(a[i], a[j], cheDo) <= 0) {
                tmp[k++] = a[i++];
            } else {
                tmp[k++] = a[j++];
            }
        }

        // Chép phần còn dư (chỉ 1 trong 2 vòng lặp dưới thực sự chạy)
        while (i <= m) {
            tmp[k++] = a[i++];
        }
        while (j <= r) {
            tmp[k++] = a[j++];
        }

        // Chép đoạn đã trộn từ tmp[l..r] về lại a[l..r]
        System.arraycopy(tmp, l, a, l, r - l + 1);
    }

    // Tính mảng thứ hạng theo chuẩn đồng hạng thi đấu (1, 1, 3)
    // Tiền điều kiện: a[0..n-1] phải được sắp xếp giảm dần theo tổng điểm trước (VD gọi DIEM_GIAM_MA)
    public static int[] tinhHang(SinhVien[] a, int n) {
        if (a == null || n <= 0) {
            return new int[0];
        }
        if (n > a.length) {
            throw new IllegalArgumentException("So phan tu n vuot qua do dai mang: " + n);
        }

        int[] hang = new int[n];
        hang[0] = 1; // Sinh viên đứng đầu luôn hạng 1

        for (int i = 1; i < n; i++) {
            int diemTruoc = a[i - 1].getTongDiemNguyen();
            int diemNay = a[i].getTongDiemNguyen();

            // Chặn lỗi gọi nhầm khi mảng chưa sắp giảm dần thay vì trả hạng sai trong im lặng
            if (diemNay > diemTruoc) {
                throw new IllegalArgumentException("Mang chua duoc sap xep giam dan theo diem.");
            }

            if (diemNay == diemTruoc) {
                hang[i] = hang[i - 1]; // Đồng điểm -> giữ nguyên hạng
            } else {
                hang[i] = i + 1;       // Thấp điểm hơn -> nhảy tới đúng vị trí thứ i + 1
            }
        }

        return hang;
    }
}