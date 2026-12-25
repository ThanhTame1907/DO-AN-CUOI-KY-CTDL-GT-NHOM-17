import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class DanhSachSinhVien {
    private SinhVien[] ds;
    private int n;

    public DanhSachSinhVien() {
        this(16);
    }

    public DanhSachSinhVien(int sucChua) {
        if (sucChua < 1) {
            sucChua = 16;
        }
        this.ds = new SinhVien[sucChua];
        this.n = 0;
    }

    private void moRong() {
        SinhVien[] moi = new SinhVien[ds.length * 2];
        for (int i = 0; i < n; i++) {
            moi[i] = ds[i];
        }
        ds = moi;
    }

    public void them(SinhVien sv) {
        if (sv == null) {
            return;
        }
        if (n == ds.length) {
            moRong();
        }
        ds[n] = sv;
        n++;
    }

    public SinhVien lay(int idx) {
        if (idx < 0 || idx >= n) {
            throw new IndexOutOfBoundsException("Chi so khong hop le: " + idx);
        }
        return ds[idx];
    }

    public void dat(int idx, SinhVien sv) {
        if (idx < 0 || idx >= n) {
            throw new IndexOutOfBoundsException("Chi so khong hop le: " + idx);
        }
        ds[idx] = sv;
    }

    public int kichThuoc() {
        return n;
    }

    public int getSucChua() {
        return ds.length;
    }

    public boolean rong() {
        return n == 0;
    }

    public SinhVien[] layMangGoc() {
        return ds;
    }

    public void xoaHet() {
        for (int i = 0; i < n; i++) {
            ds[i] = null;
        }
        n = 0;
    }

    public int docCSV(String duongDan) throws IOException {
        int boQua = 0;
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(duongDan), StandardCharsets.UTF_8))) {
            String dong = br.readLine();
            if (dong == null) {
                return 0;
            }
            while ((dong = br.readLine()) != null) {
                dong = dong.trim();
                if (dong.isEmpty()) {
                    continue;
                }
                String[] tach = dong.split(",");
                if (tach.length != 6) {
                    boQua++;
                    continue;
                }
                try {
                    String ma = tach[0].trim();
                    String ten = tach[1].trim();
                    String lop = tach[2].trim();
                    double ctdl = Double.parseDouble(tach[3].trim());
                    double csdl = Double.parseDouble(tach[4].trim());
                    double toan = Double.parseDouble(tach[5].trim());
                    them(new SinhVien(ma, ten, lop, ctdl, csdl, toan));
                } catch (NumberFormatException e) {
                    boQua++;
                }
            }
        }
        return boQua;
    }

    public void inDanhSach(int gioiHan) {
        int soIn = Math.min(n, gioiHan);
        for (int i = 0; i < soIn; i++) {
            System.out.println((i + 1) + ". " + ds[i]);
        }
        if (n > gioiHan) {
            System.out.println("... (con " + (n - gioiHan) + " sinh vien)");
        }
    }
}