
-- 테스트
USE fitneedsdb;
SELECT DATABASE();
SHOW TABLES;
-- =========================
-- 0) Database
-- =========================
CREATE DATABASE IF NOT EXISTS fitneedsdb
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_general_ci;



SHOW COLUMNS FROM USER;
DROP TABLE IF EXISTS `USER`;


SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM user
WHERE user_id IN ('user1', 'seller1', 'admin');

DROP TABLE IF EXISTS pass_trade_transaction;
DROP TABLE IF EXISTS pass_trade_post;
DROP TABLE IF EXISTS pass_log;
DROP TABLE IF EXISTS user_pass;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS sport_type;
DROP TABLE IF EXISTS branch;
DROP TABLE IF EXISTS user;

SET FOREIGN_KEY_CHECKS = 1;

SELECT user_id FROM user
WHERE user_id IN ('user1', 'seller1', 'admin');
DELETE FROM user
WHERE user_id IN ('user1', 'seller1', 'admin');


-- =========================
-- 1) USER (사용자)
-- =========================
CREATE TABLE IF NOT EXISTS `USER` (
  user_id VARCHAR(50) NOT NULL COMMENT 'PK, 사용자 고유 식별자',
  email VARCHAR(255) NOT NULL COMMENT '로그인 ID (UNIQUE)',
  password VARCHAR(255) NOT NULL COMMENT '암호화 저장 비밀번호',
  user_name VARCHAR(100) NOT NULL COMMENT '사용자 이름',
  phone_number VARCHAR(20) NULL COMMENT '사용자 연락처',
  role VARCHAR(50) NOT NULL COMMENT '권한: USER/INSTRUCTOR/MANAGER',
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_user_email (email)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='사용자';
ALTER TABLE user
ADD COLUMN auth VARCHAR(50);
ALTER TABLE user
MODIFY role VARCHAR(20) NOT NULL DEFAULT 'USER';

-- =========================
-- 2) SPORT_TYPE (운동 종목)
-- =========================
CREATE TABLE IF NOT EXISTS SPORT_TYPE (
  sport_type_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 종목 식별자',
  name VARCHAR(100) NOT NULL COMMENT '종목명 (헬스, PT, 필라테스 등)',
  PRIMARY KEY (sport_type_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='운동 종목';

-- =========================
-- 3) BRANCH (지점)
-- =========================
CREATE TABLE IF NOT EXISTS BRANCH (
  branch_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 지점 식별자',
  name VARCHAR(50) NOT NULL COMMENT '지점명 (예: 강남점)',
  address VARCHAR(255) NOT NULL COMMENT '지점 주소',
  phone VARCHAR(20) NULL COMMENT '지점 연락처',
  PRIMARY KEY (branch_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='지점';

-- =========================
-- 4) TICKET_PRODUCT (이용권 상품)
-- =========================
CREATE TABLE IF NOT EXISTS TICKET_PRODUCT (
  prod_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 이용권 상품 ID',
  sport_type_id BIGINT NOT NULL COMMENT 'FK, 종목 ID',
  prod_nm VARCHAR(100) NOT NULL COMMENT '상품명 (예: 10회 이용권)',
  prod_amt INT NOT NULL COMMENT '판매 금액',
  prv_cnt INT NOT NULL COMMENT '제공 횟수',
  PRIMARY KEY (prod_id),
  KEY idx_product_sport (sport_type_id),
  CONSTRAINT fk_product_sport
    FOREIGN KEY (sport_type_id)
    REFERENCES SPORT_TYPE (sport_type_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 상품';

-- =========================
-- 5) USER_PASS (보유 이용권)
-- =========================
CREATE TABLE IF NOT EXISTS USER_PASS (
  user_pass_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 보유 이용권 ID',
  usr_id VARCHAR(50) NOT NULL COMMENT 'FK, 사용자 ID',
  prod_id BIGINT NOT NULL COMMENT 'FK, 상품 ID',
  init_cnt INT NOT NULL COMMENT '초기 구매 횟수',
  rmn_cnt INT NOT NULL COMMENT '잔여 횟수',
  pass_status_cd VARCHAR(20) NOT NULL COMMENT '이용권 상태: ACTIVE/USED/EXPIRED',
  PRIMARY KEY (user_pass_id),
  UNIQUE KEY uk_userpass_usr_prod (usr_id, prod_id),
  KEY idx_userpass_usr (usr_id),
  KEY idx_userpass_prod (prod_id),
  CONSTRAINT fk_userpass_user
    FOREIGN KEY (usr_id)
    REFERENCES `USERs` (user_id),
  CONSTRAINT fk_userpass_prod
    FOREIGN KEY (prod_id)
    REFERENCES TICKET_PRODUCT (prod_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='보유 이용권';

ALTER TABLE user_pass
ADD COLUMN reg_dt DATETIME,
ADD COLUMN upd_dt DATETIME;

ALTER TABLE user_pass
DROP FOREIGN KEY fk_userpass_user;

SHOW CREATE TABLE user_pass;
DESCRIBE users;

-- =========================
-- 6) PAYMENT (결제 내역)
-- =========================
CREATE TABLE IF NOT EXISTS PAYMENT (
  pay_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 결제 고유 식별자',
  ord_no VARCHAR(100) NOT NULL COMMENT '주문 번호 (UNIQUE)',
  user_id VARCHAR(50) NOT NULL COMMENT '결제자 ID',
  pay_amt INT NOT NULL COMMENT '결제 금액',
  stts_cd VARCHAR(20) NOT NULL COMMENT '결제 상태: PAID/CANCELED',
  pay_type_cd VARCHAR(20) NOT NULL COMMENT '결제 방법',
  pg_order_no VARCHAR(100) NULL COMMENT 'PG 주문번호',
  reg_dt DATETIME NULL COMMENT '결제 승인 시각',
  type VARCHAR(30) NOT NULL COMMENT '결제 타입: PASS_PURCHASE',
  PRIMARY KEY (pay_id),
  UNIQUE KEY uk_payment_ordno (ord_no),
  KEY idx_payment_user (user_id),
  KEY idx_payment_status (stts_cd),
  CONSTRAINT fk_payment_user
    FOREIGN KEY (user_id)
    REFERENCES `USER` (user_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='결제 내역';

-- =========================
-- 7) PASS_TRADE_POST (이용권 거래 게시글)
-- =========================
CREATE TABLE IF NOT EXISTS PASS_TRADE_POST (
  post_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 거래 게시글 ID',
  seller_id VARCHAR(50) NOT NULL COMMENT '판매자 ID',
  user_pass_id BIGINT NOT NULL COMMENT '거래 대상 이용권 ID',
  sell_qty INT NOT NULL COMMENT '판매 수량',
  sale_amt INT NOT NULL COMMENT '판매 금액',
  cntnt TEXT NOT NULL COMMENT '게시글 내용',
  stts_cd VARCHAR(20) NOT NULL COMMENT '상태: SELLING/SOLD/CANCELED',
  reason VARCHAR(300) NOT NULL COMMENT '판매 사유',
  del_yn TINYINT(1) NOT NULL DEFAULT 0 COMMENT '삭제 여부',
  reg_dt DATETIME NULL COMMENT '등록 일시',
  upd_dt DATETIME NULL COMMENT '수정 일시',
  PRIMARY KEY (post_id),
  KEY idx_post_seller (seller_id),
  KEY idx_post_userpass (user_pass_id),
  KEY idx_post_status (stts_cd),
  CONSTRAINT fk_post_seller
    FOREIGN KEY (seller_id)
    REFERENCES `USER` (user_id),
  CONSTRAINT fk_post_userpass
    FOREIGN KEY (user_pass_id)
    REFERENCES USER_PASS (user_pass_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 거래 게시글';

ALTER TABLE pass_trade_post
ADD COLUMN title VARCHAR(255) NOT NULL COMMENT '게시글 제목';


-- =========================
-- 8) PASS_TRADE_TRANSACTION (이용권 거래 기록)
-- =========================
CREATE TABLE IF NOT EXISTS PASS_TRADE_TRANSACTION (
  trade_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 거래 기록 ID',
  post_id BIGINT NOT NULL COMMENT '게시글 ID',
  buyer_usr_id VARCHAR(50) NOT NULL COMMENT '구매자 ID',
  trade_amt INT NOT NULL COMMENT '거래 금액',
  stts_cd VARCHAR(20) NOT NULL COMMENT '상태: COMPLETED/FAILED',
  reg_dt DATETIME NOT NULL COMMENT '거래 완료 시각',
  buy_qty INT NOT NULL COMMENT '구매 수량',
  payment_id BIGINT NOT NULL COMMENT '결제 ID',
  PRIMARY KEY (trade_id),
  KEY idx_trade_post (post_id),
  KEY idx_trade_buyer (buyer_usr_id),
  KEY idx_trade_payment (payment_id),
  CONSTRAINT fk_trade_post
    FOREIGN KEY (post_id)
    REFERENCES PASS_TRADE_POST (post_id),
  CONSTRAINT fk_trade_buyer
    FOREIGN KEY (buyer_usr_id)
    REFERENCES `USER` (user_id),
  CONSTRAINT fk_trade_payment
    FOREIGN KEY (payment_id)
    REFERENCES PAYMENT (pay_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 거래 기록';

-- =========================
-- 9) FAQ
-- =========================
CREATE TABLE IF NOT EXISTS FAQ (
  faq_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, FAQ ID',
  user_id VARCHAR(50) NOT NULL COMMENT '질문자 ID',
  category VARCHAR(100) NOT NULL COMMENT '카테고리',
  question TEXT NOT NULL COMMENT '질문 내용',
  answer TEXT NULL COMMENT '답변 내용',
  created_at DATETIME NOT NULL COMMENT '작성일',
  sort_order INT NOT NULL COMMENT '정렬 순서',
  PRIMARY KEY (faq_id),
  KEY idx_faq_user (user_id),
  KEY idx_faq_category (category),
  CONSTRAINT fk_faq_user
    FOREIGN KEY (user_id)
    REFERENCES `USER` (user_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='FAQ';

-- =========================
-- 10) FAVORITE (즐겨찾기)
-- =========================
CREATE TABLE IF NOT EXISTS FAVORITE (
  favorite_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 즐겨찾기 ID',
  user_id VARCHAR(50) NOT NULL COMMENT '사용자 ID',
  post_id BIGINT NOT NULL COMMENT '거래글 ID',
  PRIMARY KEY (favorite_id),
  UNIQUE KEY uk_favorite_user_post (user_id, post_id),
  KEY idx_favorite_post (post_id),
  CONSTRAINT fk_favorite_user
    FOREIGN KEY (user_id)
    REFERENCES `USER` (user_id),
  CONSTRAINT fk_favorite_post
    FOREIGN KEY (post_id)
    REFERENCES PASS_TRADE_POST (post_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='즐겨찾기';

-- =========================
-- 11) PASS_LOG (이용권 로그)
-- =========================
CREATE TABLE IF NOT EXISTS PASS_LOG (
  pass_log_id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'PK, 로그 ID',
  user_pass_id BIGINT NOT NULL COMMENT '보유 이용권 ID',
  log_type VARCHAR(30) NOT NULL COMMENT 'BUY/USE/CANCEL/TRADE_IN/TRADE_OUT/ADMIN_ADJUST',
  chg_cnt INT NOT NULL COMMENT '수량 증감(+/-)',
  chg_rsn VARCHAR(255) NULL COMMENT '상세 사유',
  reg_dt DATETIME NOT NULL COMMENT '로그 시각',
  pocs_usr_id VARCHAR(50) NULL COMMENT '처리자 ID',
  PRIMARY KEY (pass_log_id),
  KEY idx_passlog_userpass (user_pass_id),
  KEY idx_passlog_type (log_type),
  KEY idx_passlog_pocs (pocs_usr_id),
  CONSTRAINT fk_passlog_userpass
    FOREIGN KEY (user_pass_id)
    REFERENCES USER_PASS (user_pass_id),
  CONSTRAINT fk_passlog_pocs_user
    FOREIGN KEY (pocs_usr_id)
    REFERENCES `USER` (user_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 로그';



INSERT INTO SPORT_TYPE (sport_type_id, name)
VALUES (1, '헬스');

INSERT INTO TICKET_PRODUCT
(sport_type_id, prod_nm, prod_amt, prv_cnt)
VALUES
(1, '헬스 10회권', 100000, 10);

INSERT INTO user (user_id, user_name, password)
VALUES
('user1', '유저1', 'pw'),
('seller1', '판매자', 'pw'),
('admin', '관리자', 'pw');