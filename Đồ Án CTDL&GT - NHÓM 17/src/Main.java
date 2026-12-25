import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

/**
 * Chuong trinh chinh tich hop toan bo cac cau truc du lieu & thuat toan:
 * - DanhSachSinhVien (mang dong tu cai dat)
 * - BangBamSinhVien (bang bam day chuyen, ham bam da thuc co so 31, rehash alpha > 0.75)
 * - SapXepTron (Merge Sort on dinh, ho tro 4 tieu chi, tinh hang dong hang 1-1-3)
 * - TimKiemNhiPhan (bat bien nua khoang [lo, hi))
 * - LichSuSuaDiem (Stack mang dong luu lich su sua diem de Hoan tac / Undo)
 *
 * Luu y: Khong su dung ArrayList/HashMap cua thu vien chuan Java cho nghiep vu chinh.
 */
public class Main {

    private static final String DUONG_DAN_MAU = "data/sinhvien_mau.csv";
    private static final String DUONG_DAN_BAO_CAO = "data/baocao_thongke.csv";
    private static final double NGUONG_CANH_BAO = 5.0;

    private final Scanner sc;
    private final DanhSachSinhVien ds;
    private final BangBamSinhVien bangBam;
    private final LichSuSuaDiem lichSu;

    // Ban sao da sap tang dan theo maSV phuc vu tim kiem nhi phan
    private DanhSachSinhVien banSaoMaSV;
    private boolean banSaoHopLe;

    public Main() {
        this.sc = new Scanner(System.in, StandardCharsets.UTF_8.name());
        this.ds = new DanhSachSinhVien();
        this.bangBam = new BangBamSinhVien();
        this.lichSu = new LichSuSuaDiem();
        this.banSaoMaSV = null;
        this.banSaoHopLe = false;
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.chay();
    }

    private void chay() {
        inTieuDe();
        // Thu nap san file mau neu da ton tai de tien demo ngay khi mo chuong trinh
        File fileMau = new File(DUONG_DAN_MAU);
        if (fileMau.exists()) {
            napFileCSV(DUONG_DAN_MAU);
        } else {
            System.out.println("[Goi y] Chua thay file " + DUONG_DAN_MAU
                    + ". Ban co the chon muc 1 de nap CSV hoac muc 3 de them SV.");
        }

        while (true) {
            inMenu();
            int chon = docSoNguyen("Chon chuc nang (0-11): ", 0, 11);
            System.out.println();

            switch (chon) {
                case 1:
                    xuLyNapCSV();
                    break;
                case 2:
                    xuLyHienThiDanhSach();
                    break;
                case 3:
                    xuLyThemSinhVien();
                    break;
                case 4:
                    xuLyTimKiem();
                    break;
                case 5:
                    xuLySapXep();
                    break;
                case 6:
                    xuLyXepHang();
                    break;
                case 7:
                    xuLySuaDiem();
                    break;
                case 8:
                    xuLyHoanTac();
                    break;
                case 9:
                    xuLyXemLichSu();
                    break;
                case 10:
                    xuLyThongKeVaXuatBaoCao();
                    break;
                case 11:
                    xuLyThongTinKyThuat();
                    break;
                case 0:
                    System.out.println("Da thoat chuong trinh. Tam biet!");
                    return;
                default:
                    System.out.println("Lua chon khong hop le.");
            }
            System.out.println();
        }
    }

    private void inTieuDe() {
        System.out.println("=================================================================");
        System.out.println("       HE THONG QUAN LY DIEM SINH VIEN (CTDL & GIAI THUAT)       ");
        System.out.println("  Mang dong | Bang bam | Merge Sort | Binary Search | Stack Undo ");
        System.out.println("=================================================================");
    }

    private void inMenu() {
        System.out.println("----------------------------- MENU ------------------------------");
        System.out.println("  1. Nap du lieu tu file CSV");
        System.out.println("  2. Hien thi danh sach sinh vien");
        System.out.println("  3. Them sinh vien moi");
        System.out.println("  4. Tim kiem sinh vien theo ma SV (Nhi phan / Bang bam)");
        System.out.println("  5. Sap xep danh sach (Merge Sort - 4 tieu chi)");
        System.out.println("  6. Xep hang sinh vien toan khoa (dong hang 1, 1, 3)");
        System.out.println("  7. Sua diem sinh vien (luu lich su Stack)");
        System.out.println("  8. Hoan tac sua diem (Undo - Stack LIFO)");
        System.out.println("  9. Xem lich su sua diem");
        System.out.println(" 10. Thong ke theo lop, loc SV canh bao & xuat baocao_thongke.csv");
        System.out.println(" 11. Xem thong so ky thuat cac cau truc du lieu");
        System.out.println("  0. Thoat chuong trinh");
        System.out.println("-----------------------------------------------------------------");
    }

    // ==================== 1. NAP DU LIEU CSV ====================
    private void xuLyNapCSV() {
        System.out.println("Chon file CSV can nap:");
        System.out.println("  1. " + DUONG_DAN_MAU + " (du lieu mau)");
        System.out.println("  2. Nhap duong dan khac");
        int chon = docSoNguyen("Lua chon: ", 1, 2);

        String duongDan;
        if (chon == 1) {
            duongDan = DUONG_DAN_MAU;
        } else {
            duongDan = docChuoiKhongRong("Nhap duong dan file CSV: ");
        }
        napFileCSV(duongDan);
    }

    private void napFileCSV(String duongDan) {
        File f = new File(duongDan);
        if (!f.exists() || !f.isFile()) {
            System.out.println("[Loi] Khong tim thay file: " + duongDan);
            return;
        }

        // Reset sach ca 3 cau truc truoc khi nap file moi
        ds.xoaHet();
        bangBam.xoaHet();
        lichSu.xoaHet();
        banSaoMaSV = null;
        banSaoHopLe = false;

        try {
            long t0 = System.nanoTime();
            int boQua = ds.docCSV(duongDan);
            long t1 = System.nanoTime();

            bangBam.napTuDanhSach(ds);
            long t2 = System.nanoTime();

            System.out.printf(Locale.US,
                    "[OK] Da nap %d sinh vien tu '%s' (bo qua %d dong loi).%n",
                    ds.kichThuoc(), duongDan, boQua);
            System.out.printf(Locale.US,
                    "     Thoi gian doc CSV: %.3f ms | Nap bang bam: %.3f ms | alpha = %.3f%n",
                    (t1 - t0) / 1e6, (t2 - t1) / 1e6, bangBam.getHeSoTai());
        } catch (IOException e) {
            System.out.println("[Loi] Khong doc duoc file CSV: " + e.getMessage());
        }
    }

    // ==================== 2. HIEN THI DANH SACH ====================
    private void xuLyHienThiDanhSach() {
        if (!kiemTraDaCoDuLieu()) {
            return;
        }
        int toiDa = ds.kichThuoc();
        int gioiHan = docSoNguyen("Nhap so dong muon hien thi (1-" + toiDa + "): ", 1, toiDa);
        System.out.println("Danh sach sinh vien (tong: " + toiDa + "):");
        ds.inDanhSach(gioiHan);
    }

    // ==================== 3. THEM SINH VIEN ====================
    private void xuLyThemSinhVien() {
        String maSV = docChuoiKhongRong("Ma SV: ");
        if (bangBam.timTheoMa(maSV) != null) {
            System.out.println("[Loi] Ma SV '" + maSV + "' da ton tai trong he thong!");
            return;
        }
        String hoTen = docChuoiKhongRong("Ho ten: ");
        String lop = docChuoiKhongRong("Lop: ");
        double ctdl = docDiem("Diem CTDL (0-10): ");
        double csdl = docDiem("Diem CSDL (0-10): ");
        double toan = docDiem("Diem Toan (0-10): ");

        SinhVien sv = new SinhVien(maSV, hoTen, lop, ctdl, csdl, toan);
        ds.them(sv);
        bangBam.duaVao(sv);
        banSaoHopLe = false;

        System.out.println("[OK] Da them sinh vien:");
        System.out.println("     " + sv);
    }

    // ==================== 4. TIM KIEM ====================
    private void xuLyTimKiem() {
        if (!kiemTraDaCoDuLieu()) {
            return;
        }
        System.out.println("Chon phuong phap tim kiem:");
        System.out.println("  1. Tim kiem nhi phan - O(log n) [tren ban sao da sap theo maSV]");
        System.out.println("  2. Tim kiem bang Bang bam - O(1) ky vong");
        int chon = docSoNguyen("Lua chon: ", 1, 2);
        String ma = docChuoiKhongRong("Nhap ma SV can tim: ");

        if (chon == 1) {
            damBaoBanSaoMaSV();
            long t0 = System.nanoTime();
            SinhVien kq = TimKiemNhiPhan.timTheoMa(banSaoMaSV, ma);
            long t1 = System.nanoTime();
            inKetQuaTim("Nhi phan", kq, t1 - t0);
        } else {
            long t0 = System.nanoTime();
            SinhVien kq = bangBam.timTheoMa(ma);
            long t1 = System.nanoTime();
            inKetQuaTim("Bang bam", kq, t1 - t0);
        }
    }

    private void inKetQuaTim(String phuongPhap, SinhVien kq, long thoiGianNs) {
        if (kq == null) {
            System.out.printf("[%s] Khong tim thay sinh vien (%d ns).%n", phuongPhap, thoiGianNs);
        } else {
            System.out.printf("[%s] Tim thay (%d ns):%n     %s%n", phuongPhap, thoiGianNs, kq);
        }
    }

    private void damBaoBanSaoMaSV() {
        if (!banSaoHopLe || banSaoMaSV == null || banSaoMaSV.kichThuoc() != ds.kichThuoc()) {
            long t0 = System.nanoTime();
            banSaoMaSV = TimKiemNhiPhan.taoBanSaoDaSapTheoMaSV(ds);
            long dt = System.nanoTime() - t0;
            banSaoHopLe = true;
            System.out.printf(Locale.US,
                    "[Thong bao] Da tao ban sao sap tang theo maSV bang Merge Sort (%.3f ms).%n",
                    dt / 1e6);
        }
    }

    // ==================== 5. SAP XEP (MERGE SORT) ====================
    private void xuLySapXep() {
        if (!kiemTraDaCoDuLieu()) {
            return;
        }
        System.out.println("Chon tieu chi sap xep (Merge Sort):");
        System.out.println("  1. Lop tang -> Tong diem giam (on dinh)");
        System.out.println("  2. Lop tang -> Tong diem giam -> Ma SV tang");
        System.out.println("  3. Ma SV tang dan");
        System.out.println("  4. Tong diem giam -> Ma SV tang");
        int cheDo = docSoNguyen("Lua chon (1-4): ", 1, 4);

        long t0 = System.nanoTime();
        SapXepTron.sapXep(ds.layMangGoc(), ds.kichThuoc(), cheDo);
        long dt = System.nanoTime() - t0;

        if (cheDo == SapXepTron.MA_TANG) {
            banSaoHopLe = false; // co the de damBaoBanSaoMaSV tao lai an toan
        }

        System.out.printf(Locale.US,
                "[OK] Da sap xep %d sinh vien bang Merge Sort trong %.3f ms.%n",
                ds.kichThuoc(), dt / 1e6);

        int gioiHan = Math.min(ds.kichThuoc(), 20);
        System.out.println("Hien thi " + gioiHan + " sinh vien dau tien:");
        ds.inDanhSach(gioiHan);
    }

    // ==================== 6. XEP HANG ====================
    private void xuLyXepHang() {
        if (!kiemTraDaCoDuLieu()) {
            return;
        }
        int n = ds.kichThuoc();
        SinhVien[] banSao = new SinhVien[n];
        System.arraycopy(ds.layMangGoc(), 0, banSao, 0, n);

        long t0 = System.nanoTime();
        SapXepTron.sapXep(banSao, n, SapXepTron.DIEM_GIAM_MA);
        int[] hang = SapXepTron.tinhHang(banSao, n);
        long dt = System.nanoTime() - t0;

        int top = docSoNguyen("Nhap so sinh vien top dau muon xem (1-" + n + "): ", 1, n);
        System.out.printf(Locale.US,
                "BANG XEP HANG TOAN KHOA (dong hang 1, 1, 3 | %.3f ms):%n", dt / 1e6);
        for (int i = 0; i < top; i++) {
            System.out.printf("Hang %-4d | %s%n", hang[i], banSao[i]);
        }
    }

    // ==================== 7. SUA DIEM ====================
    private void xuLySuaDiem() {
        if (!kiemTraDaCoDuLieu()) {
            return;
        }
        String ma = docChuoiKhongRong("Nhap ma SV can sua diem: ");
        SinhVien sv = bangBam.timTheoMa(ma);
        if (sv == null) {
            System.out.println("[Loi] Khong tim thay sinh vien co ma: " + ma);
            return;
        }
        System.out.println("Thong tin hien tai: " + sv);
        String mon = docMonHoc("Nhap mon hoc can sua (CTDL / CSDL / TOAN): ");
        double diemMoi = docDiem("Nhap diem moi (0-10): ");

        if (lichSu.suaDiem(sv, mon, diemMoi)) {
            System.out.println("[OK] Da cap nhat diem va luu vao lich su Stack.");
            System.out.println("     Thong tin sau khi sua: " + sv);
        } else {
            System.out.println("[Thong bao] Khong thay doi (diem moi trung diem cu hoac du lieu khong hop le).");
        }
    }

    // ==================== 8. HOAN TAC (UNDO) ====================
    private void xuLyHoanTac() {
        if (lichSu.rong()) {
            System.out.println("[Thong bao] Lich su sua diem dang rong, khong co gi de hoan tac.");
            return;
        }
        LichSuSuaDiem.BanGhiSuaDiem bg = lichSu.pop();
        SinhVien sv = bangBam.timTheoMa(bg.getMaSV());
        if (sv == null) {
            System.out.println("[Canh bao] Da lay ban ghi ra khoi Stack nhung khong tim thay SV: " + bg.getMaSV());
            return;
        }
        if (sv.setDiem(bg.getMonHoc(), bg.getDiemCu())) {
            System.out.println("[OK] Da hoan tac thao tac: " + bg);
            System.out.println("     Diem sau khi hoan tac: " + sv);
        } else {
            System.out.println("[Loi] Khong the khoi phuc diem cu cho SV: " + bg.getMaSV());
        }
    }

    // ==================== 9. XEM LICH SU ====================
    private void xuLyXemLichSu() {
        if (lichSu.rong()) {
            System.out.println("Lich su sua diem dang rong.");
            return;
        }
        int gioiHan = docSoNguyen("Nhap so thao tac gan nhat muon xem (1-"
                + lichSu.kichThuoc() + "): ", 1, lichSu.kichThuoc());
        System.out.println("Lich su sua diem (tu moi nhat den cu nhat):");
        lichSu.inLichSu(gioiHan);
    }

    // ==================== 10. THONG KE & XUAT CSV ====================
    private void xuLyThongKeVaXuatBaoCao() {
        if (!kiemTraDaCoDuLieu()) {
            return;
        }

        // Tu quan ly mang lop bang mang thuan (khong dung ArrayList / HashMap)
        int sucChuaLop = 16;
        int soLop = 0;
        String[] tenLop = new String[sucChuaLop];
        int[] siSo = new int[sucChuaLop];
        double[] tongDTB = new double[sucChuaLop];
        double[] minDTB = new double[sucChuaLop];
        double[] maxDTB = new double[sucChuaLop];
        int[] soCanhBao = new int[sucChuaLop];

        SinhVien[] a = ds.layMangGoc();
        int n = ds.kichThuoc();
        int tongCanhBao = 0;

        for (int i = 0; i < n; i++) {
            SinhVien sv = a[i];
            String lop = sv.getLop();
            double dtb = sv.getDiemTB();

            int viTri = -1;
            for (int j = 0; j < soLop; j++) {
                if (tenLop[j].equals(lop)) {
                    viTri = j;
                    break;
                }
            }

            if (viTri == -1) {
                if (soLop == sucChuaLop) {
                    sucChuaLop *= 2;
                    tenLop = moRongString(tenLop, soLop, sucChuaLop);
                    siSo = moRongInt(siSo, soLop, sucChuaLop);
                    tongDTB = moRongDouble(tongDTB, soLop, sucChuaLop);
                    minDTB = moRongDouble(minDTB, soLop, sucChuaLop);
                    maxDTB = moRongDouble(maxDTB, soLop, sucChuaLop);
                    soCanhBao = moRongInt(soCanhBao, soLop, sucChuaLop);
                }
                viTri = soLop++;
                tenLop[viTri] = lop;
                siSo[viTri] = 0;
                tongDTB[viTri] = 0.0;
                minDTB[viTri] = dtb;
                maxDTB[viTri] = dtb;
                soCanhBao[viTri] = 0;
            }

            siSo[viTri]++;
            tongDTB[viTri] += dtb;
            if (dtb < minDTB[viTri]) {
                minDTB[viTri] = dtb;
            }
            if (dtb > maxDTB[viTri]) {
                maxDTB[viTri] = dtb;
            }
            if (dtb < NGUONG_CANH_BAO) {
                soCanhBao[viTri]++;
                tongCanhBao++;
            }
        }

        // Sap xep ten lop tang dan (insertion sort tren so lop nho)
        for (int i = 1; i < soLop; i++) {
            String keyLop = tenLop[i];
            int keySiSo = siSo[i];
            double keyTong = tongDTB[i];
            double keyMin = minDTB[i];
            double keyMax = maxDTB[i];
            int keyCB = soCanhBao[i];
            int j = i - 1;
            while (j >= 0 && tenLop[j].compareTo(keyLop) > 0) {
                tenLop[j + 1] = tenLop[j];
                siSo[j + 1] = siSo[j];
                tongDTB[j + 1] = tongDTB[j];
                minDTB[j + 1] = minDTB[j];
                maxDTB[j + 1] = maxDTB[j];
                soCanhBao[j + 1] = soCanhBao[j];
                j--;
            }
            tenLop[j + 1] = keyLop;
            siSo[j + 1] = keySiSo;
            tongDTB[j + 1] = keyTong;
            minDTB[j + 1] = keyMin;
            maxDTB[j + 1] = keyMax;
            soCanhBao[j + 1] = keyCB;
        }

        System.out.println("THONG KE THEO LOP (nguong canh bao hoc vu: DTB < 5.0):");
        System.out.printf("%-12s | %6s | %8s | %8s | %8s | %10s%n",
                "Lop", "Si so", "DTB Lop", "Min DTB", "Max DTB", "Canh bao");
        System.out.println("-----------------------------------------------------------------");
        for (int i = 0; i < soLop; i++) {
            double tbLop = tongDTB[i] / siSo[i];
            System.out.printf(Locale.US, "%-12s | %6d | %8.2f | %8.2f | %8.2f | %10d%n",
                    tenLop[i], siSo[i], tbLop, minDTB[i], maxDTB[i], soCanhBao[i]);
        }

        System.out.println("\nTong so sinh vien canh bao hoc vu (DTB < 5.0): " + tongCanhBao + "/" + n);
        int maxIn = Math.min(tongCanhBao, 20);
        if (tongCanhBao > 0) {
            System.out.println("Danh sach SV canh bao (toi da " + maxIn + " SV):");
            int daIn = 0;
            for (int i = 0; i < n && daIn < maxIn; i++) {
                if (a[i].getDiemTB() < NGUONG_CANH_BAO) {
                    daIn++;
                    System.out.println("  " + daIn + ". " + a[i]);
                }
            }
            if (tongCanhBao > maxIn) {
                System.out.println("  ... (con " + (tongCanhBao - maxIn) + " SV canh bao khac)");
            }
        }

        System.out.print("\nBan co muon xuat bao cao ra file '" + DUONG_DAN_BAO_CAO + "'? (y/n): ");
        String traLoi = sc.nextLine().trim().toLowerCase();
        if (traLoi.equals("y") || traLoi.equals("yes") || traLoi.equals("co")) {
            xuatBaoCaoCSV(DUONG_DAN_BAO_CAO, tenLop, siSo, tongDTB, minDTB, maxDTB, soCanhBao, soLop);
        }
    }

    private void xuatBaoCaoCSV(String duongDan, String[] tenLop, int[] siSo, double[] tongDTB,
            double[] minDTB, double[] maxDTB, int[] soCanhBao, int soLop) {
        damBaoThuMucTonTai(duongDan);
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(duongDan), StandardCharsets.UTF_8))) {
            bw.write("Lop,SiSo,DTBLop,MinDTB,MaxDTB,SoSVCanhBao\n");
            for (int i = 0; i < soLop; i++) {
                double tbLop = tongDTB[i] / siSo[i];
                bw.write(String.format(Locale.US, "%s,%d,%.2f,%.2f,%.2f,%d%n",
                        tenLop[i], siSo[i], tbLop, minDTB[i], maxDTB[i], soCanhBao[i]));
            }

            bw.write("\nMaSV,HoTen,Lop,DiemCTDL,DiemCSDL,DiemToan,DiemTB,TrangThai\n");
            SinhVien[] a = ds.layMangGoc();
            int n = ds.kichThuoc();
            for (int i = 0; i < n; i++) {
                SinhVien sv = a[i];
                if (sv.getDiemTB() < NGUONG_CANH_BAO) {
                    bw.write(String.format(Locale.US, "%s,%s,%s,%.1f,%.1f,%.1f,%.2f,CANH BAO HOC VU%n",
                            sv.getMaSV(), sv.getHoTen(), sv.getLop(),
                            sv.getDiemCTDL(), sv.getDiemCSDL(), sv.getDiemToan(), sv.getDiemTB()));
                }
            }
            System.out.println("[OK] Da xuat bao cao thong ke va danh sach canh bao ra: " + duongDan);
        } catch (IOException e) {
            System.out.println("[Loi] Khong the ghi file bao cao: " + e.getMessage());
        }
    }

    // ==================== 11. THONG SO KY THUAT ====================
    private void xuLyThongTinKyThuat() {
        System.out.println("THONG SO KY THUAT CAC CAU TRUC DU LIEU HIEN TAI:");
        System.out.println("1. Mang dong (DanhSachSinhVien):");
        System.out.println("   - So luong phan tu (n): " + ds.kichThuoc());
        System.out.println("   - Suc chua mang hien tai: " + ds.getSucChua());
        System.out.println("2. Bang bam day chuyen (BangBamSinhVien):");
        System.out.println("   - So phan tu (n): " + bangBam.kichThuoc());
        System.out.println("   - So bucket (m): " + bangBam.getKichThuocBang());
        System.out.printf(Locale.US, "   - He so tai (alpha = n/m): %.4f (nguong rehash: %.2f)%n",
                bangBam.getHeSoTai(), BangBamSinhVien.NGUONG_HE_SO_TAI);
        System.out.println("   - Do dai day chuyen dai nhat: " + bangBam.getDoDaiChuoiDaiNhat());
        System.out.println("3. Stack lich su sua diem (LichSuSuaDiem):");
        System.out.println("   - So thao tac dang luu: " + lichSu.kichThuoc());
        System.out.println("   - Suc chua mang Stack: " + lichSu.getSucChua());
        System.out.println("4. Ban sao sap theo maSV (phuc vu Binary Search):");
        System.out.println("   - Trang thai: " + (banSaoHopLe && banSaoMaSV != null ? "Da san sang" : "Chua tao / can cap nhat"));
    }

    // ==================== HAM TIEN ICH NHAP LIEU & MANG ====================
    private boolean kiemTraDaCoDuLieu() {
        if (ds.rong()) {
            System.out.println("[Thong bao] Danh sach dang rong. Hay chon muc 1 de nap file CSV hoac muc 3 de them SV.");
            return false;
        }
        return true;
    }

    private void damBaoThuMucTonTai(String duongDanFile) {
        File parent = new File(duongDanFile).getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    private int docSoNguyen(String nhac, int min, int max) {
        while (true) {
            System.out.print(nhac);
            String dong = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(dong);
                if (val >= min && val <= max) {
                    return val;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Vui long nhap so nguyen trong khoang [" + min + " - " + max + "].");
        }
    }

    private double docDiem(String nhac) {
        while (true) {
            System.out.print(nhac);
            String dong = sc.nextLine().trim().replace(',', '.');
            try {
                double val = Double.parseDouble(dong);
                if (val >= 0.0 && val <= 10.0) {
                    return val;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Diem phai la so thuc trong khoang [0.0 - 10.0].");
        }
    }

    private String docChuoiKhongRong(String nhac) {
        while (true) {
            System.out.print(nhac);
            String dong = sc.nextLine().trim();
            if (!dong.isEmpty()) {
                return dong;
            }
            System.out.println("Khong duoc de trong, vui long nhap lai.");
        }
    }

    private String docMonHoc(String nhac) {
        while (true) {
            System.out.print(nhac);
            String mon = sc.nextLine().trim().toUpperCase();
            if (mon.equals("CTDL") || mon.equals("CSDL") || mon.equals("TOAN")) {
                return mon;
            }
            System.out.println("Ten mon khong hop le. Chi chap nhan: CTDL, CSDL hoac TOAN.");
        }
    }

    private String[] moRongString(String[] cu, int soLuong, int kichThuocMoi) {
        String[] moi = new String[kichThuocMoi];
        System.arraycopy(cu, 0, moi, 0, soLuong);
        return moi;
    }

    private int[] moRongInt(int[] cu, int soLuong, int kichThuocMoi) {
        int[] moi = new int[kichThuocMoi];
        System.arraycopy(cu, 0, moi, 0, soLuong);
        return moi;
    }

    private double[] moRongDouble(double[] cu, int soLuong, int kichThuocMoi) {
        double[] moi = new double[kichThuocMoi];
        System.arraycopy(cu, 0, moi, 0, soLuong);
        return moi;
    }
}