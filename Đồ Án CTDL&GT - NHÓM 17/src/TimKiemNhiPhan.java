// Tìm kiếm nhị phân tự cài đặt theo bất biến nửa khoảng [lo, hi) và tìm kiếm tuần tự đối chiếu
public class TimKiemNhiPhan {

    // Tìm cận dưới (lower bound): vị trí đầu tiên k trong [0..n] sao cho a[k].maSV >= maCanTim
    // Tiền điều kiện: a[0..n-1] đã sắp xếp tăng dần theo maSV (gọi SapXepTron.MA_TANG trước)
    // Độ phức tạp: Theta(log n) thời gian, O(1) bộ nhớ phụ
    public static int canDuoi(SinhVien[] a, int n, String maCanTim) {
        if (a == null || n <= 0 || maCanTim == null) {
            return 0;
        }
        if (n > a.length) {
            throw new IllegalArgumentException("So phan tu n vuot qua do dai mang: " + n);
        }

        String khoa = maCanTim.trim();

        // Bất biến vòng lặp:
        // - a[0 .. lo - 1] có maSV < khoa
        // - a[hi .. n - 1] có maSV >= khoa
        // - Đoạn nửa mở [lo, hi) là vùng chưa xác định; dừng khi lo == hi
        int lo = 0, hi = n;
        while (lo < hi) {
            // Dùng lo + (hi - lo) / 2 để tránh tràn số nguyên int khi lo + hi lớn
            int mid = lo + (hi - lo) / 2;
            if (a[mid].getMaSV().compareTo(khoa) < 0) {
                lo = mid + 1;
            } else {
                hi = mid; // Giữ mid ở vùng phải vì a[mid] >= khoa có thể là đáp án
            }
        }
        return lo;
    }

    public static int canDuoi(DanhSachSinhVien ds, String maCanTim) {
        if (ds == null) {
            return 0;
        }
        return canDuoi(ds.layMangGoc(), ds.kichThuoc(), maCanTim);
    }

    // Tìm chỉ số sinh viên theo maSV trong a[0..n-1] đã sắp tăng theo maSV (trả về -1 nếu không thấy)
    public static int timChiSo(SinhVien[] a, int n, String maSV) {
        if (a == null || n <= 0 || maSV == null) {
            return -1;
        }
        String khoa = maSV.trim();
        if (khoa.isEmpty()) {
            return -1;
        }
        int k = canDuoi(a, n, khoa);
        if (k < n && a[k].getMaSV().equals(khoa)) {
            return k;
        }
        return -1;
    }

    public static int timChiSo(DanhSachSinhVien ds, String maSV) {
        if (ds == null || ds.rong()) {
            return -1;
        }
        return timChiSo(ds.layMangGoc(), ds.kichThuoc(), maSV);
    }

    // Tìm đối tượng SinhVien theo maSV bằng tìm kiếm nhị phân (trả về null nếu không thấy)
    public static SinhVien timTheoMa(SinhVien[] a, int n, String maSV) {
        int idx = timChiSo(a, n, maSV);
        return (idx >= 0) ? a[idx] : null;
    }

    public static SinhVien timTheoMa(DanhSachSinhVien ds, String maSV) {
        if (ds == null || ds.rong()) {
            return null;
        }
        return timTheoMa(ds.layMangGoc(), ds.kichThuoc(), maSV);
    }

    // Tìm kiếm tuần tự trên mảng chưa sắp xếp — O(n)
    public static SinhVien timTuanTu(SinhVien[] a, int n, String maSV) {
        if (a == null || n <= 0 || maSV == null) {
            return null;
        }
        String khoa = maSV.trim();
        for (int i = 0; i < n; i++) {
            if (a[i].getMaSV().equals(khoa)) {
                return a[i];
            }
        }
        return null;
    }

    public static SinhVien timTuanTu(DanhSachSinhVien ds, String maSV) {
        if (ds == null || ds.rong()) {
            return null;
        }
        return timTuanTu(ds.layMangGoc(), ds.kichThuoc(), maSV);
    }

    // Kiểm tra mảng a[0..n-1] đã sắp tăng dần theo maSV chưa — O(n)
    public static boolean daSapXepTheoMaSV(SinhVien[] a, int n) {
        if (a == null || n <= 1) {
            return true;
        }
        for (int i = 1; i < n; i++) {
            if (a[i - 1].getMaSV().compareTo(a[i].getMaSV()) > 0) {
                return false;
            }
        }
        return true;
    }

    public static boolean daSapXepTheoMaSV(DanhSachSinhVien ds) {
        if (ds == null) {
            return true;
        }
        return daSapXepTheoMaSV(ds.layMangGoc(), ds.kichThuoc());
    }

    // Tạo bản sao đã sắp tăng theo maSV (dùng SapXepTron.MA_TANG) để không làm đổi thứ tự danh sách gốc
    public static DanhSachSinhVien taoBanSaoDaSapTheoMaSV(DanhSachSinhVien dsGoc) {
        if (dsGoc == null) {
            return new DanhSachSinhVien();
        }
        int n = dsGoc.kichThuoc();
        DanhSachSinhVien banSao = new DanhSachSinhVien(Math.max(16, n));
        SinhVien[] a = dsGoc.layMangGoc();
        for (int i = 0; i < n; i++) {
            banSao.them(a[i]);
        }
        SapXepTron.sapXep(banSao.layMangGoc(), banSao.kichThuoc(), SapXepTron.MA_TANG);
        return banSao;
    }
}
