WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
SET DEFINE OFF
SET SERVEROUTPUT ON

DECLARE
    V_CNT NUMBER;
    V_LM_HS NUMBER;
    V_LM_LAU NUMBER;
    V_LM_DU NUMBER;
    V_LM_HAP NUMBER;
    V_NV_TN NUMBER;
    V_NV_TK NUMBER;
    V_NCC1 NUMBER;
    V_NCC3 NUMBER;
    V_NL_CUA NUMBER;
    V_NL_CAMU NUMBER;
    V_NL_OCHUONG NUMBER;
    V_NL_HAU NUMBER;
    V_M_HAU NUMBER;
    V_M_CAMU NUMBER;
    V_M_OCHUONG NUMBER;
    V_M_MIENCUA NUMBER;
    V_M_TRADAO NUMBER;
    V_B6 NUMBER;
    V_B7 NUMBER;
    V_KH6 NUMBER;
    V_KH7 NUMBER;
    V_KH8 NUMBER;
    V_PN_NEW1 NUMBER;
    V_PN_NEW2 NUMBER;
    V_HD_PAID NUMBER;
    V_HD_OPEN NUMBER;
BEGIN
    SELECT MA_LOAI INTO V_LM_HS FROM LOAI_MON WHERE TEN_LOAI = 'Hải sản tươi sống';
    SELECT MA_LOAI INTO V_LM_LAU FROM LOAI_MON WHERE TEN_LOAI = 'Lẩu & Món nóng';
    SELECT MA_LOAI INTO V_LM_DU FROM LOAI_MON WHERE TEN_LOAI = 'Đồ uống';
    SELECT MA_LOAI INTO V_LM_HAP FROM LOAI_MON WHERE TEN_LOAI = 'Món hấp & Luộc';
    SELECT MIN(MA_NV) INTO V_NV_TN FROM NHAN_VIEN WHERE CHUC_VU LIKE '%Thu ngân%' OR ROWNUM = 1;
    SELECT MIN(MA_NV) INTO V_NV_TK FROM NHAN_VIEN WHERE CHUC_VU LIKE '%Thủ kho%' OR ROWNUM = 1;
    SELECT MIN(MA_NCC) INTO V_NCC1 FROM NHA_CUNG_CAP;
    SELECT MAX(MA_NCC) INTO V_NCC3 FROM NHA_CUNG_CAP;
    SELECT MA_NL INTO V_NL_CUA FROM NGUYEN_LIEU WHERE TEN_NL = 'Cua biển Cà Mau';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/tom-hum-hap-bia.jpg',
        MO_TA = 'Tôm hùm bông sống bắt tại bể hấp bia tươi và sả thơm, thịt chắc ngọt tự nhiên.'
    WHERE TEN_MON = 'Tôm hùm bông hấp bia';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/cua-bien-rang-me.jpg',
        MO_TA = 'Cua thịt Cà Mau rang sốt me chua ngọt đậm đà, phủ hành phi, rau răm và đậu phộng.'
    WHERE TEN_MON = 'Cua biển rang me';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/muc-la-nuong-muoi-ot.jpg',
        MO_TA = 'Mực lá dày mình khứa vảy rồng nướng than hồng cùng muối ớt đỏ, chấm muối ớt xanh.'
    WHERE TEN_MON = 'Mực lá nướng muối ớt';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/ngheu-hap-sa-ot.jpg',
        MO_TA = 'Nghêu trắng tươi hấp sả đập dập, ớt hiểm và lá quế, nước dùng ngọt thanh ấm nóng.'
    WHERE TEN_MON = 'Nghêu hấp sả ớt';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/hau-sua-nuong-mo-hanh.jpg',
        MO_TA = 'Hàu sữa béo ngậy nướng than thơm lừng mỡ hành, hành phi giòn và đậu phộng rang.'
    WHERE TEN_MON = 'Hàu sữa nướng mỡ hành';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/lau-hai-san-chua-cay.jpg',
        MO_TA = 'Nước lẩu Thái chua cay tròn vị ăn kèm tôm, mực lá, nghêu sống, nấm và rau xanh.'
    WHERE TEN_MON = 'Lẩu hải sản chua cay';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/com-chien-hai-san.jpg',
        MO_TA = 'Cơm chiên hạt tơi vàng ruộm xào cùng tôm bóc vỏ, mực tươi cắt hạt lựu và rau củ.'
    WHERE TEN_MON = 'Cơm chiên hải sản';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/rau-muong-xao-toi.jpg',
        MO_TA = 'Rau muống non xanh giòn xào lửa lớn cùng tỏi phi vàng thơm nức.'
    WHERE TEN_MON = 'Rau muống xào tỏi';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/bia-tiger-crystal.jpg',
        MO_TA = 'Bia ướp lạnh sâu sảng khoái, kết hợp hoàn hảo cùng các món hải sản nướng và hấp.'
    WHERE TEN_MON = 'Bia Tiger Crystal';

    UPDATE MON_AN SET HINH_ANH = '/images/mon-an/nuoc-ep-dua-hau.jpg',
        MO_TA = 'Dưa hấu đỏ tươi ép nguyên chất không đường, mát lạnh giải nhiệt.'
    WHERE TEN_MON = 'Nước ép dưa hấu tươi';

    SELECT COUNT(*) INTO V_CNT FROM MON_AN WHERE TEN_MON = 'Cá mú đỏ hấp xì dầu Hồng Kông';
    IF V_CNT = 0 THEN
        INSERT INTO MON_AN (MA_MON, MA_LOAI, TEN_MON, DON_VI, DON_GIA, TRANG_THAI, HINH_ANH, MO_TA)
        VALUES (SEQ_MON_AN.NEXTVAL, V_LM_HAP, 'Cá mú đỏ hấp xì dầu Hồng Kông', 'Con', 620000, 'DANG_PHUC_VU',
                '/images/mon-an/ca-mu-hap-xi-dau.jpg',
                'Cá mú đỏ nguyên con hấp xì dầu thượng hạng cùng gừng sợi, hành lá và ớt chỉ thiên.');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM MON_AN WHERE TEN_MON = 'Ốc hương sốt trứng muối';
    IF V_CNT = 0 THEN
        INSERT INTO MON_AN (MA_MON, MA_LOAI, TEN_MON, DON_VI, DON_GIA, TRANG_THAI, HINH_ANH, MO_TA)
        VALUES (SEQ_MON_AN.NEXTVAL, V_LM_HS, 'Ốc hương sốt trứng muối', 'Đĩa', 285000, 'DANG_PHUC_VU',
                '/images/mon-an/oc-huong-sot-trung-muoi.jpg',
                'Ốc hương giòn ngọt áo đẫm sốt trứng muối bơ tỏi béo mịn, dùng kèm bánh mì nướng giòn.');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM MON_AN WHERE TEN_MON = 'Miến xào cua bể';
    IF V_CNT = 0 THEN
        INSERT INTO MON_AN (MA_MON, MA_LOAI, TEN_MON, DON_VI, DON_GIA, TRANG_THAI, HINH_ANH, MO_TA)
        VALUES (SEQ_MON_AN.NEXTVAL, V_LM_LAU, 'Miến xào cua bể', 'Đĩa', 220000, 'DANG_PHUC_VU',
                '/images/mon-an/mien-xao-cua-be.jpg',
                'Miến dong dai mềm xào tơi cùng thịt cua bể tươi ngọt, mộc nhĩ, hẹ xanh và hành phi.');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM MON_AN WHERE TEN_MON = 'Trà đào cam sả';
    IF V_CNT = 0 THEN
        INSERT INTO MON_AN (MA_MON, MA_LOAI, TEN_MON, DON_VI, DON_GIA, TRANG_THAI, HINH_ANH, MO_TA)
        VALUES (SEQ_MON_AN.NEXTVAL, V_LM_DU, 'Trà đào cam sả', 'Ly', 49000, 'DANG_PHUC_VU',
                '/images/mon-an/tra-dao-cam-sa.jpg',
                'Trà đen ủ lạnh pha cùng đào miếng giòn ngọt, cam vàng tươi và sả đập dập thanh mát.');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM NGUYEN_LIEU WHERE TEN_NL = 'Cá mú đỏ tươi';
    IF V_CNT = 0 THEN
        INSERT INTO NGUYEN_LIEU (MA_NL, TEN_NL, DON_VI, SO_LUONG_TON, TRANG_THAI)
        VALUES (SEQ_NGUYEN_LIEU.NEXTVAL, 'Cá mú đỏ tươi', 'Kg', 0, 'HOAT_DONG');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM NGUYEN_LIEU WHERE TEN_NL = 'Ốc hương tươi sống';
    IF V_CNT = 0 THEN
        INSERT INTO NGUYEN_LIEU (MA_NL, TEN_NL, DON_VI, SO_LUONG_TON, TRANG_THAI)
        VALUES (SEQ_NGUYEN_LIEU.NEXTVAL, 'Ốc hương tươi sống', 'Kg', 0, 'HOAT_DONG');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM NGUYEN_LIEU WHERE TEN_NL = 'Hàu sữa Pháp';
    IF V_CNT = 0 THEN
        INSERT INTO NGUYEN_LIEU (MA_NL, TEN_NL, DON_VI, SO_LUONG_TON, TRANG_THAI)
        VALUES (SEQ_NGUYEN_LIEU.NEXTVAL, 'Hàu sữa Pháp', 'Kg', 0, 'HOAT_DONG');
    END IF;

    SELECT MA_NL INTO V_NL_CAMU FROM NGUYEN_LIEU WHERE TEN_NL = 'Cá mú đỏ tươi';
    SELECT MA_NL INTO V_NL_OCHUONG FROM NGUYEN_LIEU WHERE TEN_NL = 'Ốc hương tươi sống';
    SELECT MA_NL INTO V_NL_HAU FROM NGUYEN_LIEU WHERE TEN_NL = 'Hàu sữa Pháp';

    SELECT MA_MON INTO V_M_HAU FROM MON_AN WHERE TEN_MON = 'Hàu sữa nướng mỡ hành';
    SELECT MA_MON INTO V_M_CAMU FROM MON_AN WHERE TEN_MON = 'Cá mú đỏ hấp xì dầu Hồng Kông';
    SELECT MA_MON INTO V_M_OCHUONG FROM MON_AN WHERE TEN_MON = 'Ốc hương sốt trứng muối';
    SELECT MA_MON INTO V_M_MIENCUA FROM MON_AN WHERE TEN_MON = 'Miến xào cua bể';
    SELECT MA_MON INTO V_M_TRADAO FROM MON_AN WHERE TEN_MON = 'Trà đào cam sả';

    SELECT COUNT(*) INTO V_CNT FROM CT_PHIEU_NHAP WHERE MA_NL = V_NL_CAMU;
    IF V_CNT = 0 THEN
        INSERT INTO PHIEU_NHAP (MA_PN, MA_NCC, MA_NV, NGAY_NHAP, TONG_TIEN, PHIEN_BAN)
        VALUES (SEQ_PHIEU_NHAP.NEXTVAL, V_NCC1, V_NV_TK, TRUNC(SYSDATE) - 1, 10800000, 0)
        RETURNING MA_PN INTO V_PN_NEW1;
        INSERT INTO CT_PHIEU_NHAP (MA_PN, MA_NL, SO_LUONG, DON_GIA, THANH_TIEN) VALUES (V_PN_NEW1, V_NL_CAMU, 18, 420000, 7560000);
        INSERT INTO CT_PHIEU_NHAP (MA_PN, MA_NL, SO_LUONG, DON_GIA, THANH_TIEN) VALUES (V_PN_NEW1, V_NL_OCHUONG, 12, 270000, 3240000);
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM CT_PHIEU_NHAP WHERE MA_NL = V_NL_HAU;
    IF V_CNT = 0 THEN
        INSERT INTO PHIEU_NHAP (MA_PN, MA_NCC, MA_NV, NGAY_NHAP, TONG_TIEN, PHIEN_BAN)
        VALUES (SEQ_PHIEU_NHAP.NEXTVAL, V_NCC3, V_NV_TK, TRUNC(SYSDATE), 2250000, 0)
        RETURNING MA_PN INTO V_PN_NEW2;
        INSERT INTO CT_PHIEU_NHAP (MA_PN, MA_NL, SO_LUONG, DON_GIA, THANH_TIEN) VALUES (V_PN_NEW2, V_NL_HAU, 25, 90000, 2250000);
    END IF;

    MERGE INTO DINH_LUONG_MON d USING (SELECT V_M_CAMU AS MM, V_NL_CAMU AS MN, 0.8000 AS DM FROM DUAL) s
    ON (d.MA_MON = s.MM AND d.MA_NL = s.MN) WHEN NOT MATCHED THEN INSERT (MA_MON, MA_NL, DINH_MUC) VALUES (s.MM, s.MN, s.DM);

    MERGE INTO DINH_LUONG_MON d USING (SELECT V_M_OCHUONG AS MM, V_NL_OCHUONG AS MN, 0.5000 AS DM FROM DUAL) s
    ON (d.MA_MON = s.MM AND d.MA_NL = s.MN) WHEN NOT MATCHED THEN INSERT (MA_MON, MA_NL, DINH_MUC) VALUES (s.MM, s.MN, s.DM);

    MERGE INTO DINH_LUONG_MON d USING (SELECT V_M_MIENCUA AS MM, V_NL_CUA AS MN, 0.3500 AS DM FROM DUAL) s
    ON (d.MA_MON = s.MM AND d.MA_NL = s.MN) WHEN NOT MATCHED THEN INSERT (MA_MON, MA_NL, DINH_MUC) VALUES (s.MM, s.MN, s.DM);

    MERGE INTO DINH_LUONG_MON d USING (SELECT V_M_HAU AS MM, V_NL_HAU AS MN, 0.6000 AS DM FROM DUAL) s
    ON (d.MA_MON = s.MM AND d.MA_NL = s.MN) WHEN NOT MATCHED THEN INSERT (MA_MON, MA_NL, DINH_MUC) VALUES (s.MM, s.MN, s.DM);

    SELECT COUNT(*) INTO V_CNT FROM BAN_AN WHERE TEN_BAN = 'Bàn 06' AND KHU_VUC = 'Tầng 2 - Ban công';
    IF V_CNT = 0 THEN
        INSERT INTO BAN_AN (TEN_BAN, KHU_VUC, SO_CHO, TRANG_THAI) VALUES ('Bàn 06', 'Tầng 2 - Ban công', 6, 'TRONG');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM BAN_AN WHERE TEN_BAN = 'Phòng VIP 02' AND KHU_VUC = 'Tầng 2 - VIP';
    IF V_CNT = 0 THEN
        INSERT INTO BAN_AN (TEN_BAN, KHU_VUC, SO_CHO, TRANG_THAI) VALUES ('Phòng VIP 02', 'Tầng 2 - VIP', 12, 'TRONG');
    END IF;

    SELECT MA_BAN INTO V_B6 FROM BAN_AN WHERE TEN_BAN = 'Bàn 06' AND KHU_VUC = 'Tầng 2 - Ban công';
    SELECT MA_BAN INTO V_B7 FROM BAN_AN WHERE TEN_BAN = 'Phòng VIP 02' AND KHU_VUC = 'Tầng 2 - VIP';

    SELECT COUNT(*) INTO V_CNT FROM KHACH_HANG WHERE SDT = '0902000006';
    IF V_CNT = 0 THEN
        INSERT INTO KHACH_HANG (HO_TEN, SDT, EMAIL, DIEM_TICH_LUY) VALUES ('Nguyễn Hải Đăng', '0902000006', 'dang.nguyen@example.com', 320);
    END IF;
    SELECT COUNT(*) INTO V_CNT FROM KHACH_HANG WHERE SDT = '0902000007';
    IF V_CNT = 0 THEN
        INSERT INTO KHACH_HANG (HO_TEN, SDT, EMAIL, DIEM_TICH_LUY) VALUES ('Lê Thảo Linh', '0902000007', 'linh.le@example.com', 210);
    END IF;
    SELECT COUNT(*) INTO V_CNT FROM KHACH_HANG WHERE SDT = '0902000008';
    IF V_CNT = 0 THEN
        INSERT INTO KHACH_HANG (HO_TEN, SDT, EMAIL, DIEM_TICH_LUY) VALUES ('Phạm Đức Anh', '0902000008', 'anh.pham@example.com', 480);
    END IF;

    SELECT MA_KH INTO V_KH6 FROM KHACH_HANG WHERE SDT = '0902000006';
    SELECT MA_KH INTO V_KH7 FROM KHACH_HANG WHERE SDT = '0902000007';
    SELECT MA_KH INTO V_KH8 FROM KHACH_HANG WHERE SDT = '0902000008';

    SELECT COUNT(*) INTO V_CNT FROM DAT_BAN WHERE MA_KH = V_KH6 AND MA_BAN = V_B7;
    IF V_CNT = 0 THEN
        INSERT INTO DAT_BAN (MA_KH, MA_BAN, NGAY_DAT, THOI_GIAN_BAT_DAU, THOI_GIAN_KET_THUC, SO_NGUOI, TIEN_COC, TRANG_THAI)
        VALUES (V_KH6, V_B7, TRUNC(SYSDATE) + 1, CAST(TRUNC(SYSDATE) + 1 + 18/24 AS TIMESTAMP), CAST(TRUNC(SYSDATE) + 1 + 21/24 AS TIMESTAMP), 10, 500000, 'DA_XAC_NHAN');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM DAT_BAN WHERE MA_KH = V_KH7 AND MA_BAN = V_B6;
    IF V_CNT = 0 THEN
        INSERT INTO DAT_BAN (MA_KH, MA_BAN, NGAY_DAT, THOI_GIAN_BAT_DAU, THOI_GIAN_KET_THUC, SO_NGUOI, TIEN_COC, TRANG_THAI)
        VALUES (V_KH7, V_B6, TRUNC(SYSDATE) + 2, CAST(TRUNC(SYSDATE) + 2 + 12/24 AS TIMESTAMP), CAST(TRUNC(SYSDATE) + 2 + 14/24 AS TIMESTAMP), 5, 200000, 'CHO_XAC_NHAN');
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM HOA_DON WHERE MA_KH = V_KH8 AND MA_BAN = V_B7;
    IF V_CNT = 0 THEN
        INSERT INTO HOA_DON (MA_BAN, MA_NV, MA_KH, NGAY_LAP, GIAM_GIA, TIEN_COC_TRU, TONG_TIEN, TRANG_THAI, PHUONG_THUC_TT, THOI_DIEM_THANH_TOAN, PHIEN_BAN)
        VALUES (V_B7, V_NV_TN, V_KH8, TRUNC(SYSDATE), 50000, 0, 1173000, 'DA_THANH_TOAN', 'CHUYEN_KHOAN', SYSTIMESTAMP - INTERVAL '1' HOUR, 1)
        RETURNING MA_HD INTO V_HD_PAID;

        INSERT INTO CT_HOA_DON (MA_HD, MA_MON, SO_LUONG, SO_LUONG_DA_XAC_NHAN, DON_GIA, THANH_TIEN) VALUES (V_HD_PAID, V_M_CAMU, 1, 1, 620000, 620000);
        INSERT INTO CT_HOA_DON (MA_HD, MA_MON, SO_LUONG, SO_LUONG_DA_XAC_NHAN, DON_GIA, THANH_TIEN) VALUES (V_HD_PAID, V_M_OCHUONG, 1, 1, 285000, 285000);
        INSERT INTO CT_HOA_DON (MA_HD, MA_MON, SO_LUONG, SO_LUONG_DA_XAC_NHAN, DON_GIA, THANH_TIEN) VALUES (V_HD_PAID, V_M_MIENCUA, 1, 1, 220000, 220000);
        INSERT INTO CT_HOA_DON (MA_HD, MA_MON, SO_LUONG, SO_LUONG_DA_XAC_NHAN, DON_GIA, THANH_TIEN) VALUES (V_HD_PAID, V_M_TRADAO, 2, 2, 49000, 98000);

        INSERT INTO XUAT_KHO_HOA_DON (MA_HD, MA_NL, SO_LUONG_XUAT, THOI_DIEM_XUAT) VALUES (V_HD_PAID, V_NL_CAMU, 0.80, SYSTIMESTAMP - INTERVAL '1' HOUR);
        INSERT INTO XUAT_KHO_HOA_DON (MA_HD, MA_NL, SO_LUONG_XUAT, THOI_DIEM_XUAT) VALUES (V_HD_PAID, V_NL_OCHUONG, 0.50, SYSTIMESTAMP - INTERVAL '1' HOUR);
        INSERT INTO XUAT_KHO_HOA_DON (MA_HD, MA_NL, SO_LUONG_XUAT, THOI_DIEM_XUAT) VALUES (V_HD_PAID, V_NL_CUA, 0.35, SYSTIMESTAMP - INTERVAL '1' HOUR);
    END IF;

    SELECT COUNT(*) INTO V_CNT FROM HOA_DON WHERE MA_KH = V_KH6 AND MA_BAN = V_B6;
    IF V_CNT = 0 THEN
        INSERT INTO HOA_DON (MA_BAN, MA_NV, MA_KH, NGAY_LAP, GIAM_GIA, TIEN_COC_TRU, TONG_TIEN, TRANG_THAI, PHIEN_BAN)
        VALUES (V_B6, V_NV_TN, V_KH6, TRUNC(SYSDATE), 0, 0, 548000, 'CHUA_THANH_TOAN', 0)
        RETURNING MA_HD INTO V_HD_OPEN;

        INSERT INTO CT_HOA_DON (MA_HD, MA_MON, SO_LUONG, SO_LUONG_DA_XAC_NHAN, DON_GIA, THANH_TIEN) VALUES (V_HD_OPEN, V_M_OCHUONG, 1, 1, 285000, 285000);
        INSERT INTO CT_HOA_DON (MA_HD, MA_MON, SO_LUONG, SO_LUONG_DA_XAC_NHAN, DON_GIA, THANH_TIEN) VALUES (V_HD_OPEN, V_M_HAU, 1, 1, 165000, 165000);
        INSERT INTO CT_HOA_DON (MA_HD, MA_MON, SO_LUONG, SO_LUONG_DA_XAC_NHAN, DON_GIA, THANH_TIEN) VALUES (V_HD_OPEN, V_M_TRADAO, 2, 0, 49000, 98000);

        UPDATE BAN_AN SET TRANG_THAI = 'DANG_DUNG' WHERE MA_BAN = V_B6;
    END IF;

    UPDATE NGUYEN_LIEU nl
    SET SO_LUONG_TON =
        NVL((SELECT SUM(cp.SO_LUONG) FROM CT_PHIEU_NHAP cp WHERE cp.MA_NL = nl.MA_NL), 0)
      - NVL((SELECT SUM(xk.SO_LUONG_XUAT) FROM XUAT_KHO_HOA_DON xk WHERE xk.MA_NL = nl.MA_NL), 0)
    WHERE EXISTS (SELECT 1 FROM CT_PHIEU_NHAP cp WHERE cp.MA_NL = nl.MA_NL);

    DBMS_OUTPUT.PUT_LINE('Da bo sung xong du lieu phong phu va 14 hinh anh mon an!');
END;
/
COMMIT;
