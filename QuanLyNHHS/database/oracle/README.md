# Cài đặt, chạy ứng dụng và thêm dữ liệu Oracle

Đây là hướng dẫn duy nhất cho việc chuẩn bị môi trường, chạy ứng dụng, cập nhật schema và nạp dữ liệu. Chạy các lệnh SQL bằng đúng schema của ứng dụng; các script chỉ tác động đến Oracle khi bạn chủ động thực thi.

## 0. Chuẩn bị và chạy dự án

- Cài JDK **27** theo `pom.xml`, Maven và Oracle Database Free/XE. Kiểm tra bằng `java -version` và `mvn -version`; cả hai phải dùng đúng JDK.
- Mở PowerShell tại thư mục `QuanLyNHHS` chứa `pom.xml`, rồi chạy `mvn spring-boot:run`.
- Sau khi có schema và dữ liệu, chạy `mvn test` để kiểm tra Java/H2. Bộ lọc giao diện có thể kiểm tra bằng `node --test src/test/js/menu-filters.test.cjs` nếu đã cài Node.js. H2 không thay thế kiểm thử giao dịch trên Oracle.
- Ứng dụng đọc cấu hình từ `src/main/resources/application.properties`; đặt `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` cho đúng PDB/schema trước khi khởi động. Mật khẩu mặc định trong file cấu hình chỉ dành cho môi trường phát triển.

Ba module `/nhan-vien`, `/mon-an`, `/loai-mon` hiện đọc Oracle và có endpoint thêm/sửa/xóa. SQL bên dưới dùng để tạo dữ liệu kiểm thử hoặc thao tác trực tiếp với schema; không cần chạy SQL cho mỗi lần CRUD trên giao diện.

## Vai trò hiện tại

| Vai trò | Quyền chính |
| --- | --- |
| `ADMIN` | Toàn bộ chức năng, gồm tài khoản, nhân sự, thực đơn, bàn ăn và xóa chứng từ theo quy tắc nghiệp vụ. |
| `QUAN_LY_KHO` | Nhà cung cấp, nguyên liệu, phiếu nhập và tồn kho. |
| `KE_TOAN` | Xem báo cáo, hóa đơn và phiếu nhập; không sửa chứng từ. |
| `THU_NGAN` | Khách hàng, đặt bàn và hóa đơn; không giảm hoặc xóa món đã xác nhận. |

Giá trị cũ `QUAN_LY` được ứng dụng hiểu như `ADMIN`, `NHAN_VIEN` được hiểu như `THU_NGAN` khi đăng nhập. Để chuyển dữ liệu cũ sang bốn giá trị hiện tại, sao lưu bảng `TAI_KHOAN` rồi chạy [`migrate_account_roles.sql`](../../src/main/resources/migrate_account_roles.sql) một lần với schema ứng dụng; đăng xuất và đăng nhập lại để nhận quyền mới. Chỉ chạy **toàn bộ** `05_phan_quyen.sql` khi cả hai cột `VAI_TRO` và `SO_LUONG_DA_XAC_NHAN` đều chưa có; nếu chỉ thiếu một cột, đối chiếu DDL và chạy riêng lệnh `ALTER TABLE` cần thiết.

## 1. Kiểm tra cấu hình kết nối

Trong `src/main/resources/application.properties`, mặc định:

| Thuộc tính | Giá trị |
| --- | --- |
| Host | `localhost` |
| Port | `1521` |
| Service name | `FREEPDB1` |
| Username/schema | `NHHS_APP` |
| Password | Theo `DB_PASSWORD`; nếu chưa đặt thì dùng giá trị mặc định trong file cấu hình |

Nếu dùng Oracle XE, kiểm tra service của máy bạn, thường là `XEPDB1`. Các biến `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` ghi đè giá trị mặc định. Kết nối SQL Developer phải dùng cùng service và schema với ứng dụng.

Nếu **chưa có schema**, dùng tài khoản quản trị trong đúng PDB để chạy một lần, thay mật khẩu bên dưới bằng mật khẩu bạn chọn:

```sql
-- Chỉ chạy CREATE USER khi NHHS_APP chưa tồn tại.
CREATE USER NHHS_APP IDENTIFIED BY "ThayMatKhauCuaBan";
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO NHHS_APP;
ALTER USER NHHS_APP QUOTA UNLIMITED ON USERS;
```

Đặt `DB_PASSWORD` tương ứng khi chạy ứng dụng. Không cần chạy toàn bộ `oracle_setup_user.sql` để INSERT: file đó còn tạo role và các tài khoản ví dụ khác.

## 2. Cho ứng dụng tạo/cập nhật bảng

Chạy dự án từ IDE hoặc, tại thư mục chứa `pom.xml`:

```powershell
mvn spring-boot:run
```

Cấu hình hiện tại là `spring.jpa.hibernate.ddl-auto=update`. Sau khi ứng dụng khởi động thành công, Hibernate tạo các bảng/sequence còn thiếu và bổ sung cột mới:

- `NHAN_VIEN`: `EMAIL`, `CA_LAM_VIEC`, `TRANG_THAI`.
- `MON_AN`: `HINH_ANH`, `MO_TA`.

Với schema kho cũ, kiểm tra cột `PHIEU_NHAP.PHIEN_BAN` dùng cho `@Version`. Nếu cột chưa tồn tại, sao lưu dữ liệu rồi chạy riêng:

```sql
ALTER TABLE PHIEU_NHAP ADD (PHIEN_BAN NUMBER(19) DEFAULT 0 NOT NULL);
```

Nếu cột đã có nhưng chứa `NULL`, cập nhật dữ liệu cũ trước khi đặt `NOT NULL`. Sequence kho phải cấp mã lớn hơn mã hiện có; không reset sequence của schema đang có dữ liệu.

Nếu bạn đã đổi `ddl-auto` thành `none` hoặc `validate`, cần bổ sung các cột này thủ công trước khi chạy:

```sql
-- Chỉ chạy từng lệnh nếu cột chưa tồn tại.
ALTER TABLE NHAN_VIEN ADD EMAIL VARCHAR2(100 CHAR);
ALTER TABLE NHAN_VIEN ADD CA_LAM_VIEC VARCHAR2(100 CHAR);
ALTER TABLE NHAN_VIEN ADD TRANG_THAI VARCHAR2(30 CHAR);
ALTER TABLE MON_AN ADD HINH_ANH VARCHAR2(1000 CHAR);
ALTER TABLE MON_AN ADD MO_TA VARCHAR2(1000 CHAR);
```

Kiểm tra trong SQL Developer:

```sql
SELECT USER FROM DUAL;
SELECT TABLE_NAME FROM USER_TABLES ORDER BY TABLE_NAME;
SELECT SEQUENCE_NAME FROM USER_SEQUENCES ORDER BY SEQUENCE_NAME;
SELECT COLUMN_NAME, DATA_TYPE, CHAR_LENGTH
FROM USER_TAB_COLUMNS WHERE TABLE_NAME = 'NHAN_VIEN';
```

Không chạy `01_inventory.sql` trên schema đã được Hibernate tạo bảng kho vì sẽ trùng tên bảng/sequence. `02_routines.sql` chỉ cần nếu muốn cài các procedure/trigger quản trị kho có sẵn; script INSERT mới không phụ thuộc các procedure đó. Nếu tạo schema kho thủ công bằng `01_inventory.sql`, script này tự gọi `02_routines.sql`; schema cần có bảng `NHAN_VIEN` trước và quyền tạo procedure/trigger tương ứng.

## 3. Chạy bộ INSERT có đủ quan hệ

### Bộ dữ liệu kiểm thử đầy đủ, có tài khoản đăng nhập

File [`04_du_lieu_kiem_thu.sql`](04_du_lieu_kiem_thu.sql) thêm dữ liệu vào **toàn bộ 13 bảng entity hiện có**: tài khoản, nhân viên, loại món, món ăn, bàn, khách, đặt bàn, nhà cung cấp, nguyên liệu, phiếu nhập và chi tiết, hóa đơn và chi tiết. Giá món, đơn giá nhập, số lượng, tổng tiền và các trạng thái được đặt sát nghiệp vụ nhà hàng hải sản. Tên người, tên cơ sở, số điện thoại và email là **dữ liệu giả lập**, không phải thông tin đã xác minh của người hoặc doanh nghiệp thật. Các dòng sẽ được ghi vào Oracle thật khi bạn chạy script.

Mở file UTF-8 và chạy **Run Script (F5)** trên schema ứng dụng sau khi ứng dụng đã tạo bảng/sequence. Chỉ chạy một lần: chạy lại sẽ bị trùng `TEN_DANG_NHAP` và toàn bộ lần chạy sau sẽ rollback. Không chạy script này sau `03_insert_data.sql` nếu bạn muốn một bộ dữ liệu sạch; hai script độc lập.

Script chỉ thêm **một** tài khoản đăng nhập: `nhhs_admin` / `NhhsAdmin@2026` (họ tên hiển thị: Nguyễn Minh An). Ba nhân viên là bản ghi của bảng `NHAN_VIEN`, không phải ba tài khoản đăng nhập.

Trước khi đăng nhập, kiểm tra trong đúng kết nối Oracle của ứng dụng:

```sql
SELECT USER FROM DUAL;
SELECT TEN_DANG_NHAP, HO_TEN FROM TAI_KHOAN ORDER BY MA_TK;
```

Nếu chưa thấy `nhhs_admin`, script chưa được chạy thành công trên schema này. Ứng dụng không tự nạp script khi khởi động; mật khẩu chỉ dùng được sau khi bản ghi đã được `COMMIT`.

Mật khẩu trong `TAI_KHOAN` đã được băm bằng BCrypt độ khó 12, khớp `SecurityConfig`. Tài khoản kiểm thử mang vai trò `ADMIN`; đây là mật khẩu công khai trong repository, cần đổi hoặc xóa trước khi dùng cơ sở dữ liệu cho mục đích khác.

### Nâng cấp phân quyền

Với schema cũ thiếu **cả hai** cột, có thể chạy `05_phan_quyen.sql` sau khi kiểm tra DDL. Sau đó chạy `migrate_account_roles.sql` để chuyển giá trị cũ sang vai trò hiện tại. Nếu hai cột đã có mà constraint vai trò vẫn là bản cũ, chỉ chạy `migrate_account_roles.sql`. Trên schema mới do Hibernate tạo, không chạy lại `05_phan_quyen.sql` vì lệnh `ADD` sẽ trùng cột.

Thu ngân lập/sửa hóa đơn chưa thanh toán, xác nhận món và thanh toán, quản lý khách hàng và đặt bàn; không xem báo cáo doanh thu. Kế toán chỉ xem báo cáo và chứng từ. Quản lý kho xử lý nhập kho. Khi thêm tài khoản mới trực tiếp vào Oracle, cần lưu mật khẩu BCrypt và gán một trong bốn vai trò ở bảng trên.

Script có một hóa đơn đã thanh toán để thử báo cáo doanh thu và một hóa đơn chưa thanh toán để thử thao tác thanh toán. Phiếu nhập và tồn kho được cập nhật cùng giao dịch để sửa/xóa phiếu nhập từ giao diện vẫn nhất quán.

### Bộ INSERT mẫu tối giản

1. Trong SQL Developer, kết nối bằng schema của ứng dụng, thường là `NHHS_APP`.
2. Mở worksheet mới, không có giao dịch chưa lưu, tắt Auto Commit để script quản lý giao dịch.
3. Mở file UTF-8 `03_insert_data.sql` trong thư mục này. Đổi tên, số điện thoại, giá, ngày… thành dữ liệu muốn sử dụng.
4. Chọn **Run Script (F5)** để chạy cả file. File dùng khối PL/SQL nên cần chạy cả `DECLARE … END;` và dấu `/` ở dòng riêng.
5. Kiểm tra thông báo và kết quả SELECT cuối file, rồi tải lại các trang của ứng dụng. Thay đổi SQL đã COMMIT sẽ được đọc ở lần tải trang tiếp theo.

Script thêm nhân viên, loại món, món ăn, bàn, khách hàng, đặt bàn, nhà cung cấp, nguyên liệu, phiếu nhập/chi tiết và hóa đơn/chi tiết. Không tạo tài khoản đăng nhập. Hệ thống không hỗ trợ tự đăng ký; quản lý cấp tài khoản tại `/tai-khoan`. Tên đăng nhập được chuẩn hóa thành chữ thường; mật khẩu được băm BCrypt (độ khó 12) trước khi lưu vào `TAI_KHOAN`.

**Mỗi lần chạy thành công sẽ thêm một bộ dữ liệu nữa.** Chỉ chạy một lần nếu không muốn lặp dữ liệu. Nếu một INSERT lỗi, khối PL/SQL ROLLBACK toàn bộ bộ dữ liệu của lần chạy đó. Sequence/identity vẫn có thể nhảy số sau ROLLBACK; đây không phải lỗi.

## 4. Tự INSERT từng bảng

Ví dụ thêm riêng một nhân viên sau khi bảng đã có các cột mới:

```sql
INSERT INTO NHAN_VIEN
    (MA_NV, HO_TEN, GIOI_TINH, SDT, CHUC_VU, LUONG,
     NGAY_VAO_LAM, EMAIL, CA_LAM_VIEC, TRANG_THAI)
VALUES
    (SEQ_NHAN_VIEN.NEXTVAL, 'Nguyễn Văn Nam', 'Nam', '0909000001',
     'Nhân viên phục vụ', 8000000, DATE '2026-11-09',
     'nam@example.com', 'Ca tối (15:00 - 23:00)', 'Đang làm việc');

COMMIT;
SELECT * FROM NHAN_VIEN ORDER BY MA_NV;
```

Thêm loại món trước, lấy mã được sinh ra rồi dùng mã đó để thêm món ăn. Ví dụ sau dùng biến PL/SQL để giữ đúng quan hệ mà không giả định mã loại luôn là `1`:

```sql
SET DEFINE OFF
DECLARE
    V_MA_LOAI LOAI_MON.MA_LOAI%TYPE;
BEGIN
    INSERT INTO LOAI_MON (MA_LOAI, TEN_LOAI, MO_TA, TRANG_THAI)
    VALUES (SEQ_LOAI_MON.NEXTVAL, 'Món hấp', 'Hải sản hấp', 'Hoạt động')
    RETURNING MA_LOAI INTO V_MA_LOAI;

    INSERT INTO MON_AN (MA_MON, MA_LOAI, TEN_MON, DON_VI, DON_GIA, TRANG_THAI)
    VALUES (SEQ_MON_AN.NEXTVAL, V_MA_LOAI, 'Nghêu hấp sả', 'Đĩa', 120000, 'Đang phục vụ');
EXCEPTION
    WHEN OTHERS THEN
        ROLLBACK;
        RAISE;
END;
/
COMMIT;
```

| Bảng | Cách sinh mã |
| --- | --- |
| `NHAN_VIEN` | `SEQ_NHAN_VIEN.NEXTVAL` |
| `LOAI_MON` | `SEQ_LOAI_MON.NEXTVAL` |
| `MON_AN` | `SEQ_MON_AN.NEXTVAL` |
| `NHA_CUNG_CAP` | `SEQ_NHA_CUNG_CAP.NEXTVAL` |
| `NGUYEN_LIEU` | `SEQ_NGUYEN_LIEU.NEXTVAL` |
| `PHIEU_NHAP` | `SEQ_PHIEU_NHAP.NEXTVAL` |
| `BAN_AN`, `KHACH_HANG`, `DAT_BAN`, `HOA_DON` | Identity: không ghi cột mã trong INSERT |
| `CT_HOA_DON`, `CT_PHIEU_NHAP` | Khóa ghép: dùng mã bản ghi cha đã tồn tại |

Đây là cách sinh mã theo các entity hiện tại. Nếu schema cũ được tạo theo thiết kế khác, kiểm tra `USER_TAB_IDENTITY_COLS` và `USER_SEQUENCES` trước khi chạy script.

Thứ tự quan hệ: loại món → món ăn; bàn + khách → đặt bàn; nhân viên + nhà cung cấp → phiếu nhập → chi tiết với nguyên liệu; bàn + nhân viên + khách → hóa đơn → chi tiết với món ăn.

## 5. Giá trị và lỗi thường gặp

- Mã là số (`NUMBER`). Không INSERT chuỗi `NV01`, `LM01` hoặc `MA01` vào cột mã.
- Dùng `DATE 'YYYY-MM-DD'` để tránh phụ thuộc định dạng ngày của Oracle. `SYSDATE` theo đồng hồ máy chủ Oracle; nếu muốn ngày cụ thể, thay bằng DATE literal.
- Giá và lương ghi `8000000`, không ghi dấu phân cách hàng nghìn hoặc chữ `đ`.
- Trạng thái chuẩn hóa `UPPER_SNAKE_CASE` trên toàn bộ database (hiển thị nhãn tiếng Việt trên giao diện):
  - Bàn ăn: `TRONG`, `DA_DAT`, `DANG_DUNG`.
  - Đặt bàn: `CHO_XAC_NHAN`, `DA_XAC_NHAN`, `DA_HUY`, `HOAN_THANH` (kèm khung giờ `THOI_GIAN_BAT_DAU`, `THOI_GIAN_KET_THUC`).
  - Loại món: `HOAT_DONG`, `TAM_DUNG`; Món ăn: `DANG_PHUC_VU`, `TAM_HET`; Nhân viên: `DANG_LAM_VIEC`, `NGHI_PHEP`, `DA_NGHI_VIEC`.
  - Nguyên liệu: `HOAT_DONG`, `NGUNG_SU_DUNG`; Tài khoản: `HOAT_DONG`, `KHOA` (có thể liên kết `MA_NV`).
  - Hóa đơn: `CHUA_THANH_TOAN`, `DA_THANH_TOAN` (kèm `MA_DAT`, `TIEN_COC_TRU`, `THOI_DIEM_THANH_TOAN`, `PHUONG_THUC_TT`, `PHIEN_BAN`). Báo cáo tính doanh thu theo `THOI_DIEM_THANH_TOAN` của hóa đơn đã thanh toán.
- Để nâng cấp schema cũ lên phiên bản chuẩn hóa đủ 14 FK, 25 CHECK, 6 UNIQUE, 11 Index và giữ nguyên dữ liệu cũ, chạy script [`06_chuan_hoa_toan_ven_v2.sql`](06_chuan_hoa_toan_ven_v2.sql) (script hỗ trợ chạy lặp idempotent).
- Để bổ sung định lượng món ăn (`DINH_LUONG_MON`) và tự động trừ kho khi thanh toán (`XUAT_KHO_HOA_DON`), chạy tiếp [`07_dinh_luong_xuat_kho.sql`](07_dinh_luong_xuat_kho.sql) (tổng cộng 15 bảng, 18 FK, 27 CHECK, 6 UNIQUE, 14 Index).
- Để đảm bảo toàn bộ 15 bảng đều có ≥ 5 bản ghi (lưu trên tablespace mới `TS_NHHS_DATA` tạo từ `oracle_setup_user.sql`), chạy [`08_bo_sung_du_lieu_5_dong.sql`](08_bo_sung_du_lieu_5_dong.sql).
- Bộ 12 câu truy vấn SQL (cơ bản, truy vấn lồng nhau, `GROUP BY`/`HAVING`, hàm thống kê) lưu tại [`09_truy_van_sql_12_cau.sql`](09_truy_van_sql_12_cau.sql).
- Bộ script quản trị Oracle DBA (Instance/Tablespace/Datafile và tạo Profile, 4 Role chức danh, 4 Oracle User, `DIRECTORY` cho `expdp`/`impdp`) lưu tại [`10_kiem_tra_instance_tablespace.sql`](10_kiem_tra_instance_tablespace.sql) và [`11_quan_tri_user_role_oracle.sql`](11_quan_tri_user_role_oracle.sql).
- `ORA-00942`: kiểm tra đúng schema/service và đã chạy ứng dụng tạo bảng. `ORA-00904`: kiểm tra các cột mới trong bước 2. `ORA-02289`: thiếu sequence hoặc đang kết nối sai schema.
- `ORA-02291`: mã cha chưa tồn tại; dùng đúng thứ tự INSERT. `ORA-00001`: trùng khóa; nếu từng gán mã bằng tay, kiểm tra và đồng bộ sequence với dữ liệu hiện có khi ứng dụng đã dừng, không tự chuyển sang mã cố định khác.
- Tiếng Việt bị lỗi: mở script bằng UTF-8 và kiểm tra bộ ký tự database hỗ trợ tiếng Việt. `SET DEFINE OFF` tránh SQL Developer hỏi biến khi dữ liệu có ký tự `&`.
- INSERT phiếu nhập trực tiếp phải cập nhật `THANH_TIEN`, `TONG_TIEN`, `PHIEN_BAN` và tồn kho nhất quán. Bộ INSERT đã làm việc này; khi tạo phiếu trên giao diện, service tự cộng tồn nên không cộng thêm bằng SQL.
