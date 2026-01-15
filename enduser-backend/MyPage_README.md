# 나의 운동 주요기능 

## 1. 예약 관리

###1) API 엔드포인트

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/reservations/myReservations` | 내 예약 목록 조회 |
| DELETE | `/api/reservations/{rsvId}` | 예약 취소 |

###2) 예약 상태 코드
```java
public enum RsvSttsCd {
    CONFIRMED,   // 예약 확정 (결제 완료 후)
    PENDING,     // 결제 대기
    CANCELED,    // 취소
    COMPLETED,   // 수업 완료
    NO_SHOW,     // 불참
    ATTENDED,    // 출석 (강사 체크)
    ABSENT       // 결석 (강사 체크)
}
```

###3) 데이터 흐름
```
1. 수업 선택 → 예약 생성 (CONFIRMED)
2. 예약 목록에서 확인 가능
3. 취소 시 CANCELED 상태로 변경
4. 수업 날짜 지나면 자동으로 COMPLETED
```

###4) 응답 예시
```json
{
  "resultCode": "SUCCESS",
  "message": "조회 성공",
  "data": [
    {
      "rsvId": 1,
      "programName": "요가 클래스",
      "sportTypeName": "요가",
      "branchName": "강남점",
      "classDate": "2024-01-15",
      "classTime": "10:00",
      "teacherName": "김강사",
      "sttsCd": "CONFIRMED"
    }
  ]
}
```

###5) 패키지 구조
```
reservation/
├── controller/
│   └── ReservationController.java
├── entity/
│   ├── Reservation.java
│   └── RsvSttsCd.java
├── service/
│   └── ReservationService.java
├── repository/
│   └── ReservationRepository.java
└── dto/
    └── MyReservationResponseDto.java
```

---

## 2. 결제 내역 조회

###1) API 엔드포인트

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/payments/my` | 내 결제 내역 조회 |

###2) 결제 상태 코드
```java
public enum PaymentSttsCd {
    PENDING,     // 결제 대기
    COMPLETED,   // 결제 완료
    FAILED,      // 결제 실패
    CANCELED,    // 결제 취소
    REFUNDED     // 환불 완료
}
```

###3) 결제 타입
```java
public enum PaymentPayTypeCd {
    PASS,        // 이용권 구매
    RESERVATION, // 예약 결제
    PRODUCT      // 상품 구매
}
```

###4) 응답 예시
```json
{
  "resultCode": "SUCCESS",
  "data": [
    {
      "paymentId": 1,
      "payTypeCd": "PASS",
      "amount": 150000,
      "payMethod": "CARD",
      "sttsCd": "COMPLETED",
      "paymentDate": "2024-01-10T14:30:00",
      "itemName": "1개월 이용권"
    }
  ]
}
```

###5) 패키지 구조
```
payment/
├── controller/
│   └── MyPaymentController.java
├── entity/
│   ├── Payment.java
│   ├── PaymentSttsCd.java
│   └── PaymentPayTypeCd.java
├── service/
│   └── MyPaymentService.java
├── repository/
│   └── MyPaymentRepository.java
└── dto/
    └── MyPaymentResponseDto.java
```

---

## 3. 이용 내역 조회

###1) API 엔드포인트

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/pass-logs` | 이용권 로그 조회 |
| GET | `/api/pass-logs/usage` | 이용 내역만 조회 |

###2) PassLog 변경 타입
```java
public enum PassLogChgTypeCd {
    BUY,      // 구매
    USE,      // 사용 (수업 이용)
    CANCEL,   // 취소
    EXPIRE,   // 만료
    REFUND    // 환불
}
```

###3) 데이터 흐름
```
1. 수업 완료 (COMPLETED) → PassLog에 USE 타입으로 기록
2. 이용권 잔여 횟수 차감
3. 이용 내역 조회 시 USE 타입만 필터링
```

###4) 응답 예시
```json
{
  "resultCode": "SUCCESS",
  "data": [
    {
      "passLogId": 1,
      "userPassId": 10,
      "chgTypeCd": "USE",
      "chgCnt": -1,
      "chgRsn": "수업 완료",
      "regDt": "2024-01-15T10:00:00",
      "programName": "요가 클래스",
      "branchName": "강남점"
    }
  ]
}
```

###5) 패키지 구조
```
userpass/
├── controller/
│   └── PassLogController.java
├── entity/
│   ├── PassLog.java
│   ├── PassLogChgTypeCd.java
│   └── UserPass.java
├── service/
│   ├── PassLogService.java
│   └── PassLogQueryService.java
└── repository/
    └── PassLogRepository.java
```

###6) 주요 로직
```java
// 수업 완료 시 PassLog 생성
passLogService.createPassLog(
    userPass,
    PassLogChgTypeCd.USE,
    -1,
    "수업 완료",
    null
);
```

---

## 4. 출석 현황

###1) 출석 상태 확인 방법

#### 방법 1: Reservation 테이블 조회
```sql
SELECT * FROM RESERVATION 
WHERE user_id = ? 
AND stts_cd IN ('ATTENDED', 'ABSENT', 'COMPLETED')
```

#### 방법 2: PassLog 조회
```sql
SELECT * FROM PASS_LOG 
WHERE user_pass_id IN (사용자의 이용권)
AND chg_type_cd = 'USE'
```

###2) 출석 통계 계산
```java
// COMPLETED 상태의 예약 조회
List<Reservation> completedReservations = 
    reservationRepository.findByUserIdAndSttsCd(userId, RsvSttsCd.COMPLETED);

// 출석률 계산
int totalClasses = completedReservations.size();
int attendedClasses = (int) completedReservations.stream()
    .filter(r -> "ATTENDED".equals(r.getSttsCd()))
    .count();
double attendanceRate = (double) attendedClasses / totalClasses * 100;
```

###3) 응답 예시
```json
{
  "userId": "user123",
  "totalClasses": 20,
  "attended": 18,
  "absent": 2,
  "attendanceRate": 90.0,
  "recentAttendance": [
    {
      "date": "2024-01-15",
      "programName": "요가 클래스",
      "status": "ATTENDED"
    }
  ]
}
```

---

## 5. 리뷰 관리

###1) API 엔드포인트

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/reviews/reviewable` | 리뷰 작성 가능한 수업 목록 |
| POST | `/api/reviews` | 리뷰 작성 |
| GET | `/api/reviews/my` | 내가 작성한 리뷰 목록 |
| PUT | `/api/reviews/{reviewId}` | 리뷰 수정 |
| DELETE | `/api/reviews/{reviewId}` | 리뷰 삭제 |

###2) 리뷰 작성 가능 조건
```
1. 예약 상태가 COMPLETED
2. 아직 리뷰를 작성하지 않은 수업
```

###3) 리뷰 작성 흐름
```
1. COMPLETED 상태의 예약 조회
2. 리뷰 작성 가능한 수업 목록 표시
3. 리뷰 작성 (평점 + 내용)
4. REVIEW 테이블에 저장
```

###4) 요청 예시
```json
POST /api/reviews
{
  "reservationId": 1,
  "rating": 5,
  "content": "정말 좋은 수업이었습니다!",
  "instructorId": "inst-001"
}
```

###5) 응답 예시
```json
{
  "resultCode": "SUCCESS",
  "message": "리뷰가 등록되었습니다",
  "data": {
    "reviewId": 1,
    "reservationId": 1,
    "rating": 5,
    "content": "정말 좋은 수업이었습니다!",
    "createdAt": "2024-01-16T10:00:00"
  }
}
```

###6) 패키지 구조
```
review/
├── controller/
│   └── ReviewController.java
├── service/
│   ├── ReviewService.java
│   ├── ReviewServiceImpl.java
│   └── ReviewHistoryService.java
├── mapper/
│   └── ReviewMapper.java (MyBatis)
└── dto/
    ├── ReviewDto.java
    └── HistoryReviewResponseDto.java
```

###7) 리뷰 작성 가능 수업 조회
```java
// ReviewHistoryService
public List<HistoryReviewResponseDto> getReviewableClasses(String userId) {
    // COMPLETED 상태의 예약 조회
    List<Reservation> completedReservations = 
        reservationRepository.findByUser_UserIdAndSttsCd(userId, RsvSttsCd.COMPLETED);
    
    // DTO 변환
    return completedReservations.stream()
        .map(HistoryReviewResponseDto::from)
        .collect(Collectors.toList());
}
```


## 전체 데이터 흐름

### 1. 이용권 구매
```
결제 → Payment 생성 → UserPass 생성 → PassLog 기록 (BUY)
```

### 2. 수업 예약
```
스케줄 선택 → Reservation 생성 (CONFIRMED) → 예약 목록에 표시
```

### 3. 수업 출석
```
강사 출석 체크 → Reservation 상태 변경 (ATTENDED/ABSENT)
```

### 4. 수업 완료
```
스케줄러 실행 → CONFIRMED → COMPLETED 
→ 이용권 차감 → PassLog 기록 (USE)
```

### 5. 리뷰 작성
```
COMPLETED 예약 조회 → 리뷰 작성 → Review 테이블 저장
```

---

## 주요 테이블 관계

```
USER (회원)
  ↓
  ├─ RESERVATION (예약)
  │    ├─ SCHEDULE (스케줄)
  │    └─ USER_PASS (이용권)
  │
  ├─ USER_PASS (이용권)
  │    └─ PASS_LOG (이용권 로그)
  │
  ├─ PAYMENT (결제)
  │
  └─ REVIEW (리뷰)
       └─ RESERVATION (예약)
```

---

## 스케줄러

### 1)예약 자동 완료
```java
@Scheduled(cron = "0 0 1 * * ?") // 매일 새벽 1시
public void completePastReservations() {
    LocalDate baseDate = LocalDate.now();
    reservationService.completeReservations(baseDate, "SCHEDULER");
}
```

---

## 2)테스트 시나리오

### 예약 → 출석 → 리뷰 전체 흐름
```
1. 회원 로그인
2. 수업 예약 (CONFIRMED)
3. 예약 목록에서 확인
4. 강사가 출석 체크 (ATTENDED)
5. 스케줄러가 완료 처리 (COMPLETED)
6. 이용권 차감 확인
7. PassLog 기록 확인
8. 리뷰 작성 가능 목록에 표시
9. 리뷰 작성
10. 내 리뷰 목록에서 확인
```

---

## 주요 파일 위치

### 예약 관리
- `reservation/service/ReservationService.java`
- `reservation/controller/ReservationController.java`
- `reservation/scheduler/ReservationCompleteScheduler.java`

### 결제 내역
- `payment/service/MyPaymentService.java`
- `payment/controller/MyPaymentController.java`

### 이용 내역
- `userpass/service/PassLogService.java`
- `userpass/service/PassLogQueryService.java`

### 리뷰 관리
- `review/service/ReviewServiceImpl.java`
- `review/service/ReviewHistoryService.java`
- `review/controller/ReviewController.java`


---

## 핵심 기능 요약

| 기능 | 설명 | 상태 |
|------|------|------|
| 예약 관리 | 수업 예약/취소/조회 | ✅ |
| 결제 내역 | 모든 결제 내역 조회 | ✅ |
| 이용 내역 | PassLog 기반 이용 내역 | ✅ |
| 출석 현황 | 출석/결석 통계 | ✅ |
| 리뷰 관리 | 리뷰 작성/수정/삭제 | ✅ |
| 이용권 거래 | 회원 간 이용권 거래 | ✅ |
| 자동 완료 | 스케줄러 기반 자동 처리 | ✅ |

===============================================

# 출결 관리 시스템 (Attendance Management System)

### Enduser-Backend (회원용)

#### 1. **예약 시스템**
- **예약 생성**: 수업 예약 시 `CONFIRMED` 상태로 생성
- **예약 취소**: 예약 취소 시 `CANCELED` 상태로 변경
- **예약 목록**: 현재 예약 목록 조회 (`CONFIRMED` 상태만)

#### 2. **예약 상태 관리**
```java
public enum RsvSttsCd {
    CONFIRMED,   // 예약 확정
    PENDING,     // 결제 대기
    CANCELED,    // 취소
    COMPLETED,   // 완료
    NO_SHOW,     // 불참
    ATTENDED,    // 출석 (강사가 체크)
    ABSENT       // 결석 (강사가 체크)
}
```

#### 3. **자동 완료 처리**
- **스케줄러**: 매일 새벽 1시 실행
- **처리 내용**:
  - 수업 날짜가 지난 `CONFIRMED` 예약 → `COMPLETED` 상태 변경
  - 이용권 차감 (수업 완료 시점)
  - PassLog에 이용내역 기록

#### 4. **이용권 관리**
- **예약 생성 시**: 이용권 차감 안함 (예약만 생성)
- **수업 완료 시**: 이용권 차감 + PassLog 기록
- **예약 취소 시**: 기존 PassLog 로직 처리

---

### Admin-Backend (강사용)

#### 1. **출석 관리 스케줄 목록**
- `GET /api/attendance`
- 강사 본인의 스케줄 목록 조회
- 활성 상태(`ACTIVE`)인 스케줄만 표시

#### 2. **스케줄 상세 조회 (예약자 목록)**
- `GET /api/attendance/{schdId}`
- 해당 수업의 예약자 목록 조회
- 사용자 이름, 전화번호 포함
- 출석 통계 (총원, 출석, 결석)

#### 3. **출석 체크 기능**
- 강사가 예약 상태를 변경:
  - `CONFIRMED` → `ATTENDED` (출석)
  - `CONFIRMED` → `ABSENT` (결석)

---

## 패키지 구조

### Enduser-Backend

```
com.project.app/
├── reservation/
│   ├── controller/
│   │   └── ReservationController.java
│   ├── entity/
│   │   ├── Reservation.java
│   │   └── RsvSttsCd.java (enum)
│   ├── service/
│   │   └── ReservationService.java
│   ├── repository/
│   │   └── ReservationRepository.java
│   └── scheduler/
│       └── ReservationCompleteScheduler.java
└── userpass/
    ├── entity/
    │   ├── UserPass.java
    │   └── PassLog.java
    └── service/
        └── PassLogService.java
```

### Admin-Backend

```
com.project.app/
└── attendance/
    ├── controller/
    │   └── AttendanceController.java
    ├── entity/
    │   ├── AttendanceSchedule.java (SCHEDULE 테이블)
    │   ├── Reservation.java (RESERVATION 테이블)
    │   ├── User.java (USERS 테이블)
    │   └── AttendanceStatus.java (enum)
    ├── dto/
    │   ├── AttendanceScheduleDto.java
    │   ├── ScheduleDetailDto.java
    │   ├── ReservationDto.java
    │   └── SummaryDto.java
    ├── repository/
    │   ├── AttendanceScheduleRepository.java
    │   ├── AttendanceScheduleView.java
    │   └── ReservationRepository.java
    └── service/
        └── AttendanceService.java
```

---

## 데이터 흐름

### 1. 예약 생성 (Enduser)
```
회원 → 수업 예약 → RESERVATION 테이블에 CONFIRMED 상태로 저장
```

### 2. 출석 체크 (Admin)
```
강사 로그인 → 자신의 스케줄 목록 조회 → 특정 수업 선택 
→ 예약자 목록 확인 → 출석/결석 체크 
→ RESERVATION.stts_cd 업데이트 (ATTENDED/ABSENT)
```

### 3. 자동 완료 처리 (Scheduler)
```
매일 새벽 1시 → 지난 날짜의 CONFIRMED 예약 조회 
→ COMPLETED 상태로 변경 → 이용권 차감 → PassLog 기록
```

---

## 데이터베이스 구조

### RESERVATION 테이블
```sql
CREATE TABLE RESERVATION (
    rsv_id    BIGINT PRIMARY KEY,
    user_id   VARCHAR(50) NOT NULL,  -- 회원 ID
    schd_id   BIGINT NOT NULL,       -- 스케줄 ID
    stts_cd   VARCHAR(20) NOT NULL,  -- 상태 코드
    rsv_dt    DATE NOT NULL,         -- 예약 날짜
    rsv_time  TIME NOT NULL,         -- 예약 시간
    ...
);
```

### SCHEDULE 테이블
```sql
CREATE TABLE SCHEDULE (
    schd_id   BIGINT PRIMARY KEY,
    user_id   VARCHAR(50) NOT NULL,  -- 강사 ID
    strt_dt   DATE NOT NULL,         -- 시작 날짜
    strt_tm   TIME NOT NULL,         -- 시작 시간
    stts_cd   VARCHAR(20) NOT NULL,  -- 상태 코드
    ...
);
```

---

## API 엔드포인트

### Enduser-Backend

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/reservations/myReservations` | 내 예약 목록 |
| DELETE | `/api/reservations/{rsvId}` | 예약 취소 |

### Admin-Backend

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/attendance` | 강사의 스케줄 목록 |
| GET | `/api/attendance/{schdId}` | 스케줄 상세 (예약자 목록) |

---

## 스케줄러 설정

```java
@Scheduled(cron = "0 0 1 * * ?") // 매일 새벽 1시
public void completePastReservations() {
    LocalDate baseDate = LocalDate.now();
    reservationService.completeReservations(baseDate, "SCHEDULER");
}
```

---

## 테스트 시나리오

### 1. 예약 생성 테스트
```
1. 회원이 수업 예약
2. RESERVATION 테이블에 CONFIRMED 상태로 저장 확인
3. 이용권 차감 안됨 확인
```

### 2. 출석 체크 테스트
```
1. 강사 로그인
2. 자신의 스케줄 목록 조회
3. 특정 수업의 예약자 목록 확인
4. 출석/결석 체크
5. stts_cd가 ATTENDED/ABSENT로 변경 확인
```

### 3. 자동 완료 테스트
```
1. 어제 날짜의 CONFIRMED 예약 생성
2. 스케줄러 실행 (또는 수동 호출)
3. COMPLETED 상태로 변경 확인
4. 이용권 차감 확인
5. PassLog 기록 확인
```

---

## ⚠️ 주의사항

### 테이블 변경 없음
- 기존 `RESERVATION`, `SCHEDULE` 테이블 사용
- 새로운 테이블 생성 없음
- `stts_cd` 컬럼에 새로운 enum 값 추가 (`ATTENDED`, `ABSENT`)

### 데이터 일관성
- Enduser와 Admin이 같은 테이블 공유
- 상태 코드 통일 필요
- 트랜잭션 관리 중요

### 성능 최적화
- JOIN FETCH 사용으로 N+1 문제 방지
- Projection 인터페이스로 필요한 데이터만 조회
- 스케줄러 배치 처리로 부하 분산

---

## 관련 파일

### Enduser-Backend
- `ReservationService.java` - 예약 비즈니스 로직
- `ReservationCompleteScheduler.java` - 자동 완료 처리
- `PassLogService.java` - 이용권 로그 관리

### Admin-Backend
- `AttendanceService.java` - 출석 관리 비즈니스 로직
- `AttendanceController.java` - 출석 관리 API
- `ReservationRepository.java` - 예약자 조회 (USERS 조인)

---

## 핵심 기능 요약

1.  **예약 시스템**: 회원이 수업 예약
2.  **출석 관리**: 강사가 예약자 출석 체크
3.  **자동 완료**: 스케줄러가 지난 수업 자동 완료 처리
4.  **이용권 연동**: 수업 완료 시 이용권 차감
5.  **데이터 공유**: Enduser와 Admin이 같은 테이블 사용

