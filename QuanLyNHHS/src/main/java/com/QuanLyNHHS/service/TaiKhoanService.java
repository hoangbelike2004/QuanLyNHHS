package com.QuanLyNHHS.service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.QuanLyNHHS.model.TaiKhoan;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.repository.NhanVienRepository;
import com.QuanLyNHHS.repository.TaiKhoanRepository;

/**
 * Xử lý nghiệp vụ tài khoản: liên kết nhân viên (MA_NV), trạng thái hoạt động/khóa và phân quyền Spring Security.
 */
@Service
@Transactional(readOnly = true)
public class TaiKhoanService implements UserDetailsService {
    private final TaiKhoanRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final NhanVienRepository nhanVienRepository;
    private static final Set<String> VAI_TRO_HOP_LE = Set.of("ADMIN", "QUAN_LY_KHO", "KE_TOAN", "THU_NGAN");

    public TaiKhoanService(TaiKhoanRepository repository,
                           PasswordEncoder passwordEncoder,
                           NhanVienRepository nhanVienRepository) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.nhanVienRepository = nhanVienRepository;
    }

    public List<TaiKhoan> layDanhSach() {
        return repository.findAll(org.springframework.data.domain.Sort.by("maTk").ascending());
    }

    @Transactional
    public TaiKhoan taoTaiKhoan(String hoTen, String tenDangNhap, String matKhau, String vaiTro) {
        return taoTaiKhoan(hoTen, tenDangNhap, matKhau, vaiTro, null);
    }

    @Transactional
    public TaiKhoan taoTaiKhoan(String hoTen, String tenDangNhap, String matKhau, String vaiTro, Long maNv) {
        String name = hoTen == null ? "" : hoTen.strip();
        String username = tenDangNhap == null ? "" : tenDangNhap.strip().toLowerCase(Locale.ROOT);
        if (name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Họ tên phải có từ 1 đến 100 ký tự.");
        }
        if (!username.matches("[a-z0-9_]{3,30}")) {
            throw new IllegalArgumentException("Tên đăng nhập phải có 3-30 ký tự chữ thường, số hoặc dấu gạch dưới.");
        }
        if (matKhau == null || matKhau.length() < 8
                || matKhau.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 8 ký tự và không quá 72 byte UTF-8.");
        }
        if (!VAI_TRO_HOP_LE.contains(vaiTro)) {
            throw new IllegalArgumentException("Vai trò không hợp lệ.");
        }
        if (repository.findByTenDangNhap(username).isPresent()) {
            throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
        }
        if (maNv != null) {
            if (!nhanVienRepository.existsById(maNv)) {
                throw new IllegalArgumentException("Nhân viên liên kết không tồn tại.");
            }
            if (repository.existsByMaNv(maNv)) {
                throw new IllegalArgumentException("Nhân viên này đã được gắn với một tài khoản khác.");
            }
        }
        TaiKhoan account = new TaiKhoan();
        account.setHoTen(name);
        account.setTenDangNhap(username);
        account.setMatKhau(passwordEncoder.encode(matKhau));
        account.setVaiTro(vaiTro);
        account.setMaNv(maNv);
        account.setTrangThai(TrangThai.TK_HOAT_DONG);
        try {
            return repository.saveAndFlush(account);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc liên kết nhân viên đã tồn tại.", e);
        }
    }

    @Transactional
    public TaiKhoan capNhatTrangThai(Long maTk, String trangThai, String currentUsername) {
        if (!TrangThai.TK_HOP_LE.contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái tài khoản không hợp lệ.");
        }
        TaiKhoan account = repository.findById(maTk)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        if (TrangThai.TK_KHOA.equals(trangThai)
                && currentUsername != null
                && account.getTenDangNhap().equalsIgnoreCase(currentUsername.strip())) {
            throw new IllegalArgumentException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        account.setTrangThai(trangThai);
        return repository.saveAndFlush(account);
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        String normalized = username == null ? "" : username.strip().toLowerCase(Locale.ROOT);
        return repository.findByTenDangNhap(normalized)
                .map(NguoiDung::new)
                .orElseThrow(() -> new UsernameNotFoundException("Thông tin đăng nhập không đúng."));
    }

    /**
     * Principal Spring Security giữ thêm họ tên và mã nhân viên liên kết; tài khoản KHOA sẽ bị từ chối đăng nhập.
     */
    public static final class NguoiDung extends User {
        private static final long serialVersionUID = 1L;
        private final String hoTen;
        private final Long maNv;

        public NguoiDung(TaiKhoan account) {
            super(account.getTenDangNhap(),
                    account.getMatKhau(),
                    !TrangThai.TK_KHOA.equals(account.getTrangThai()),
                    true, true, true,
                    List.of(new SimpleGrantedAuthority("ROLE_" + chuanHoaVaiTro(account.getVaiTro()))));
            this.hoTen = account.getHoTen();
            this.maNv = account.getMaNv();
        }

        private static String chuanHoaVaiTro(String vaiTro) {
            if (vaiTro == null || "QUAN_LY".equals(vaiTro)) return "ADMIN";
            if ("NHAN_VIEN".equals(vaiTro)) return "THU_NGAN";
            return vaiTro;
        }

        public String getHoTen() { return hoTen; }
        public Long getMaNv() { return maNv; }
    }
}
