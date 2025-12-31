-- ===================================================
-- FitNeeds 관리자 시스템 - 테이블 초기화 SQL
-- ===================================================
-- 주의: 이 SQL을 실행하면 모든 데이터가 삭제됩니다!
-- 개발/테스트 환경에서만 사용하세요.
-- ===================================================

-- 외래키 제약 조건 일시 비활성화
SET FOREIGN_KEY_CHECKS = 0;

-- ===================================================
-- 1단계: 독립적인 테이블 (외래키 없음)
-- ===================================================

-- USERS 테이블 초기화
TRUNCATE TABLE USERS;

-- USERS_ADMIN 테이블 초기화
TRUNCATE TABLE USERS_ADMIN;

-- BRANCH 테이블 초기화
TRUNCATE TABLE BRANCH;

-- SPORT_TYPE 테이블 초기화
TRUNCATE TABLE SPORT_TYPE;

-- ===================================================
-- 2단계: 1단계에 종속된 테이블
-- ===================================================

-- USER_PASS 테이블 초기화 (usr_id, sport_id FK)
TRUNCATE TABLE USER_PASS;

-- PASS_PRODUCT 테이블 초기화 (sport_id FK)
TRUNCATE TABLE PASS_PRODUCT;

-- PROGRAM 테이블 초기화 (sport_id, brch_id FK)
TRUNCATE TABLE PROGRAM;

-- SCHEDULE 테이블 초기화 (prog_id, usr_id, brch_id FK)
TRUNCATE TABLE SCHEDULE;

-- PAYMENT 테이블 초기화 (usr_id FK)
TRUNCATE TABLE PAYMENT;

-- PASS_TRADE_POST 테이블 초기화 (user_pass_id FK)
TRUNCATE TABLE PASS_TRADE_POST;

-- ===================================================
-- 3단계: 다른 테이블에 종속된 테이블
-- ===================================================

-- RESERVATION 테이블 초기화 (usr_id, schd_id, brch_id, pass_id FK)
TRUNCATE TABLE RESERVATION;

-- PASS_LOG 테이블 초기화 (user_pass_id, pocs_usr_id FK)
TRUNCATE TABLE PASS_LOG;

-- PASS_TRADE_TRANSACTION 테이블 초기화 (post_id, buyer_usr_id, payment_id FK)
TRUNCATE TABLE PASS_TRADE_TRANSACTION;

-- ===================================================
-- 4단계: AUTO_INCREMENT 리셋
-- ===================================================

ALTER TABLE USER_PASS
    AUTO_INCREMENT = 1;
ALTER TABLE PASS_PRODUCT
    AUTO_INCREMENT = 1;
ALTER TABLE PROGRAM
    AUTO_INCREMENT = 1;
ALTER TABLE SCHEDULE
    AUTO_INCREMENT = 1;
ALTER TABLE PAYMENT
    AUTO_INCREMENT = 1;
ALTER TABLE PASS_TRADE_POST
    AUTO_INCREMENT = 1;
ALTER TABLE RESERVATION
    AUTO_INCREMENT = 1;
ALTER TABLE PASS_LOG
    AUTO_INCREMENT = 1;
ALTER TABLE PASS_TRADE_TRANSACTION
    AUTO_INCREMENT = 1;

-- 외래키 제약 조건 다시 활성화
SET FOREIGN_KEY_CHECKS = 1;

-- ===================================================
-- 초기화 완료 메시지
-- ===================================================
-- 모든 테이블이 초기화되었습니다.
-- 다음 단계: createTestData.sql을 실행하여 더미데이터를 입력하세요.
-- ===================================================

