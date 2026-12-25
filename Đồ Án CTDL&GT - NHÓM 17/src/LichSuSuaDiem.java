public class LichSuSuaDiem {

    // Đối tượng gói 4 thông tin của 1 lần sửa điểm để đưa vào Stack
    public static class BanGhiSuaDiem {
        private final String maSV;
        private final String monHoc;
        private final double diemCu;
        private final double diemMoi;

        public BanGhiSuaDiem(String maSV, String monHoc, double diemCu, double diemMoi) {
            this.maSV = maSV;
            this.monHoc = monHoc;
            this.diemCu = diemCu;
            this.diemMoi = diemMoi;
        }

        public String getMaSV() {
            return maSV;
        }

        public String getMonHoc() {
            return monHoc;
        }

        public double getDiemCu() {
            return diemCu;
        }

        public double getDiemMoi() {
            return diemMoi;
        }

        @Override
        public String toString() {
            return String.format("%s | Mon: %s | %.1f -> %.1f", maSV, monHoc, diemCu, diemMoi);
        }
    }

    // Bất biến Stack:
    // - top là số phần tử hiện có trong Stack, cũng là chỉ số ô trống tiếp theo để push
    // - Các bản ghi hợp lệ nằm ở ds[0 .. top - 1]; đỉnh Stack (bản ghi mới nhất) nằm ở ds[top - 1]
    // - Các ô từ top đến ds.length - 1 luôn là null
    private BanGhiSuaDiem[] ds;
    private int top;

    public LichSuSuaDiem() {
        this(16);
    }

    public LichSuSuaDiem(int sucChua) {
        if (sucChua < 1) {
            sucChua = 16;
        }
        this.ds = new BanGhiSuaDiem[sucChua];
        this.top = 0;
    }

    // Nhân đôi dung lượng mảng khi đầy -> chi phí push khấu hao O(1)
    private void moRong() {
        BanGhiSuaDiem[] moi = new BanGhiSuaDiem[ds.length * 2];
        System.arraycopy(ds, 0, moi, 0, top);
        ds = moi;
    }

    // Đẩy 1 bản ghi sửa điểm lên đỉnh Stack (khớp chữ ký trong tài liệu nền móng của nhóm)
    public void push(String maSV, String monHoc, double diemCu, double diemMoi) {
        if (maSV == null || monHoc == null) {
            throw new IllegalArgumentException("Ma SV va mon hoc khong duoc null.");
        }
        String maChuan = maSV.trim();
        String monChuan = monHoc.trim().toUpperCase();
        if (maChuan.isEmpty()
                || (!monChuan.equals("CTDL") && !monChuan.equals("CSDL") && !monChuan.equals("TOAN"))) {
            throw new IllegalArgumentException("Ma SV rong hoac ten mon khong hop le: " + monHoc);
        }
        // Chặn cả số âm, số > 10 lẫn NaN (cùng mẹo phủ định như SinhVien.setDiem)
        if (!(diemCu >= 0.0 && diemCu <= 10.0) || !(diemMoi >= 0.0 && diemMoi <= 10.0)) {
            throw new IllegalArgumentException("Diem khong hop le trong lich su sua.");
        }
        if (top == ds.length) {
            moRong();
        }
        ds[top] = new BanGhiSuaDiem(maChuan, monChuan, diemCu, diemMoi);
        top++;
    }

    // Lấy và xóa bản ghi ở đỉnh Stack (LIFO: sửa sau cùng -> hoàn tác đầu tiên)
    // Trả về null nếu Stack rỗng để Main.java dễ in thông báo an toàn thay vì crash
    public BanGhiSuaDiem pop() {
        if (rong()) {
            return null;
        }
        top--;
        BanGhiSuaDiem bg = ds[top];
        ds[top] = null; // Gỡ tham chiếu để GC thu hồi được bộ nhớ (tránh giữ rác trong mảng)
        return bg;
    }

    // Xem thao tác sửa gần nhất mà không xóa khỏi Stack (trả null nếu rỗng)
    public BanGhiSuaDiem peek() {
        if (rong()) {
            return null;
        }
        return ds[top - 1];
    }

    // Hàm tiện ích gộp trọn luồng sửa điểm: đọc điểm cũ -> cập nhật -> chỉ push nếu sửa thành công
    public boolean suaDiem(SinhVien sv, String monHoc, double diemMoi) {
        if (sv == null || monHoc == null) {
            return false;
        }
        double diemCu = sv.getDiemTheoMon(monHoc);
        if (diemCu < 0 || diemCu == diemMoi) {
            // Tên môn sai hoặc điểm mới trùng điểm cũ -> không ghi bản ghi rác vào Stack
            return false;
        }
        if (!sv.setDiem(monHoc, diemMoi)) {
            // Điểm ngoài [0..10] hoặc NaN -> SinhVien đã tự chặn và giữ nguyên điểm cũ
            return false;
        }
        push(sv.getMaSV(), monHoc, diemCu, diemMoi);
        return true;
    }

    public boolean rong() {
        return top == 0;
    }

    public int kichThuoc() {
        return top;
    }

    public int getSucChua() {
        return ds.length;
    }

    // Xóa sạch lịch sử (bắt buộc gọi cùng ds.xoaHet() khi nạp lại file CSV mới)
    public void xoaHet() {
        for (int i = 0; i < top; i++) {
            ds[i] = null;
        }
        top = 0;
    }

    // In tối đa gioiHan thao tác gần nhất theo thứ tự từ đỉnh Stack đi xuống
    public void inLichSu(int gioiHan) {
        if (rong()) {
            System.out.println("Lich su sua diem dang rong.");
            return;
        }
        if (gioiHan <= 0) {
            return;
        }
        int cuoi = Math.max(0, top - gioiHan);
        for (int i = top - 1; i >= cuoi; i--) {
            System.out.println((top - i) + ". " + ds[i]);
        }
        if (cuoi > 0) {
            System.out.println("... (con " + cuoi + " thao tac cu hon)");
        }
    }
}