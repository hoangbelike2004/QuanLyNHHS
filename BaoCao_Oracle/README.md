# Báo cáo môn Oracle – Nhóm 4

Đề tài: **Ứng dụng Oracle trong hệ thống quản lý nhà hàng hải sản**.

- `BaoCao_Oracle_Nhom4.docx`: báo cáo chỉnh sửa được, bản cập nhật 31 trang theo bố cục PDF.
- `BaoCao_Oracle_Nhom4.pdf`: bản dàn trang 31 trang để xem/in, có mục lục liên kết.
- `ThuyetTrinh_Oracle_Nhom4.docx` và `.pdf`: lời trình bày khoảng 10–12 phút, demo và 16 câu hỏi bảo vệ.
- `demo_oracle_chi_doc.sql`: câu lệnh SELECT kiểm tra cấu trúc, PL/SQL và đối chiếu số liệu. Không thay đổi dữ liệu.
- `so_do/erd_12_bang.png`: sơ đồ nghiệp vụ lấy từ tài nguyên báo cáo hiện có của dự án, phù hợp cấu trúc 12 bảng người dùng gửi.
- `so_do/logo_utc.jpeg`: logo trường lấy từ tài nguyên bìa BTL hiện có, được chèn vào cả Word và PDF.
- `nguon/noi_dung.cjs`: toàn bộ nội dung và bảng biểu để cập nhật.
- `nguon/tao_tai_lieu.cjs`: dựng Word/PDF, không truy cập Oracle.

Biên soạn theo tài liệu BTL, báo cáo PTTK, sơ đồ và mã nguồn hiện tại ngày **12/12/2026**. Giữ thông tin trường, lớp, nhóm và MSSV theo BTL; **cần điền tên giảng viên môn Oracle** trước khi nộp. Phân công phát biểu do nhóm tự thống nhất, không gán thành tích cá nhân ngoài bằng chứng.

## Cập nhật ngày 13/12/2026

- Bỏ 22 đoạn ghi chú cuối mục, gồm đoạn về 36 test trong tài liệu PTTK cũ theo ảnh phản hồi. Viết lại lời mở đầu theo văn phong báo cáo; bỏ ghi chú sử dụng mục lục khỏi nội dung chính.
- Bổ sung logo UTC và khung bìa đôi vào Word/PDF, giữ thông tin nhóm và MSSV.
- Bổ sung Phụ lục A, trang 29–31: bảng định lượng, lịch sử xuất kho, trừ nguyên liệu khi thanh toán, kiểm tra thiếu tồn, chống thanh toán lặp và thống kê cùng khoảng thời gian.
- Phụ lục là **thiết kế bổ sung**, chưa thay đổi mã ứng dụng hoặc schema Oracle. Mô hình mở rộng đề xuất có 15 bảng; mô hình hiện có vẫn gồm 13 entity.
- Bản trước khi sửa được sao lưu trong `target/report-build/oracle-before-20261213-000447/`.
- Đã kiểm tra XML DOCX, ảnh nhúng, bookmark và bố cục PDF. Thử kiểm tra bằng Word COM bị lỗi phiên đăng nhập `0x80070520`; chưa xác nhận phân trang bằng Word.

Báo cáo phân biệt phần đã có trong mã, phần có script nhưng chưa xác nhận cài đặt và phần đề xuất. Không khẳng định đã có view/function/package, bốn Oracle role nghiệp vụ, tự trừ kho khi bán món hoặc kiểm thử Oracle hoàn chỉnh. Trong lần biên soạn không chạy ứng dụng, Maven hay Oracle; không dùng lại số test đạt từ tài liệu cũ làm kết quả mới.

PDF được kiểm tra tự động về khổ trang và giới hạn nội dung. Word có ngắt trang và cùng nội dung, nhưng có thể phân trang khác theo trình soạn thảo; chưa mở để xác nhận phân trang bằng Microsoft Word trên môi trường này. Sau khi sửa Word, xuất PDF mới và đối chiếu lại mục lục. Footer Word dùng trường PAGE để hiển thị số trang.

Để tái tạo, dùng Node.js với `pdf-lib` và `@pdf-lib/fontkit` đã có trong `target/report-build/pdf-tools/node_modules`, hoặc cài hai gói đó vào môi trường của bạn. Font mặc định lấy từ `C:/Windows/Fonts`; có thể đặt `NHHS_FONT_DIR` tới thư mục có `times.ttf`, `timesbd.ttf`, `timesi.ttf`, `consola.ttf`. Chạy từ thư mục gốc repository:

```powershell
node BaoCao_Oracle/nguon/tao_tai_lieu.cjs
```

Lệnh chỉ tái tạo các báo cáo trong thư mục `BaoCao_Oracle`. Chỉnh sửa trực tiếp Word sẽ không được nhập ngược vào `noi_dung.cjs`.
