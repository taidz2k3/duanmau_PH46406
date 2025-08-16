package com.example.jpmartproject.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.jpmartproject.R;
import com.example.jpmartproject.common.Common;
import com.example.jpmartproject.database.DatabaseHelper;
import com.example.jpmartproject.model.DanhMuc;
import com.example.jpmartproject.model.HoaDon;
import com.example.jpmartproject.model.HoaDonChiTiet;
import com.example.jpmartproject.model.KhachHang;
import com.example.jpmartproject.model.NhanVien;
import com.example.jpmartproject.model.SanPham;

public class LoginActivity extends AppCompatActivity {
    private EditText edtUsername, edtPassword;
    private CheckBox chkRemember;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        chkRemember = findViewById(R.id.chkRemember);
        Button btnLogin = findViewById(R.id.btnLogin);

        db = new DatabaseHelper(this);

        // Khởi tạo dữ liệu nếu là lần đầu mở app
        SharedPreferences prefs = getSharedPreferences("my_prefs", MODE_PRIVATE);
        boolean isInit = prefs.getBoolean("init", false);
        if (!isInit) {
            taoDuLieuNhanVien();
            taoDuLieuDanhMuc();
            taoDuLieuSanPham();
            taoDuLieuKhachHang();
            taoDuLieuHoaDon();
            taoDuLieuHoaDonChiTiet();
            prefs.edit().putBoolean("init", true).apply();
        }

        sharedPreferences = getSharedPreferences("LoginPrefs", MODE_PRIVATE);
        ghiNhoThongTinNguoiDung();

        btnLogin.setOnClickListener(view -> checkDangNhap());
    }

    private void ghiNhoThongTinNguoiDung() {
        String savedUsername = sharedPreferences.getString("username", "");
        String savedPassword = sharedPreferences.getString("password", "");
        boolean isRemembered = sharedPreferences.getBoolean("remember", false);

        edtUsername.setText(savedUsername);
        edtPassword.setText(savedPassword);
        chkRemember.setChecked(isRemembered);
    }

    private void checkDangNhap() {
        String maNhanVien = edtUsername.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();

        if (maNhanVien.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ tài khoản và mật khẩu!", Toast.LENGTH_SHORT).show();
            return;
        }

        NhanVien nhanVien = db.layNhanVienBangMaNV(maNhanVien);

        if (nhanVien == null) {
            Toast.makeText(this, "Tài khoản không tồn tại!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.equals(nhanVien.getMatKhau())) {
            if (chkRemember.isChecked()) {
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("username", maNhanVien);
                editor.putString("password", password);
                editor.putBoolean("remember", true);
                editor.apply();
            } else {
                sharedPreferences.edit().clear().apply();
            }

            // Đăng nhập thành công
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("CHUC_VU", nhanVien.getChucVu());
            Common.maNhanVien = maNhanVien;
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Sai mật khẩu!", Toast.LENGTH_SHORT).show();
        }
    }

    // Dưới đây là các phương thức khởi tạo dữ liệu (copy từ bạn, không sửa)
    public void taoDuLieuNhanVien() {
        DatabaseHelper db = new DatabaseHelper(this);
        db.themNhanVien(new NhanVien("NV001", "Nguyễn Văn An", "12 Lý Tự Trọng, Q1, TP.HCM", 1, 25000000, "admin123"));
        // thêm các nhân viên khác nếu cần...
    }

    public void taoDuLieuDanhMuc() {
        DatabaseHelper db = new DatabaseHelper(this);
        db.themDanhMuc(new DanhMuc("DM001", "Đồ uống"));
        // thêm các danh mục khác...
    }

    public void taoDuLieuSanPham() {
        DatabaseHelper db = new DatabaseHelper(this);
        db.themSanPham(new SanPham("SP001", "Nước ngọt Calpis", 12000, 50, "Lon", "2024-02-08", "DM001"));
        // thêm các sản phẩm khác...
    }

    public void taoDuLieuKhachHang() {
        DatabaseHelper db = new DatabaseHelper(this);
        db.themKhachHang(new KhachHang("KH001", "Nặc danh", "", "0000", ""));
        // thêm các khách hàng khác...
    }

    public void taoDuLieuHoaDon() {
        DatabaseHelper db = new DatabaseHelper(this);
        db.themHoaDon(new HoaDon("HD001", "NV001", "KH001", "2024-01-05", 180000));
        // thêm các hóa đơn khác...
    }

    public void taoDuLieuHoaDonChiTiet() {
        DatabaseHelper db = new DatabaseHelper(this);
        int soLuongRecords = 150;
        int hdIndex = 1;

        for (int i = 1; i <= soLuongRecords; ) {
            String maHoaDon = "HD" + String.format("%03d", hdIndex);
            int soSanPham = (int) (Math.random() * 6) + 5;
            double tongTien = 0;

            for (int j = 0; j < soSanPham && i <= soLuongRecords; j++, i++) {
                String maHDCT = "HDCT" + String.format("%03d", i);
                String maSanPham = "SP" + String.format("%03d", ((i - 1) % 20) + 1);
                int soLuong = (int) (Math.random() * 10) + 1;
                double donGia = db.layDonGiaSanPham(maSanPham);

                db.themHDCT(new HoaDonChiTiet(maHDCT, maHoaDon, maSanPham, soLuong, donGia));
                tongTien += soLuong * donGia;
            }

            db.capNhatTongTienHoaDon(maHoaDon, tongTien);
            hdIndex++;
            if (hdIndex > 48) {
                hdIndex = 1;
            }
        }
    }
}
