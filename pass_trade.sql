

SHOW CREATE TABLE user_pass;
<<<<<<< Updated upstream
<<<<<<< Updated upstream
SHOW CREATE TABLE users;

SET FOREIGN_KEY_CHECKS = 0;
SET FOREIGN_KEY_CHECKS = 1;

SELECT * FROM USERS WHERE email = 'park@naver.com';

-- ======================================================
-- 1) USER (사용자)
-- ======================================================
DROP TABLE IF EXISTS `USERs`;                        -- USER 테이블 삭제

CREATE TABLE `USERs` (
=======
=======
>>>>>>> Stashed changes

SET FOREIGN_KEY_CHECKS = 0;
SET FOREIGN_KEY_CHECKS = 1;
-- ======================================================
-- 1) USER (사용자)
-- ======================================================
DROP TABLE IF EXISTS `USER`;                        -- USER 테이블 삭제

CREATE TABLE `USER` (
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
  user_id      VARCHAR(50)  NOT NULL COMMENT 'PK, 사용자 고유 ID (UUID 등)',                 -- 사용자 ID
  user_name    VARCHAR(100) NOT NULL COMMENT '사용자 이름 (한글/영문 고려)',                  -- 사용자명
  email        VARCHAR(255) NOT NULL COMMENT '사용자 이메일 (UNIQUE)',                        -- 이메일
  password     VARCHAR(255) NOT NULL COMMENT '암호화된 비밀번호',                              -- 비밀번호
  phone_number VARCHAR(20)  NULL     COMMENT '전화번호 (국가코드/하이픈 고려)',               -- 전화번호
  role         VARCHAR(50)  NOT NULL DEFAULT 'USER' COMMENT '권한(USER, ADMIN 등)',           -- 권한
  cash_point   INT          NOT NULL DEFAULT 0 COMMENT '보유 캐시 포인트',                    -- 캐시
  grade_point  INT          NOT NULL DEFAULT 0 COMMENT '등급 포인트',                         -- 등급포인트
  is_active    TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '활성화 여부(0:비활성,1:활성)',         -- 활성여부
  agree_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '개인정보 동의 시각',  -- 동의시각
  PRIMARY KEY (user_id),
  UNIQUE KEY uk_user_email (email)                  -- 이메일 유니크
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='사용자';

<<<<<<< Updated upstream
<<<<<<< Updated upstream

=======
ALTER TABLE `USER`
MODIFY COLUMN user_id VARCHAR(255) NOT NULL COMMENT 'PK, 사용자 고유 ID (UUID 등)';
>>>>>>> Stashed changes
=======
ALTER TABLE `USER`
MODIFY COLUMN user_id VARCHAR(255) NOT NULL COMMENT 'PK, 사용자 고유 ID (UUID 등)';
>>>>>>> Stashed changes

-- ======================================================
-- 2) SPORT_TYPE (운동 종목)
-- ======================================================
DROP TABLE IF EXISTS sport_type;                    -- sport_type 테이블 삭제

CREATE TABLE sport_type (
  sport_id   BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'PK, 스포츠 종목 ID',               -- 종목ID
  sport_nm   VARCHAR(100) NOT NULL COMMENT '스포츠 종목 이름(헬스, 요가 등)',                 -- 종목명
  sport_memo VARCHAR(500) NULL     COMMENT '메모',                                            -- 메모
  use_yn     TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '사용 여부(1:활성,0:비활성)',              -- 사용여부
  reg_dt     DATETIME     NOT NULL COMMENT '등록일시(로그 확인용)',                             -- 등록일
  upd_dt     DATETIME     NOT NULL COMMENT '수정일시(로그 확인용)',                             -- 수정일
  del_dt     DATETIME     NULL     COMMENT '삭제/비활성 일시(로그 확인용)',                     -- 삭제일
  PRIMARY KEY (sport_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='운동 종목';

-- ======================================================
-- 3) BRANCH (지점)
-- ======================================================
DROP TABLE IF EXISTS branch;                        -- branch 테이블 삭제

CREATE TABLE branch (
  brch_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'PK, 지점ID',                          -- 지점ID
  brch_nm VARCHAR(50)  NOT NULL COMMENT '지점명',                                              -- 지점명
  addr    VARCHAR(255) NOT NULL COMMENT '주소',                                                -- 주소
  oper_yn TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '운영여부(1:운영,0:미운영)',                  -- 운영여부
  reg_dt  DATETIME     NOT NULL COMMENT '등록일시',                                            -- 등록일
  upd_dt  DATETIME     NOT NULL COMMENT '수정일시',                                            -- 수정일
  phone   VARCHAR(50)  NULL     COMMENT '지점 전화번호',                                       -- 전화번호
  PRIMARY KEY (brch_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='지점';

-- ======================================================
-- 4) TICKET_PRODUCT (이용권 상품)
-- ======================================================
DROP TABLE IF EXISTS ticket_product;                -- ticket_product 테이블 삭제

CREATE TABLE ticket_product (
  prod_id  BIGINT         NOT NULL AUTO_INCREMENT COMMENT 'PK, 상품ID',                       -- 상품ID
  sport_id BIGINT         NOT NULL COMMENT 'FK, 스포츠ID',                                     -- 종목 FK
  prod_nm  VARCHAR(100)   NOT NULL COMMENT '상품명',                                           -- 상품명
  prod_amt DECIMAL(19,4)  NOT NULL COMMENT '가격',                                             -- 가격
  prv_cnt  INT            NOT NULL COMMENT '제공횟수(보통 1회 단위)',                            -- 제공횟수
  use_yn   TINYINT(1)     NOT NULL DEFAULT 1 COMMENT '판매여부(1:판매,0:미판매)',               -- 판매여부
  reg_dt   DATETIME       NOT NULL COMMENT '등록일시',                                         -- 등록일
  upd_dt   DATETIME       NOT NULL COMMENT '수정일시',                                         -- 수정일
  PRIMARY KEY (prod_id),
  KEY idx_product_sport (sport_id),                                                           -- 조회 인덱스
  CONSTRAINT fk_product_sport
    FOREIGN KEY (sport_id) REFERENCES sport_type (sport_id)                                   -- FK 연결
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 상품';

-- ======================================================
-- 5) USER_PASS (보유 이용권)
-- ======================================================
DROP TABLE IF EXISTS user_pass;                     -- user_pass 테이블 삭제

CREATE TABLE user_pass (
  user_pass_id   BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'PK, 보유이용권ID',               -- 보유이용권ID
  user_id         VARCHAR(50) NOT NULL COMMENT 'FK, 회원(사용자)ID',                             -- 사용자 FK
  sport_id       BIGINT      NOT NULL COMMENT 'FK, 스포츠ID',                                   -- 스포츠 FK
  pass_status_cd VARCHAR(50) NOT NULL COMMENT '상태코드',                                       -- 상태코드
  rmn_cnt        INT         NOT NULL DEFAULT 0 COMMENT '잔여횟수',                              -- 잔여횟수
  lst_prod_id    BIGINT      NULL     COMMENT '마지막구매상품ID',                               -- 마지막구매상품
  init_cnt       INT         NOT NULL COMMENT '초기구매수량',                                    -- 초기구매수량
  reg_dt         DATETIME    NOT NULL COMMENT '등록일시',                                       -- 등록일
  upd_dt         DATETIME    NOT NULL COMMENT '수정일시',                                       -- 수정일
  PRIMARY KEY (user_pass_id),
  UNIQUE KEY uk_userpass_usr_sport (user_id, sport_id),                                         -- 복합 유니크
  KEY idx_userpass_usr (user_id),
  KEY idx_userpass_sport (sport_id),
  CONSTRAINT fk_userpass_user
<<<<<<< Updated upstream
<<<<<<< Updated upstream
    FOREIGN KEY (user_id) REFERENCES `USERs` (user_id),
=======
    FOREIGN KEY (user_id) REFERENCES `USER` (user_id),
>>>>>>> Stashed changes
=======
    FOREIGN KEY (user_id) REFERENCES `USER` (user_id),
>>>>>>> Stashed changes
  CONSTRAINT fk_userpass_sport
    FOREIGN KEY (sport_id) REFERENCES sport_type (sport_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='보유 이용권';

-- ======================================================
-- 6) PASS_LOG (이용권 로그)
-- ======================================================
DROP TABLE IF EXISTS pass_log;                      -- pass_log 삭제

CREATE TABLE pass_log (
  pass_log_id  BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'PK, 이력ID',                       -- 로그ID
  user_pass_id BIGINT      NOT NULL COMMENT 'FK, 이용권ID',                                     -- 이용권 FK
  chg_type_cd  VARCHAR(30) NOT NULL COMMENT '변경유형(사용/구매/예약취소 등)',                   -- 변경유형
  chg_cnt      INT         NOT NULL COMMENT '변경수량(+/-)',                                    -- 변경수량
  chg_rsn      VARCHAR(255) NULL    COMMENT '변경사유',                                         -- 사유
  pocs_usr_id  VARCHAR(50)  NULL    COMMENT '처리자ID(직원 등)',                                -- 처리자
  reg_dt       DATETIME    NOT NULL COMMENT '등록일시',                                         -- 등록일
  PRIMARY KEY (pass_log_id),
  KEY idx_passlog_userpass (user_pass_id),
  CONSTRAINT fk_passlog_userpass
    FOREIGN KEY (user_pass_id) REFERENCES user_pass (user_pass_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 로그';

-- ======================================================
-- 7) PAYMENT (결제)
-- ======================================================
DROP TABLE IF EXISTS payment;                       -- payment 삭제

CREATE TABLE payment (
  pay_id      BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'PK, 결제ID',                      -- 결제ID
  ord_no      VARCHAR(100)  NOT NULL COMMENT '주문번호(UNIQUE)',                                -- 주문번호
  usr_id      VARCHAR(50)   NOT NULL COMMENT 'FK, 회원(사용자)ID',                              -- 결제자
  pay_type_cd VARCHAR(20)   NOT NULL COMMENT '결제유형(상품구매/단건결제/이용권거래)',           -- 결제유형
  ref_id      BIGINT        NULL     COMMENT '참조ID(상품/스케줄/거래 등)',                      -- 참조ID
  pay_amt     DECIMAL(19,4) NOT NULL COMMENT '결제금액',                                        -- 결제금액
  pay_method  VARCHAR(20)   NOT NULL COMMENT '결제수단(무통장/포인트/카드 등)',                   -- 결제수단
  stts_cd     VARCHAR(20)   NOT NULL COMMENT '상태코드',                                        -- 상태
  reg_dt      DATETIME      NOT NULL COMMENT '등록일시',                                        -- 등록일
  pg_order_no VARCHAR(100)  NULL     COMMENT 'PG 주문번호',                                     -- PG 주문번호
  target_id   BIGINT        NOT NULL COMMENT '결제 대상 ID',                                    -- 대상ID
  target_name VARCHAR(100)  NOT NULL COMMENT '결제 대상 이름',                                  -- 대상명
  PRIMARY KEY (pay_id),
  UNIQUE KEY uk_payment_ordno (ord_no),
  KEY idx_payment_user (usr_id),
  CONSTRAINT fk_payment_user
    FOREIGN KEY (usr_id) REFERENCES `USER` (user_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='결제';

-- ======================================================
-- 8) PASS_TRADE_POST (이용권 거래 게시글)
-- ======================================================
DROP TABLE IF EXISTS pass_trade_post;               -- 게시글 삭제

CREATE TABLE pass_trade_post (
  post_id      BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'PK, 게시글ID',                   -- 게시글ID
  seller_id    VARCHAR(50)   NOT NULL COMMENT 'FK, 판매자(사용자)ID',                           -- 판매자
  user_pass_id BIGINT        NOT NULL COMMENT 'FK, 판매대상 이용권ID',                           -- 이용권
  title        VARCHAR(255)  NOT NULL COMMENT '게시글 제목',                                     -- 제목
  cntnt        TEXT          NOT NULL COMMENT '게시글 본문/판매사유',                             -- 본문
  sell_qty     INT           NOT NULL COMMENT '판매수량',                                        -- 판매수량
  sale_amt     DECIMAL(19,4) NOT NULL COMMENT '판매희망가',                                      -- 판매금액
  stts_cd      VARCHAR(20)   NOT NULL COMMENT '상태(판매중/예약중/판매완료)',                    -- 상태
  del_yn       TINYINT(1)    NOT NULL DEFAULT 0 COMMENT '삭제여부(soft delete)',                 -- 삭제여부
  reg_dt       DATETIME      NOT NULL COMMENT '등록일시',                                        -- 등록일
  upd_dt       DATETIME      NOT NULL COMMENT '수정일시',                                        -- 수정일
  PRIMARY KEY (post_id),
  KEY idx_post_seller (seller_id),
  KEY idx_post_userpass (user_pass_id),
  CONSTRAINT fk_trade_post_seller
    FOREIGN KEY (seller_id) REFERENCES `USER` (user_id),
  CONSTRAINT fk_trade_post_userpass
    FOREIGN KEY (user_pass_id) REFERENCES user_pass (user_pass_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 거래 게시글';

-- ======================================================
-- 9) PASS_TRADE_TRANSACTION (이용권 거래 내역)  -- 너가 추가로 준 trade_id 스펙 반영
-- ======================================================
DROP TABLE IF EXISTS pass_trade_transaction;        -- 거래내역 삭제

CREATE TABLE pass_trade_transaction (
  trade_id     BIGINT        NOT NULL AUTO_INCREMENT COMMENT 'PK, 거래ID',                      -- 거래ID
  post_id      BIGINT        NOT NULL COMMENT 'FK, 게시글ID',                                    -- 게시글ID
  buyer_usr_id VARCHAR(50)   NOT NULL COMMENT 'FK, 구매자(사용자)ID',                             -- 구매자
  trade_amt    DECIMAL(19,4) NOT NULL COMMENT '실거래금액',                                       -- 거래금액
  stts_cd      VARCHAR(20)   NOT NULL COMMENT '상태(거래완료/취소)',                               -- 상태
  reg_dt       DATETIME      NOT NULL COMMENT '거래일시',                                         -- 거래일시
  buy_qty      INT           NOT NULL COMMENT '구매 장수(결제 수량)',                              -- 구매수량
  payment_id   BIGINT        NOT NULL COMMENT 'FK, PAYMENT(pay_id) 참조',                         -- 결제 FK
  PRIMARY KEY (trade_id),
  KEY idx_trade_post (post_id),
  KEY idx_trade_buyer (buyer_usr_id),
  KEY idx_trade_payment (payment_id),
  CONSTRAINT fk_trade_post
    FOREIGN KEY (post_id) REFERENCES pass_trade_post (post_id),
  CONSTRAINT fk_trade_buyer
    FOREIGN KEY (buyer_usr_id) REFERENCES `USER` (user_id),
  CONSTRAINT fk_trade_payment
    FOREIGN KEY (payment_id) REFERENCES payment (pay_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 거래 내역';

-- ======================================================
-- 10) FAQ (DTO 기준 반영: title/content/view_cnt/reg_dt/upd_dt)
-- ======================================================
DROP TABLE IF EXISTS faq;                           -- FAQ 삭제

CREATE TABLE faq (
  faq_id     BIGINT       NOT NULL AUTO_INCREMENT COMMENT 'PK, FAQ 식별자',                     -- FAQ ID
  title      VARCHAR(255) NOT NULL COMMENT 'FAQ 제목(질문 요약)',                                -- 제목
  content    TEXT         NOT NULL COMMENT 'FAQ 내용(답변 본문)',                                 -- 내용
  category   VARCHAR(100) NOT NULL COMMENT '카테고리(PURCHASE/USAGE/TRADE/GENERAL)',             -- 카테고리
  view_cnt   INT          NOT NULL DEFAULT 0 COMMENT '조회수',                                   -- 조회수
  reg_dt     DATETIME     NOT NULL COMMENT '등록일시',                                           -- 등록일
  upd_dt     DATETIME     NOT NULL COMMENT '수정일시',                                           -- 수정일
  PRIMARY KEY (faq_id),
  KEY idx_faq_category (category)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='이용권 FAQ';

ALTER TABLE faq
ADD COLUMN ans_stat VARCHAR(20) NOT NULL DEFAULT 'WAIT',
ADD COLUMN ans_by VARCHAR(50) NULL,
ADD COLUMN ans_at DATETIME NULL;

-- ======================================================
-- 11) FAVORITE (즐겨찾기)
-- ======================================================
DROP TABLE IF EXISTS favorite;                      -- 즐겨찾기 삭제

CREATE TABLE favorite (
  favorite_id BIGINT      NOT NULL AUTO_INCREMENT COMMENT 'PK, 즐겨찾기 고유 ID',               -- 즐겨찾기ID
  user_id     VARCHAR(50) NOT NULL COMMENT 'FK, 즐겨찾기한 회원',                                -- 유저ID
  post_id     BIGINT      NOT NULL COMMENT 'FK, 즐겨찾기된 게시글',                              -- 게시글ID
  PRIMARY KEY (favorite_id),
  UNIQUE KEY uk_favorite_user_post (user_id, post_id),
  KEY idx_favorite_post (post_id),
  CONSTRAINT fk_favorite_user
    FOREIGN KEY (user_id) REFERENCES `USER` (user_id),
  CONSTRAINT fk_favorite_post
    FOREIGN KEY (post_id) REFERENCES pass_trade_post (post_id)
) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COMMENT='즐겨찾기';

SET FOREIGN_KEY_CHECKS = 1;                         -- FK 체크 복구
<<<<<<< Updated upstream
<<<<<<< Updated upstream

=======
=======
>>>>>>> Stashed changes
지금 위에가 내 sql 인데 팀장한테 오더가 옴
본인이 맡은 DB에 대해 다른 사람들도 테스트할 수 있도록 DDL sql과 샘플 데이터 INSERT를 포함한 코드를 모두 등록해주세요.

디렉토리 위치 : src > main > resources > sql
(sql 폴더를 만들어서 그 밑에다 sql 추가)

파일명
테이블이름.sql
테이블이 너무 많다면, 기능이름.sql로 만들고 관련 테이블 DDL 모두 포함
<<<<<<< Updated upstream
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
-- 운동 종목 테이블 생성 쿼리
CREATE TABLE IF NOT EXISTS sport_type (
    sport_id   BIGINT NOT NULL AUTO_INCREMENT,
    sport_nm   VARCHAR(100) NOT NULL,
    sport_memo VARCHAR(500) NULL,
    use_yn     TINYINT(1) NOT NULL DEFAULT 1,
    reg_dt     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    upd_dt     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    del_dt     DATETIME NULL,
    PRIMARY KEY (sport_id),
    INDEX idx_sport_type_useyn (use_yn),
    INDEX idx_sport_type_sportnm (sport_nm)
<<<<<<< Updated upstream
<<<<<<< Updated upstream
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=UTF8MB4_GENERAL_CI;


=======
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
>>>>>>> Stashed changes
=======
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
>>>>>>> Stashed changes
-- 샘플 데이터
INSERT INTO sport_type(sport_nm, sport_memo, use_yn, reg_dt, upd_dt)
    VALUES ('헬스', '근력 증강 및 유산소 운동을 기본으로 하는 운동입니다.', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO sport_type(sport_nm, sport_memo, use_yn, reg_dt, upd_dt)
    VALUES ('요가', '몸과 마음을 이완하는 운동입니다.', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO sport_type(sport_nm, sport_memo, use_yn, reg_dt, upd_dt)
    VALUES ('수영', '생존 수영부터 다양한 영법까지 수영에 대한 모든 것', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
<<<<<<< Updated upstream
<<<<<<< Updated upstream
    
    
SET @LOGIN_USER_ID = 'adb075fd08a5493e85d3c49bd0960da6';

INSERT INTO user_pass
(
  user_id,
  sport_id,
  pass_status_cd,
  rmn_cnt,
  init_cnt,
  lst_prod_id,
  reg_dt,
  upd_dt
)
VALUES
(
  @LOGIN_USER_ID,   -- ✅ 실제 users.user_id
  1,                -- 피트니스
  'AVAILABLE',
  10,
  10,
  NULL,
  CURRENT_TIMESTAMP,
  CURRENT_TIMESTAMP
);

SELECT user_id FROM users;

SELECT *
FROM user_pass
WHERE user_id = @LOGIN_USER_ID;

SELECT * FROM fitneedsdb.users WHERE user_id = 'adb075fd08a5493e85d3c49bd0960da6';

SHOW CREATE TABLE user_pass;

SELECT *
FROM user_pass
WHERE user_id = 'adb075fd08a5493e85d3c49bd0960da6';
SELECT user_id FROM user_pass;

select user_id
from users
where user_id = 'adb075fd08a5493e85d3c49bd0960da6';

select up.*
from user_pass up
join users u on up.user_id = u.user_id
where u.user_id = 'adb075fd08a5493e85d3c49bd0960da6';
desc users;
desc user_pass;

SELECT user_pass_id, user_id
FROM fitneedsdb.user_pass;
=======
>>>>>>> Stashed changes
=======
>>>>>>> Stashed changes
