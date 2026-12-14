# Báo cáo môn Oracle – Nhóm 21

Đề tài: **Ứng dụng Oracle trong hệ thống quản lý nhà hàng hải sản**.

- `BaoCao_Oracle_Nhom21.docx`: báo cáo chỉnh sửa được, 31 trang khớp mục lục.
- `BaoCao_Oracle_Nhom21.pdf`: bản dàn trang 31 trang để xem/in, có mục lục liên kết.
- `ThuyetTrinh_Oracle_Nhom21.docx` và `.pdf`: lời trình bày 10–12 phút, kịch bản demo và 16 câu hỏi bảo vệ.
- `demo_oracle_chi_doc.sql`: bộ câu lệnh SELECT chỉ đọc kiểm tra 15 bảng, 18 khóa ngoại, 27 CHECK, 6 UNIQUE, 14 chỉ mục, định lượng món, xuất kho và doanh thu.
- `so_do/erd_15_bang.png`: sơ đồ quan hệ 15 bảng và 18 khóa ngoại của hệ thống.
- `so_do/logo_utc.jpeg`: logo trường chèn vào trang bìa Word và PDF.
- `nguon/noi_dung.cjs` và `nguon/tao_tai_lieu.cjs`: nguồn nội dung và script dựng đồng bộ Word/PDF.

## Cập nhật ngày 13/12/2026

- Đồng bộ toàn bộ báo cáo, sơ đồ 15 bảng, kịch bản thuyết trình và `demo_oracle_chi_doc.sql` với mã nguồn hiện tại trên nhánh `Hoang`:
  - Sơ đồ **15 bảng / 18 khóa ngoại** (`so_do/erd_15_bang.png`), bổ sung `DAT_BAN → HOA_DON`, `NHAN_VIEN → TAI_KHOAN`, `DINH_LUONG_MON` và `XUAT_KHO_HOA_DON`.
  - Cập nhật tính năng đã triển khai: định lượng món (`/dinh-luong`), tự động trừ kho và ghi lịch sử xuất kho khi thanh toán (kèm dự kiến tồn trên chi tiết hóa đơn và rollback khi thiếu tồn), cùng bảng thống kê nhập–xuất–tồn trên `/bao-cao`.
  - Cập nhật ràng buộc Oracle đã kiểm chứng (**15 bảng, 18 khóa ngoại, 27 CHECK, 6 UNIQUE, 14 chỉ mục**) và **47/47 bài kiểm thử tự động đạt** (43 Java + 4 JS).
  - Văn phong ngắn gọn, dễ hiểu, giữ rạch ròi các hạng mục hướng phát triển tiếp theo (tách quyền user Oracle, View/Function/Package báo cáo, quản lý hao hụt bếp).

## Tái tạo tài liệu

Chạy từ thư mục gốc repository:

```powershell
node BaoCao_Oracle/nguon/tao_tai_lieu.cjs
```
