// Bảng băm dây chuyền (Separate Chaining) tự cài đặt với khóa maSV bất biến
// Hàm băm chuỗi đa thức cơ số 31, tự động nhân đôi bảng và rehash khi hệ số tải alpha > 0.75
public class BangBamSinhVien {

    // Nút của danh sách liên kết đơn trong mỗi bucket
    private static class Node {
        final String maSV;
        SinhVien sv;
        Node next;

        Node(String maSV, SinhVien sv, Node next) {
            this.maSV = maSV;
            this.sv = sv;
            this.next = next;
        }
    }

    public static final int SUC_CHUA_MAC_DINH = 16;
    public static final double NGUONG_HE_SO_TAI = 0.75;

    private Node[] bang;
    private int soLuong;

    public BangBamSinhVien() {
        this(SUC_CHUA_MAC_DINH);
    }

    public BangBamSinhVien(int sucChuaBanDau) {
        int m = SUC_CHUA_MAC_DINH;
        while (m < sucChuaBanDau) {
            m *= 2;
        }
        this.bang = new Node[m];
        this.soLuong = 0;
    }

    // Hàm băm chuỗi đa thức cơ số 31 theo lược đồ Horner: s[0]*31^(L-1) + ... + s[L-1]
    public static int tinhMaBamCoSo31(String khoa) {
        int h = 0;
        for (int i = 0; i < khoa.length(); i++) {
            h = 31 * h + khoa.charAt(i);
        }
        return h;
    }

    // Ánh xạ khóa về chỉ số bucket trong [0..m-1]; xóa bit dấu (& 0x7fffffff) để không bao giờ âm
    private int chiSoBucket(String khoa, int m) {
        return (tinhMaBamCoSo31(khoa) & 0x7fffffff) % m;
    }

    // Thêm mới hoặc cập nhật SinhVien theo khóa maSV — chi phí kỳ vọng O(1) khấu hao
    public void duaVao(SinhVien sv) {
        if (sv == null || sv.getMaSV() == null) {
            return;
        }
        String khoa = sv.getMaSV().trim();
        if (khoa.isEmpty()) {
            return;
        }

        int idx = chiSoBucket(khoa, bang.length);
        Node p = bang[idx];
        while (p != null) {
            if (p.maSV.equals(khoa)) {
                p.sv = sv; // Trùng khóa -> cập nhật tham chiếu, không tăng soLuong
                return;
            }
            p = p.next;
        }

        // Chèn đầu dây chuyền trong O(1)
        bang[idx] = new Node(khoa, sv, bang[idx]);
        soLuong++;

        // Hệ số tải alpha = n / m vượt 0.75 -> nhân đôi kích thước bảng và băm lại
        if ((double) soLuong / bang.length > NGUONG_HE_SO_TAI) {
            rehash(bang.length * 2);
        }
    }

    public void put(SinhVien sv) {
        duaVao(sv);
    }

    // Nạp toàn bộ danh sách sinh viên vào bảng băm
    public void napTuDanhSach(DanhSachSinhVien ds) {
        if (ds == null) {
            return;
        }
        SinhVien[] a = ds.layMangGoc();
        int n = ds.kichThuoc();
        for (int i = 0; i < n; i++) {
            duaVao(a[i]);
        }
    }

    // Tra cứu SinhVien theo maSV — kỳ vọng O(1 + alpha), xấu nhất O(n)
    public SinhVien tim(String maSV) {
        if (maSV == null) {
            return null;
        }
        String khoa = maSV.trim();
        if (khoa.isEmpty()) {
            return null;
        }
        int idx = chiSoBucket(khoa, bang.length);
        Node p = bang[idx];
        while (p != null) {
            if (p.maSV.equals(khoa)) {
                return p.sv;
            }
            p = p.next;
        }
        return null;
    }

    public SinhVien timTheoMa(String maSV) {
        return tim(maSV);
    }

    public SinhVien get(String maSV) {
        return tim(maSV);
    }

    // Xóa SinhVien theo maSV dùng nút giả dummy để xử lý thống nhất cả trường hợp xóa đầu dây chuyền
    public SinhVien xoa(String maSV) {
        if (maSV == null || soLuong == 0) {
            return null;
        }
        String khoa = maSV.trim();
        if (khoa.isEmpty()) {
            return null;
        }

        int idx = chiSoBucket(khoa, bang.length);
        if (bang[idx] == null) {
            return null;
        }

        Node dummy = new Node(null, null, bang[idx]);
        Node p = dummy;
        while (p.next != null) {
            if (p.next.maSV.equals(khoa)) {
                SinhVien biXoa = p.next.sv;
                p.next = p.next.next;
                bang[idx] = dummy.next;
                soLuong--;
                return biXoa;
            }
            p = p.next;
        }
        return null;
    }

    public SinhVien remove(String maSV) {
        return xoa(maSV);
    }

    // Xóa sạch bảng băm về trạng thái ban đầu (gọi khi nạp lại file CSV mới)
    public void xoaHet() {
        this.bang = new Node[SUC_CHUA_MAC_DINH];
        this.soLuong = 0;
    }

    // Nhân đôi kích thước bảng và băm lại toàn bộ nút — O(n + m); chi phí khấu hao O(1)
    private void rehash(int kichThuocMoi) {
        Node[] bangMoi = new Node[kichThuocMoi];
        for (int i = 0; i < bang.length; i++) {
            Node p = bang[i];
            while (p != null) {
                Node tiepTheo = p.next; // Lưu nút kế tiếp trước khi đổi con trỏ next
                int idxMoi = chiSoBucket(p.maSV, kichThuocMoi);
                p.next = bangMoi[idxMoi];
                bangMoi[idxMoi] = p;
                p = tiepTheo;
            }
        }
        this.bang = bangMoi;
    }

    public int kichThuoc() {
        return soLuong;
    }

    public boolean rong() {
        return soLuong == 0;
    }

    public int getKichThuocBang() {
        return bang.length;
    }

    public double getHeSoTai() {
        return (double) soLuong / bang.length;
    }

    // Trả về độ dài dây chuyền dài nhất hiện có trong bảng băm
    public int getDoDaiChuoiDaiNhat() {
        int maxLen = 0;
        for (int i = 0; i < bang.length; i++) {
            int len = 0;
            for (Node p = bang[i]; p != null; p = p.next) {
                len++;
            }
            if (len > maxLen) {
                maxLen = len;
            }
        }
        return maxLen;
    }
}
