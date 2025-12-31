-- ===================================================
-- FitNeeds 관리자 시스템 - 테스트용 더미데이터 SQL
-- ===================================================
-- 주의: resetTables.sql을 먼저 실행한 후 이 파일을 실행하세요!
-- FK 관계를 고려하여 순서대로 데이터를 삽입합니다.
-- ===================================================

-- 외래키 제약 조건 일시 비활성화 (안전성을 위해)
SET FOREIGN_KEY_CHECKS = 0;

-- ===================================================
-- 1단계: 독립적인 데이터 삽입
-- ===================================================

-- BRANCH 데이터 (3개)
INSERT INTO BRANCH (brch_id, brch_nm, addr, oper_yn, reg_dt, upd_dt)
VALUES (1, 'SUWON', '경기도 수원시', 1, NOW(), NULL),
       (2, 'SEOUL', '서울특별시 강남구', 1, NOW(), NULL),
       (3, 'JEJU', '제주특별자치도', 1, NOW(), NULL);

-- SPORT_TYPE 데이터 (10개)
INSERT INTO SPORT_TYPE (sport_id, sport_nm, sport_memo, use_yn, reg_dt, upd_dt, del_dt)
VALUES (1, '헬스', '종합 헬스 센터', 1, NOW(), NULL, NULL),
       (2, '요가', '요가 및 필라테스', 1, NOW(), NULL, NULL),
       (3, '필라테스', '코어 강화 필라테스', 1, NOW(), NULL, NULL),
       (4, '수영', '실내 수영장 회원권', 1, NOW(), NULL, NULL),
       (5, '복싱', '복싱 트레이닝', 1, NOW(), NULL, NULL),
       (6, '탁구', '탁구 레슨 및 장비', 1, NOW(), NULL, NULL),
       (7, '배드민턴', '배드민턴 코트', 1, NOW(), NULL, NULL),
       (8, '테니스', '실내 테니스', 1, NOW(), NULL, NULL),
       (9, '골프', '실내 골프 시뮬레이터', 1, NOW(), NULL, NULL),
       (10, '댄스', '줌바 및 댄스 레슨', 1, NOW(), NULL, NULL);

-- USERS (일반 회원) 데이터 (10개)
INSERT INTO USERS (user_id, email, password, user_name, phone_number, role, cash_point, grade_point, agree_at,
                   is_active)
VALUES ('user1', 'user1@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '김철수',
        '01012345001', 'USER', 100000, 500, NOW(), 1),
       ('user2', 'user2@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '이영희',
        '01012345002', 'USER', 50000, 300, NOW(), 1),
       ('user3', 'user3@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '박민준',
        '01012345003', 'USER', 75000, 400, NOW(), 1),
       ('user4', 'user4@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '최수진',
        '01012345004', 'USER', 200000, 1000, NOW(), 1),
       ('user5', 'user5@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '정준호',
        '01012345005', 'USER', 30000, 200, NOW(), 1),
       ('user6', 'user6@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '윤지은',
        '01012345006', 'USER', 120000, 600, NOW(), 1),
       ('user7', 'user7@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '조현철',
        '01012345007', 'USER', 80000, 450, NOW(), 1),
       ('user8', 'user8@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '강미라',
        '01012345008', 'USER', 150000, 800, NOW(), 1),
       ('user9', 'user9@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '송은미',
        '01012345009', 'USER', 60000, 350, NOW(), 1),
       ('user10', 'user10@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '오정혁',
        '01012345010', 'USER', 90000, 500, NOW(), 1);

-- USERS_ADMIN (관리자) 데이터 (10개)
INSERT INTO USERS_ADMIN (user_id, email, password, user_name, phone_number, role, agree_at, is_active, brch_id)
VALUES ('admin1', 'admin1@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '관리자1',
        '01011111001', 'ADMIN', NOW(), 1, 1),
       ('admin2', 'admin2@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '관리자2',
        '01011111002', 'ADMIN', NOW(), 1, 2),
       ('admin3', 'admin3@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '관리자3',
        '01011111003', 'ADMIN', NOW(), 1, 3),
       ('admin4', 'admin4@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '트레이너1',
        '01011111004', 'ADMIN', NOW(), 1, 1),
       ('admin5', 'admin5@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '트레이너2',
        '01011111005', 'ADMIN', NOW(), 1, 2),
       ('admin6', 'admin6@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '트레이너3',
        '01011111006', 'ADMIN', NOW(), 1, 3),
       ('admin7', 'admin7@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '접수담당1',
        '01011111007', 'ADMIN', NOW(), 1, 1),
       ('admin8', 'admin8@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '접수담당2',
        '01011111008', 'ADMIN', NOW(), 1, 2),
       ('admin9', 'admin9@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '경영관리1',
        '01011111009', 'ADMIN', NOW(), 1, 3),
       ('admin10', 'admin10@fitneeds.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '경영관리2',
        '01011111010', 'ADMIN', NOW(), 1, 1);

-- ===================================================
-- 2단계: 외래키에 종속된 데이터
-- ===================================================

-- PASS_PRODUCT (상품) 데이터 (10개)
INSERT INTO PASS_PRODUCT (prod_id, sport_id, prod_nm, prod_amt, prv_cnt, use_yn, reg_dt, upd_dt)
VALUES (1, 1, '헬스 1개월권', 100000, 10, 1, NOW(), NULL),
       (2, 1, '헬스 3개월권', 250000, 30, 1, NOW(), NULL),
       (3, 2, '요가 1개월권', 80000, 8, 1, NOW(), NULL),
       (4, 2, '요가 3개월권', 200000, 24, 1, NOW(), NULL),
       (5, 4, '수영 1개월권', 120000, 12, 1, NOW(), NULL),
       (6, 4, '수영 3개월권', 300000, 36, 1, NOW(), NULL),
       (7, 5, '복싱 1개월권', 150000, 15, 1, NOW(), NULL),
       (8, 3, '필라테스 1개월권', 110000, 11, 1, NOW(), NULL),
       (9, 6, '탁구 1개월권', 90000, 9, 1, NOW(), NULL),
       (10, 9, '골프 1개월권', 200000, 10, 1, NOW(), NULL);

-- USER_PASS (회원 이용권) 데이터 (10개)
INSERT INTO USER_PASS (user_pass_id, usr_id, sport_id, pass_status_cd, rmn_cnt, lst_prod_id, init_cnt, reg_dt, upd_dt)
VALUES (1, 'user1', 1, 'ACTIVE', 8, 1, 10, NOW(), NULL),
       (2, 'user2', 2, 'ACTIVE', 6, 3, 8, NOW(), NULL),
       (3, 'user3', 4, 'ACTIVE', 10, 5, 12, NOW(), NULL),
       (4, 'user4', 1, 'ACTIVE', 25, 2, 30, NOW(), NULL),
       (5, 'user5', 5, 'ACTIVE', 12, 7, 15, NOW(), NULL),
       (6, 'user6', 3, 'ACTIVE', 9, 8, 11, NOW(), NULL),
       (7, 'user7', 6, 'ACTIVE', 7, 9, 9, NOW(), NULL),
       (8, 'user8', 2, 'SUSPENDED', 3, 4, 8, NOW(), NULL),
       (9, 'user9', 9, 'ACTIVE', 8, 10, 10, NOW(), NULL),
       (10, 'user10', 1, 'ACTIVE', 15, 1, 10, NOW(), NULL);

-- PROGRAM (프로그램/수업) 데이터 (10개)
INSERT INTO PROGRAM (prog_id, prog_nm, sport_id, brch_id, one_time_amt, rwd_game_pt, use_yn, reg_dt, upd_dt)
VALUES (1, '헬스 기초반', 1, 1, 50000, 100, 1, NOW(), NULL),
       (2, '헬스 중급반', 1, 2, 60000, 150, 1, NOW(), NULL),
       (3, '요가 초급반', 2, 1, 40000, 80, 1, NOW(), NULL),
       (4, '요가 고급반', 2, 3, 50000, 120, 1, NOW(), NULL),
       (5, '수영 어린이반', 4, 1, 45000, 90, 1, NOW(), NULL),
       (6, '수영 성인반', 4, 2, 55000, 110, 1, NOW(), NULL),
       (7, '복싱 기초', 5, 3, 60000, 140, 1, NOW(), NULL),
       (8, '필라테스 1:1', 3, 1, 80000, 200, 1, NOW(), NULL),
       (9, '탁구 그룹레슨', 6, 2, 35000, 70, 1, NOW(), NULL),
       (10, '골프 스윙교정', 9, 3, 100000, 300, 1, NOW(), NULL);

-- SCHEDULE (스케줄/일정) 데이터 (10개)
INSERT INTO SCHEDULE (schd_id, prog_id, usr_id, brch_id, strt_dt, strt_tm, end_tm, max_nop_cnt, rsv_cnt, stts_cd,
                      reg_dt, upd_dt)
VALUES (1, 1, 'admin4', 1, CURDATE() + INTERVAL 1 DAY, '10:00:00', '11:00:00', 20, 15, 'OPEN', NOW(), NULL),
       (2, 2, 'admin5', 2, CURDATE() + INTERVAL 1 DAY, '14:00:00', '15:00:00', 15, 12, 'OPEN', NOW(), NULL),
       (3, 3, 'admin4', 1, CURDATE() + INTERVAL 2 DAY, '09:00:00', '10:00:00', 25, 18, 'OPEN', NOW(), NULL),
       (4, 4, 'admin6', 3, CURDATE() + INTERVAL 2 DAY, '16:00:00', '17:00:00', 20, 20, 'FULL', NOW(), NULL),
       (5, 5, 'admin7', 1, CURDATE() + INTERVAL 3 DAY, '15:00:00', '16:00:00', 10, 8, 'OPEN', NOW(), NULL),
       (6, 6, 'admin5', 2, CURDATE() + INTERVAL 3 DAY, '10:00:00', '11:00:00', 12, 10, 'OPEN', NOW(), NULL),
       (7, 7, 'admin6', 3, CURDATE() + INTERVAL 4 DAY, '18:00:00', '19:30:00', 15, 14, 'OPEN', NOW(), NULL),
       (8, 8, 'admin4', 1, CURDATE() + INTERVAL 4 DAY, '11:00:00', '12:00:00', 8, 6, 'OPEN', NOW(), NULL),
       (9, 9, 'admin5', 2, CURDATE() + INTERVAL 5 DAY, '13:00:00', '14:00:00', 20, 17, 'OPEN', NOW(), NULL),
       (10, 10, 'admin6', 3, CURDATE() + INTERVAL 5 DAY, '17:00:00', '18:00:00', 10, 9, 'OPEN', NOW(), NULL);

-- RESERVATION (예약) 데이터 (10개)
INSERT INTO RESERVATION (rsv_id, usr_id, schd_id, brch_id, pass_id, rsv_dt, rsv_time, stts_cd, cncl_rsn, upd_id, reg_dt,
                         upd_dt)
VALUES (1, 'user1', 1, 1, 1, CURDATE() + INTERVAL 1 DAY, '10:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL),
       (2, 'user2', 3, 1, 2, CURDATE() + INTERVAL 2 DAY, '09:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL),
       (3, 'user3', 5, 1, 3, CURDATE() + INTERVAL 3 DAY, '15:00:00', 'COMPLETED', NULL, NULL, NOW(), NULL),
       (4, 'user4', 2, 2, 4, CURDATE() + INTERVAL 1 DAY, '14:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL),
       (5, 'user5', 6, 2, 5, CURDATE() + INTERVAL 3 DAY, '10:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL),
       (6, 'user6', 4, 3, 6, CURDATE() + INTERVAL 2 DAY, '16:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL),
       (7, 'user7', 9, 2, 7, CURDATE() + INTERVAL 5 DAY, '13:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL),
       (8, 'user8', 8, 1, 8, CURDATE() + INTERVAL 4 DAY, '11:00:00', 'CANCELED', '개인 사유', 'admin7', NOW(), NOW()),
       (9, 'user9', 7, 3, 9, CURDATE() + INTERVAL 4 DAY, '18:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL),
       (10, 'user10', 10, 3, 10, CURDATE() + INTERVAL 5 DAY, '17:00:00', 'SCHEDULED', NULL, NULL, NOW(), NULL);

-- PAYMENT (결제) 데이터 (10개)
INSERT INTO PAYMENT (pay_id, ord_no, usr_id, pay_type_cd, ref_id, pay_amt, pay_method, stts_cd, reg_dt, pg_order_no)
VALUES (1, 'ORD20241229001', 'user1', 'PRODUCT', 1, 100000, 'CARD', 'PAID', NOW(), 'PG001'),
       (2, 'ORD20241229002', 'user2', 'PRODUCT', 3, 80000, 'CARD', 'PAID', NOW(), 'PG002'),
       (3, 'ORD20241229003', 'user3', 'PRODUCT', 5, 120000, 'TRANSFER', 'PENDING', NOW(), NULL),
       (4, 'ORD20241229004', 'user4', 'PRODUCT', 2, 250000, 'CARD', 'PAID', NOW(), 'PG004'),
       (5, 'ORD20241229005', 'user5', 'PRODUCT', 7, 150000, 'CARD', 'PAID', NOW(), 'PG005'),
       (6, 'ORD20241229006', 'user6', 'PRODUCT', 8, 110000, 'CARD', 'PAID', NOW(), 'PG006'),
       (7, 'ORD20241229007', 'user7', 'PRODUCT', 9, 90000, 'TRANSFER', 'PAID', NOW(), 'PG007'),
       (8, 'ORD20241229008', 'user8', 'PRODUCT', 4, 200000, 'CARD', 'CANCELED', NOW(), 'PG008'),
       (9, 'ORD20241229009', 'user9', 'PRODUCT', 10, 200000, 'CARD', 'PAID', NOW(), 'PG009'),
       (10, 'ORD20241229010', 'user10', 'PRODUCT', 1, 100000, 'TRANSFER', 'PAID', NOW(), 'PG010');

-- PASS_TRADE_POST (이용권 거래 게시글) 데이터 (10개)
INSERT INTO PASS_TRADE_POST (post_id, seller_id, user_pass_id, title, cntnt, sell_qty, sale_amt, stts_cd, del_yn,
                             reg_dt, upd_dt)
VALUES (1, 'user1', 1, '헬스 1개월권 판매합니다', '거의 안 썼습니다. 빠른 거래 원합니다.', 1, 70000, 'ON_SALE', 0, NOW(), NULL),
       (2, 'user2', 2, '요가 이용권 급매', '개인 사정으로 판매합니다.', 1, 60000, 'ON_SALE', 0, NOW(), NULL),
       (3, 'user3', 3, '수영장 회원권', '좋은 시설입니다. 얏!', 1, 90000, 'RESERVED', 0, NOW(), NULL),
       (4, 'user4', 4, '헬스 3개월 권 판매', '거의 미사용 상태입니다.', 1, 180000, 'ON_SALE', 0, NOW(), NULL),
       (5, 'user5', 5, '복싱 체험권', '한두 번 가봤는데 관심 없어서 팔아요', 1, 100000, 'ON_SALE', 0, NOW(), NULL),
       (6, 'user6', 6, '필라테스 회원권', '쌈 가격으로 판매중입니다', 1, 80000, 'SOLD_OUT', 0, NOW(), NULL),
       (7, 'user7', 7, '탁구 레슨권', '월급받고 살게요 싸게 팝니다', 1, 65000, 'ON_SALE', 0, NOW(), NULL),
       (8, 'user8', 8, '요가 회원권 (사용함)', '자주 사용했지만 팝니다', 1, 100000, 'ON_SALE', 0, NOW(), NULL),
       (9, 'user9', 9, '골프 시뮬레이터', '최신 골프 시뮬레이터 회원권', 1, 150000, 'ON_SALE', 0, NOW(), NULL),
       (10, 'user10', 10, '헬스 3개월권', '이사로 판매합니다', 1, 200000, 'ON_SALE', 0, NOW(), NULL);

-- PASS_TRADE_TRANSACTION (이용권 거래 내역) 데이터 (10개)
INSERT INTO PASS_TRADE_TRANSACTION (trade_id, post_id, buyer_usr_id, trade_amt, buy_qty, stts_cd, payment_id, reg_dt)
VALUES (1, 3, 'user5', 90000, 1, 'COMPLETED', 3, NOW()),
       (2, 6, 'user7', 80000, 1, 'COMPLETED', NULL, NOW()),
       (3, 1, 'user6', 70000, 1, 'PENDING', NULL, NOW()),
       (4, 2, 'user8', 60000, 1, 'PENDING', NULL, NOW()),
       (5, 4, 'user9', 180000, 1, 'COMPLETED', NULL, NOW()),
       (6, 5, 'user10', 100000, 1, 'PENDING', NULL, NOW()),
       (7, 7, 'user1', 65000, 1, 'PENDING', NULL, NOW()),
       (8, 8, 'user2', 100000, 1, 'COMPLETED', NULL, NOW()),
       (9, 9, 'user3', 150000, 1, 'CANCELED', NULL, NOW()),
       (10, 10, 'user4', 200000, 1, 'PENDING', NULL, NOW());

-- PASS_LOG (이용권 변동 이력) 데이터 (10개)
INSERT INTO PASS_LOG (pass_log_id, user_pass_id, chg_type_cd, chg_cnt, chg_rsn, pocs_usr_id, reg_dt)
VALUES (1, 1, 'MANUAL_ADD', 10, '관리자 추가', 'admin1', NOW()),
       (2, 2, 'MANUAL_REG', 8, '신규 등록', 'admin2', NOW()),
       (3, 3, 'ADJUST', 2, '횟수 조정', 'admin3', NOW()),
       (4, 4, 'TRADE_BUY', 30, '거래로 인한 추가', NULL, NOW()),
       (5, 5, 'RESERVATION_USE', -1, '예약 사용', NULL, NOW()),
       (6, 6, 'MANUAL_ADD', 5, '관리자 추가', 'admin4', NOW()),
       (7, 7, 'STATUS_CHG', 0, '상태 변경', 'admin5', NOW()),
       (8, 8, 'MANUAL_DEL', -3, '관리자 삭제', 'admin6', NOW()),
       (9, 9, 'TRADE_SELL', -5, '거래로 인한 감소', NULL, NOW()),
       (10, 10, 'ADJUST', 3, '횟수 조정', 'admin7', NOW());

-- 외래키 제약 조건 다시 활성화
SET FOREIGN_KEY_CHECKS = 1;

-- ===================================================
-- 데이터 삽입 완료
-- ===================================================
-- 더미데이터 삽입이 완료되었습니다.
-- 각 테이블당 약 10개의 테스트 데이터가 생성되었습니다.
-- ===================================================

