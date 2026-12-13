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
p('Nhóm 4 thực hiện đề tài “Hệ thống quản lý nhà hàng hải sản” để vận dụng kiến thức môn Oracle vào một ứng dụng có nghiệp vụ cụ thể. Báo cáo tập trung giải thích cách thiết kế mô hình quan hệ, lựa chọn kiểu dữ liệu, sử dụng SQL, tổ chức PL/SQL, quản lý giao dịch, phân quyền và kết nối Oracle với Java. Giao diện web là phương tiện để quan sát việc đọc và cập nhật dữ liệu.'),
h('Mục tiêu và phương pháp thực hiện'),
p('Nhóm tiếp cận đề tài từ phân tích nghiệp vụ, xây dựng mô hình quan hệ và xác định các ràng buộc dữ liệu. Trên cơ sở đó, nhóm tổ chức bảng, khóa, truy vấn và các xử lý liên quan đến chứng từ; đồng thời tích hợp Oracle với ứng dụng Java để theo dõi kết quả trên giao diện.'),
p('Nội dung báo cáo gồm thiết kế cơ sở dữ liệu; SQL và triển khai dữ liệu; ứng dụng PL/SQL; giao dịch và xử lý đồng thời; user, role và privilege; tích hợp và kiểm thử; kết quả và bài học. Các ví dụ sử dụng số lượng, đơn giá và trạng thái gần với hoạt động nhà hàng hải sản để làm rõ ý nghĩa của từng kiến thức.'),
h('Phạm vi nghiên cứu'),
p('Báo cáo tập trung vào dữ liệu quản lý của một nhà hàng, gồm khách hàng, bàn ăn, thực đơn, nhân viên, bán hàng và nhập nguyên liệu. Các hướng mở rộng được trình bày riêng để phân biệt với phần cài đặt hiện tại. Căn cứ thực hiện gồm tài liệu bài tập lớn, sơ đồ cơ sở dữ liệu và mã nguồn của nhóm.'),
]),
page('1. BÀI TOÁN VÀ MỤC TIÊU ỨNG DỤNG ORACLE',[
h('1.1. Bài toán nghiệp vụ'),
p('Hệ thống quản lý nội bộ cho một nhà hàng, bao gồm quản lý khách hàng và đặt bàn; quản lý loại món, món ăn và nhân viên; lập hóa đơn, xác nhận món và thanh toán; quản lý nhà cung cấp, nguyên liệu, phiếu nhập và báo cáo doanh thu. Khách hàng và nhà cung cấp là đối tượng lưu trữ, chưa có cổng đăng nhập riêng.'),
h('1.2. Những vấn đề cần giải quyết bằng dữ liệu'),
table(['Tình huống','Yêu cầu đối với cơ sở dữ liệu'],[
['Một hóa đơn gọi nhiều món','Tách HOA_DON và CT_HOA_DON; mỗi dòng lưu món, số lượng, đơn giá và thành tiền.'],
['Một loại món có nhiều món','Lưu loại một lần ở LOAI_MON và tham chiếu bằng MA_LOAI.'],
['Một phiếu nhập có nhiều nguyên liệu','Tách PHIEU_NHAP và CT_PHIEU_NHAP; bảo vệ quan hệ với nhà cung cấp, nhân viên.'],
['Lỗi giữa lúc lưu chứng từ','Gộp các thay đổi liên quan trong cùng giao dịch; tránh chỉ lưu được một phần.'],
['Nhiều người sửa một phiếu nhập','Khóa bản ghi và kiểm tra phiên bản để phát hiện biểu mẫu cũ.'],
['Cần thống kê doanh thu','Chỉ tổng hợp hóa đơn đã thanh toán và lọc đúng khoảng ngày.']],[.34,.66]),
h('1.3. Mục tiêu học phần'),
p('Sau dự án, nhóm cần giải thích được vì sao phải tách bảng, cách nhận diện khóa chính/khóa ngoại, sự khác nhau giữa SQL và PL/SQL, vai trò của COMMIT/ROLLBACK, sự khác nhau giữa phân quyền Oracle và phân quyền ứng dụng. Mỗi kiến thức được gắn với một đối tượng hoặc tình huống trong hệ thống.'),
p('Phạm vi hiện tại chưa bao gồm quản lý nhiều chi nhánh, thanh toán qua ngân hàng, định lượng nguyên liệu theo món, tính giá vốn đầy đủ, tính lợi nhuận hoặc kiểm chứng hiệu năng trên lượng dữ liệu lớn.')
]),
page('2.1. MÔ HÌNH QUAN HỆ 12 BẢNG NGHIỆP VỤ',[
{kind:'image',path:'so_do/erd_12_bang.png',width:455,caption:'Hình 2.1. Mô hình quan hệ nghiệp vụ, vẽ lại theo sơ đồ đề tài.'},
p('Sơ đồ mô tả 12 bảng nghiệp vụ. Mã nguồn bổ sung TAI_KHOAN để xác thực và phân quyền, vì vậy có 13 bảng entity. TAI_KHOAN hiện chưa có khóa ngoại nối trực tiếp tới NHAN_VIEN.'),
], 'CHƯƠNG 2. THIẾT KẾ CƠ SỞ DỮ LIỆU'),
page('2.2. KHÓA VÀ CÁC QUAN HỆ CHÍNH',[
table(['Quan hệ cha → con','Khóa tham chiếu ở bảng con'],[
['KHACH_HANG → DAT_BAN','DAT_BAN.MA_KH'],
['BAN_AN → DAT_BAN','DAT_BAN.MA_BAN'],
['LOAI_MON → MON_AN','MON_AN.MA_LOAI'],
['BAN_AN → HOA_DON','HOA_DON.MA_BAN'],
['NHAN_VIEN → HOA_DON','HOA_DON.MA_NV'],
['KHACH_HANG → HOA_DON','HOA_DON.MA_KH; có thể để trống khi không gắn hồ sơ khách.'],
['HOA_DON → CT_HOA_DON','CT_HOA_DON.MA_HD'],
['MON_AN → CT_HOA_DON','CT_HOA_DON.MA_MON'],
['NHA_CUNG_CAP → PHIEU_NHAP','PHIEU_NHAP.MA_NCC'],
['NHAN_VIEN → PHIEU_NHAP','PHIEU_NHAP.MA_NV'],
['PHIEU_NHAP → CT_PHIEU_NHAP','CT_PHIEU_NHAP.MA_PN'],
['NGUYEN_LIEU → CT_PHIEU_NHAP','CT_PHIEU_NHAP.MA_NL']],[.49,.51]),
p('Mỗi quan hệ trên có dạng một–nhiều: một bản ghi cha có thể được nhiều bản ghi con tham chiếu. Quan hệ nhiều–nhiều giữa hóa đơn và món ăn được tách qua CT_HOA_DON; quan hệ giữa phiếu nhập và nguyên liệu được tách qua CT_PHIEU_NHAP.'),
p('Khóa chính ghép (MA_HD, MA_MON) bảo đảm một món chỉ có một dòng trong một hóa đơn. Khóa (MA_PN, MA_NL) bảo đảm một nguyên liệu chỉ có một dòng trong một phiếu nhập. Các bảng chi tiết còn lưu thuộc tính của lần giao dịch, điều không thể thể hiện nếu chỉ nối hai bảng danh mục.'),
]),
page('2.3. DỮ LIỆU KHÁCH HÀNG, BÀN VÀ ĐẶT BÀN',[
table(['Bảng / khóa','Thuộc tính và kiểu thiết kế'],[
['KHACH_HANG\nPK: MA_KH','MA_KH NUMBER; HO_TEN VARCHAR2(100); SDT VARCHAR2(15); EMAIL VARCHAR2(100); DIEM_TICH_LUY NUMBER(10,0).'],
['BAN_AN\nPK: MA_BAN','MA_BAN NUMBER; TEN_BAN VARCHAR2(50); SO_CHO NUMBER(3); KHU_VUC VARCHAR2(50); TRANG_THAI VARCHAR2(20).'],
['DAT_BAN\nPK: MA_DAT','MA_DAT NUMBER; MA_KH NUMBER; MA_BAN NUMBER; NGAY_DAT DATE; SO_NGUOI NUMBER(3); TIEN_COC NUMBER(12,2); TRANG_THAI VARCHAR2(20).']],[.29,.71]),
h('Ý nghĩa nghiệp vụ'),
p('KHACH_HANG lưu hồ sơ dùng lại cho nhiều lượt đặt và hóa đơn. BAN_AN lưu đặc điểm và trạng thái hiện tại của bàn. DAT_BAN lưu từng lần đặt, tránh ghi đè lịch sử lên bảng khách hoặc bảng bàn.'),
p('Trạng thái đặt bàn gồm CHO_XAC_NHAN, DA_XAC_NHAN, DA_HUY và HOAN_THANH. Trạng thái bàn trong mã nguồn là Trống, Đã đặt và Đang dùng. Hai nhóm trạng thái có ý nghĩa khác nhau và không nên dùng lẫn.'),
h('Nhận xét về phạm vi thiết kế'),
p('NGAY_DAT hiện được ánh xạ bằng LocalDate nên chưa biểu diễn khung giờ hoặc ca đặt bàn. SO_NGUOI được ánh xạ Integer, không tự bảo đảm độ chính xác NUMBER(3) giống sơ đồ. DIEM_TICH_LUY mới là trường dữ liệu; chưa thấy quy trình tự cộng điểm hoàn chỉnh để trình bày như chức năng đã có.'),
p('Bài học rút ra là phải phân biệt dữ liệu mô tả đối tượng với dữ liệu phát sinh theo thời gian. Muốn xử lý nhiều lượt đặt theo giờ, cần bổ sung thời điểm bắt đầu/kết thúc và cơ chế chống trùng lịch.')
]),
page('2.4. DỮ LIỆU THỰC ĐƠN VÀ NHÂN VIÊN',[
table(['Bảng / khóa','Thuộc tính và kiểu thiết kế'],[
['LOAI_MON\nPK: MA_LOAI','MA_LOAI NUMBER; TEN_LOAI VARCHAR2(100); MO_TA VARCHAR2(255); TRANG_THAI VARCHAR2(20).'],
['MON_AN\nPK: MA_MON\nFK: MA_LOAI','MA_MON NUMBER; MA_LOAI NUMBER; TEN_MON VARCHAR2(150); DON_VI VARCHAR2(20); DON_GIA NUMBER(12,2); TRANG_THAI VARCHAR2(20). Mã nguồn bổ sung HINH_ANH và MO_TA, mỗi cột độ dài 1000.'],
['NHAN_VIEN\nPK: MA_NV','MA_NV NUMBER; HO_TEN VARCHAR2(100); GIOI_TINH VARCHAR2(10); SDT VARCHAR2(15); CHUC_VU VARCHAR2(50); LUONG NUMBER(12,2); NGAY_VAO_LAM DATE. Mã nguồn bổ sung EMAIL (100), CA_LAM_VIEC (100), TRANG_THAI (30).']],[.29,.71]),
p('Một loại món có nhiều món; mỗi món trong mã nguồn bắt buộc thuộc một loại. Khi loại đã có món hoặc món đã phát sinh hóa đơn, service kiểm tra tham chiếu trước khi xóa để giữ lịch sử. Đổi trạng thái là lựa chọn phù hợp khi ngừng phục vụ mà vẫn cần giữ chứng từ cũ.'),
h('Lựa chọn kiểu dữ liệu'),
p('Tên, đơn vị, trạng thái, số điện thoại được lưu dạng chuỗi. Số điện thoại không dùng NUMBER vì cần giữ số 0 đầu và không phục vụ phép tính. Giá, lương dùng NUMBER có phần thập phân; Java dùng BigDecimal để xử lý tiền. Ngày vào làm dùng DATE và ánh xạ LocalDate.'),
p('Với tiếng Việt, cần database có bộ ký tự phù hợp và xác định rõ độ dài theo ký tự. Script kho dùng VARCHAR2(n CHAR); không nên mặc định mọi VARCHAR2(n) đều mang ngữ nghĩa CHAR trên mọi môi trường.'),
]),
page('2.5. DỮ LIỆU HÓA ĐƠN VÀ TÀI KHOẢN',[
table(['Bảng / khóa','Các thuộc tính'],[
['HOA_DON\nPK: MA_HD','MA_HD, MA_BAN, MA_NV, MA_KH: NUMBER; NGAY_LAP: DATE; GIAM_GIA: NUMBER(12,2); TONG_TIEN: NUMBER(14,2); TRANG_THAI: VARCHAR2(20).'],
['CT_HOA_DON\nPK: (MA_HD, MA_MON)','MA_HD, MA_MON: NUMBER; SO_LUONG: NUMBER(10,2); DON_GIA: NUMBER(12,2); THANH_TIEN: NUMBER(14,2). Bổ sung SO_LUONG_DA_XAC_NHAN NUMBER(10,2) để bảo vệ phần món đã chốt.'],
['TAI_KHOAN\nPK: MA_TK','MA_TK: NUMBER; HO_TEN: chuỗi 100; TEN_DANG_NHAP: chuỗi 30, duy nhất; MAT_KHAU: chuỗi 100 chứa BCrypt; VAI_TRO: chuỗi 20. Đây là bảng bổ sung ngoài sơ đồ 12 bảng.']],[.30,.70]),
h('Vì sao đơn giá xuất hiện ở cả món ăn và chi tiết?'),
p('MON_AN.DON_GIA là giá danh mục hiện tại. CT_HOA_DON.DON_GIA ghi giá dùng để tính dòng chứng từ. Nếu báo cáo lấy giá hiện tại của MON_AN để tính hóa đơn đã chốt, số liệu quá khứ có thể bị thay đổi khi thực đơn đổi giá.'),
p('Mã nguồn tính THANH_TIEN = SO_LUONG × DON_GIA và TONG_TIEN = max(0, tổng thành tiền − giảm giá). Giảm giá là số tiền, không phải phần trăm. Doanh thu dùng TONG_TIEN của hóa đơn đã thanh toán; tổng tiền món trước giảm giá có ý nghĩa khác.'),
]),
page('2.6. DỮ LIỆU KHO VÀ NHẬP HÀNG',[
table(['Bảng / khóa','Thuộc tính theo script kho'],[
['NHA_CUNG_CAP\nPK: MA_NCC','MA_NCC NUMBER(19); TEN_NCC VARCHAR2(150 CHAR); SDT VARCHAR2(15 CHAR); DIA_CHI VARCHAR2(200 CHAR); EMAIL VARCHAR2(100 CHAR).'],
['NGUYEN_LIEU\nPK: MA_NL','MA_NL NUMBER(19); TEN_NL VARCHAR2(100 CHAR); DON_VI VARCHAR2(20 CHAR); SO_LUONG_TON NUMBER(10,2); TRANG_THAI VARCHAR2(20 CHAR).'],
['PHIEU_NHAP\nPK: MA_PN','MA_PN, MA_NCC, MA_NV: NUMBER(19); NGAY_NHAP DATE; TONG_TIEN NUMBER(14,2); PHIEN_BAN NUMBER(19) DEFAULT 0 NOT NULL.'],
['CT_PHIEU_NHAP\nPK: (MA_PN, MA_NL)','MA_PN, MA_NL: NUMBER(19); SO_LUONG NUMBER(10,2); DON_GIA NUMBER(12,2); THANH_TIEN NUMBER(14,2).']],[.30,.70]),
p('PHIEU_NHAP lưu phần thông tin chung: nhà cung cấp, nhân viên, ngày nhập và tổng tiền. CT_PHIEU_NHAP lưu các nguyên liệu cùng số lượng, giá và thành tiền. Một nhà cung cấp có nhiều phiếu; một nguyên liệu có thể xuất hiện trên nhiều phiếu.'),
p('PHIEN_BAN là phần bổ sung trong mã nguồn so với hình ban đầu. Khi người dùng mở biểu mẫu, phiên bản được gửi kèm; nếu phiếu đã bị cập nhật bởi người khác thì server từ chối biểu mẫu cũ.'),
h('Giới hạn ý nghĩa của tồn kho'),
p('Ở phiên bản này, tồn nguyên liệu thay đổi qua việc tạo, sửa hoặc xóa phiếu nhập. Chưa có bảng định lượng nối MON_AN với NGUYEN_LIEU và chưa có nghiệp vụ xuất nguyên liệu khi bán món. Vì vậy, chưa nên diễn giải SO_LUONG_TON là số tồn vận hành đầy đủ sau tất cả hoạt động chế biến.'),
p('Phụ lục A trình bày thiết kế bổ sung định lượng món, xuất kho khi thanh toán và lưu lịch sử xuất theo hóa đơn. Thiết kế này giúp nối dữ liệu bán hàng với tồn nguyên liệu và tạo cơ sở đối chiếu báo cáo nhập–xuất–tồn.'),
]),
page('2.7. CHUẨN HÓA VÀ BẢO VỆ TÍNH TOÀN VẸN',[
h('Chuẩn hóa dữ liệu'),
p('Thiết kế tách riêng khách hàng, nhân viên, loại món, món ăn và nhà cung cấp để tránh lặp thông tin trên nhiều chứng từ. Các bảng chi tiết thể hiện từng dòng giao dịch, không lưu danh sách nhiều món hoặc nguyên liệu trong một ô. Với khóa ghép, số lượng và đơn giá gắn với toàn bộ cặp khóa của dòng chứng từ.'),
p('Cách tách bảng giúp giảm bất thường khi thêm, sửa, xóa và hướng tới 3NF cho phần dữ liệu danh mục. Tuy nhiên, THANH_TIEN, TONG_TIEN và SO_LUONG_TON là dữ liệu tính toán được lưu lại để phục vụ nghiệp vụ. Nhóm cần duy trì quy tắc đồng bộ, thay vì khẳng định toàn bộ mô hình đã chuẩn hóa tuyệt đối chỉ dựa trên sơ đồ.'),
table(['Cơ chế','Áp dụng và ý nghĩa'],[
['PRIMARY KEY','Định danh bản ghi; bảng chi tiết dùng khóa ghép để chống trùng dòng.'],
['FOREIGN KEY','Bảo vệ tham chiếu cha–con khi đã được tạo trong Oracle.'],
['UNIQUE / NOT NULL','TEN_DANG_NHAP duy nhất; các trường bắt buộc không để trống.'],
['CHECK','Trong script kho: tồn ≥ 0, số lượng nhập > 0, đơn giá và tiền ≥ 0, trạng thái thuộc tập hợp cho phép.'],
['Service / giao dịch','Kiểm tra nghiệp vụ nhiều bảng, quyền sửa, trạng thái hóa đơn và chênh lệch tồn kho.']],[.28,.72]),
p('CHECK không thay thế NOT NULL: biểu thức kiểm tra cần đi cùng yêu cầu bắt buộc nếu không chấp nhận giá trị rỗng. Kiểm tra ở giao diện giúp báo lỗi sớm; ràng buộc ở database còn bảo vệ dữ liệu được ghi từ SQL Developer hoặc ứng dụng khác. [1]'),
]),
page('3.1. SCHEMA, KIỂU DỮ LIỆU VÀ SINH MÃ',[
h('Môi trường cấu hình của dự án'),
p('Ứng dụng cấu hình JDBC Thin tới service FREEPDB1 ở localhost:1521 và sử dụng schema NHHS_APP. DB_URL, DB_USERNAME và DB_PASSWORD cho phép thay đổi kết nối. Tên service phụ thuộc bản Oracle đã cài; không đồng nhất tên PDB với tên tài khoản/schema.'),
table(['Nhóm bảng','Cơ chế sinh mã trong entity'],[
['BAN_AN, KHACH_HANG, DAT_BAN, HOA_DON','GenerationType.IDENTITY; khi INSERT trực tiếp theo schema tương ứng, bỏ cột mã để Oracle sinh.'],
['NHAN_VIEN, LOAI_MON, MON_AN','Sequence riêng: SEQ_NHAN_VIEN, SEQ_LOAI_MON, SEQ_MON_AN.'],
['NHA_CUNG_CAP, NGUYEN_LIEU, PHIEU_NHAP','Sequence riêng: SEQ_NHA_CUNG_CAP, SEQ_NGUYEN_LIEU, SEQ_PHIEU_NHAP.'],
['TAI_KHOAN','SEQ_TAI_KHOAN; tên đăng nhập được bảo vệ duy nhất.'],
['CT_HOA_DON, CT_PHIEU_NHAP','Không sinh mã đơn; dùng cặp mã cha và mã danh mục.']],[.49,.51]),
code('SELECT USER FROM DUAL;\nSELECT SEQUENCE_NAME FROM USER_SEQUENCES;\nSELECT TABLE_NAME, COLUMN_NAME, GENERATION_TYPE\nFROM USER_TAB_IDENTITY_COLS;'),
p('Sequence cấp số độc lập với việc COMMIT hoặc ROLLBACK, vì thế có thể xuất hiện khoảng trống mã. Không dùng tính liên tục của mã để suy ra có mất dữ liệu. Các sequence của entity đặt allocationSize = 1; cần đồng bộ bộ cấp mã khi đã từng nhập mã thủ công. [2]'),
], 'CHƯƠNG 3. SQL VÀ TRIỂN KHAI DỮ LIỆU'),
page('3.2. MINH HỌA DDL VÀ THAO TÁC DỮ LIỆU',[
p('Đoạn sau trích cấu trúc NGUYEN_LIEU trong 01_inventory.sql. Đây là ví dụ cho thấy kiểu dữ liệu, giá trị mặc định và ràng buộc được khai báo ngay khi tạo bảng; không phải yêu cầu chạy lại trên schema đang dùng.'),
code("CREATE TABLE NGUYEN_LIEU (\n  MA_NL NUMBER(19) PRIMARY KEY,\n  TEN_NL VARCHAR2(100 CHAR) NOT NULL,\n  DON_VI VARCHAR2(20 CHAR) NOT NULL,\n  SO_LUONG_TON NUMBER(10,2) DEFAULT 0 NOT NULL,\n  TRANG_THAI VARCHAR2(20 CHAR)\n    DEFAULT 'HOAT_DONG' NOT NULL,\n  CONSTRAINT CK_NL_TON CHECK (SO_LUONG_TON >= 0),\n  CONSTRAINT CK_NL_TRANG_THAI CHECK\n    (TRANG_THAI IN ('HOAT_DONG','NGUNG_SU_DUNG'))\n);"),
h('Ví dụ DML trong schema thử nghiệm'),
code("INSERT INTO NGUYEN_LIEU\n  (MA_NL, TEN_NL, DON_VI, SO_LUONG_TON, TRANG_THAI)\nVALUES (SEQ_NGUYEN_LIEU.NEXTVAL,\n        'Tom minh hoa', 'kg', 0, 'HOAT_DONG');\n-- Kiem tra ket qua trong cung phien:\nSELECT MA_NL, TEN_NL, SO_LUONG_TON FROM NGUYEN_LIEU;\nROLLBACK; -- Khong giu dong minh hoa"),
p('DDL định nghĩa cấu trúc như CREATE TABLE, ALTER TABLE và CREATE INDEX. DML đọc/ghi dữ liệu như SELECT, INSERT, UPDATE và DELETE. COMMIT xác nhận giao dịch; ROLLBACK hủy thay đổi chưa commit. Oracle có cơ chế implicit commit quanh DDL, do đó không dùng ROLLBACK để kỳ vọng hoàn tác CREATE TABLE. [3]'),
]),
page('3.3. TRUY VẤN LIÊN KẾT VÀ TỔNG HỢP',[
h('Tra cứu nội dung một hóa đơn'),
code('SELECT h.MA_HD, b.TEN_BAN, n.HO_TEN AS NHAN_VIEN,\n       m.TEN_MON, c.SO_LUONG, c.DON_GIA, c.THANH_TIEN\nFROM HOA_DON h\nJOIN BAN_AN b ON b.MA_BAN = h.MA_BAN\nJOIN NHAN_VIEN n ON n.MA_NV = h.MA_NV\nJOIN CT_HOA_DON c ON c.MA_HD = h.MA_HD\nJOIN MON_AN m ON m.MA_MON = c.MA_MON\nWHERE h.MA_HD = :ma_hd\nORDER BY m.MA_MON;'),
p('JOIN kết nối các bản ghi qua mã liên quan để đưa dữ liệu chuẩn hóa thành thông tin dễ đọc. :ma_hd là biến bind, nhận mã hóa đơn cần xem. Nếu cần liệt kê cả chứng từ thiếu liên kết trong lúc rà soát dữ liệu cũ, có thể dùng LEFT JOIN thay vì để INNER JOIN loại bỏ chúng.'),
h('Đếm số món của từng loại, kể cả loại chưa có món'),
code('SELECT l.MA_LOAI, l.TEN_LOAI, COUNT(m.MA_MON) SO_MON\nFROM LOAI_MON l\nLEFT JOIN MON_AN m ON m.MA_LOAI = l.MA_LOAI\nGROUP BY l.MA_LOAI, l.TEN_LOAI\nORDER BY l.MA_LOAI;'),
p('LEFT JOIN giữ lại loại chưa có món. COUNT(m.MA_MON) trả 0 cho loại đó; COUNT(*) vẫn đếm dòng kết quả của phép nối nên không phù hợp để đếm số món. GROUP BY giúp tổng hợp từ dữ liệu chi tiết thành số liệu quản lý.'),
]),
page('3.4. DOANH THU VÀ MÓN BÁN CHẠY',[
h('Doanh thu sau giảm giá theo khoảng ngày'),
code("SELECT NVL(SUM(TONG_TIEN), 0) AS DOANH_THU\nFROM HOA_DON\nWHERE TRANG_THAI = 'Da thanh toan'\n  AND NGAY_LAP >= :tu_ngay\n  AND NGAY_LAP < :den_ngay + 1;"),
p('Hai biến ngày cần được truyền dưới dạng DATE tại 00:00. Khoảng nửa mở [từ ngày, ngày sau ngày kết thúc) bao trùm cả ngày cuối. BaoCaoService kiểm tra thứ tự ngày rồi truyền denNgay.plusDays(1) vào repository. NVL hoặc COALESCE đưa kết quả không có dữ liệu về 0.'),
h('Tổng hợp món bán chạy'),
code("SELECT m.MA_MON, m.TEN_MON,\n       SUM(c.SO_LUONG) AS TONG_SO_LUONG,\n       SUM(c.THANH_TIEN) AS TIEN_MON_TRUOC_GIAM\nFROM CT_HOA_DON c\nJOIN HOA_DON h ON h.MA_HD = c.MA_HD\nJOIN MON_AN m ON m.MA_MON = c.MA_MON\nWHERE h.TRANG_THAI = 'Da thanh toan'\nGROUP BY m.MA_MON, m.TEN_MON\nORDER BY TONG_SO_LUONG DESC;"),
p('Ví dụ: hai dòng món là 360.000 và 240.000 đồng, giảm giá hóa đơn 50.000 đồng thì tổng doanh thu là 550.000 đồng; tổng tiền món trước giảm là 600.000 đồng. Không cộng TONG_TIEN sau khi JOIN trực tiếp hóa đơn với nhiều dòng chi tiết, vì tổng hóa đơn sẽ bị lặp.'),
]),
page('4.1. PROCEDURE CẬP NHẬT TỒN KHO',[
p('02_routines.sql đã có SP_CAP_NHAT_TON_KHO. Procedure nhận mã nguyên liệu và lượng tăng/giảm; từ chối chênh lệch không hợp lệ, tồn âm hoặc tồn vượt giới hạn. Đoạn dưới giữ nguyên logic chính, lược thông báo dài để dễ trình bày.'),
code("CREATE OR REPLACE PROCEDURE SP_CAP_NHAT_TON_KHO (\n  P_MA_NL IN NGUYEN_LIEU.MA_NL%TYPE,\n  P_CHENH_LECH IN NUMBER\n) AS\nBEGIN\n  IF P_CHENH_LECH IS NULL OR\n     P_CHENH_LECH <> ROUND(P_CHENH_LECH, 2) THEN\n    RAISE_APPLICATION_ERROR(-20001, 'Sai do chinh xac');\n  END IF;\n  UPDATE NGUYEN_LIEU\n     SET SO_LUONG_TON = SO_LUONG_TON + P_CHENH_LECH\n   WHERE MA_NL = P_MA_NL\n     AND SO_LUONG_TON + P_CHENH_LECH\n         BETWEEN 0 AND 99999999.99;\n  IF SQL%ROWCOUNT = 0 THEN\n    RAISE_APPLICATION_ERROR(-20002, 'Khong the cap nhat ton');\n  END IF;\nEND;\n/"),
p('%TYPE lấy kiểu theo cột hiện có, giảm việc lặp khai báo kiểu. SQL%ROWCOUNT kiểm tra số dòng vừa được cập nhật. RAISE_APPLICATION_ERROR đưa lỗi nghiệp vụ về chương trình gọi. Dùng UPDATE có điều kiện giúp cập nhật số tồn dựa trên giá trị ở database trong cùng câu lệnh.'),
p('Procedure không tự COMMIT. Bên gọi quyết định giao dịch để có thể gộp cập nhật tồn với phiếu nhập và chi tiết. Chỉ gọi tăng tồn đơn lẻ mà không có chứng từ tương ứng sẽ làm mất khả năng đối chiếu.'),
], 'CHƯƠNG 4. ỨNG DỤNG PL/SQL'),
page('4.2. TỔNG PHIẾU NHẬP VÀ TRIGGER CHI TIẾT',[
h('Procedure SP_TINH_TONG_PHIEU_NHAP'),
p('Procedure trong 02_routines.sql khóa phiếu bằng SELECT ... FOR UPDATE, tính NVL(SUM(THANH_TIEN), 0), kiểm tra giới hạn NUMBER(14,2), rồi cập nhật TONG_TIEN và tăng PHIEN_BAN. Nếu phiếu không tồn tại, NO_DATA_FOUND được đổi thành lỗi nghiệp vụ. Tổng bằng 0 khi chưa có dòng; điều kiện bắt buộc có dòng cần được đặt ở luồng nghiệp vụ nếu muốn áp dụng.'),
h('Trigger TRG_CTPN_THANH_TIEN'),
code("CREATE OR REPLACE TRIGGER TRG_CTPN_THANH_TIEN\nBEFORE INSERT OR UPDATE ON CT_PHIEU_NHAP\nFOR EACH ROW\nBEGIN\n  IF :NEW.SO_LUONG IS NULL OR :NEW.SO_LUONG <= 0\n     OR :NEW.DON_GIA IS NULL OR :NEW.DON_GIA < 0 THEN\n    RAISE_APPLICATION_ERROR(-20005,\n      'So luong phai duong va don gia khong duoc am');\n  END IF;\n  :NEW.THANH_TIEN := ROUND(\n    :NEW.SO_LUONG * :NEW.DON_GIA, 2);\nEND;\n/"),
p('BEFORE chạy trước khi ghi dòng; FOR EACH ROW xử lý từng dòng; :NEW chứa giá trị mới. Nếu trigger đã cài và đang ENABLED, Oracle tự gọi khi INSERT hoặc UPDATE bảng chi tiết, kể cả thao tác từ SQL Developer. Đây là khác biệt với procedure phải được gọi tường minh. [4]'),
p('Trigger trên chỉ kiểm tra dòng và tính THANH_TIEN. Nó không cộng tồn, không tự tính tổng phiếu và không tự gọi SP_TINH_TONG_PHIEU_NHAP. Cần mô tả đúng trách nhiệm để tránh cộng tồn hai lần nếu sau này bổ sung trigger kho.'),
]),
page('4.3. VIEW, FUNCTION VÀ PACKAGE: HƯỚNG MỞ RỘNG',[
p('Trong phần mã đã rà soát, chưa thấy CREATE VIEW, CREATE FUNCTION hoặc CREATE PACKAGE cho nghiệp vụ nhà hàng. Mục này minh họa cách vận dụng kiến thức trong sơ đồ đề tài; chưa được tính là kết quả đã tích hợp.'),
h('View cho báo cáo doanh thu theo ngày'),
code("CREATE OR REPLACE VIEW V_DOANH_THU_NGAY AS\nSELECT TRUNC(NGAY_LAP) NGAY,\n       COUNT(*) SO_HOA_DON, SUM(TONG_TIEN) DOANH_THU\nFROM HOA_DON\nWHERE TRANG_THAI = 'Da thanh toan'\nGROUP BY TRUNC(NGAY_LAP);"),
p('View đóng gói truy vấn để dùng lại và có thể làm điểm cấp quyền chỉ đọc. View thông thường không phải bản sao vật lý và không tự tạo cơ chế làm mới dữ liệu như materialized view.'),
h('Function tính doanh thu trong package – giao diện đề xuất'),
code('CREATE OR REPLACE PACKAGE PKG_BAO_CAO AS\n  FUNCTION FN_DOANH_THU(\n    P_TU_NGAY DATE, P_DEN_NGAY DATE\n  ) RETURN NUMBER;\nEND PKG_BAO_CAO;\n/'),
p('Function trả về một giá trị; phần thân có thể kiểm tra ngày rồi SELECT NVL(SUM(TONG_TIEN),0) INTO biến để trả kết quả. Package gom các hàm và thủ tục của cùng module, phân tách giao diện và cài đặt. Đoạn khai báo trên chỉ là specification; cần PACKAGE BODY đầy đủ mới gọi được hàm.'),
]),
page('5.1. GIAO DỊCH TRONG LẬP VÀ THANH TOÁN HÓA ĐƠN',[
p('Một nghiệp vụ có thể ghi nhiều bảng nhưng phải được nhìn như một đơn vị công việc. Với hóa đơn, không chấp nhận lưu phần đầu thành công trong khi một dòng món thất bại hoặc chuyển bàn sang Đang dùng mà không có hóa đơn tương ứng. Giao dịch tập hợp các thay đổi để cùng xác nhận hoặc cùng hoàn tác. [3]'),
table(['Thao tác','Các bước cần đi cùng nhau'],[
['Tạo hóa đơn','Kiểm tra bàn → tạo HOA_DON → lưu CT_HOA_DON → tính tổng → đổi trạng thái bàn.'],
['Cập nhật danh sách món','Kiểm tra chưa thanh toán → kiểm tra món/số lượng/quyền → lưu chi tiết → tính lại tổng.'],
['Thanh toán','Kiểm tra có món và chưa trả → tính lại tổng → chuyển Da thanh toan → trả bàn nếu không còn hóa đơn mở.']],[.28,.72]),
p('HoaDonService đặt @Transactional trên các thao tác ghi chính. Khi một lỗi runtime được ném ra ngoài phương thức qua cơ chế transaction của Spring, các ghi dữ liệu trong giao dịch được rollback. Không nên suy ra mọi loại exception đều tự rollback nếu chưa xem cấu hình và cách gọi phương thức.'),
h('Ví dụ để trình bày'),
p('Một hóa đơn có tôm 2 kg × 180.000 = 360.000 đồng và mực 1 đĩa × 240.000 = 240.000 đồng. Giảm 50.000 đồng thì TONG_TIEN = 550.000 đồng. Nếu mã mực không tồn tại giữa lúc lưu, hóa đơn, dòng tôm và thay đổi bàn phải được hoàn tác. Nếu thanh toán thành công, báo cáo mới cộng hóa đơn đó.'),
h('Liên hệ ACID'),
p('Atomicity: không lưu dở chứng từ. Consistency: dữ liệu thỏa ràng buộc và quy tắc đã thiết kế. Isolation: điều phối các giao dịch đồng thời bằng cơ chế cô lập và khóa phù hợp. Durability: thay đổi đã commit được database quản lý bền vững. @Transactional không tự giải quyết mọi tranh chấp; khóa/phòng trùng vẫn cần thiết. [3]')
], 'CHƯƠNG 5. GIAO DỊCH VÀ XỬ LÝ ĐỒNG THỜI'),
page('5.2. ĐIỀU CHỈNH TỒN VÀ CHỐNG GHI ĐÈ PHIẾU NHẬP',[
h('Cập nhật theo chênh lệch'),
p('PhieuNhapService lưu phiếu, chi tiết và số tồn trong cùng giao dịch. Khi sửa phiếu, service tính Δ = lượng mới − lượng cũ cho từng nguyên liệu; khi xóa dòng hoặc xóa phiếu, lượng mới được coi bằng 0. Cách này tránh cộng lặp phần lượng đã nhập từ lần lưu trước.'),
table(['Tình huống minh họa','Cách tính tồn'],[
['Tồn trước nhập: 20 kg; phiếu nhập 10 kg','Tồn sau nhập: 20 + 10 = 30 kg.'],
['Sửa phiếu từ 10 kg xuống 6 kg','Δ = 6 − 10 = −4; tồn mới: 30 − 4 = 26 kg.'],
['Xóa phiếu đang có 6 kg','Δ = 0 − 6 = −6; tồn về 20 kg nếu không có biến động khác.'],
['Phần cần giảm lớn hơn tồn hiện tại','Từ chối thao tác và rollback cả chứng từ.']],[.51,.49]),
h('Cơ chế đồng thời đã có trong mã'),
p('Phiếu nhập có @Version và PHIEN_BAN. Biểu mẫu gửi phiên bản mà người dùng đã đọc; nếu không còn khớp, server yêu cầu tải lại. Service còn dùng khóa PESSIMISTIC_WRITE/PESSIMISTIC_FORCE_INCREMENT cho bản ghi liên quan. Các nguyên liệu được khóa theo thứ tự mã tăng dần để giảm nguy cơ deadlock.'),
p('Ví dụ hai người cùng mở phiên bản 3. Người A lưu trước và phiên bản tăng. Khi B gửi biểu mẫu phiên bản 3, service phải từ chối; nếu chỉ dùng @Transactional mà không so phiên bản, biểu mẫu cũ vẫn có thể ghi đè nội dung mới sau khi giao dịch trước đã kết thúc.'),
]),
page('6.1. PHÂN QUYỀN ỨNG DỤNG VÀ PHÂN QUYỀN ORACLE',[
h('Hai tầng quyền khác nhau'),
p('Ứng dụng kết nối Oracle bằng tài khoản/schema cấu hình trong datasource. Người dùng website đăng nhập bằng TAI_KHOAN; Spring Security đọc VAI_TRO để kiểm soát URL và thao tác. Tạo một dòng TAI_KHOAN không tạo ra một Oracle user và không tự thực hiện lệnh GRANT.'),
table(['Vai trò website','Quyền chính theo SecurityConfig'],[
['ADMIN','Quản trị tài khoản, nhân viên, thực đơn, bàn ăn và mọi module nghiệp vụ.'],
['THU_NGAN','Khách hàng, đặt bàn, xem bàn; lập/sửa/xác nhận món và thanh toán hóa đơn. Không xóa hóa đơn; không giảm/xóa món đã xác nhận theo kiểm tra service.'],
['QUAN_LY_KHO','Nhà cung cấp, nguyên liệu, phiếu nhập và tồn kho.'],
['KE_TOAN','Đọc báo cáo và xem chứng từ hóa đơn/phiếu nhập; không sửa chứng từ.']],[.27,.73]),
p('Mật khẩu website được băm BCrypt độ khó 12 trước khi lưu. Đây là băm để kiểm tra mật khẩu, không phải mã hóa có thể giải mã. Ràng buộc tên đăng nhập duy nhất giúp tránh trùng tài khoản. CSRF và phiên đăng nhập được xử lý trong tầng bảo mật web.'),
h('Kiến thức Oracle cần phân biệt'),
p('User là tài khoản xác thực vào database và gắn với schema cùng tên. System privilege cho phép tác vụ như CREATE SESSION, CREATE TABLE. Object privilege cho phép thao tác trên đối tượng cụ thể như SELECT trên một bảng hoặc EXECUTE một procedure. Role là tập hợp quyền để cấp phát thuận tiện. [5]'),
], 'CHƯƠNG 6. USER, ROLE VÀ PRIVILEGE'),
page('6.2. THIẾT KẾ QUYỀN ORACLE TỐI THIỂU',[
p('Phương án hoàn thiện là tách tài khoản sở hữu cấu trúc với tài khoản vận hành. Dưới đây là ví dụ cấp quyền đọc báo cáo cho người dùng database, chưa được thực thi trong lần lập báo cáo. Role Oracle đặt tên riêng để tránh nhầm với VAI_TRO của website.'),
code('-- Nguoi quan tri thuc hien trong dung PDB:\nCREATE ROLE R_NHHS_BAO_CAO;\n-- Nguoi so huu bang hoac nguoi co quyen GRANT:\nGRANT SELECT ON NHHS_APP.HOA_DON\n  TO R_NHHS_BAO_CAO;\nGRANT SELECT ON NHHS_APP.CT_HOA_DON\n  TO R_NHHS_BAO_CAO;\nGRANT SELECT ON NHHS_APP.MON_AN\n  TO R_NHHS_BAO_CAO;\n-- Voi user bao cao da duoc tao rieng:\nGRANT CREATE SESSION TO NHHS_REPORT;\nGRANT R_NHHS_BAO_CAO TO NHHS_REPORT;'),
p('NHHS_REPORT phải được tạo trước bằng cơ chế quản lý mật khẩu phù hợp; ví dụ này không chứa mật khẩu và không phải script thiết lập hoàn chỉnh. User báo cáo truy vấn bằng tên đầy đủ NHHS_APP.HOA_DON. Nếu chỉ cần dữ liệu tổng hợp, có thể cấp SELECT trên view thay vì mở các bảng chi tiết.'),
h('Cách chứng minh quyền khi demo'),
p('Dùng phiên NHHS_REPORT để SELECT dữ liệu được phép. Thử UPDATE trên bảng mà user không được cấp quyền: Oracle phải từ chối. Chỉ thực hiện thao tác ghi thử trên schema thử nghiệm và chủ động rollback nếu quyền thực tế ngoài dự kiến cho phép ghi.'),
p('Ở mô hình tách chủ sở hữu, tài khoản chạy ứng dụng chỉ nhận các quyền cần cho thao tác nghiệp vụ; migration dùng tài khoản triển khai có quyền DDL. Không dùng SYS/SYSTEM hoặc quyền DBA làm điều kiện bắt buộc để ứng dụng quản lý nhà hàng hoạt động. [5]'),
]),
page('7.1. TÍCH HỢP JAVA VỚI ORACLE',[
table(['Tầng','Vai trò trong hệ thống'],[
['Trình duyệt / Thymeleaf','Hiển thị dữ liệu và gửi biểu mẫu: món ăn, hóa đơn, phiếu nhập…'],
['Controller','Nhận yêu cầu HTTP, liên kết dữ liệu và chuyển tới service hoặc repository theo từng module.'],
['Service','Kiểm tra nghiệp vụ, tính tổng, kiểm tra trạng thái, điều phối giao dịch và khóa.'],
['Repository / JPA / Hibernate','Ánh xạ entity với bảng, thực hiện CRUD, JPQL và truy vấn khóa.'],
['JDBC / ojdbc17 → Oracle','Driver truyền thao tác SQL tới database; Oracle lưu dữ liệu, thực thi ràng buộc và các đối tượng đã được cài.']],[.34,.66]),
code('spring.datasource.url=${DB_URL:jdbc:oracle:thin:@//localhost:1521/FREEPDB1}\nspring.datasource.driver-class-name=oracle.jdbc.OracleDriver\nspring.jpa.hibernate.ddl-auto=update\nspring.jpa.database-platform=org.hibernate.dialect.OracleDialect'),
p('Luồng nhập kho là ví dụ rõ nhất: người dùng gửi biểu mẫu nhiều dòng; service kiểm tra nhà cung cấp, nhân viên, nguyên liệu, giá và số lượng; tính chênh lệch tồn; repository lưu các entity; JDBC chuyển SQL tới Oracle; transaction được commit khi hoàn tất. Nếu có lỗi phù hợp quy tắc rollback, dữ liệu không được giữ một phần.'),
p('Repository dùng tham số truy vấn hoặc phương thức truy vấn của JPA. Điều này giúp tách dữ liệu đầu vào khỏi nội dung lệnh, đồng thời tránh phải ghép chuỗi SQL từ biểu mẫu. Truy vấn JPQL viết theo tên entity/thuộc tính Java; SQL trong SQL Developer viết theo bảng/cột Oracle.'),
], 'CHƯƠNG 7. TÍCH HỢP VÀ KIỂM CHỨNG'),
page('7.2. KIỂM TRA SCHEMA VÀ ĐỐI TƯỢNG ORACLE',[
h('Đối chiếu cấu trúc trước khi báo cáo kết quả'),
code("SELECT TABLE_NAME FROM USER_TABLES ORDER BY TABLE_NAME;\nSELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE,\n       DATA_PRECISION, DATA_SCALE, CHAR_USED, CHAR_LENGTH\nFROM USER_TAB_COLUMNS\nWHERE TABLE_NAME IN ('HOA_DON','PHIEU_NHAP','NGUYEN_LIEU')\nORDER BY TABLE_NAME, COLUMN_ID;\n\nSELECT TABLE_NAME, CONSTRAINT_NAME, CONSTRAINT_TYPE,\n       STATUS, VALIDATED\nFROM USER_CONSTRAINTS\nWHERE CONSTRAINT_TYPE IN ('P','R','U','C')\nORDER BY TABLE_NAME, CONSTRAINT_NAME;"),
h('Kiểm tra PL/SQL sau khi cài script'),
code("SELECT OBJECT_NAME, OBJECT_TYPE, STATUS\nFROM USER_OBJECTS\nWHERE OBJECT_NAME IN ('SP_CAP_NHAT_TON_KHO',\n  'SP_TINH_TONG_PHIEU_NHAP','TRG_CTPN_THANH_TIEN');\nSELECT NAME, TYPE, LINE, TEXT FROM USER_ERRORS\nORDER BY NAME, SEQUENCE;\nSELECT TRIGGER_NAME, STATUS FROM USER_TRIGGERS;"),
p('Một procedure có STATUS = VALID mới cho thấy biên dịch thành công; trigger còn cần trạng thái ENABLED để tự chạy. Không có dòng lỗi trong USER_ERRORS chưa đủ chứng minh đối tượng đã tồn tại, nên phải kiểm tra cả USER_OBJECTS. Có đối tượng hợp lệ vẫn cần thử các ca đúng/sai để xác nhận hành vi.'),
]),
page('7.3. KỊCH BẢN KIỂM THỬ NGHIỆP VỤ',[
table(['Mã / tình huống','Kết quả cần quan sát'],[
['TC01 – Tham chiếu sai','Thêm chi tiết với mã cha không có phải bị FK từ chối nếu FK đã cài; nếu không bị chặn, ghi nhận thiếu ràng buộc.'],
['TC02 – Giá/lượng nhập sai','Lượng ≤ 0 hoặc giá âm bị từ chối bởi validation, CHECK hoặc trigger phù hợp.'],
['TC03 – Lưu phiếu nhiều dòng lỗi','Một dòng không hợp lệ phải rollback phiếu, chi tiết và tồn liên quan.'],
['TC04 – Sửa/xóa phiếu nhập','Tồn thay đổi đúng chênh lệch, không cộng lặp lượng đã nhập.'],
['TC05 – Hai tab sửa cùng phiếu','Tab gửi phiên bản cũ bị từ chối; dữ liệu tab lưu trước được giữ.'],
['TC06 – Thanh toán hóa đơn','Tính đúng tổng sau giảm; đổi trạng thái và trả bàn; từ chối thanh toán lặp qua service.'],
['TC07 – Báo cáo','Chỉ cộng hóa đơn đã trả trong khoảng ngày; đối chiếu được với SELECT trực tiếp.'],
['TC08 – Phân quyền','KE_TOAN xem nhưng không sửa; THU_NGAN không xem báo cáo; user Oracle chỉ đọc không UPDATE được.'],
['TC09 – Tranh chấp bàn/thanh toán','Dùng hai phiên gửi đồng thời; ghi nhận thực tế, không suy ra đạt chỉ từ kiểm tra tuần tự.']],[.34,.66]),
p('Các test Java hiện có trong BusinessRulesIntegrationTests, MenuCrudIntegrationTests và các lớp liên quan giúp kiểm tra nghiệp vụ/phân quyền. application-test.properties dùng H2 MODE=Oracle cùng H2Dialect. H2 không thực thi thay Oracle mọi DDL, PL/SQL hoặc hành vi khóa.'),
]),
page('8.1. NHỮNG KIẾN THỨC NHÓM ĐÃ VẬN DỤNG',[
table(['Kiến thức','Minh chứng trong dự án / điều nhóm nắm được'],[
['Mô hình dữ liệu quan hệ','Từ nghiệp vụ xây dựng 12 bảng chính và bảng tài khoản; phân biệt thực thể, thuộc tính, quan hệ 1–N và N–N.'],
['Khóa và chuẩn hóa','Tách danh mục với chứng từ; dùng khóa ghép cho dòng hóa đơn/phiếu nhập; hiểu nhu cầu FK thật để bảo vệ tham chiếu.'],
['Kiểu dữ liệu Oracle','NUMBER cho mã, tiền, lượng; VARCHAR2 cho chuỗi; DATE cho ngày; phân biệt độ chính xác và số chữ số thập phân.'],
['SQL thao tác và tổng hợp','CRUD, JOIN, GROUP BY, SUM, COUNT, NVL/COALESCE, lọc trạng thái và khoảng ngày; tránh lặp tổng sau JOIN.'],
['PL/SQL','Có script procedure kho và trigger chi tiết; hiểu tham số, %TYPE, SQL%ROWCOUNT, :NEW, exception và lỗi nghiệp vụ.'],
['Giao dịch và đồng thời','Có @Transactional, khóa và @Version trong kho; hiểu rollback và lý do phải kiểm tra biểu mẫu cũ.'],
['Bảo mật dữ liệu','Phân biệt user/role/privilege Oracle với tài khoản/vai trò web; nhận diện nhu cầu giảm quyền DBA ở tài khoản ứng dụng.'],
['Kết nối ứng dụng','Ánh xạ entity–bảng, sequence/identity; JDBC truyền truy vấn, JPA hỗ trợ truy xuất và Oracle lưu dữ liệu tập trung.']],[.31,.69]),
p('Kết quả có ý nghĩa nhất là nhóm đã nối được kiến thức cơ sở dữ liệu với hành vi thực tế: một hóa đơn được tách thành nhiều dòng; sửa phiếu nhập phải tính phần chênh lệch; báo cáo chỉ cộng dữ liệu đủ điều kiện; người dùng chỉ được thực hiện thao tác phù hợp với vai trò.'),
p('Qua đó, nhóm hiểu rằng hệ thống đúng không chỉ là giao diện hiển thị được danh sách. Dữ liệu còn phải giữ được quan hệ, tính nhất quán và khả năng giải thích khi xảy ra lỗi. Các phần chưa kiểm chứng cũng là căn cứ để xây dựng kế hoạch kiểm thử và hoàn thiện tiếp theo.')
], 'CHƯƠNG 8. KẾT QUẢ VÀ BÀI HỌC'),
page('8.2. HẠN CHẾ, HƯỚNG PHÁT TRIỂN VÀ KẾT LUẬN',[
h('Những điểm cần hoàn thiện'),
table(['Ưu tiên','Công việc tiếp theo'],[
['1. Toàn vẹn và quyền Oracle','Rà soát FK/CHECK thực tế, dữ liệu mồ côi; chuẩn hóa migration; tách owner và user vận hành, giảm quyền quá rộng.'],
['2. Xử lý đồng thời','Kiểm thử hai phiên đặt cùng bàn, tạo hóa đơn và thanh toán; bổ sung khóa/ràng buộc phù hợp, không chỉ dựa vào kiểm tra trạng thái trước khi ghi.'],
['3. Chính sách dữ liệu lịch sử','Thống nhất cách giữ giá khi sửa hóa đơn mở; bổ sung thời điểm thanh toán và truy vết chỉnh sửa.'],
['4. Hoàn thiện PL/SQL','Cài và kiểm thử routines đã có; nếu cần thì bổ sung view, function, package và quy định rõ nơi tính tổng/cập nhật tồn.'],
['5. Kho và báo cáo nâng cao','Thêm định lượng món–nguyên liệu, xuất kho, hao hụt, giá vốn; khi đủ dữ liệu mới phát triển báo cáo lợi nhuận.'],
['6. Vận hành và hiệu năng','Kiểm thử Oracle thật, phân tích kế hoạch truy vấn/index theo dữ liệu; xây dựng sao lưu/khôi phục và kiểm tra phục hồi.']],[.34,.66]),
h('Kết luận'),
p('Đề tài giúp nhóm vận dụng Oracle vào bài toán quản lý nhà hàng hải sản từ thiết kế dữ liệu đến truy xuất và xử lý nghiệp vụ. Mô hình gồm 12 bảng nghiệp vụ và bảng tài khoản bổ sung; mã nguồn thể hiện các luồng quản lý danh mục, hóa đơn, nhập kho, báo cáo và phân quyền web. Script Oracle hiện có bổ sung DDL, procedure và trigger cho nhóm kho.'),
p('Sau dự án, nhóm nắm rõ hơn cách dữ liệu quan hệ hỗ trợ nghiệp vụ, cách viết truy vấn có ý nghĩa, sự cần thiết của giao dịch và khóa, cùng sự khác biệt giữa quyền ứng dụng và quyền database. View, function, package, phân quyền Oracle theo từng nhiệm vụ và các kịch bản đồng thời còn cần được hoàn thiện hoặc kiểm chứng trước khi trình bày là kết quả đã triển khai.')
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
p('BTL.docx; BaoCao_PTTKHDoiTuong/nguon/BaoCao_noi_dung.md; ảnh sơ đồ 12 bảng của đề tài. Các tài liệu cũ chỉ dùng làm bối cảnh, không thay thế việc đối chiếu mã hiện tại.'),
p('QuanLyNHHS/database/oracle: README.md, 01_inventory.sql, 02_routines.sql, 04_du_lieu_kiem_thu.sql, 05_phan_quyen.sql. Java: model/*, service/HoaDonService.java, service/PhieuNhapService.java, service/BaoCaoService.java, repository/HoaDonRepository.java, repository/CTHoaDonRepository.java và config/SecurityConfig.java.'),
])
];

const oral = [
page('KỊCH BẢN TRÌNH BÀY MÔN ORACLE – NHÓM 4',[
p('Đề tài: Hệ thống quản lý nhà hàng hải sản. Thời lượng gợi ý 10–12 phút, gồm phần trình bày và demo ngắn; hỏi đáp thực hiện sau đó. Các đoạn dưới là lời nói gợi ý, nhóm điều chỉnh theo phần việc đã thực sự làm.'),
h('0:00–1:00 | Mở đầu và phạm vi'),
p('Kính thưa thầy, nhóm em trình bày việc ứng dụng Oracle trong đề tài quản lý nhà hàng hải sản. Mục tiêu của nhóm là tổ chức dữ liệu có quan hệ, xử lý chứng từ nhất quán và dùng dữ liệu để thống kê. Sơ đồ ban đầu có 12 bảng nghiệp vụ; khi tích hợp đăng nhập, nhóm có thêm bảng TAI_KHOAN nên mã nguồn hiện có 13 bảng.'),
h('1:00–2:30 | Giải thích sơ đồ, mở trang 5–6 báo cáo'),
p('Nhóm chia dữ liệu thành khách hàng–bàn–đặt bàn, thực đơn–nhân viên, hóa đơn và nhập kho. Một hóa đơn có nhiều món, một món xuất hiện trên nhiều hóa đơn nên nhóm tách CT_HOA_DON với khóa ghép MA_HD và MA_MON. Tương tự, CT_PHIEU_NHAP lưu từng nguyên liệu của từng phiếu. Việc tách này vừa tránh lặp thông tin danh mục, vừa giữ được số lượng và đơn giá của lần giao dịch.'),
h('2:30–3:30 | SQL và dữ liệu, mở trang 12–15'),
p('Nhóm dùng NUMBER cho mã, tiền và số lượng; VARCHAR2 cho tên, trạng thái và số điện thoại; DATE cho ngày. Mã tự sinh bằng sequence hoặc identity theo entity. Khi truy vấn, JOIN đưa các bảng liên quan thành thông tin hóa đơn; GROUP BY, SUM và COUNT tạo báo cáo. Doanh thu chỉ cộng hóa đơn Da thanh toan và dùng tổng sau giảm giá, tránh cộng lặp tổng hóa đơn khi nối nhiều dòng món.'),
note('Điểm nhấn: giải thích được lý do thiết kế và điều kiện tính số liệu. Không cần đọc toàn bộ tên bảng hoặc từng dòng SQL.')
]),
page('LỜI TRÌNH BÀY: PL/SQL, GIAO DỊCH VÀ BẢO MẬT',[
h('3:30–5:00 | PL/SQL, mở trang 16–18'),
p('Trong script Oracle, nhóm có procedure cập nhật tồn kho, procedure tính tổng phiếu nhập và trigger tính thành tiền dòng nhập. Procedure được gọi khi cần, còn trigger tự chạy theo INSERT hoặc UPDATE nếu đã cài và đang bật. Trigger chi tiết tính số lượng nhân đơn giá và kiểm tra dữ liệu; nó chưa tự cộng tồn hoặc tính tổng cả phiếu. Hiện luồng web nhập kho vẫn xử lý qua service Java, chưa gọi trực tiếp các procedure này.'),
p('Với view, function và package, nhóm mới trình bày hướng mở rộng: view doanh thu theo ngày; function trả doanh thu khoảng ngày; package gom chức năng theo module. Nhóm chưa tính đây là phần đã tích hợp vào ứng dụng.'),
h('5:00–6:30 | Giao dịch và đồng thời, mở trang 19–20'),
p('Khi lưu hóa đơn hoặc phiếu nhập, nhiều bảng phải cùng thành công hoặc cùng rollback. Với kho, nhóm cập nhật tồn theo lượng mới trừ lượng cũ. Ví dụ tồn 20 kg, nhập 10 thành 30; sửa phiếu còn 6 thì chỉ trừ 4, còn 26. Phiếu nhập có phiên bản và khóa: nếu hai người mở cùng bản cũ, người lưu sau phải tải lại, tránh ghi đè. Nhóm vẫn cần kiểm thử riêng tranh chấp cùng bàn và thanh toán trên Oracle thật.'),
h('6:30–7:30 | Phân quyền, mở trang 21–22'),
p('Nhóm phân biệt hai tầng bảo mật. Website có ADMIN, THU_NGAN, QUAN_LY_KHO và KE_TOAN do Spring Security xử lý từ bảng tài khoản. Oracle user và role kiểm soát quyền trực tiếp với database. Một tài khoản web không phải một Oracle user. Hướng hoàn thiện là cấp quyền Oracle theo nhiệm vụ, tách tài khoản vận hành khỏi chủ sở hữu schema và bỏ sự phụ thuộc vào quyền DBA.'),
note('Nếu đã cài routines hoặc role để demo, dùng SELECT kiểm tra trạng thái và quyền trước. Nếu chưa cài, trình bày script là phần chuẩn bị, không nói “đã chạy thành công”.')
]),
page('DEMO NGẮN VÀ KẾT THÚC TRÌNH BÀY',[
h('7:30–10:30 | Demo khoảng 3 phút'),
table(['Bước','Thao tác / điều cần chỉ ra'],[
['1. Kiểm tra database','Mở SQL Developer, chạy SELECT USER FROM DUAL và danh sách bảng. Chỉ ra 12 bảng nghiệp vụ và TAI_KHOAN.'],
['2. Nhập kho','Dùng phiếu và nguyên liệu thử đã chuẩn bị. Ghi tồn ban đầu; tạo phiếu rồi sửa lượng; đối chiếu chênh lệch với SELECT.'],
['3. Hai tab','Mở cùng phiếu ở hai tab; lưu tab A rồi thử tab B. Chỉ ra thông báo phiên bản cũ.'],
['4. Doanh thu','Xem hóa đơn đã thanh toán và câu SELECT doanh thu. Đối chiếu cùng khoảng ngày, giải thích tổng sau giảm giá.']],[.26,.74]),
p('Nếu chỉ còn 1 phút demo, chọn một nghiệp vụ nhập kho và đối chiếu dữ liệu. Nếu môi trường lỗi, dùng ảnh/log đã tự chạy trước và nêu thời điểm kiểm thử; không thay ảnh minh họa bằng lời khẳng định đó là kết quả trực tiếp.'),
h('10:30–12:00 | Bài học và kết luận'),
p('Sau dự án, nhóm em nắm rõ hơn cách chuyển nghiệp vụ thành mô hình quan hệ, chọn khóa và kiểu dữ liệu; viết truy vấn liên kết, tổng hợp; hiểu procedure, trigger và vai trò của giao dịch. Nhóm nhận ra dữ liệu đúng còn cần ràng buộc ở database và kiểm soát thao tác đồng thời. Các phần tiếp theo là rà soát FK/CHECK trên schema thật, hoàn thiện quyền Oracle, bổ sung kiểm thử đồng thời và định lượng nguyên liệu cho món ăn. Nhóm em xin kết thúc và sẵn sàng trả lời câu hỏi của thầy.'),
h('Chuẩn bị trước buổi báo cáo'),
p('Điền tên giảng viên Oracle; thống nhất người trình bày; chuẩn bị tài khoản đúng vai trò; chọn ngày có dữ liệu để demo; dùng schema thử nghiệm; lưu ảnh truy vấn trước/sau và log kiểm thử. Bộ câu SQL chỉ đọc được lưu trong demo_oracle_chi_doc.sql. Các mã phiếu/nguyên liệu phải lấy từ dữ liệu thực tế, không giả định luôn là 1.')
]),
page('CÂU HỎI BẢO VỆ – THIẾT KẾ VÀ SQL',[
h('1. Vì sao sơ đồ 12 bảng nhưng code có 13 bảng?'),
p('12 bảng là phần nghiệp vụ nhà hàng. Bảng TAI_KHOAN được bổ sung để đăng nhập và phân quyền. Hiện chưa có FK nối trực tiếp tài khoản với nhân viên.'),
h('2. Vì sao chi tiết hóa đơn dùng khóa ghép?'),
p('Mỗi dòng được xác định bởi hóa đơn và món. Cặp khóa ngăn một món xuất hiện thành hai dòng trùng; service gộp số lượng khi cùng món được gửi nhiều lần.'),
h('3. Có cột MA_NV thì đã có khóa ngoại chưa?'),
p('Chưa thể kết luận. Phải xem DDL hoặc USER_CONSTRAINTS. Một số mã trong Java chỉ là Long nên Hibernate có thể không tạo FK tương ứng.'),
h('4. Vì sao dùng BigDecimal và NUMBER cho tiền?'),
p('Để thao tác với số thập phân theo độ chính xác đã chọn. NUMBER(12,2) có tổng 12 chữ số, trong đó 2 chữ số sau dấu thập phân. Không dùng chuỗi có ký hiệu tiền để lưu giá trị tính toán.'),
h('5. Sequence bị nhảy số sau rollback có phải lỗi không?'),
p('Không. Việc cấp số sequence độc lập với commit/rollback; mã không bắt buộc liên tục. Điều cần bảo đảm là định danh không trùng theo khóa đã thiết kế.'),
h('6. Vì sao có đơn giá trong MON_AN và CT_HOA_DON?'),
p('Một bên là giá hiện tại, một bên là giá dòng giao dịch. Tuy nhiên code sửa danh sách món ở hóa đơn mở đang lấy lại giá hiện tại; nhóm cần hoàn thiện nếu yêu cầu giữ nguyên giá ban đầu qua mọi lần sửa.'),
h('7. Doanh thu có bằng lợi nhuận không?'),
p('Không. Doanh thu hiện là tổng tiền hóa đơn đã trả sau giảm giá. Chưa tính đầy đủ giá vốn, hao hụt, lương và chi phí; chưa đủ dữ liệu để báo cáo lợi nhuận.'),
h('8. Vì sao báo cáo không cộng hóa đơn chưa trả?'),
p('Hóa đơn chưa thanh toán vẫn có thể thay đổi và chưa hoàn tất thu tiền. Điều kiện trạng thái giúp số liệu phù hợp phạm vi báo cáo hiện tại; báo cáo đang lọc ngày lập, chưa có ngày thanh toán riêng.')
]),
page('CÂU HỎI BẢO VỆ – PL/SQL VÀ GIAO DỊCH',[
h('9. Procedure và trigger khác nhau thế nào?'),
p('Procedure được gọi tường minh và có tham số. Trigger được Oracle kích hoạt theo sự kiện khi đang bật. Trigger trong dự án tính thành tiền dòng nhập, chưa tự cập nhật tổng phiếu hoặc tồn kho.'),
h('10. Có @Transactional thì tại sao vẫn cần khóa/phiên bản?'),
p('Giao dịch giữ các thao tác trong một lần xử lý nhất quán nhưng không tự phát hiện một biểu mẫu đã được mở từ trước. Kiểm tra phiên bản và khóa giúp từ chối dữ liệu cũ, điều phối cập nhật đồng thời.'),
h('11. Vì sao sửa phiếu phải lấy lượng mới trừ lượng cũ?'),
p('Lượng cũ đã được cộng vào tồn từ lần lưu trước. Chỉ điều chỉnh chênh lệch mới tránh cộng lặp. Nếu làm tồn âm thì phải từ chối và rollback cả thao tác.'),
h('12. Dự án đã tự trừ nguyên liệu khi bán món chưa?'),
p('Phiên bản hiện tại chưa thực hiện. Phụ lục A đã bổ sung thiết kế DINH_LUONG_MON và XUAT_KHO_HOA_DON: khi thanh toán, cộng gộp lượng nguyên liệu cần dùng, kiểm tra đủ tồn, trừ kho và ghi lịch sử trong cùng giao dịch. Nếu thiếu tồn thì rollback; gửi lại thanh toán không được trừ lần hai.'),
h('13. Vai trò ADMIN của web có phải quyền DBA Oracle?'),
p('Không. ADMIN trong TAI_KHOAN là quyền ứng dụng. DBA là quyền database rất rộng. Các tầng này được cấu hình và kiểm tra độc lập.'),
h('14. Đã có đủ view, function và package chưa?'),
p('Chưa thấy đối tượng nghiệp vụ đó trong script hiện có. Báo cáo ghi rõ phần đề xuất; routines đã có là hai procedure và một trigger ở module kho.'),
h('15. H2 MODE=Oracle có thay được kiểm thử Oracle thật không?'),
p('Không. Nó hỗ trợ kiểm tra ứng dụng trên H2 nhưng chưa chứng minh cú pháp PL/SQL, metadata, quyền hoặc hành vi khóa của Oracle. Cần chạy lại các kịch bản trọng tâm trên Oracle và lưu bằng chứng.'),
h('16. Dữ liệu đã trả tiền có bị sửa bằng SQL trực tiếp không?'),
p('Quy tắc chặn sửa hiện ở service nên người có quyền UPDATE trực tiếp vẫn có thể vượt qua. Muốn bảo vệ thêm ở database cần thiết kế quyền và cơ chế kiểm soát phù hợp, rồi kiểm thử.')
])
];

report.push(
page('A.1. ĐỊNH LƯỢNG MÓN VÀ LỊCH SỬ XUẤT KHO',[
p('Để bán món gắn với việc giảm tồn nguyên liệu, cần bổ sung quan hệ giữa món ăn và các nguyên liệu cấu thành. Phần này trình bày thiết kế mở rộng cho hệ thống hiện tại, làm cơ sở triển khai quy trình bán hàng và thống kê kho.'),
h('Hai bảng dữ liệu bổ sung'),
table(['Bảng và khóa','Nội dung thiết kế'],[
['DINH_LUONG_MON\nPK: (MA_MON, MA_NL)','MA_MON, MA_NL: NUMBER(19), tham chiếu MON_AN và NGUYEN_LIEU; DINH_MUC: NUMBER(10,4) NOT NULL, CHECK > 0. Lưu lượng nguyên liệu cần cho một đơn vị món bán.'],
['XUAT_KHO_HOA_DON\nPK: (MA_HD, MA_NL)','MA_HD, MA_NL: NUMBER(19), tham chiếu HOA_DON và NGUYEN_LIEU; SO_LUONG_XUAT: NUMBER(10,2) NOT NULL, CHECK > 0; THOI_DIEM_XUAT: TIMESTAMP NOT NULL. Lưu lượng thực tế đã trừ theo hóa đơn.']],[.34,.66]),
p('Khi triển khai hai bảng này, mô hình mở rộng có 15 bảng: 12 bảng nghiệp vụ ban đầu, TAI_KHOAN và 2 bảng phục vụ định lượng/xuất kho. Sơ đồ 12 bảng trong Chương 2 vẫn mô tả mô hình gốc; các bảng bổ sung nối vào MON_AN, NGUYEN_LIEU và HOA_DON.'),
h('Quy đổi đúng đơn vị'),
p('Định mức được tính theo đơn vị tồn của nguyên liệu cho một đơn vị bán của món. Ví dụ một đĩa tôm hấp dùng 0,30 kg tôm và 0,02 kg sả; bán 2 đĩa cần 0,60 kg tôm và 0,04 kg sả. Nếu món được bán theo kg thì định mức áp dụng cho 1 kg món. Không được mặc định một món tương ứng một nguyên liệu hoặc trừ thẳng số đĩa khỏi số kg.'),
p('Lượng cần xuất của nguyên liệu bằng tổng số lượng bán nhân định mức ở tất cả món có sử dụng nguyên liệu đó. Phải cộng gộp trước khi kiểm tra tồn và chỉ làm tròn tại bước ghi số lượng xuất theo độ chính xác của kho.'),
p('Lịch sử xuất kho lưu lượng thực tế tại thời điểm bán. Khi công thức món thay đổi, chứng từ cũ vẫn giữ số lượng đã xuất; báo cáo không dùng công thức hiện tại để tính lại quá khứ.')
], 'PHỤ LỤC A. THIẾT KẾ BỔ SUNG BÁN HÀNG VÀ THỐNG KÊ'),
page('A.2. THANH TOÁN GẮN VỚI TRỪ NGUYÊN LIỆU',[
h('Thời điểm ghi nhận'),
p('Trong phương án này, bán hàng hoàn tất khi thanh toán hóa đơn thành công. Tại thời điểm đó, hệ thống ghi doanh thu và trừ nguyên liệu. Việc mở hóa đơn hoặc sửa số lượng trước thanh toán chưa làm giảm tồn. Quy tắc này phù hợp mô hình hiện tại; nếu cần phản ánh chế biến ngay khi bếp xác nhận món, phải bổ sung quy trình xuất, hoàn và hao hụt riêng.'),
table(['Bước','Xử lý trong cùng giao dịch'],[
['1. Khóa hóa đơn','Đọc hóa đơn với khóa ghi; từ chối hóa đơn đã thanh toán hoặc không có món. Khóa ngăn hai yêu cầu thanh toán cùng xử lý.'],
['2. Tính nhu cầu nguyên liệu','Lấy định lượng của từng món; từ chối món chưa có định lượng hoặc có nguyên liệu ngừng sử dụng. Cộng gộp nhu cầu theo MA_NL.'],
['3. Kiểm tra tồn','Khóa các nguyên liệu theo thứ tự mã tăng dần. Kiểm tra số tồn hiện tại đủ cho toàn bộ lượng cần xuất.'],
['4. Ghi xuất kho','Trừ SO_LUONG_TON và ghi XUAT_KHO_HOA_DON để truy vết lượng thực tế theo hóa đơn.'],
['5. Chốt bán hàng','Tính tổng sau giảm giá; lưu thời điểm thanh toán; chuyển trạng thái; giải phóng bàn khi phù hợp; COMMIT.']],[.28,.72]),
p('Nếu bất kỳ nguyên liệu nào thiếu, giao dịch phải ROLLBACK: tồn của tất cả nguyên liệu giữ nguyên, không có dòng xuất kho dở dang và hóa đơn vẫn chưa thanh toán. Thông báo cần chỉ rõ nguyên liệu thiếu, lượng cần và lượng đang có.'),
h('Ví dụ đối chiếu'),
p('Kho có 5,00 kg tôm. Bán 2 đĩa dùng 0,30 kg/đĩa thì lượng xuất là 0,60 kg, tồn còn 4,40 kg. Gửi lại thanh toán cùng hóa đơn bị từ chối và tồn vẫn là 4,40 kg. Nếu kho chỉ có 0,50 kg thì hóa đơn chưa được chốt và tồn vẫn là 0,50 kg.'),
p('Cần kiểm thử thêm món dùng nhiều nguyên liệu, nhiều món dùng chung một nguyên liệu, thiếu tồn ở dòng cuối, thanh toán lặp và hai hóa đơn cạnh tranh phần tồn cuối cùng. Không điều chỉnh ngược dữ liệu đã bán bằng cách xóa hóa đơn; nếu có trả hàng hoặc hủy sau bán thì cần chứng từ hoàn riêng.')
]),
page('A.3. HOÀN THIỆN BÁO CÁO DOANH THU VÀ TỒN KHO',[
h('Thống nhất thời điểm và phạm vi thống kê'),
p('Mô hình mở rộng cần bổ sung THOI_DIEM_THANH_TOAN TIMESTAMP cho HOA_DON. Doanh thu, số hóa đơn và món bán chạy phải dùng cùng điều kiện đã thanh toán và cùng khoảng thời gian lựa chọn. Ngày lập vẫn phục vụ tra cứu chứng từ; không dùng thay cho thời điểm thanh toán khi cần thống kê tiền bán theo ngày thực thu.'),
table(['Chỉ tiêu','Quy tắc tính và trình bày'],[
['Doanh thu bán hàng','SUM(HOA_DON.TONG_TIEN) của hóa đơn đã thanh toán trong khoảng; đây là số tiền sau giảm giá.'],
['Số hóa đơn / trung bình','COUNT hóa đơn theo cùng bộ lọc; trung bình = doanh thu / số hóa đơn, bằng 0 khi chưa có hóa đơn.'],
['Món bán chạy','SUM số lượng chi tiết của các hóa đơn cùng khoảng; hiển thị đơn vị món. Tiền dòng món phải ghi rõ trước giảm giá nếu chưa phân bổ giảm giá.'],
['Nhập và xuất nguyên liệu','Tổng lượng nhập từ CT_PHIEU_NHAP; tổng lượng xuất thực tế từ XUAT_KHO_HOA_DON theo thời gian tương ứng.'],
['Tồn hiện tại / tồn cuối kỳ','Tồn hiện tại lấy từ NGUYEN_LIEU. Tồn cuối kỳ cần số đầu kỳ và đầy đủ nhập, xuất, hoàn, điều chỉnh; không dùng tồn hiện tại thay cho tồn lịch sử.'],
['Hết hàng / cảnh báo','Hết nguyên liệu khi tồn bằng 0; mức cảnh báo cần thiết lập riêng theo từng nguyên liệu và đơn vị. Không cộng tổng kg, lít và chai thành một số tồn chung.']],[.32,.68]),
p('Để tránh cộng lặp, báo cáo doanh thu tổng hợp trực tiếp từ HOA_DON; nếu nối với chi tiết thì cần tổng hợp theo hóa đơn trước. Chứng từ đã chốt giữ đơn giá và số lượng xuất lịch sử. Dữ liệu thiếu thời điểm thanh toán cần được đối chiếu khi nâng cấp; không tự gán một ngày giả để làm đẹp số liệu.'),
h('Các nội dung tiếp tục phát triển'),
p('Bổ sung bộ lọc ngày cho mọi bảng thống kê, lịch sử nhập–xuất theo nguyên liệu, báo cáo hóa đơn theo nhân viên, trạng thái món thiếu nguyên liệu và nghiệp vụ hoàn/hao hụt. Chỉ tính lợi nhuận khi đã có cách xác định giá vốn và các chi phí; tiền mua nguyên liệu trong kỳ không tự động bằng giá vốn của món đã bán.')
])
);

module.exports = {report,oral};
