const p = text => ({kind:'p',text});
const h = text => ({kind:'h',text});
const note = text => ({kind:'note',text});
const code = text => ({kind:'code',text});
const table = (headers,rows,widths) => ({kind:'table',headers,rows,widths});
const page = (title,blocks,chapter='') => ({title,blocks,chapter});
const report = [
page('TRANG BÌA',[], 'cover'),
page('MỤC LỤC',[], 'toc'),
page('LỜI MỞ ĐẦU VÀ PHẠM VI BÁO CÁO',[
p('Trong hoạt động của nhà hàng hải sản, dữ liệu về khách hàng, bàn ăn, thực đơn, hóa đơn và nguyên liệu luôn liên quan với nhau. Một sai sót khi ghi nhận món, cập nhật tồn kho hoặc thanh toán có thể làm sai chứng từ và số liệu quản lý. Vì vậy, cơ sở dữ liệu cần được tổ chức có cấu trúc, có ràng buộc và có cơ chế xử lý giao dịch.'),
p('Nhóm 21 thực hiện đề tài “Hệ thống quản lý nhà hàng hải sản” để vận dụng kiến thức môn Oracle vào một ứng dụng có nghiệp vụ cụ thể. Báo cáo tập trung giải thích cách thiết kế mô hình quan hệ, lựa chọn kiểu dữ liệu, sử dụng SQL, tổ chức PL/SQL, quản lý giao dịch, phân quyền và kết nối Oracle với Java. Giao diện web là phương tiện để quan sát việc đọc và cập nhật dữ liệu.'),
h('Mục tiêu và phương pháp thực hiện'),
p('Nhóm tiếp cận đề tài từ phân tích nghiệp vụ, xây dựng mô hình quan hệ và xác định các ràng buộc dữ liệu. Trên cơ sở đó, nhóm tổ chức bảng, khóa, truy vấn và các xử lý liên quan đến chứng từ; đồng thời tích hợp Oracle với ứng dụng Java để theo dõi và kiểm chứng kết quả trên thực tế.'),
p('Nội dung báo cáo gồm thiết kế cơ sở dữ liệu; SQL và triển khai dữ liệu; ứng dụng PL/SQL; giao dịch và xử lý đồng thời; user, role và privilege; tích hợp và kiểm chứng; kết quả và bài học. Các ví dụ sử dụng số lượng, đơn giá và trạng thái gần với hoạt động nhà hàng hải sản để làm rõ ý nghĩa của từng kiến thức.'),
h('Phạm vi nghiên cứu'),
p('Báo cáo tập trung vào dữ liệu quản lý của một nhà hàng, gồm khách hàng, bàn ăn, đặt bàn theo khung giờ, thực đơn, nhân viên, tài khoản, bán hàng và nhập nguyên liệu. Các hướng mở rộng được trình bày riêng để phân biệt rõ với phần đã cài đặt. Căn cứ thực hiện gồm tài liệu bài tập lớn, sơ đồ cơ sở dữ liệu và mã nguồn hiện tại của nhóm.'),
]),
page('1. BÀI TOÁN VÀ MỤC TIÊU ỨNG DỤNG ORACLE',[
h('1.1. Bài toán nghiệp vụ'),
p('Hệ thống quản lý nội bộ cho một nhà hàng, bao gồm quản lý khách hàng, bàn ăn và đặt bàn theo khung giờ; quản lý loại món, món ăn, nhân viên và tài khoản; lập hóa đơn, trừ tiền cọc, xác nhận món và thanh toán; quản lý nhà cung cấp, nguyên liệu, phiếu nhập và báo cáo doanh thu. Khách hàng và nhà cung cấp là đối tượng lưu trữ, chưa có cổng đăng nhập riêng.'),
h('1.2. Những vấn đề cần giải quyết bằng dữ liệu'),
table(['Tình huống','Yêu cầu đối với cơ sở dữ liệu'],[
['Một hóa đơn gọi nhiều món','Tách HOA_DON và CT_HOA_DON; mỗi dòng lưu món, số lượng, đơn giá tại thời điểm gọi và thành tiền.'],
['Đặt bàn theo khung giờ và tiền cọc','Lưu giờ bắt đầu, giờ kết thúc để tránh đặt trùng bàn; nối đặt bàn sang hóa đơn để trừ tiền cọc.'],
['Một phiếu nhập nhiều nguyên liệu','Tách PHIEU_NHAP và CT_PHIEU_NHAP; bảo vệ quan hệ với nhà cung cấp, nhân viên.'],
['Lỗi giữa lúc lưu chứng từ','Gộp các thay đổi liên quan trong cùng giao dịch; tránh chỉ lưu được một phần.'],
['Nhiều người sửa cùng chứng từ','Khóa bản ghi và kiểm tra phiên bản trên cả hóa đơn lẫn phiếu nhập để tránh ghi đè dữ liệu cũ.'],
['Cần thống kê doanh thu','Chỉ tổng hợp hóa đơn đã thanh toán theo thời điểm thanh toán và đúng khoảng ngày.']],[.34,.66]),
h('1.3. Mục tiêu học phần'),
p('Sau dự án, nhóm cần giải thích được vì sao phải tách bảng, vai trò của khóa chính/khóa ngoại và ràng buộc kiểm tra, sự khác nhau giữa SQL và PL/SQL, vai trò của COMMIT/ROLLBACK, cũng như sự khác nhau giữa phân quyền Oracle và phân quyền ứng dụng.'),
p('Phạm vi hiện tại đã ghi nhận hình thức thanh toán tại quầy (tiền mặt, chuyển khoản, thẻ), thiết lập định lượng món và tự động trừ kho nguyên liệu khi thanh toán; chưa bao gồm quản lý nhiều chi nhánh, cổng thanh toán trực tuyến hay tính lợi nhuận đầy đủ.')
]),
page('2.1. MÔ HÌNH QUAN HỆ 15 BẢNG',[
{kind:'image',path:'so_do/erd_15_bang.png',width:455,caption:'Hình 2.1. Mô hình quan hệ 15 bảng và 18 khóa ngoại của hệ thống quản lý nhà hàng hải sản.'},
p('Từ 12 bảng nghiệp vụ cơ bản, hệ thống bổ sung TAI_KHOAN (nối 1–1 với NHAN_VIEN để đăng nhập, phân quyền), cùng hai bảng DINH_LUONG_MON và XUAT_KHO_HOA_DON (nối món ăn và hóa đơn với nguyên liệu để tự trừ kho khi thanh toán), đồng thời nối 1–1 DAT_BAN sang HOA_DON để khấu trừ tiền cọc.'),
], 'CHƯƠNG 2. THIẾT KẾ CƠ SỞ DỮ LIỆU'),
page('2.2. KHÓA VÀ CÁC QUAN HỆ CHÍNH',[
table(['Quan hệ cha → con','Khóa tham chiếu ở bảng con'],[
['KHACH_HANG → DAT_BAN','DAT_BAN.MA_KH'],
['BAN_AN → DAT_BAN','DAT_BAN.MA_BAN'],
['DAT_BAN → HOA_DON (1–1)','HOA_DON.MA_DAT (để trống nếu vãng lai)'],
['LOAI_MON → MON_AN','MON_AN.MA_LOAI'],
['BAN_AN / NHAN_VIEN / KHACH_HANG → HOA_DON','HOA_DON.MA_BAN, MA_NV, MA_KH (tùy chọn)'],
['HOA_DON → CT_HOA_DON','CT_HOA_DON.MA_HD'],
['MON_AN → CT_HOA_DON','CT_HOA_DON.MA_MON'],
['NHAN_VIEN → TAI_KHOAN (1–1)','TAI_KHOAN.MA_NV (duy nhất)'],
['MON_AN → DINH_LUONG_MON','DINH_LUONG_MON.MA_MON'],
['NGUYEN_LIEU → DINH_LUONG_MON','DINH_LUONG_MON.MA_NL'],
['HOA_DON → XUAT_KHO_HOA_DON','XUAT_KHO_HOA_DON.MA_HD'],
['NGUYEN_LIEU → XUAT_KHO_HOA_DON','XUAT_KHO_HOA_DON.MA_NL'],
['NHA_CUNG_CAP / NHAN_VIEN → PHIEU_NHAP','PHIEU_NHAP.MA_NCC, PHIEU_NHAP.MA_NV'],
['PHIEU_NHAP / NGUYEN_LIEU → CT_PHIEU_NHAP','CT_PHIEU_NHAP.MA_PN, CT_PHIEU_NHAP.MA_NL']],[.48,.52]),
p('Tổng cộng hệ thống có 18 khóa ngoại thực sự được cài đặt trong Oracle. Đa số quan hệ có dạng một–nhiều; riêng DAT_BAN → HOA_DON và NHAN_VIEN → TAI_KHOAN có thêm ràng buộc duy nhất để giữ quan hệ một–một.'),
p('Các bảng trung gian CT_HOA_DON, CT_PHIEU_NHAP, DINH_LUONG_MON và XUAT_KHO_HOA_DON đều dùng khóa chính ghép hai cột để tránh trùng dòng và lưu riêng số lượng, đơn giá hoặc định mức của từng cặp đối tượng.'),
]),
page('2.3. DỮ LIỆU KHÁCH HÀNG, BÀN VÀ ĐẶT BÀN',[
table(['Bảng / khóa','Thuộc tính và kiểu dữ liệu'],[
['KHACH_HANG\nPK: MA_KH','MA_KH NUMBER; HO_TEN VARCHAR2(100); SDT VARCHAR2(15), duy nhất; EMAIL VARCHAR2(100); DIEM_TICH_LUY NUMBER(10,0), không âm.'],
['BAN_AN\nPK: MA_BAN','MA_BAN NUMBER; TEN_BAN VARCHAR2(50); KHU_VUC VARCHAR2(50) (không trùng tên trong cùng khu vực); SO_CHO NUMBER > 0; TRANG_THAI VARCHAR2(20).'],
['DAT_BAN\nPK: MA_DAT','MA_DAT, MA_KH, MA_BAN NUMBER; NGAY_DAT DATE; THOI_GIAN_BAT_DAU, THOI_GIAN_KET_THUC TIMESTAMP; SO_NGUOI > 0; TIEN_COC NUMBER(12,2); TRANG_THAI VARCHAR2(20).']],[.28,.72]),
h('Ý nghĩa nghiệp vụ'),
p('KHACH_HANG lưu hồ sơ dùng lại cho nhiều lượt đặt và hóa đơn. BAN_AN lưu đặc điểm và trạng thái hiện tại của bàn. DAT_BAN lưu từng lần đặt theo khung giờ, tránh ghi đè lịch sử lên bảng khách hoặc bảng bàn.'),
p('Để dữ liệu nhất quán và dễ kiểm tra, toàn bộ trạng thái trong cơ sở dữ liệu được lưu thống nhất bằng mã chữ hoa không dấu, còn giao diện hiển thị tiếng Việt có dấu. Ví dụ trạng thái bàn lưu TRONG, DA_DAT, DANG_DUNG; trạng thái đặt bàn lưu CHO_XAC_NHAN, DA_XAC_NHAN, DA_HUY và HOAN_THANH.'),
h('Xử lý khung giờ đặt bàn'),
p('Bổ sung giờ bắt đầu và giờ kết thúc (với ràng buộc giờ kết thúc sau giờ bắt đầu) giúp hệ thống chặn đặt trùng lịch trên cùng một bàn. Khi khách đặt bàn cho ngày hôm sau, bàn vẫn giữ trạng thái trống cho khách dùng bữa trong ngày hôm nay. Riêng DIEM_TICH_LUY hiện mới là trường lưu trữ, chưa có quy trình tự cộng điểm.')
]),
page('2.4. DỮ LIỆU THỰC ĐƠN VÀ NHÂN VIÊN',[
table(['Bảng / khóa','Thuộc tính và kiểu dữ liệu'],[
['LOAI_MON\nPK: MA_LOAI','MA_LOAI NUMBER; TEN_LOAI VARCHAR2(100); MO_TA VARCHAR2(255); TRANG_THAI VARCHAR2(20) (HOAT_DONG, TAM_DUNG).'],
['MON_AN\nPK: MA_MON\nFK: MA_LOAI','MA_MON, MA_LOAI NUMBER; TEN_MON VARCHAR2(150); DON_VI VARCHAR2(20); DON_GIA NUMBER(12,2); TRANG_THAI VARCHAR2(20) (DANG_PHUC_VU, TAM_HET); HINH_ANH và MO_TA (1000).'],
['NHAN_VIEN\nPK: MA_NV','MA_NV NUMBER; HO_TEN VARCHAR2(100); GIOI_TINH (10); SDT (15); CHUC_VU (50); LUONG NUMBER(12,2); NGAY_VAO_LAM DATE; EMAIL (100); CA_LAM_VIEC (100); TRANG_THAI (30).']],[.28,.72]),
p('Một loại món có nhiều món; mỗi món bắt buộc thuộc một loại. Khi loại đã có món, món đã phát sinh hóa đơn, hoặc nhân viên đã gắn với hóa đơn, phiếu nhập hay tài khoản, hệ thống kiểm tra và chặn xóa để giữ lịch sử. Đổi trạng thái (như tạm hết món hoặc nhân viên đã nghỉ việc) là cách xử lý phù hợp.'),
h('Lựa chọn kiểu dữ liệu'),
p('Tên, đơn vị, trạng thái và số điện thoại được lưu dạng chuỗi. Số điện thoại không dùng NUMBER vì cần giữ số 0 ở đầu và không dùng để tính toán. Giá món và lương dùng NUMBER có phần thập phân; Java dùng BigDecimal để tránh sai số khi tính tiền. Ngày vào làm dùng DATE.'),
p('Với tiếng Việt có dấu, cơ sở dữ liệu cần dùng bộ ký tự UTF-8 (AL32UTF8) và thiết lập đúng bộ mã khi chạy script để tránh lỗi hiển thị chữ.'),
]),
page('2.5. DỮ LIỆU HÓA ĐƠN VÀ TÀI KHOẢN',[
table(['Bảng / khóa','Các thuộc tính'],[
['HOA_DON\nPK: MA_HD','MA_HD, MA_BAN, MA_NV, MA_KH, MA_DAT (tùy chọn): NUMBER; NGAY_LAP: DATE; GIAM_GIA, TIEN_COC_TRU: NUMBER(12,2); TONG_TIEN: NUMBER(14,2); TRANG_THAI, PHUONG_THUC_TT: VARCHAR2(20); THOI_DIEM_THANH_TOAN: TIMESTAMP; PHIEN_BAN: NUMBER.'],
['CT_HOA_DON\nPK: (MA_HD, MA_MON)','MA_HD, MA_MON: NUMBER; SO_LUONG, SO_LUONG_DA_XAC_NHAN: NUMBER(10,2); DON_GIA: NUMBER(12,2); THANH_TIEN: NUMBER(14,2).'],
['TAI_KHOAN\nPK: MA_TK','MA_TK, MA_NV (duy nhất): NUMBER; HO_TEN (100); TEN_DANG_NHAP (30, duy nhất); MAT_KHAU (100, băm BCrypt); VAI_TRO, TRANG_THAI (HOAT_DONG, KHOA): chuỗi 20.']],[.29,.71]),
h('Đơn giá lịch sử và khấu trừ tiền cọc'),
p('MON_AN.DON_GIA là giá bán hiện tại, còn CT_HOA_DON.DON_GIA ghi đơn giá tại thời điểm gọi món. Khi sửa hóa đơn chưa thanh toán, hệ thống giữ nguyên đơn giá cũ của các món đã gọi và chỉ lấy giá mới cho món mới thêm, nhờ đó số liệu không bị thay đổi khi thực đơn điều chỉnh giá.'),
p('Hệ thống tính THANH_TIEN = SO_LUONG × DON_GIA và TONG_TIEN = max(0, tổng thành tiền − giảm giá). Doanh thu báo cáo dùng TONG_TIEN của hóa đơn đã thanh toán; tiền cọc (TIEN_COC_TRU) chỉ trừ vào số tiền khách còn phải thanh toán tại quầy để không làm hụt doanh thu thực của nhà hàng.'),
]),
page('2.6. DỮ LIỆU KHO VÀ NHẬP HÀNG',[
table(['Bảng / khóa','Thuộc tính theo script kho'],[
['NHA_CUNG_CAP\nPK: MA_NCC','MA_NCC NUMBER(19); TEN_NCC VARCHAR2(150 CHAR); SDT VARCHAR2(15 CHAR); DIA_CHI VARCHAR2(200 CHAR); EMAIL VARCHAR2(100 CHAR).'],
['NGUYEN_LIEU\nPK: MA_NL','MA_NL NUMBER(19); TEN_NL VARCHAR2(100 CHAR), duy nhất; DON_VI VARCHAR2(20 CHAR); SO_LUONG_TON NUMBER(10,2); TRANG_THAI VARCHAR2(20 CHAR).'],
['PHIEU_NHAP\nPK: MA_PN','MA_PN, MA_NCC, MA_NV: NUMBER(19); NGAY_NHAP DATE; TONG_TIEN NUMBER(14,2); PHIEN_BAN NUMBER(19) DEFAULT 0 NOT NULL.'],
['CT_PHIEU_NHAP\nPK: (MA_PN, MA_NL)','MA_PN, MA_NL: NUMBER(19); SO_LUONG NUMBER(10,2); DON_GIA NUMBER(12,2); THANH_TIEN NUMBER(14,2).']],[.30,.70]),
p('PHIEU_NHAP lưu thông tin chung: nhà cung cấp, nhân viên lập phiếu (có khóa ngoại nối NHAN_VIEN), ngày nhập và tổng tiền. CT_PHIEU_NHAP lưu từng nguyên liệu cùng số lượng, đơn giá và thành tiền. Tên nguyên liệu có ràng buộc duy nhất để tránh tạo trùng mặt hàng trong kho.'),
p('Cột PHIEN_BAN giúp phát hiện biểu mẫu cũ: khi nhiều người cùng mở một phiếu nhập để sửa, người lưu sau sẽ bị từ chối nếu dữ liệu đã thay đổi.'),
h('Liên kết bán hàng và tồn kho'),
p('Hệ thống bổ sung hai bảng DINH_LUONG_MON và XUAT_KHO_HOA_DON để gắn món ăn với nguyên liệu: tồn kho tăng khi lập/sửa phiếu nhập và tự động trừ đúng theo định lượng khi thanh toán hóa đơn. Chi tiết quy trình trừ kho và thống kê nhập–xuất–tồn được trình bày tại Phụ lục A.'),
]),
page('2.7. CHUẨN HÓA VÀ BẢO VỆ TÍNH TOÀN VẸN',[
h('Chuẩn hóa dữ liệu'),
p('Thiết kế tách riêng khách hàng, nhân viên, loại món, món ăn và nhà cung cấp để tránh lặp thông tin trên nhiều chứng từ. Các bảng chi tiết thể hiện từng dòng giao dịch, không lưu nhiều món hay nguyên liệu trong một ô. Cách tách này giúp giảm bất thường khi thêm, sửa, xóa và hướng tới dạng chuẩn 3NF cho phần danh mục.'),
p('Các cột tính toán như THANH_TIEN, TONG_TIEN và SO_LUONG_TON được lưu lại để thuận tiện tra cứu và thống kê, nên cần được đồng bộ chặt chẽ trong mỗi giao dịch.'),
table(['Cơ chế','Áp dụng trong hệ thống'],[
['PRIMARY KEY','Định danh duy nhất bản ghi ở cả 15 bảng (13 bảng chính và 2 bảng định lượng/xuất kho); các bảng chi tiết dùng khóa ghép chống trùng dòng.'],
['FOREIGN KEY','Cài đặt đủ 18 khóa ngoại trong Oracle bảo vệ toàn bộ quan hệ cha–con.'],
['UNIQUE / NOT NULL','6 ràng buộc duy nhất (tên đăng nhập, số điện thoại khách, tên bàn theo khu vực, tên nguyên liệu, mã đặt bàn trên hóa đơn, mã nhân viên trên tài khoản).'],
['CHECK','27 ràng buộc kiểm tra tập trạng thái hợp lệ, định mức > 0, lượng xuất > 0, tiền/tồn/điểm không âm, số chỗ > 0 và giờ kết thúc sau giờ bắt đầu.'],
['INDEX & Service','14 chỉ mục hỗ trợ khóa ngoại, lịch đặt bàn, xuất kho và báo cáo; tầng service kiểm tra nghiệp vụ nhiều bảng trước khi ghi hoặc xóa.']],[.28,.72]),
p('CHECK cần đi kèm NOT NULL khi không chấp nhận giá trị rỗng. Việc kết hợp kiểm tra ở ứng dụng với ràng buộc ngay trong Oracle giúp bảo vệ dữ liệu cả khi có thao tác trực tiếp từ SQL Developer. [1]'),
]),
page('3.1. SCHEMA, KIỂU DỮ LIỆU VÀ SINH MÃ',[
h('Môi trường cấu hình của dự án'),
p('Ứng dụng cấu hình kết nối JDBC Thin tới dịch vụ FREEPDB1 ở localhost:1521 và sử dụng schema NHHS_APP. Các biến DB_URL, DB_USERNAME và DB_PASSWORD cho phép đổi thông số kết nối linh hoạt theo từng máy cài đặt.'),
table(['Nhóm bảng','Cơ chế sinh mã trong entity'],[
['BAN_AN, KHACH_HANG, DAT_BAN, HOA_DON','Cột tự tăng (IDENTITY); khi thêm bằng SQL trực tiếp chỉ cần bỏ cột mã để Oracle tự sinh.'],
['NHAN_VIEN, LOAI_MON, MON_AN','Sequence riêng: SEQ_NHAN_VIEN, SEQ_LOAI_MON, SEQ_MON_AN.'],
['NHA_CUNG_CAP, NGUYEN_LIEU, PHIEU_NHAP','Sequence riêng: SEQ_NHA_CUNG_CAP, SEQ_NGUYEN_LIEU, SEQ_PHIEU_NHAP.'],
['TAI_KHOAN','SEQ_TAI_KHOAN; tên đăng nhập và mã nhân viên liên kết được bảo vệ duy nhất.'],
['CT_HOA_DON, CT_PHIEU_NHAP,\nDINH_LUONG_MON, XUAT_KHO_HOA_DON','Không sinh mã đơn; dùng khóa ghép từ hai bảng liên quan.']],[.48,.52]),
code('SELECT USER FROM DUAL;\nSELECT SEQUENCE_NAME FROM USER_SEQUENCES;\nSELECT TABLE_NAME, COLUMN_NAME, GENERATION_TYPE\nFROM USER_TAB_IDENTITY_COLS;'),
p('Sequence cấp số độc lập với COMMIT hoặc ROLLBACK nên có thể xuất hiện khoảng trống mã; không dùng tính liên tục của mã để suy ra mất dữ liệu. Các sequence đặt bước nhảy bằng 1 và cần đồng bộ lại nếu từng chèn mã thủ công. [2]'),
], 'CHƯƠNG 3. SQL VÀ TRIỂN KHAI DỮ LIỆU'),
page('3.2. MINH HỌA DDL VÀ THAO TÁC DỮ LIỆU',[
p('Đoạn sau trích cấu trúc bảng NGUYEN_LIEU trong 01_inventory.sql để minh họa cách khai báo kiểu dữ liệu, giá trị mặc định và ràng buộc CHECK. Với schema đã có sẵn dữ liệu, nhóm bổ sung script 06_chuan_hoa_toan_ven_v2.sql để nâng cấp cột, chuẩn hóa trạng thái và thêm đủ ràng buộc mà không mất dữ liệu cũ.'),
code("CREATE TABLE NGUYEN_LIEU (\n  MA_NL NUMBER(19) PRIMARY KEY,\n  TEN_NL VARCHAR2(100 CHAR) NOT NULL,\n  DON_VI VARCHAR2(20 CHAR) NOT NULL,\n  SO_LUONG_TON NUMBER(10,2) DEFAULT 0 NOT NULL,\n  TRANG_THAI VARCHAR2(20 CHAR)\n    DEFAULT 'HOAT_DONG' NOT NULL,\n  CONSTRAINT CK_NL_TON CHECK (SO_LUONG_TON >= 0),\n  CONSTRAINT CK_NL_TRANG_THAI CHECK\n    (TRANG_THAI IN ('HOAT_DONG','NGUNG_SU_DUNG'))\n);"),
h('Ví dụ DML trong phiên thử nghiệm'),
code("INSERT INTO NGUYEN_LIEU\n  (MA_NL, TEN_NL, DON_VI, SO_LUONG_TON, TRANG_THAI)\nVALUES (SEQ_NGUYEN_LIEU.NEXTVAL,\n        'Tom minh hoa', 'Kg', 0, 'HOAT_DONG');\nSELECT MA_NL, TEN_NL, SO_LUONG_TON FROM NGUYEN_LIEU;\nROLLBACK; -- Huy dong minh hoa, khong luu vao bang"),
p('DDL định nghĩa cấu trúc như CREATE TABLE, ALTER TABLE và CREATE INDEX. DML đọc/ghi dữ liệu như SELECT, INSERT, UPDATE và DELETE. COMMIT xác nhận giao dịch, còn ROLLBACK hủy thay đổi chưa lưu. Lưu ý DDL trong Oracle tự động xác nhận giao dịch trước đó nên không dùng ROLLBACK để hoàn tác lệnh tạo/sửa bảng. [3]'),
]),
page('3.3. TRUY VẤN LIÊN KẾT VÀ TỔNG HỢP',[
h('Tra cứu nội dung một hóa đơn'),
code('SELECT h.MA_HD, b.TEN_BAN, n.HO_TEN AS NHAN_VIEN,\n       m.TEN_MON, c.SO_LUONG, c.DON_GIA, c.THANH_TIEN\nFROM HOA_DON h\nJOIN BAN_AN b ON b.MA_BAN = h.MA_BAN\nJOIN NHAN_VIEN n ON n.MA_NV = h.MA_NV\nJOIN CT_HOA_DON c ON c.MA_HD = h.MA_HD\nJOIN MON_AN m ON m.MA_MON = c.MA_MON\nWHERE h.MA_HD = :ma_hd\nORDER BY m.MA_MON;'),
p('JOIN kết nối các bản ghi qua khóa ngoại để đưa dữ liệu đã tách bảng thành thông tin dễ đọc. Tham số :ma_hd giúp tách giá trị đầu vào khỏi câu lệnh SQL. Khi cần rà soát dữ liệu thiếu liên kết, có thể dùng LEFT JOIN thay vì INNER JOIN.'),
h('Đếm số món của từng loại, kể cả loại chưa có món'),
code('SELECT l.MA_LOAI, l.TEN_LOAI, COUNT(m.MA_MON) AS SO_MON\nFROM LOAI_MON l\nLEFT JOIN MON_AN m ON m.MA_LOAI = l.MA_LOAI\nGROUP BY l.MA_LOAI, l.TEN_LOAI\nORDER BY l.MA_LOAI;'),
p('LEFT JOIN giữ lại loại chưa có món ăn. COUNT(m.MA_MON) trả về 0 cho loại trống, còn COUNT(*) sẽ đếm cả dòng rỗng của phép nối nên không phù hợp để đếm số món. GROUP BY giúp tổng hợp dữ liệu chi tiết thành số liệu quản lý.'),
]),
page('3.4. DOANH THU VÀ MÓN BÁN CHẠY',[
h('Doanh thu sau giảm giá theo khoảng thời gian'),
code("SELECT NVL(SUM(TONG_TIEN), 0) AS DOANH_THU\nFROM HOA_DON\nWHERE TRANG_THAI = 'DA_THANH_TOAN'\n  AND COALESCE(THOI_DIEM_THANH_TOAN,\n               CAST(NGAY_LAP AS TIMESTAMP)) >= :tu_ngay\n  AND COALESCE(THOI_DIEM_THANH_TOAN,\n               CAST(NGAY_LAP AS TIMESTAMP)) < :den_ngay;"),
p('Truy vấn chỉ cộng các hóa đơn mang trạng thái DA_THANH_TOAN và lọc theo thời điểm thanh toán (nếu chứng từ cũ chưa có giờ thanh toán thì lấy theo ngày lập). Khoảng nửa mở [từ ngày 00:00, ngày sau ngày kết thúc 00:00) bao trùm trọn ngày cuối. Hàm NVL đưa kết quả rỗng về 0.'),
h('Tổng hợp món bán chạy'),
code("SELECT m.MA_MON, m.TEN_MON,\n       SUM(c.SO_LUONG) AS TONG_SO_LUONG,\n       SUM(c.THANH_TIEN) AS TIEN_MON_TRUOC_GIAM\nFROM CT_HOA_DON c\nJOIN HOA_DON h ON h.MA_HD = c.MA_HD\nJOIN MON_AN m ON m.MA_MON = c.MA_MON\nWHERE h.TRANG_THAI = 'DA_THANH_TOAN'\nGROUP BY m.MA_MON, m.TEN_MON\nORDER BY TONG_SO_LUONG DESC;"),
p('Ví dụ: hai món có thành tiền 360.000 và 240.000 đồng, giảm giá 50.000 đồng thì doanh thu thực là 550.000 đồng; tổng tiền món trước giảm là 600.000 đồng. Không cộng TONG_TIEN sau khi JOIN trực tiếp với nhiều dòng chi tiết vì tổng hóa đơn sẽ bị cộng lặp.'),
]),
page('4.1. PROCEDURE CẬP NHẬT TỒN KHO',[
p('Tệp 02_routines.sql định nghĩa thủ tục SP_CAP_NHAT_TON_KHO nhận mã nguyên liệu và lượng tăng/giảm; từ chối chênh lệch không hợp lệ, tồn âm hoặc tồn vượt giới hạn. Đoạn dưới giữ nguyên logic chính:'),
code("CREATE OR REPLACE PROCEDURE SP_CAP_NHAT_TON_KHO (\n  P_MA_NL IN NGUYEN_LIEU.MA_NL%TYPE,\n  P_CHENH_LECH IN NUMBER\n) AS\nBEGIN\n  IF P_CHENH_LECH IS NULL OR\n     P_CHENH_LECH <> ROUND(P_CHENH_LECH, 2) THEN\n    RAISE_APPLICATION_ERROR(-20001, 'Sai do chinh xac');\n  END IF;\n  UPDATE NGUYEN_LIEU\n     SET SO_LUONG_TON = SO_LUONG_TON + P_CHENH_LECH\n   WHERE MA_NL = P_MA_NL\n     AND SO_LUONG_TON + P_CHENH_LECH\n         BETWEEN 0 AND 99999999.99;\n  IF SQL%ROWCOUNT = 0 THEN\n    RAISE_APPLICATION_ERROR(-20002, 'Khong the cap nhat ton');\n  END IF;\nEND;\n/"),
p('%TYPE lấy kiểu theo cột hiện có để tránh khai báo lặp. SQL%ROWCOUNT kiểm tra có dòng nào được cập nhật hay không. RAISE_APPLICATION_ERROR trả thông báo lỗi nghiệp vụ về chương trình gọi. Đặt điều kiện kiểm tra ngay trong câu UPDATE giúp tính toán dựa trên giá trị mới nhất trong database.'),
p('Procedure không tự COMMIT để bên gọi gộp chung vào giao dịch của phiếu nhập. Hiện ứng dụng web xử lý tồn kho qua tầng service Java và dùng thủ tục này cho mục đích quản trị SQL tường minh.'),
], 'CHƯƠNG 4. ỨNG DỤNG PL/SQL'),
page('4.2. TỔNG PHIẾU NHẬP VÀ TRIGGER CHI TIẾT',[
h('Procedure SP_TINH_TONG_PHIEU_NHAP'),
p('Thủ tục trong 02_routines.sql khóa phiếu bằng SELECT ... FOR UPDATE, tính NVL(SUM(THANH_TIEN), 0), kiểm tra giới hạn NUMBER(14,2), rồi cập nhật TONG_TIEN và tăng PHIEN_BAN. Nếu phiếu không tồn tại, ngoại lệ NO_DATA_FOUND được chuyển thành thông báo lỗi nghiệp vụ.'),
h('Trigger TRG_CTPN_THANH_TIEN'),
code("CREATE OR REPLACE TRIGGER TRG_CTPN_THANH_TIEN\nBEFORE INSERT OR UPDATE ON CT_PHIEU_NHAP\nFOR EACH ROW\nBEGIN\n  IF :NEW.SO_LUONG IS NULL OR :NEW.SO_LUONG <= 0\n     OR :NEW.DON_GIA IS NULL OR :NEW.DON_GIA < 0 THEN\n    RAISE_APPLICATION_ERROR(-20005,\n      'So luong phai duong va don gia khong duoc am');\n  END IF;\n  :NEW.THANH_TIEN := ROUND(\n    :NEW.SO_LUONG * :NEW.DON_GIA, 2);\nEND;\n/"),
p('BEFORE chạy trước khi ghi dữ liệu; FOR EACH ROW xử lý từng dòng; :NEW chứa giá trị mới. Khi trigger đã cài và đang bật, Oracle tự động gọi mỗi khi thêm hoặc sửa chi tiết phiếu nhập, kể cả từ SQL Developer. Đây là điểm khác biệt với procedure phải gọi tường minh. [4]'),
p('Trigger này chỉ kiểm tra dòng và tính thành tiền; không tự cộng tồn kho để tránh cộng lặp hai lần cùng tầng ứng dụng.'),
]),
page('4.3. VIEW, FUNCTION VÀ PACKAGE: HƯỚNG MỞ RỘNG',[
p('Trong mã nguồn hiện tại chưa tích hợp sẵn VIEW, FUNCTION hay PACKAGE cho nghiệp vụ nhà hàng. Mục này minh họa cách mở rộng các đối tượng đó trên cùng cấu trúc bảng của dự án:'),
h('View cho báo cáo doanh thu theo ngày'),
code("CREATE OR REPLACE VIEW V_DOANH_THU_NGAY AS\nSELECT TRUNC(COALESCE(THOI_DIEM_THANH_TOAN,\n                      CAST(NGAY_LAP AS TIMESTAMP))) AS NGAY,\n       COUNT(*) AS SO_HOA_DON,\n       SUM(TONG_TIEN) AS DOANH_THU\nFROM HOA_DON\nWHERE TRANG_THAI = 'DA_THANH_TOAN'\nGROUP BY TRUNC(COALESCE(THOI_DIEM_THANH_TOAN,\n                        CAST(NGAY_LAP AS TIMESTAMP)));"),
p('View giúp đóng gói câu truy vấn để dùng lại và làm điểm cấp quyền chỉ đọc cho người xem báo cáo mà không cần mở toàn bộ bảng chi tiết.'),
h('Function tính doanh thu trong package – giao diện đề xuất'),
code('CREATE OR REPLACE PACKAGE PKG_BAO_CAO AS\n  FUNCTION FN_DOANH_THU(\n    P_TU_NGAY DATE, P_DEN_NGAY DATE\n  ) RETURN NUMBER;\nEND PKG_BAO_CAO;\n/'),
p('Function nhận khoảng ngày và trả về một giá trị tổng doanh thu. Package gom các hàm, thủ tục cùng nhóm nghiệp vụ và tách phần khai báo khỏi phần cài đặt (PACKAGE BODY).'),
]),
page('5.1. GIAO DỊCH TRONG ĐẶT BÀN VÀ HÓA ĐƠN',[
p('Một nghiệp vụ ghi nhiều bảng phải được xử lý như một khối thống nhất: hoặc cùng thành công, hoặc cùng hoàn tác khi gặp lỗi. Nhờ vậy tránh được tình trạng đã đổi trạng thái bàn nhưng không lưu được hóa đơn, hoặc lưu thiếu dòng món. [3]'),
table(['Thao tác','Các bước thực hiện trong cùng giao dịch'],[
['Đặt bàn theo giờ','Khóa bàn ăn → kiểm tra không trùng khung giờ → lưu DAT_BAN → chỉ đổi bàn sang DA_DAT nếu đặt trong hôm nay.'],
['Tạo hóa đơn','Khóa bàn và phiếu đặt bàn (nếu có) → tạo HOA_DON kèm tiền cọc trừ → lưu CT_HOA_DON → đổi đặt bàn HOAN_THANH, bàn DANG_DUNG.'],
['Sửa danh sách món','Khóa hóa đơn và kiểm tra phiên bản → giữ nguyên đơn giá cũ của món đã gọi → chặn giảm món đã chốt → tính lại tổng tiền.'],
['Thanh toán','Khóa hóa đơn → cộng gộp và kiểm tra đủ tồn nguyên liệu → trừ kho & ghi XUAT_KHO_HOA_DON → chuyển DA_THANH_TOAN → trả bàn.']],[.27,.73]),
h('Ví dụ và liên hệ ACID'),
p('Ví dụ một hóa đơn gọi tôm 2 kg × 180.000 = 360.000 đồng và mực 1 đĩa × 240.000 = 240.000 đồng, giảm 50.000 đồng thì TONG_TIEN = 550.000 đồng. Nếu dòng mực bị lỗi giữa lúc lưu, toàn bộ hóa đơn, dòng tôm và trạng thái bàn đều được hoàn tác.'),
p('Các giao dịch được đánh dấu @Transactional và kết hợp khóa ghi cùng cột PHIEN_BAN giúp bảo đảm bốn tính chất ACID: không lưu dở chứng từ (Atomicity), giữ đúng ràng buộc (Consistency), tránh hai phiên sửa đè nhau (Isolation) và lưu bền vững sau khi xác nhận (Durability). [3]')
], 'CHƯƠNG 5. GIAO DỊCH VÀ XỬ LÝ ĐỒNG THỜI'),
page('5.2. ĐIỀU CHỈNH TỒN VÀ CHỐNG GHI ĐÈ PHIẾU NHẬP',[
h('Cập nhật theo chênh lệch'),
p('PhieuNhapService lưu phiếu, chi tiết và số tồn trong cùng giao dịch. Khi sửa phiếu, hệ thống tính lượng chênh lệch Δ = lượng mới − lượng cũ cho từng nguyên liệu; khi xóa dòng hoặc xóa phiếu, lượng mới được coi bằng 0. Cách này tránh cộng lặp phần lượng đã nhập từ lần lưu trước.'),
table(['Tình huống minh họa','Cách tính tồn'],[
['Tồn trước nhập: 20 kg; phiếu nhập 10 kg','Tồn sau nhập: 20 + 10 = 30 kg.'],
['Sửa phiếu từ 10 kg xuống 6 kg','Δ = 6 − 10 = −4; tồn mới: 30 − 4 = 26 kg.'],
['Xóa phiếu đang có 6 kg','Δ = 0 − 6 = −6; tồn về 20 kg nếu không có biến động khác.'],
['Phần cần giảm lớn hơn tồn hiện tại','Từ chối thao tác và hoàn tác cả chứng từ.']],[.51,.49]),
h('Cơ chế chống ghi đè và tránh khóa chéo'),
p('Phiếu nhập (cũng như hóa đơn) có cột PHIEN_BAN. Khi mở biểu mẫu, số phiên bản được gửi kèm; nếu người khác đã lưu thay đổi trước đó thì hệ thống từ chối biểu mẫu cũ và yêu cầu tải lại.'),
p('Ngoài ra, các bản ghi nguyên liệu (và bàn ăn khi đặt bàn) đều được khóa theo thứ tự mã tăng dần để tránh tình trạng hai giao dịch chờ khóa chéo nhau (deadlock).'),
]),
page('6.1. PHÂN QUYỀN ỨNG DỤNG VÀ PHÂN QUYỀN ORACLE',[
h('Hai tầng quyền khác nhau'),
p('Ứng dụng kết nối Oracle bằng tài khoản schema cấu hình trong datasource. Người dùng website đăng nhập qua bảng TAI_KHOAN; Spring Security kiểm soát quyền theo VAI_TRO và trạng thái hoạt động. Mỗi tài khoản có thể gắn với một nhân viên (MA_NV) và có chức năng khóa/mở khóa (tài khoản bị khóa không thể đăng nhập, đồng thời chặn tự khóa tài khoản đang dùng).'),
table(['Vai trò website','Quyền chính trên ứng dụng'],[
['ADMIN','Quản trị tài khoản, nhân viên, thực đơn, bàn ăn và mọi nghiệp vụ.'],
['THU_NGAN','Khách hàng, đặt bàn, xem bàn; lập/sửa/xác nhận món và thanh toán hóa đơn. Không xóa hóa đơn và không giảm món đã chốt.'],
['QUAN_LY_KHO','Nhà cung cấp, nguyên liệu, phiếu nhập, tồn kho và thiết lập định lượng món ăn.'],
['KE_TOAN','Đọc báo cáo và xem chứng từ hóa đơn/phiếu nhập; không sửa chứng từ.']],[.27,.73]),
p('Mật khẩu website được băm một chiều bằng BCrypt độ khó 12 trước khi lưu, không thể giải mã ngược. Tên đăng nhập được bảo vệ duy nhất, cùng cơ chế phiên đăng nhập và bảo vệ CSRF của Spring Security.'),
h('Kiến thức Oracle cần phân biệt'),
p('Tạo một dòng trong TAI_KHOAN không tạo ra Oracle User. Trong Oracle, User là tài khoản vào database gắn với schema; System privilege là quyền hệ thống (như CREATE SESSION, CREATE TABLE); Object privilege là quyền trên bảng/thủ tục (như SELECT, EXECUTE); Role là nhóm quyền để cấp phát gọn hơn. [5]'),
], 'CHƯƠNG 6. USER, ROLE VÀ PRIVILEGE'),
page('6.2. THIẾT KẾ QUYỀN ORACLE TỐI THIỂU',[
p('Để bảo mật tốt hơn khi triển khai thực tế, cần tách tài khoản sở hữu cấu trúc bảng khỏi tài khoản chạy ứng dụng và tài khoản chỉ đọc báo cáo. Ví dụ dưới minh họa cách cấp quyền đọc báo cáo bằng role riêng trong Oracle (chưa tạo user phụ trong môi trường phát triển hiện tại):'),
code('-- Nguoi quan tri thuc hien trong dung PDB:\nCREATE ROLE R_NHHS_BAO_CAO;\n-- Chu so huu bang cap quyen doc cho role:\nGRANT SELECT ON NHHS_APP.HOA_DON TO R_NHHS_BAO_CAO;\nGRANT SELECT ON NHHS_APP.CT_HOA_DON TO R_NHHS_BAO_CAO;\nGRANT SELECT ON NHHS_APP.MON_AN TO R_NHHS_BAO_CAO;\n-- Cap cho user bao cao da tao rieng:\nGRANT CREATE SESSION TO NHHS_REPORT;\nGRANT R_NHHS_BAO_CAO TO NHHS_REPORT;'),
p('User NHHS_REPORT truy vấn bằng tên đầy đủ NHHS_APP.HOA_DON. Nếu chỉ cần số liệu tổng hợp, có thể cấp quyền SELECT trên view thay vì mở bảng chi tiết.'),
h('Cách chứng minh quyền và hướng hoàn thiện'),
p('Khi kiểm tra, phiên NHHS_REPORT đọc được dữ liệu cho phép nhưng sẽ bị Oracle từ chối nếu thử chạy lệnh UPDATE hoặc DELETE. Ngoài ra, script cài đặt mẫu đang cấp quyền DBA cho NHHS_APP để tiện dựng môi trường học tập; khi vận hành thực tế cần thu hồi quyền DBA và chỉ cấp các quyền tối thiểu cần thiết. [5]'),
]),
page('7.1. TÍCH HỢP JAVA VỚI ORACLE',[
table(['Tầng','Vai trò trong hệ thống'],[
['Trình duyệt / Thymeleaf','Hiển thị giao diện tiếng Việt và gửi biểu mẫu kèm mã phiên bản.'],
['Controller','Nhận yêu cầu HTTP, gắn mã nhân viên đang đăng nhập và chuyển sang service.'],
['Service','Kiểm tra nghiệp vụ, tính tiền, điều phối giao dịch và khóa dữ liệu.'],
['Repository / JPA / Hibernate','Ánh xạ 15 entity với 15 bảng, thực hiện truy vấn có tham số và khóa ghi.'],
['JDBC / ojdbc17 → Oracle','Truyền lệnh SQL tới Oracle 23c Free; Oracle lưu dữ liệu và thực thi ràng buộc.']],[.34,.66]),
code('spring.datasource.url=${DB_URL:jdbc:oracle:thin:@//localhost:1521/FREEPDB1}\nspring.datasource.driver-class-name=oracle.jdbc.OracleDriver\nspring.jpa.hibernate.ddl-auto=update\nspring.jpa.database-platform=org.hibernate.dialect.OracleDialect'),
p('Luồng nhập kho hoặc lập hóa đơn minh họa rõ sự phối hợp giữa các tầng: người dùng gửi biểu mẫu; service kiểm tra dữ liệu và tính toán trong giao dịch; repository chuyển qua Hibernate và driver ojdbc17 tới Oracle; mọi thay đổi chỉ được xác nhận khi tất cả ràng buộc đều thỏa mãn.'),
p('Các truy vấn đều truyền tham số tách biệt với câu lệnh SQL thay vì ghép chuỗi trực tiếp, giúp mã nguồn gọn gàng và an toàn trước lỗi tiêm SQL.'),
], 'CHƯƠNG 7. TÍCH HỢP VÀ KIỂM CHỨNG'),
page('7.2. KIỂM TRA SCHEMA VÀ ĐỐI TƯỢNG ORACLE',[
h('Đối chiếu cấu trúc trên Oracle'),
p('Kiểm tra trực tiếp trên schema NHHS_APP (Oracle 23c Free) sau khi chạy nâng cấp cho thấy hệ thống có đủ 15 bảng, 18 khóa ngoại, 27 ràng buộc CHECK, 6 ràng buộc UNIQUE và 14 chỉ mục, không có đối tượng lỗi.'),
code("SELECT TABLE_NAME FROM USER_TABLES ORDER BY TABLE_NAME;\nSELECT CONSTRAINT_TYPE, COUNT(*) AS SO_LUONG\nFROM USER_CONSTRAINTS\nWHERE CONSTRAINT_NAME NOT LIKE 'SYS_%'\nGROUP BY CONSTRAINT_TYPE ORDER BY CONSTRAINT_TYPE;\n\nSELECT INDEX_NAME, TABLE_NAME FROM USER_INDEXES\nWHERE INDEX_NAME LIKE 'IX_%' OR INDEX_NAME LIKE 'UK_%'\nORDER BY INDEX_NAME;"),
h('Kiểm tra PL/SQL sau khi cài script'),
code("SELECT OBJECT_NAME, OBJECT_TYPE, STATUS FROM USER_OBJECTS\nWHERE OBJECT_NAME IN ('SP_CAP_NHAT_TON_KHO',\n  'SP_TINH_TONG_PHIEU_NHAP','TRG_CTPN_THANH_TIEN');\nSELECT NAME, TYPE, LINE, TEXT FROM USER_ERRORS\nORDER BY NAME, SEQUENCE;\nSELECT TRIGGER_NAME, STATUS FROM USER_TRIGGERS;"),
p('Trạng thái VALID cho biết thủ tục biên dịch thành công, còn trạng thái ENABLED cho biết trigger đang hoạt động. Cần kiểm tra cả USER_OBJECTS và thử chạy trực tiếp thay vì chỉ nhìn bảng USER_ERRORS rỗng.'),
]),
page('7.3. KỊCH BẢN KIỂM THỬ NGHIỆP VỤ',[
table(['Mã / tình huống','Kết quả kiểm thử'],[
['TC01 – Toàn vẹn dữ liệu','Chặn tham chiếu sai bằng 18 khóa ngoại trên Oracle; chặn xóa bàn, khách, món hoặc nhân viên đang có chứng từ.'],
['TC02 – Đặt bàn theo giờ','Chặn đặt trùng khung giờ cùng bàn; cho phép đặt ca khác; đặt cho ngày sau không khóa bàn hôm nay.'],
['TC03 – Hóa đơn & trừ cọc','Lập hóa đơn từ đặt bàn tự trừ tiền cọc vào số còn phải thu nhưng giữ nguyên doanh thu thực.'],
['TC04 – Giữ giá lịch sử','Đổi giá bán trên thực đơn không làm đổi đơn giá của các món đã gọi khi sửa hóa đơn mở.'],
['TC05 – Chống ghi đè','Mở hai tab cùng sửa hóa đơn hoặc phiếu nhập: tab gửi phiên bản cũ bị từ chối.'],
['TC06 – Sửa/xóa phiếu nhập','Cập nhật tồn kho đúng theo chênh lệch, từ chối tồn âm và hoàn tác nếu có dòng lỗi.'],
['TC07 – Thanh toán & trừ kho','Thanh toán tự trừ tồn kho theo định lượng, ghi XUAT_KHO_HOA_DON, chặn thanh toán lặp và hoàn tác toàn bộ nếu thiếu tồn hoặc nguyên liệu ngừng dùng.'],
['TC08 – Phân quyền & báo cáo','Kế toán chỉ xem, thủ kho thiết lập định lượng, tài khoản bị khóa bị từ chối đăng nhập; báo cáo doanh thu và nhập–xuất–tồn khớp Oracle.']],[.33,.67]),
p('Hệ thống hiện có 47 bài kiểm thử tự động (43 bài Java và 4 bài JavaScript) đều đạt, kết hợp kiểm tra trực tiếp các màn hình và dữ liệu tiếng Việt trên Oracle 23c Free. Bộ kiểm thử Java chạy trên H2 chế độ Oracle để phản hồi nhanh, không thay thế hoàn toàn kiểm thử tải đồng thời cao trên Oracle thật.'),
]),
page('8.1. NHỮNG KIẾN THỨC NHÓM ĐÃ VẬN DỤNG',[
table(['Kiến thức','Minh chứng trong dự án'],[
['Mô hình dữ liệu quan hệ','Thiết kế hoàn chỉnh 15 bảng (13 bảng chính và 2 bảng định lượng/xuất kho) với 18 khóa ngoại, phân biệt rõ quan hệ 1–N, 1–1 và N–N.'],
['Khóa và ràng buộc','Dùng khóa ghép cho các bảng chi tiết và định lượng; cài đủ 18 khóa ngoại, 27 CHECK, 6 UNIQUE và 14 chỉ mục trên Oracle.'],
['Kiểu dữ liệu Oracle','Dùng NUMBER cho mã và tiền, VARCHAR2 cho chuỗi, DATE/TIMESTAMP cho ngày giờ; chuẩn hóa mã trạng thái không dấu.'],
['SQL thao tác và tổng hợp','JOIN nhiều bảng, GROUP BY, SUM, COUNT, lọc hóa đơn đã thanh toán theo thời điểm thanh toán, tránh cộng lặp tổng.'],
['PL/SQL','Xây dựng thủ tục cập nhật tồn kho, tính tổng phiếu nhập và trigger tính thành tiền chi tiết phiếu nhập.'],
['Giao dịch và đồng thời','Dùng @Transactional, khóa ghi và kiểm tra phiên bản cho cả hóa đơn lẫn phiếu nhập; khóa tăng dần tránh deadlock.'],
['Bảo mật dữ liệu','Băm mật khẩu BCrypt, gắn tài khoản với nhân viên, khóa/mở khóa tài khoản; phân biệt quyền web với quyền Oracle.'],
['Tích hợp ứng dụng','Kết nối Spring Boot với Oracle 23c Free qua JDBC/Hibernate; kiểm chứng bằng 47 bài test tự động và chạy thực tế.']],[.30,.70]),
p('Kết quả có ý nghĩa nhất là nhóm đã gắn chặt kiến thức cơ sở dữ liệu với bài toán thực tế: chứng từ được bảo vệ bởi ràng buộc cứng trong Oracle, số liệu lịch sử không bị sai lệch khi đổi giá, và các thao tác đồng thời được kiểm soát an toàn.'),
], 'CHƯƠNG 8. KẾT QUẢ VÀ BÀI HỌC'),
page('8.2. HẠN CHẾ, HƯỚNG PHÁT TRIỂN VÀ KẾT LUẬN',[
h('Những điểm tiếp tục hoàn thiện'),
table(['Ưu tiên','Công việc tiếp theo'],[
['1. Tách quyền user Oracle','Thu hồi quyền DBA trên môi trường vận hành; tách tài khoản quản trị cấu trúc, tài khoản chạy ứng dụng và tài khoản chỉ đọc báo cáo.'],
['2. Hoàn thiện PL/SQL','Cài đặt thường trực thủ tục kho và bổ sung View, Function, Package báo cáo để tái sử dụng trên database.'],
['3. Hoàn kho & hao hụt bếp','Bổ sung quy trình hoàn trả hoặc ghi nhận hao hụt nguyên liệu khi cần hủy món sau khi bếp đã chế biến.'],
['4. Khách hàng thân thiết','Xây dựng quy tắc tự cộng và đổi điểm tích lũy gắn với lịch sử hóa đơn.'],
['5. Vận hành và hiệu năng','Kiểm thử đồng thời tải cao trên Oracle thật, phân tích kế hoạch truy vấn và xây dựng quy trình sao lưu, khôi phục.']],[.33,.67]),
h('Kết luận'),
p('Đề tài giúp nhóm vận dụng kiến thức môn Oracle vào hệ thống quản lý nhà hàng hải sản từ thiết kế mô hình 15 bảng, cài đặt đầy đủ ràng buộc toàn vẹn, viết truy vấn tổng hợp đến xử lý giao dịch trừ kho tự động và kết nối với Java.'),
p('Qua quá trình thực hiện, nhóm hiểu rõ hơn rằng một ứng dụng đáng tin cậy không chỉ dừng ở giao diện, mà cần nền tảng cơ sở dữ liệu chặt chẽ, bảo toàn lịch sử và kiểm soát đồng thời tốt. Các hạng mục mở rộng như tách quyền người dùng Oracle, hoàn thiện Package báo cáo hay quản lý hao hụt bếp là nền tảng để nhóm tiếp tục phát triển.')
]),
page('TÀI LIỆU THAM KHẢO VÀ ĐỐI CHIẾU MÃ NGUỒN',[
h('Tài liệu chính thức Oracle'),
p('[1] Oracle Database SQL Language Reference – constraint. Căn cứ về PRIMARY KEY, FOREIGN KEY, UNIQUE, NOT NULL và CHECK.'),
{kind:'link',text:'https://docs.oracle.com/en/database/oracle/oracle-database/21/sqlrf/constraint.html'},
p('[2] Oracle Database SQL Language Reference – CREATE SEQUENCE. Căn cứ về cấp mã và khoảng trống sequence sau rollback.'),
{kind:'link',text:'https://docs.oracle.com/en/database/oracle/oracle-database/21/sqlrf/CREATE-SEQUENCE.html'},
p('[3] Oracle Database Concepts – Transactions. Căn cứ về giao dịch, COMMIT/ROLLBACK và implicit commit với DDL.'),
{kind:'link',text:'https://docs.oracle.com/en/database/oracle/oracle-database/21/cncpt/transactions.html'},
p('[4] Oracle Database PL/SQL Language Reference – PL/SQL Triggers. Căn cứ về trigger tự chạy theo sự kiện và trigger trên từng dòng.'),
{kind:'link',text:'https://docs.oracle.com/en/database/oracle/oracle-database/21/lnpls/plsql-triggers.html'},
p('[5] Oracle Database Security Guide – Configuring Privilege and Role Authorization. Căn cứ về user, system/object privilege và role.'),
{kind:'link',text:'https://docs.oracle.com/en/database/oracle/oracle-database/21/dbseg/configuring-privilege-and-role-authorization.html'},
h('Tài liệu và mã nguồn nội bộ'),
p('BTL.docx; BaoCao_PTTKHDoiTuong; sơ đồ 15 bảng (BaoCao_Oracle/so_do/erd_15_bang.png); truy vấn demo chỉ đọc (BaoCao_Oracle/demo_oracle_chi_doc.sql).'),
p('Script Oracle (QuanLyNHHS/database/oracle): README.md, 01_inventory.sql, 02_routines.sql, 03_insert_data.sql, 04_du_lieu_kiem_thu.sql, 05_phan_quyen.sql, 06_chuan_hoa_toan_ven_v2.sql, 07_dinh_luong_xuat_kho.sql.'),
p('Mã Java: model/* (gồm TrangThai, DinhLuongMon, XuatKhoHoaDon), repository/*, service/DatBanService, HoaDonService, PhieuNhapService, DinhLuongMonService, BaoCaoService, TaiKhoanService và config/SecurityConfig.'),
])
];

const oral = [
page('KỊCH BẢN TRÌNH BÀY MÔN ORACLE – NHÓM 21',[
p('Đề tài: Hệ thống quản lý nhà hàng hải sản. Thời lượng gợi ý 10–12 phút, gồm phần trình bày và demo ngắn; hỏi đáp thực hiện sau đó. Các đoạn dưới là lời nói gợi ý, ngắn gọn và dễ trình bày.'),
h('0:00–1:00 | Mở đầu và phạm vi'),
p('Kính thưa thầy, nhóm em trình bày việc ứng dụng Oracle trong đề tài quản lý nhà hàng hải sản. Mục tiêu của nhóm là tổ chức dữ liệu chặt chẽ, bảo vệ tính toàn vẹn ngay trong Oracle, xử lý chứng từ nhất quán (kèm trừ kho tự động khi thanh toán) và thống kê chính xác. Hệ thống gồm 15 bảng dữ liệu với 18 khóa ngoại đã cài đặt trên Oracle.'),
h('1:00–2:30 | Giải thích sơ đồ, mở trang 5–6 báo cáo'),
p('Nhóm chia dữ liệu thành các nhóm: khách hàng–bàn–đặt bàn theo khung giờ, thực đơn–nhân viên–tài khoản, hóa đơn, nhập kho và nhóm định lượng–xuất kho. So với 12 bảng ban đầu, hệ thống có thêm TAI_KHOAN nối 1–1 với NHAN_VIEN, nối 1–1 DAT_BAN sang HOA_DON để trừ tiền cọc, cùng DINH_LUONG_MON và XUAT_KHO_HOA_DON để tự trừ nguyên liệu khi thanh toán.'),
h('2:30–3:30 | SQL và dữ liệu, mở trang 11–15'),
p('Toàn bộ trạng thái trong Oracle được chuẩn hóa bằng mã không dấu và bảo vệ bằng 18 khóa ngoại, 27 ràng buộc CHECK, 6 ràng buộc duy nhất và 14 chỉ mục. Doanh thu chỉ cộng các hóa đơn DA_THANH_TOAN theo thời điểm thanh toán, lấy tổng sau giảm giá và không trừ tiền cọc ra khỏi doanh thu thực.'),
note('Điểm nhấn: giải thích ngắn gọn lý do thiết kế và cách tính tiền, không cần đọc thuộc từng tên bảng hay từng dòng SQL.')
]),
page('LỜI TRÌNH BÀY: PL/SQL, GIAO DỊCH VÀ BẢO MẬT',[
h('3:30–5:00 | PL/SQL, mở trang 16–18'),
p('Trong script 02_routines.sql, nhóm xây dựng thủ tục cập nhật tồn kho, thủ tục tính tổng phiếu nhập và trigger tính thành tiền dòng nhập. Thủ tục được gọi tường minh và không tự COMMIT để ghép chung giao dịch; còn trigger tự chạy trước khi ghi dữ liệu để kiểm tra và tính thành tiền (không cộng tồn để tránh cộng lặp với Java). Phần View, Function và Package báo cáo là thiết kế đề xuất để mở rộng thêm.'),
h('5:00–6:30 | Giao dịch và đồng thời, mở trang 19–20'),
p('Các thao tác đặt bàn, lập/thanh toán hóa đơn và nhập kho đều chạy trong giao dịch @Transactional. Đặt bàn có kiểm tra trùng khung giờ và chỉ khóa bàn trong ngày hôm nay. Cả hóa đơn lẫn phiếu nhập đều có cột phiên bản kết hợp khóa ghi để chặn hai người sửa đè lên nhau. Khi sửa hóa đơn mở, đơn giá cũ của món đã gọi vẫn được giữ nguyên; khi sửa phiếu nhập, tồn kho chỉ cộng trừ theo phần chênh lệch mới trừ cũ.'),
h('6:30–7:30 | Phân quyền, mở trang 21–22'),
p('Nhóm tách rõ hai tầng quyền. Trên web, bảng TAI_KHOAN gắn với nhân viên, dùng mật khẩu băm BCrypt, có 4 vai trò (ADMIN, THU_NGAN, QUAN_LY_KHO, KE_TOAN) và chức năng khóa/mở khóa tài khoản. Dưới Oracle là User, Role và Privilege: tạo tài khoản web không tạo ra Oracle User. Hướng hoàn thiện là thu hồi quyền DBA của NHHS_APP và tách riêng user đọc báo cáo.'),
note('Khi demo có thể chạy nhanh tệp demo_oracle_chi_doc.sql để chứng minh trực tiếp các ràng buộc và số liệu trên Oracle.')
]),
page('DEMO NGẮN VÀ KẾT THÚC TRÌNH BÀY',[
h('7:30–10:30 | Demo khoảng 3 phút'),
table(['Bước','Thao tác / điều cần chỉ ra'],[
['1. Kiểm tra Oracle','Chạy demo_oracle_chi_doc.sql để chỉ ra 15 bảng, 18 khóa ngoại, 27 CHECK, 6 UNIQUE và 14 chỉ mục.'],
['2. Định lượng & Hóa đơn','Xem định lượng món (/dinh-luong), mở hóa đơn chưa thanh toán thấy bảng dự kiến trừ kho, thanh toán xong tồn tự giảm và hiện lịch sử xuất kho.'],
['3. Nhập kho & khóa','Tạo/sửa phiếu nhập để thấy tồn kho đổi theo chênh lệch, hoặc mở hai tab để thấy hệ thống chặn phiên bản cũ.'],
['4. Khóa TK & Báo cáo','Thử đăng nhập tài khoản bị khóa bị từ chối; đối chiếu doanh thu và bảng nhập–xuất–tồn trên /bao-cao với SELECT trên Oracle.']],[.26,.74]),
p('Nếu thời gian gấp, chỉ cần chạy bước 1 (chứng minh cấu trúc và ràng buộc trên Oracle) cùng bước 2 và 4 (đối chiếu hóa đơn và doanh thu).'),
h('10:30–12:00 | Bài học và kết luận'),
p('Qua đề tài, nhóm đã hoàn thành 47/47 bài kiểm thử tự động và chạy thực tế trên Oracle 23c Free, bao gồm cả định lượng món ăn và tự động trừ kho khi thanh toán. Hướng tiếp theo là tách quyền Oracle user, hoàn thiện Package báo cáo và bổ sung quản lý hao hụt bếp. Nhóm em xin kết thúc và sẵn sàng trả lời câu hỏi của thầy.'),
h('Chuẩn bị trước buổi báo cáo'),
p('Điền tên giảng viên vào trang bìa; chạy sẵn ứng dụng web nối Oracle 23c Free; mở sẵn SQL Developer với tệp demo_oracle_chi_doc.sql và chuẩn bị sẵn các tài khoản kiểm thử theo từng vai trò.'),
]),
page('CÂU HỎI BẢO VỆ – THIẾT KẾ VÀ SQL',[
h('1. Vì sao sơ đồ có 15 bảng thay vì 12 bảng ban đầu?'),
p('12 bảng ban đầu là nghiệp vụ nhà hàng cơ bản; nhóm bổ sung TAI_KHOAN (nối 1–1 NHAN_VIEN để đăng nhập, phân quyền), DINH_LUONG_MON và XUAT_KHO_HOA_DON để tự trừ nguyên liệu khi thanh toán hóa đơn.'),
h('2. Vì sao chi tiết hóa đơn dùng khóa ghép?'),
p('Mỗi dòng được xác định bởi mã hóa đơn và mã món, giúp ngăn trùng dòng cho cùng một món và lưu riêng số lượng, đơn giá của từng lần gọi.'),
h('3. Làm sao chắc chắn các cột khóa ngoại đã có ràng buộc thật trên Oracle?'),
p('Không chỉ nhìn tên cột mà phải kiểm tra bảng USER_CONSTRAINTS. Dự án đã khai báo đầy đủ quan hệ trên 15 entity và chạy script tạo đủ 18 khóa ngoại thật trong Oracle.'),
h('4. Vì sao dùng BigDecimal và NUMBER cho tiền?'),
p('Để tránh sai số làm tròn của kiểu số thực. NUMBER(12,2) lưu chính xác đến 2 chữ số thập phân, tương ứng kiểu BigDecimal trong Java.'),
h('5. Sequence bị nhảy số sau ROLLBACK có phải lỗi không?'),
p('Không. Sequence cấp mã độc lập với giao dịch để không gây nghẽn; khóa chính chỉ cần duy nhất, không bắt buộc liên tục.'),
h('6. Khi thực đơn đổi giá, hóa đơn cũ có bị đổi tiền không?'),
p('Không. CT_HOA_DON lưu đơn giá riêng tại thời điểm gọi món. Ngay cả khi sửa hóa đơn chưa thanh toán, hệ thống vẫn giữ nguyên đơn giá cũ của các món đã gọi.'),
h('7. Tiền cọc đặt bàn có bị trừ vào doanh thu báo cáo không?'),
p('Không. Doanh thu là tổng tiền sau giảm giá của hóa đơn. Tiền cọc chỉ trừ vào số tiền khách còn phải trả thêm tại quầy để tránh ghi thiếu doanh thu.'),
h('8. Báo cáo doanh thu lọc theo điều kiện nào?'),
p('Chỉ cộng các hóa đơn có trạng thái DA_THANH_TOAN và lọc theo thời điểm thanh toán (nếu thiếu thì lấy theo ngày lập).')
]),
page('CÂU HỎI BẢO VỆ – PL/SQL, GIAO DỊCH VÀ BẢO MẬT',[
h('9. Procedure và trigger khác nhau thế nào?'),
p('Procedure được gọi chủ động khi cần và có tham số. Trigger do Oracle tự chạy theo sự kiện thêm/sửa/xóa khi đang bật. Trigger trong dự án chỉ kiểm tra và tính thành tiền dòng nhập, không cộng tồn kho.'),
h('10. Có @Transactional rồi tại sao vẫn cần khóa và phiên bản?'),
p('@Transactional chỉ gom các lệnh trong một phiên, không phát hiện được biểu mẫu đã mở từ trước bị cũ. Cột PHIEN_BAN và khóa ghi (trên cả hóa đơn và phiếu nhập) giúp từ chối ghi đè dữ liệu cũ.'),
h('11. Vì sao sửa phiếu nhập phải lấy lượng mới trừ lượng cũ?'),
p('Vì lượng cũ đã được cộng vào tồn ở lần lưu trước. Chỉ cộng trừ phần chênh lệch mới tránh cộng lặp; nếu làm tồn âm thì từ chối và hoàn tác.'),
h('12. Dự án đã tự trừ nguyên liệu khi bán món chưa?'),
p('Đã triển khai hoàn chỉnh theo Phụ lục A với hai bảng DINH_LUONG_MON và XUAT_KHO_HOA_DON: khi thanh toán hóa đơn, hệ thống cộng gộp nhu cầu nguyên liệu, khóa tăng dần, kiểm tra đủ tồn, trừ kho và lưu lịch sử trong cùng giao dịch. Nếu thiếu tồn thì hoàn tác toàn bộ.'),
h('13. Vai trò ADMIN trên web có phải quyền DBA Oracle không?'),
p('Không. ADMIN là vai trò ứng dụng trong bảng TAI_KHOAN do Spring Security xử lý, hoàn toàn tách biệt với User và Role của Oracle.'),
h('14. Dự án đã có View, Function và Package nghiệp vụ chưa?'),
p('Chưa tích hợp vào ứng dụng; báo cáo trình bày ở mục 4.3 như hướng mở rộng. Phần PL/SQL đã viết gồm hai thủ tục và một trigger ở module kho.'),
h('15. Test H2 chế độ Oracle có thay được kiểm thử Oracle thật không?'),
p('Không hoàn toàn. 47 test tự động giúp kiểm tra nhanh logic và phân quyền, còn nhóm vẫn chạy script và kiểm tra trực tiếp trên Oracle 23c Free để xác nhận ràng buộc và dữ liệu thật.'),
h('16. Làm thế nào giảm nguy cơ deadlock khi khóa nhiều bản ghi?'),
p('Sắp xếp và khóa các bản ghi theo thứ tự mã tăng dần (như khóa danh sách nguyên liệu khi nhập kho và khóa bàn khi đặt bàn) để tránh vòng chờ chéo nhau.')
])
];

report.push(
page('A.1. ĐỊNH LƯỢNG MÓN VÀ LỊCH SỬ XUẤT KHO',[
p('Để bán món gắn với việc giảm tồn nguyên liệu, hệ thống đã triển khai hai bảng DINH_LUONG_MON và XUAT_KHO_HOA_DON (script 07_dinh_luong_xuat_kho.sql) cùng giao diện thiết lập tại /dinh-luong và bảng nhập–xuất–tồn tại /bao-cao.'),
h('Hai bảng dữ liệu bổ sung'),
table(['Bảng và khóa','Nội dung thiết kế'],[
['DINH_LUONG_MON\nPK: (MA_MON, MA_NL)','MA_MON, MA_NL: NUMBER(19), tham chiếu MON_AN và NGUYEN_LIEU; DINH_MUC: NUMBER(10,4) NOT NULL, CHECK > 0. Lưu lượng nguyên liệu cần cho một đơn vị món bán.'],
['XUAT_KHO_HOA_DON\nPK: (MA_HD, MA_NL)','MA_HD, MA_NL: NUMBER(19), tham chiếu HOA_DON và NGUYEN_LIEU; SO_LUONG_XUAT: NUMBER(10,2) NOT NULL, CHECK > 0; THOI_DIEM_XUAT: TIMESTAMP NOT NULL. Lưu lượng thực tế đã trừ theo hóa đơn.']],[.34,.66]),
p('Với hai bảng này, hệ thống hoàn thiện gồm 15 bảng: 13 bảng ở Chương 2 và 2 bảng định lượng/xuất kho nối vào MON_AN, NGUYEN_LIEU và HOA_DON.'),
h('Quy đổi đúng đơn vị'),
p('Định mức được tính theo đơn vị tồn của nguyên liệu cho một đơn vị bán của món. Ví dụ một đĩa tôm hấp dùng 0,30 kg tôm và 0,02 kg sả; bán 2 đĩa cần 0,60 kg tôm và 0,04 kg sả. Không được mặc định một món tương ứng một nguyên liệu hoặc trừ thẳng số đĩa khỏi số kg.'),
p('Lượng cần xuất của nguyên liệu bằng tổng số lượng bán nhân định mức ở tất cả món có sử dụng nguyên liệu đó. Phải cộng gộp trước khi kiểm tra tồn và chỉ làm tròn tại bước ghi số lượng xuất theo độ chính xác của kho.'),
p('Lịch sử xuất kho lưu lượng thực tế tại thời điểm bán. Khi công thức món thay đổi, chứng từ cũ vẫn giữ số lượng đã xuất; báo cáo không dùng công thức hiện tại để tính lại quá khứ.')
], 'PHỤ LỤC A. ĐỊNH LƯỢNG MÓN, XUẤT KHO VÀ THỐNG KÊ'),
page('A.2. THANH TOÁN GẮN VỚI TRỪ NGUYÊN LIỆU',[
h('Thời điểm ghi nhận'),
p('Hệ thống thực hiện trừ nguyên liệu tại thời điểm thanh toán hóa đơn thành công. Việc mở hóa đơn hoặc sửa món trước thanh toán chưa làm giảm tồn, tránh phát sinh bài toán hoàn kho khi khách đổi ý. Trên màn hình chi tiết hóa đơn chưa thanh toán, hệ thống hiển thị sẵn bảng dự kiến nguyên liệu cần xuất để thu ngân đối chiếu trước.'),
table(['Bước','Xử lý thực tế trong giao dịch thanh toán'],[
['1. Khóa hóa đơn','Đọc hóa đơn với khóa ghi; từ chối hóa đơn đã DA_THANH_TOAN, đã xuất kho hoặc chưa có món.'],
['2. Cộng gộp nguyên liệu','Lấy định lượng của từng món đã khai báo; từ chối nếu có nguyên liệu đang ngừng sử dụng; cộng gộp nhu cầu theo MA_NL trước khi làm tròn.'],
['3. Khóa & kiểm tra tồn','Khóa các nguyên liệu theo thứ tự mã tăng dần để tránh deadlock. Kiểm tra tồn hiện tại đủ cho toàn bộ lượng cần xuất.'],
['4. Trừ kho & ghi lịch sử','Trừ SO_LUONG_TON và ghi bảng XUAT_KHO_HOA_DON để truy vết lượng xuất thực tế theo từng hóa đơn.'],
['5. Chốt thanh toán','Tính tổng sau giảm giá, lưu thời điểm và hình thức thanh toán, chuyển DA_THANH_TOAN, đồng bộ trạng thái bàn, COMMIT.']],[.28,.72]),
p('Nếu bất kỳ nguyên liệu nào thiếu, giao dịch tự động ROLLBACK toàn bộ: tồn của tất cả nguyên liệu giữ nguyên, không tạo dòng xuất kho dở dang và hóa đơn vẫn chưa thanh toán. Thông báo lỗi nêu rõ tên nguyên liệu thiếu, lượng cần và lượng đang còn.'),
h('Ví dụ đối chiếu'),
p('Kho có 5,00 kg tôm. Bán 2 đĩa dùng 0,30 kg/đĩa và 1 nồi lẩu dùng 0,50 kg thì tổng lượng xuất là 1,10 kg, tồn còn 3,90 kg. Gửi lại thanh toán cùng hóa đơn bị từ chối nên không bao giờ trừ kho hai lần. Nếu thiếu tồn ở nguyên liệu thứ hai, cả nguyên liệu thứ nhất cũng được hoàn tác nguyên vẹn.')
]),
page('A.3. HOÀN THIỆN BÁO CÁO DOANH THU VÀ TỒN KHO',[
h('Thống nhất thời điểm và phạm vi thống kê'),
p('Bảng HOA_DON đã có cột THOI_DIEM_THANH_TOAN và báo cáo đã tích hợp bảng thống kê nhập–xuất–tồn theo cùng khoảng ngày được chọn trên /bao-cao.'),
table(['Chỉ tiêu','Quy tắc tính và trình bày'],[
['Doanh thu bán hàng','SUM(HOA_DON.TONG_TIEN) của hóa đơn đã thanh toán trong khoảng; đây là số tiền sau giảm giá.'],
['Số hóa đơn / trung bình','COUNT hóa đơn theo cùng bộ lọc; trung bình = doanh thu / số hóa đơn, bằng 0 khi chưa có hóa đơn.'],
['Món bán chạy','SUM số lượng chi tiết của các hóa đơn cùng khoảng; hiển thị đơn vị món. Tiền dòng món ghi rõ là tiền trước giảm giá.'],
['Nhập và xuất nguyên liệu','Tổng lượng nhập từ CT_PHIEU_NHAP; tổng lượng xuất thực tế từ XUAT_KHO_HOA_DON theo thời gian tương ứng.'],
['Tồn hiện tại / tồn cuối kỳ','Tồn hiện tại lấy từ NGUYEN_LIEU. Tồn cuối kỳ cần số đầu kỳ và đầy đủ nhập, xuất, hoàn, điều chỉnh.'],
['Hết hàng / cảnh báo','Hết nguyên liệu khi tồn bằng 0; mức cảnh báo đặt riêng theo từng nguyên liệu và đơn vị, không cộng gộp kg với chai.']],[.32,.68]),
p('Để tránh cộng lặp, báo cáo doanh thu tổng hợp trực tiếp từ HOA_DON. Chứng từ đã chốt luôn giữ đơn giá và số lượng xuất tại thời điểm bán.'),
h('Các nội dung tiếp tục phát triển'),
p('Bổ sung bộ lọc ngày cho mọi bảng thống kê, lịch sử nhập–xuất theo từng nguyên liệu, thống kê theo nhân viên và hình thức thanh toán. Chỉ tính lợi nhuận khi đã có đủ dữ liệu giá vốn và các chi phí vận hành.')
])
);

module.exports = {report,oral};
