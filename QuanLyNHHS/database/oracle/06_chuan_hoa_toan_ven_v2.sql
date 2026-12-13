-- ============================================================================
-- 06_chuan_hoa_toan_ven_v2.sql
-- Migration nâng cấp Phương án 1 + Phương án 2 cho schema NHHS_APP (Oracle):
--   1. Bổ sung cột mới (DAT_BAN khung giờ, HOA_DON liên kết đặt bàn/cọc/TT/@Version, TAI_KHOAN liên kết NV/trạng thái)
--   2. Chuẩn hóa toàn bộ TRANG_THAI hiện có sang UPPER_SNAKE_CASE, giữ nguyên dữ liệu cũ
--   3. Áp dụng đầy đủ 14 Foreign Key, Unique, NOT NULL, CHECK và Index cho FK/báo cáo
-- Script có tính idempotent: có thể chạy lại an toàn mà không gây lỗi trùng cột/ràng buộc.
-- ============================================================================
WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
SET DEFINE OFF
SET SERVEROUTPUT ON

DECLARE
    PROCEDURE add_col_if_missing(p_table VARCHAR2, p_col VARCHAR2, p_def VARCHAR2) IS
        v_cnt NUMBER;
    BEGIN
        SELECT COUNT(*) INTO v_cnt
        FROM USER_TAB_COLUMNS
        WHERE TABLE_NAME = UPPER(p_table) AND COLUMN_NAME = UPPER(p_col);
        IF v_cnt = 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table || ' ADD (' || p_col || ' ' || p_def || ')';
            DBMS_OUTPUT.PUT_LINE('+ Added column ' || p_table || '.' || p_col);
        END IF;
    END;
BEGIN
    -- DAT_BAN: khung giờ đặt bàn
    add_col_if_missing('DAT_BAN', 'THOI_GIAN_BAT_DAU', 'TIMESTAMP');
    add_col_if_missing('DAT_BAN', 'THOI_GIAN_KET_THUC', 'TIMESTAMP');

    -- HOA_DON: liên kết đặt bàn, trừ cọc, thời điểm & phương thức thanh toán, @Version
    add_col_if_missing('HOA_DON', 'MA_DAT', 'NUMBER(19)');
    add_col_if_missing('HOA_DON', 'TIEN_COC_TRU', 'NUMBER(12,2) DEFAULT 0');
    add_col_if_missing('HOA_DON', 'THOI_DIEM_THANH_TOAN', 'TIMESTAMP');
    add_col_if_missing('HOA_DON', 'PHUONG_THUC_TT', 'VARCHAR2(20 CHAR)');
    add_col_if_missing('HOA_DON', 'PHIEN_BAN', 'NUMBER(19) DEFAULT 0');

    -- CT_HOA_DON: bảo đảm có cột số lượng đã xác nhận
    add_col_if_missing('CT_HOA_DON', 'SO_LUONG_DA_XAC_NHAN', 'NUMBER(10,2) DEFAULT 0');

    -- TAI_KHOAN: liên kết nhân viên & trạng thái khóa tài khoản
    add_col_if_missing('TAI_KHOAN', 'MA_NV', 'NUMBER(19)');
    add_col_if_missing('TAI_KHOAN', 'TRANG_THAI', 'VARCHAR2(20 CHAR) DEFAULT ''HOAT_DONG''');
END;
/

-- Gỡ bỏ constraint CHECK cũ nếu đã tồn tại để cập nhật dữ liệu sạch trước khi tạo lại
DECLARE
    PROCEDURE drop_ck_if_exists(p_table VARCHAR2, p_name VARCHAR2) IS
        v_cnt NUMBER;
    BEGIN
        SELECT COUNT(*) INTO v_cnt
        FROM USER_CONSTRAINTS
        WHERE TABLE_NAME = UPPER(p_table) AND CONSTRAINT_NAME = UPPER(p_name);
        IF v_cnt > 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table || ' DROP CONSTRAINT ' || p_name;
        END IF;
    END;
BEGIN
    drop_ck_if_exists('TAI_KHOAN', 'CK_TAI_KHOAN_VAI_TRO');
    drop_ck_if_exists('TAI_KHOAN', 'CK_TAI_KHOAN_TRANG_THAI');
    drop_ck_if_exists('BAN_AN', 'CK_BAN_AN_TRANG_THAI');
    drop_ck_if_exists('DAT_BAN', 'CK_DAT_BAN_TRANG_THAI');
    drop_ck_if_exists('LOAI_MON', 'CK_LOAI_MON_TRANG_THAI');
    drop_ck_if_exists('MON_AN', 'CK_MON_AN_TRANG_THAI');
    drop_ck_if_exists('NHAN_VIEN', 'CK_NHAN_VIEN_TRANG_THAI');
    drop_ck_if_exists('HOA_DON', 'CK_HOA_DON_TRANG_THAI');
END;
/

-- ============================================================================
-- BƯỚC 2: CHUẨN HÓA DỮ LIỆU HIỆN CÓ (GIỮ NGUYÊN BẢN GHI, ĐỔI TRANG_THAI SANG UPPER_SNAKE_CASE)
-- ============================================================================

-- KHACH_HANG
UPDATE KHACH_HANG SET DIEM_TICH_LUY = 0 WHERE DIEM_TICH_LUY IS NULL OR DIEM_TICH_LUY < 0;
UPDATE KHACH_HANG SET SDT = NULL WHERE TRIM(SDT) IS NULL;
UPDATE KHACH_HANG SET HO_TEN = 'Khách hàng #' || MA_KH WHERE TRIM(HO_TEN) IS NULL;

-- DAT_BAN: chuẩn hóa trạng thái & điền khung giờ mặc định 18:00 - 20:00 cho dữ liệu cũ
UPDATE DAT_BAN SET NGAY_DAT = TRUNC(SYSDATE) WHERE NGAY_DAT IS NULL;
UPDATE DAT_BAN
SET THOI_GIAN_BAT_DAU = CAST(TRUNC(NGAY_DAT) + (18/24) AS TIMESTAMP)
WHERE THOI_GIAN_BAT_DAU IS NULL;
UPDATE DAT_BAN
SET THOI_GIAN_KET_THUC = THOI_GIAN_BAT_DAU + INTERVAL '2' HOUR
WHERE THOI_GIAN_KET_THUC IS NULL OR THOI_GIAN_KET_THUC <= THOI_GIAN_BAT_DAU;
UPDATE DAT_BAN SET SO_NGUOI = 1 WHERE SO_NGUOI IS NULL OR SO_NGUOI <= 0;
UPDATE DAT_BAN SET TIEN_COC = 0 WHERE TIEN_COC < 0;
UPDATE DAT_BAN
SET TRANG_THAI = CASE
    WHEN UPPER(TRIM(TRANG_THAI)) IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'DA_HUY', 'HOAN_THANH') THEN UPPER(TRIM(TRANG_THAI))
    ELSE 'CHO_XAC_NHAN'
END;

-- LOAI_MON
UPDATE LOAI_MON
SET TRANG_THAI = CASE
    WHEN UPPER(TRIM(TRANG_THAI)) IN ('HOAT_DONG', 'TAM_DUNG') THEN UPPER(TRIM(TRANG_THAI))
    WHEN LOWER(TRIM(TRANG_THAI)) LIKE '%tạm dừng%' OR LOWER(TRIM(TRANG_THAI)) LIKE '%tam dung%' THEN 'TAM_DUNG'
    ELSE 'HOAT_DONG'
END;

-- MON_AN
UPDATE MON_AN SET DON_VI = 'Phần' WHERE TRIM(DON_VI) IS NULL;
UPDATE MON_AN SET DON_GIA = 0 WHERE DON_GIA IS NULL OR DON_GIA < 0;
UPDATE MON_AN
SET TRANG_THAI = CASE
    WHEN UPPER(TRIM(TRANG_THAI)) IN ('DANG_PHUC_VU', 'TAM_HET') THEN UPPER(TRIM(TRANG_THAI))
    WHEN LOWER(TRIM(TRANG_THAI)) LIKE '%tạm hết%' OR LOWER(TRIM(TRANG_THAI)) LIKE '%tam het%' THEN 'TAM_HET'
    ELSE 'DANG_PHUC_VU'
END;

-- NHAN_VIEN
UPDATE NHAN_VIEN SET LUONG = 0 WHERE LUONG < 0;
UPDATE NHAN_VIEN
SET TRANG_THAI = CASE
    WHEN UPPER(TRIM(TRANG_THAI)) IN ('DANG_LAM_VIEC', 'NGHI_PHEP', 'DA_NGHI_VIEC') THEN UPPER(TRIM(TRANG_THAI))
    WHEN LOWER(TRIM(TRANG_THAI)) LIKE '%nghỉ phép%' OR LOWER(TRIM(TRANG_THAI)) LIKE '%nghi phep%' THEN 'NGHI_PHEP'
    WHEN LOWER(TRIM(TRANG_THAI)) LIKE '%nghỉ việc%' OR LOWER(TRIM(TRANG_THAI)) LIKE '%nghi viec%' THEN 'DA_NGHI_VIEC'
    ELSE 'DANG_LAM_VIEC'
END;

-- HOA_DON
UPDATE HOA_DON
SET TRANG_THAI = CASE
    WHEN UPPER(TRIM(TRANG_THAI)) IN ('DA_THANH_TOAN', 'CHUA_THANH_TOAN') THEN UPPER(TRIM(TRANG_THAI))
    WHEN LOWER(TRIM(TRANG_THAI)) IN ('da thanh toan', 'đã thanh toán') THEN 'DA_THANH_TOAN'
    ELSE 'CHUA_THANH_TOAN'
END;
UPDATE HOA_DON SET NGAY_LAP = TRUNC(SYSDATE) WHERE NGAY_LAP IS NULL;
UPDATE HOA_DON SET GIAM_GIA = 0 WHERE GIAM_GIA IS NULL OR GIAM_GIA < 0;
UPDATE HOA_DON SET TIEN_COC_TRU = 0 WHERE TIEN_COC_TRU IS NULL OR TIEN_COC_TRU < 0;
UPDATE HOA_DON SET TONG_TIEN = 0 WHERE TONG_TIEN IS NULL OR TONG_TIEN < 0;
UPDATE HOA_DON SET PHIEN_BAN = 0 WHERE PHIEN_BAN IS NULL;
UPDATE HOA_DON
SET THOI_DIEM_THANH_TOAN = CAST(NGAY_LAP AS TIMESTAMP)
WHERE TRANG_THAI = 'DA_THANH_TOAN' AND THOI_DIEM_THANH_TOAN IS NULL;
UPDATE HOA_DON
SET PHUONG_THUC_TT = 'TIEN_MAT'
WHERE TRANG_THAI = 'DA_THANH_TOAN' AND PHUONG_THUC_TT IS NULL;

-- CT_HOA_DON
UPDATE CT_HOA_DON SET DON_GIA = 0 WHERE DON_GIA IS NULL OR DON_GIA < 0;
UPDATE CT_HOA_DON SET SO_LUONG = 1 WHERE SO_LUONG IS NULL OR SO_LUONG <= 0;
UPDATE CT_HOA_DON SET THANH_TIEN = ROUND(SO_LUONG * DON_GIA, 2) WHERE THANH_TIEN IS NULL OR THANH_TIEN < 0;
UPDATE CT_HOA_DON c
SET c.SO_LUONG_DA_XAC_NHAN = CASE
    WHEN EXISTS (SELECT 1 FROM HOA_DON h WHERE h.MA_HD = c.MA_HD AND h.TRANG_THAI = 'DA_THANH_TOAN') THEN c.SO_LUONG
    ELSE 0
END
WHERE c.SO_LUONG_DA_XAC_NHAN IS NULL;
UPDATE CT_HOA_DON
SET SO_LUONG_DA_XAC_NHAN = GREATEST(0, LEAST(SO_LUONG_DA_XAC_NHAN, SO_LUONG));

-- BAN_AN: chuẩn hóa và đồng bộ lại theo trạng thái hóa đơn mở & đặt bàn đang hiệu lực
UPDATE BAN_AN SET SO_CHO = 4 WHERE SO_CHO IS NULL OR SO_CHO <= 0;
UPDATE BAN_AN SET TEN_BAN = 'Bàn #' || MA_BAN WHERE TRIM(TEN_BAN) IS NULL;
UPDATE BAN_AN b
SET b.TRANG_THAI = CASE
    WHEN EXISTS (SELECT 1 FROM HOA_DON h WHERE h.MA_BAN = b.MA_BAN AND h.TRANG_THAI = 'CHUA_THANH_TOAN') THEN 'DANG_DUNG'
    WHEN EXISTS (SELECT 1 FROM DAT_BAN d WHERE d.MA_BAN = b.MA_BAN AND d.TRANG_THAI IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN') AND d.NGAY_DAT = TRUNC(SYSDATE)) THEN 'DA_DAT'
    ELSE 'TRONG'
END;

-- NGUYEN_LIEU
UPDATE NGUYEN_LIEU SET SO_LUONG_TON = 0 WHERE SO_LUONG_TON IS NULL OR SO_LUONG_TON < 0;
UPDATE NGUYEN_LIEU
SET TRANG_THAI = 'HOAT_DONG'
WHERE TRANG_THAI IS NULL OR TRANG_THAI NOT IN ('HOAT_DONG', 'NGUNG_SU_DUNG');

-- TAI_KHOAN: chuyển vai trò cũ QUAN_LY/NHAN_VIEN sang 4 vai trò chuẩn & đặt TRANG_THAI
UPDATE TAI_KHOAN SET VAI_TRO = 'ADMIN' WHERE VAI_TRO IS NULL OR VAI_TRO = 'QUAN_LY';
UPDATE TAI_KHOAN SET VAI_TRO = 'THU_NGAN' WHERE VAI_TRO = 'NHAN_VIEN';
UPDATE TAI_KHOAN SET TRANG_THAI = 'HOAT_DONG' WHERE TRANG_THAI IS NULL OR TRANG_THAI NOT IN ('HOAT_DONG', 'KHOA');

COMMIT;

-- ============================================================================
-- BƯỚC 3: ÁP DỤNG NOT NULL, FOREIGN KEY, UNIQUE, CHECK VÀ INDEX (IDEMPOTENT)
-- ============================================================================
DECLARE
    PROCEDURE set_not_null(p_table VARCHAR2, p_col VARCHAR2, p_default VARCHAR2 DEFAULT NULL) IS
        v_nullable VARCHAR2(1);
    BEGIN
        SELECT NULLABLE INTO v_nullable
        FROM USER_TAB_COLUMNS
        WHERE TABLE_NAME = UPPER(p_table) AND COLUMN_NAME = UPPER(p_col);
        IF p_default IS NOT NULL THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table || ' MODIFY (' || p_col || ' DEFAULT ' || p_default || ')';
        END IF;
        IF v_nullable = 'Y' THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table || ' MODIFY (' || p_col || ' NOT NULL)';
            DBMS_OUTPUT.PUT_LINE('+ Set NOT NULL on ' || p_table || '.' || p_col);
        END IF;
    END;

    PROCEDURE add_fk_if_missing(p_table VARCHAR2, p_col VARCHAR2, p_name VARCHAR2, p_ref_table VARCHAR2, p_ref_col VARCHAR2) IS
        v_cnt NUMBER;
    BEGIN
        SELECT COUNT(*) INTO v_cnt
        FROM USER_CONSTRAINTS c
        JOIN USER_CONS_COLUMNS cc ON cc.CONSTRAINT_NAME = c.CONSTRAINT_NAME
        WHERE c.TABLE_NAME = UPPER(p_table)
          AND c.CONSTRAINT_TYPE = 'R'
          AND cc.COLUMN_NAME = UPPER(p_col);
        IF v_cnt = 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table || ' ADD CONSTRAINT ' || p_name ||
                              ' FOREIGN KEY (' || p_col || ') REFERENCES ' || p_ref_table || '(' || p_ref_col || ')';
            DBMS_OUTPUT.PUT_LINE('+ Added FK ' || p_name);
        END IF;
    END;

    PROCEDURE add_uk_if_missing(p_table VARCHAR2, p_name VARCHAR2, p_cols VARCHAR2) IS
        v_cnt NUMBER;
        v_norm VARCHAR2(200) := UPPER(REPLACE(p_cols, ' ', ''));
    BEGIN
        SELECT COUNT(*) INTO v_cnt
        FROM (
            SELECT c.CONSTRAINT_NAME,
                   LISTAGG(cc.COLUMN_NAME, ',') WITHIN GROUP (ORDER BY cc.POSITION) AS COL_LIST
            FROM USER_CONSTRAINTS c
            JOIN USER_CONS_COLUMNS cc ON cc.CONSTRAINT_NAME = c.CONSTRAINT_NAME
            WHERE c.TABLE_NAME = UPPER(p_table)
              AND c.CONSTRAINT_TYPE IN ('U', 'P')
            GROUP BY c.CONSTRAINT_NAME
        )
        WHERE COL_LIST = v_norm OR CONSTRAINT_NAME = UPPER(p_name);
        IF v_cnt = 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table || ' ADD CONSTRAINT ' || p_name || ' UNIQUE (' || p_cols || ')';
            DBMS_OUTPUT.PUT_LINE('+ Added UK ' || p_name);
        END IF;
    END;

    PROCEDURE add_ck_if_missing(p_table VARCHAR2, p_name VARCHAR2, p_expr VARCHAR2) IS
        v_cnt NUMBER;
    BEGIN
        SELECT COUNT(*) INTO v_cnt
        FROM USER_CONSTRAINTS
        WHERE TABLE_NAME = UPPER(p_table) AND CONSTRAINT_NAME = UPPER(p_name);
        IF v_cnt = 0 THEN
            EXECUTE IMMEDIATE 'ALTER TABLE ' || p_table || ' ADD CONSTRAINT ' || p_name || ' CHECK (' || p_expr || ')';
            DBMS_OUTPUT.PUT_LINE('+ Added CHECK ' || p_name);
        END IF;
    END;

    PROCEDURE add_idx_if_missing(p_table VARCHAR2, p_name VARCHAR2, p_cols VARCHAR2) IS
        v_cnt NUMBER;
        v_norm VARCHAR2(200) := UPPER(REPLACE(p_cols, ' ', ''));
    BEGIN
        SELECT COUNT(*) INTO v_cnt
        FROM (
            SELECT INDEX_NAME,
                   LISTAGG(COLUMN_NAME, ',') WITHIN GROUP (ORDER BY COLUMN_POSITION) AS COL_LIST
            FROM USER_IND_COLUMNS
            WHERE TABLE_NAME = UPPER(p_table)
            GROUP BY INDEX_NAME
        )
        WHERE INDEX_NAME = UPPER(p_name) OR COL_LIST = v_norm;
        IF v_cnt = 0 THEN
            EXECUTE IMMEDIATE 'CREATE INDEX ' || p_name || ' ON ' || p_table || '(' || p_cols || ')';
            DBMS_OUTPUT.PUT_LINE('+ Created INDEX ' || p_name);
        END IF;
    END;
BEGIN
    -- 1. NOT NULL & DEFAULTS
    set_not_null('BAN_AN', 'TEN_BAN');
    set_not_null('BAN_AN', 'SO_CHO');
    set_not_null('BAN_AN', 'TRANG_THAI', '''TRONG''');

    set_not_null('KHACH_HANG', 'HO_TEN');
    set_not_null('KHACH_HANG', 'DIEM_TICH_LUY', '0');

    set_not_null('DAT_BAN', 'MA_KH');
    set_not_null('DAT_BAN', 'MA_BAN');
    set_not_null('DAT_BAN', 'NGAY_DAT');
    set_not_null('DAT_BAN', 'THOI_GIAN_BAT_DAU');
    set_not_null('DAT_BAN', 'THOI_GIAN_KET_THUC');
    set_not_null('DAT_BAN', 'SO_NGUOI');
    set_not_null('DAT_BAN', 'TRANG_THAI', '''CHO_XAC_NHAN''');

    set_not_null('LOAI_MON', 'TRANG_THAI', '''HOAT_DONG''');
    set_not_null('MON_AN', 'DON_VI');
    set_not_null('MON_AN', 'DON_GIA');
    set_not_null('MON_AN', 'TRANG_THAI', '''DANG_PHUC_VU''');
    set_not_null('NHAN_VIEN', 'TRANG_THAI', '''DANG_LAM_VIEC''');

    set_not_null('HOA_DON', 'MA_BAN');
    set_not_null('HOA_DON', 'MA_NV');
    set_not_null('HOA_DON', 'NGAY_LAP');
    set_not_null('HOA_DON', 'GIAM_GIA', '0');
    set_not_null('HOA_DON', 'TIEN_COC_TRU', '0');
    set_not_null('HOA_DON', 'TONG_TIEN', '0');
    set_not_null('HOA_DON', 'TRANG_THAI', '''CHUA_THANH_TOAN''');
    set_not_null('HOA_DON', 'PHIEN_BAN', '0');

    set_not_null('CT_HOA_DON', 'SO_LUONG');
    set_not_null('CT_HOA_DON', 'SO_LUONG_DA_XAC_NHAN', '0');
    set_not_null('CT_HOA_DON', 'DON_GIA');
    set_not_null('CT_HOA_DON', 'THANH_TIEN');

    set_not_null('TAI_KHOAN', 'VAI_TRO', '''ADMIN''');
    set_not_null('TAI_KHOAN', 'TRANG_THAI', '''HOAT_DONG''');

    -- 2. ĐỦ 14 KHÓA NGOẠI TRÊN TOÀN SCHEMA
    add_fk_if_missing('DAT_BAN', 'MA_KH', 'FK_DAT_BAN_KHACH_HANG', 'KHACH_HANG', 'MA_KH');
    add_fk_if_missing('DAT_BAN', 'MA_BAN', 'FK_DAT_BAN_BAN_AN', 'BAN_AN', 'MA_BAN');
    add_fk_if_missing('MON_AN', 'MA_LOAI', 'FK_MON_AN_LOAI_MON', 'LOAI_MON', 'MA_LOAI');
    add_fk_if_missing('HOA_DON', 'MA_BAN', 'FK_HOA_DON_BAN_AN', 'BAN_AN', 'MA_BAN');
    add_fk_if_missing('HOA_DON', 'MA_NV', 'FK_HOA_DON_NHAN_VIEN', 'NHAN_VIEN', 'MA_NV');
    add_fk_if_missing('HOA_DON', 'MA_KH', 'FK_HOA_DON_KHACH_HANG', 'KHACH_HANG', 'MA_KH');
    add_fk_if_missing('HOA_DON', 'MA_DAT', 'FK_HOA_DON_DAT_BAN', 'DAT_BAN', 'MA_DAT');
    add_fk_if_missing('CT_HOA_DON', 'MA_HD', 'FK_CT_HOA_DON_HOA_DON', 'HOA_DON', 'MA_HD');
    add_fk_if_missing('CT_HOA_DON', 'MA_MON', 'FK_CT_HOA_DON_MON_AN', 'MON_AN', 'MA_MON');
    add_fk_if_missing('PHIEU_NHAP', 'MA_NCC', 'FK_PHIEU_NHAP_NCC', 'NHA_CUNG_CAP', 'MA_NCC');
    add_fk_if_missing('PHIEU_NHAP', 'MA_NV', 'FK_PHIEU_NHAP_NHAN_VIEN', 'NHAN_VIEN', 'MA_NV');
    add_fk_if_missing('CT_PHIEU_NHAP', 'MA_PN', 'FK_CT_PN_PHIEU_NHAP', 'PHIEU_NHAP', 'MA_PN');
    add_fk_if_missing('CT_PHIEU_NHAP', 'MA_NL', 'FK_CT_PN_NGUYEN_LIEU', 'NGUYEN_LIEU', 'MA_NL');
    add_fk_if_missing('TAI_KHOAN', 'MA_NV', 'FK_TAI_KHOAN_NHAN_VIEN', 'NHAN_VIEN', 'MA_NV');

    -- 3. UNIQUE
    add_uk_if_missing('BAN_AN', 'UK_BAN_AN_TEN_KHU_VUC', 'TEN_BAN, KHU_VUC');
    add_uk_if_missing('KHACH_HANG', 'UK_KHACH_HANG_SDT', 'SDT');
    add_uk_if_missing('HOA_DON', 'UK_HOA_DON_MA_DAT', 'MA_DAT');
    add_uk_if_missing('TAI_KHOAN', 'UK_TAI_KHOAN_MA_NV', 'MA_NV');
    add_uk_if_missing('NGUYEN_LIEU', 'UK_NGUYEN_LIEU_TEN', 'TEN_NL');

    -- 4. CHECK CONSTRAINTS
    add_ck_if_missing('BAN_AN', 'CK_BAN_AN_SO_CHO', 'SO_CHO > 0');
    add_ck_if_missing('BAN_AN', 'CK_BAN_AN_TRANG_THAI', 'TRANG_THAI IN (''TRONG'', ''DA_DAT'', ''DANG_DUNG'')');
    add_ck_if_missing('KHACH_HANG', 'CK_KH_DIEM_TICH_LUY', 'DIEM_TICH_LUY >= 0');
    add_ck_if_missing('DAT_BAN', 'CK_DAT_BAN_SO_NGUOI', 'SO_NGUOI > 0');
    add_ck_if_missing('DAT_BAN', 'CK_DAT_BAN_TIEN_COC', 'TIEN_COC IS NULL OR TIEN_COC >= 0');
    add_ck_if_missing('DAT_BAN', 'CK_DAT_BAN_KHUNG_GIO', 'THOI_GIAN_KET_THUC > THOI_GIAN_BAT_DAU');
    add_ck_if_missing('DAT_BAN', 'CK_DAT_BAN_TRANG_THAI', 'TRANG_THAI IN (''CHO_XAC_NHAN'', ''DA_XAC_NHAN'', ''DA_HUY'', ''HOAN_THANH'')');
    add_ck_if_missing('LOAI_MON', 'CK_LOAI_MON_TRANG_THAI', 'TRANG_THAI IN (''HOAT_DONG'', ''TAM_DUNG'')');
    add_ck_if_missing('MON_AN', 'CK_MON_AN_DON_GIA', 'DON_GIA >= 0');
    add_ck_if_missing('MON_AN', 'CK_MON_AN_TRANG_THAI', 'TRANG_THAI IN (''DANG_PHUC_VU'', ''TAM_HET'')');
    add_ck_if_missing('NHAN_VIEN', 'CK_NHAN_VIEN_LUONG', 'LUONG IS NULL OR LUONG >= 0');
    add_ck_if_missing('NHAN_VIEN', 'CK_NHAN_VIEN_TRANG_THAI', 'TRANG_THAI IN (''DANG_LAM_VIEC'', ''NGHI_PHEP'', ''DA_NGHI_VIEC'')');
    add_ck_if_missing('HOA_DON', 'CK_HOA_DON_TIEN', 'GIAM_GIA >= 0 AND TIEN_COC_TRU >= 0 AND TONG_TIEN >= 0');
    add_ck_if_missing('HOA_DON', 'CK_HOA_DON_TRANG_THAI', 'TRANG_THAI IN (''CHUA_THANH_TOAN'', ''DA_THANH_TOAN'')');
    add_ck_if_missing('HOA_DON', 'CK_HOA_DON_PTTT', 'PHUONG_THUC_TT IS NULL OR PHUONG_THUC_TT IN (''TIEN_MAT'', ''CHUYEN_KHOAN'', ''THE'')');
    add_ck_if_missing('CT_HOA_DON', 'CK_CTHD_SO_LUONG', 'SO_LUONG > 0 AND SO_LUONG_DA_XAC_NHAN >= 0 AND SO_LUONG_DA_XAC_NHAN <= SO_LUONG');
    add_ck_if_missing('CT_HOA_DON', 'CK_CTHD_TIEN', 'DON_GIA >= 0 AND THANH_TIEN >= 0');
    add_ck_if_missing('NGUYEN_LIEU', 'CK_NL_TON', 'SO_LUONG_TON >= 0');
    add_ck_if_missing('NGUYEN_LIEU', 'CK_NL_TRANG_THAI', 'TRANG_THAI IN (''HOAT_DONG'', ''NGUNG_SU_DUNG'')');
    add_ck_if_missing('PHIEU_NHAP', 'CK_PN_TIEN', 'TONG_TIEN >= 0');
    add_ck_if_missing('CT_PHIEU_NHAP', 'CK_CTPN_SL', 'SO_LUONG > 0');
    add_ck_if_missing('CT_PHIEU_NHAP', 'CK_CTPN_GIA', 'DON_GIA >= 0');
    add_ck_if_missing('CT_PHIEU_NHAP', 'CK_CTPN_TIEN', 'THANH_TIEN >= 0');
    add_ck_if_missing('TAI_KHOAN', 'CK_TAI_KHOAN_VAI_TRO', 'VAI_TRO IN (''ADMIN'', ''QUAN_LY_KHO'', ''KE_TOAN'', ''THU_NGAN'')');
    add_ck_if_missing('TAI_KHOAN', 'CK_TAI_KHOAN_TRANG_THAI', 'TRANG_THAI IN (''HOAT_DONG'', ''KHOA'')');

    -- 5. INDEX CHO KHÓA NGOẠI & TRUY VẤN BÁO CÁO / TRÙNG LỊCH
    add_idx_if_missing('DAT_BAN', 'IX_DAT_BAN_KH', 'MA_KH');
    add_idx_if_missing('DAT_BAN', 'IX_DAT_BAN_BAN_GIO', 'MA_BAN, THOI_GIAN_BAT_DAU, THOI_GIAN_KET_THUC');
    add_idx_if_missing('MON_AN', 'IX_MON_AN_LOAI', 'MA_LOAI');
    add_idx_if_missing('HOA_DON', 'IX_HOA_DON_BAN', 'MA_BAN');
    add_idx_if_missing('HOA_DON', 'IX_HOA_DON_NV', 'MA_NV');
    add_idx_if_missing('HOA_DON', 'IX_HOA_DON_KH', 'MA_KH');
    add_idx_if_missing('HOA_DON', 'IX_HOA_DON_TT_THOI_DIEM', 'TRANG_THAI, THOI_DIEM_THANH_TOAN');
    add_idx_if_missing('CT_HOA_DON', 'IX_CTHD_MON', 'MA_MON');
    add_idx_if_missing('PHIEU_NHAP', 'IX_PN_NCC', 'MA_NCC');
    add_idx_if_missing('PHIEU_NHAP', 'IX_PN_NV', 'MA_NV');
    add_idx_if_missing('CT_PHIEU_NHAP', 'IX_CTPN_NL', 'MA_NL');
END;
/

-- ĐỐI CHIẾU KẾT QUẢ SAU MIGRATION
SELECT CONSTRAINT_TYPE, COUNT(*) AS SO_RANG_BUOC
FROM USER_CONSTRAINTS
WHERE CONSTRAINT_TYPE IN ('P', 'R', 'U', 'C')
  AND CONSTRAINT_NAME NOT LIKE 'SYS_%'
GROUP BY CONSTRAINT_TYPE
ORDER BY CONSTRAINT_TYPE;
