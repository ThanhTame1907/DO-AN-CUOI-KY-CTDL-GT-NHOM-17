public class SinhVien {
    private String maSV;
    private String hoTen;
    private String lop;
    private double diemCTDL;
    private double diemCSDL;
    private double diemToan;
    private double diemTB;

    public SinhVien(String maSV, String hoTen, String lop,
            double diemCTDL, double diemCSDL, double diemToan) {
        this.maSV = maSV;
        this.hoTen = hoTen;
        this.lop = lop;
        this.diemCTDL = diemCTDL;
        this.diemCSDL = diemCSDL;
        this.diemToan = diemToan;
        tinhLaiDiemTB();
    }

    private void tinhLaiDiemTB() {
        this.diemTB = (diemCTDL + diemCSDL + diemToan) / 3.0;
    }

    public String getMaSV() {
        return maSV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public String getLop() {
        return lop;
    }

    public double getDiemCTDL() {
        return diemCTDL;
    }

    public double getDiemCSDL() {
        return diemCSDL;
    }

    public double getDiemToan() {
        return diemToan;
    }

    public double getDiemTB() {
        return diemTB;
    }

    public int getTongDiemNguyen() {
        return (int) Math.round(diemCTDL * 10)
                + (int) Math.round(diemCSDL * 10)
                + (int) Math.round(diemToan * 10);
    }

    public double getDiemTheoMon(String mon) {
        String key = mon.trim().toUpperCase();
        switch (key) {
            case "CTDL":
                return diemCTDL;
            case "CSDL":
                return diemCSDL;
            case "TOAN":
                return diemToan;
            default:
                return -1;
        }
    }

    public boolean setDiem(String mon, double diemMoi) {
        if (mon == null || !(diemMoi >= 0.0 && diemMoi <= 10.0)) {
            return false;
        }
        String key = mon.trim().toUpperCase();
        switch (key) {
            case "CTDL":
                diemCTDL = diemMoi;
                break;
            case "CSDL":
                diemCSDL = diemMoi;
                break;
            case "TOAN":
                diemToan = diemMoi;
                break;
            default:
                return false;
        }
        tinhLaiDiemTB();
        return true;
    }

    @Override
    public String toString() {
        return String.format("%s | %-20s | %s | CTDL: %.1f | CSDL: %.1f | Toan: %.1f | TB: %.2f",
                maSV, hoTen, lop, diemCTDL, diemCSDL, diemToan, diemTB);
    }
}