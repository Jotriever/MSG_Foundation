# MSG Foundation — 파일럿 모기지 관리 시스템

저소득층 부부를 위한 모기지 자금 지원 비영리 단체의 파일럿 관리 시스템입니다.

---

## 실행 방법

### 사전 요구사항

| 항목 | 버전 |
|------|------|
| Java | 17 이상 (테스트: Java 21 Temurin) |
| Gradle | 별도 설치 불필요 — 캐시 활용 |

### 서버 시작

프로젝트 루트에서 아래 명령어를 실행합니다.

```powershell
& "C:\Users\EZ\.gradle\wrapper\dists\gradle-8.14.4-bin\92wwslzcyst3phie3o264zltu\gradle-8.14.4\bin\gradle.bat" run --offline
```

> `--offline` 옵션을 사용하는 이유: 의존 라이브러리(Gson 2.10.1)가 이미 Gradle 캐시에 존재하므로 네트워크 없이 빌드 가능합니다.

서버가 시작되면 터미널에 아래 메시지가 출력됩니다.

```
MSG Foundation server started at http://localhost:8080
```

### 접속

브라우저에서 [http://localhost:8080](http://localhost:8080) 을 엽니다.

### 서버 종료

터미널에서 `Ctrl + C`

---

## 기술 스택

| 구분 | 내용 |
|------|------|
| 언어 | Java 17+ |
| 빌드 | Gradle (단일 모듈) |
| 외부 라이브러리 | Gson 2.10.1 (JSON 직렬화) |
| HTTP 서버 | JDK 내장 `com.sun.net.httpserver.HttpServer` (포트 8080) |
| 프레임워크 | 없음 (Spring 미사용) |
| 저장소 | 인메모리 (`ConcurrentHashMap`, 프로세스 수명) |
| 프론트엔드 | 정적 HTML + 바닐라 JS (단일 파일) |

---

## 프로젝트 구조

```
MSG_Foundation/
├── build.gradle                        # Gradle 빌드 설정
├── settings.gradle
├── lib/
│   └── gson-2.10.1.jar                 # Gradle 캐시에서 복사된 라이브러리
└── src/main/
    ├── java/com/msg/foundation/
    │   ├── Main.java                   # 진입점
    │   │
    │   ├── domain/
    │   │   ├── entity/                 # 핵심 도메인 엔티티
    │   │   │   ├── Couple.java         # 부부 정보
    │   │   │   ├── Mortgage.java       # 모기지 계좌 (계산 로직 포함)
    │   │   │   ├── MortgageStatus.java # 상태 enum (ACTIVE / CLOSED)
    │   │   │   ├── Investment.java     # 투자 항목
    │   │   │   ├── OperatingExpense.java       # 운영비 (싱글톤)
    │   │   │   ├── SystemConfig.java           # 시스템 설정 (싱글톤)
    │   │   │   ├── WeeklyFundsSummary.java      # UC-01 결과 (가변)
    │   │   │   ├── WeeklyRepaymentRecord.java   # 주간 상환 기록
    │   │   │   └── RemainingFundsReport.java    # 잔여 자금 보고서
    │   │   │
    │   │   └── repository/             # 인메모리 저장소 (싱글톤)
    │   │       ├── CoupleRepository.java
    │   │       ├── MortgageRepository.java
    │   │       ├── InvestmentRepository.java
    │   │       ├── WeeklyRepaymentRecordRepository.java
    │   │       ├── WeeklyFundsSummaryRepository.java
    │   │       └── RemainingFundsReportRepository.java
    │   │
    │   ├── application/
    │   │   └── service/                # 유스케이스 구현
    │   │       ├── CoupleService.java          # UC-08, UC-09
    │   │       ├── MortgageService.java         # UC-03, UC-06, UC-10
    │   │       ├── RepaymentService.java        # UC-11
    │   │       ├── WeeklyFundsService.java      # UC-01, UC-02, UC-04
    │   │       ├── InvestmentService.java       # UC-05, UC-13
    │   │       ├── OperatingExpenseService.java # UC-12
    │   │       └── SystemConfigService.java     # UC-07
    │   │
    │   └── infrastructure/http/
    │       ├── AppServer.java          # HttpServer 초기화 및 라우트 등록
    │       ├── BaseHandler.java        # 공통 CORS·에러 처리 추상 핸들러
    │       ├── StaticFileHandler.java  # index.html 서빙
    │       ├── GsonConfig.java         # LocalDate 직렬화 포함 Gson 설정
    │       └── handler/                # REST API 핸들러
    │           ├── CoupleHandler.java
    │           ├── MortgageHandler.java
    │           ├── WeeklyFundsHandler.java
    │           ├── RepaymentHandler.java
    │           ├── InvestmentHandler.java
    │           ├── OperatingExpenseHandler.java
    │           └── SystemConfigHandler.java
    │
    └── resources/
        └── static/
            └── index.html              # 단일 페이지 프론트엔드 (5개 탭)
```

---

## API 엔드포인트

### 부부 (`/api/couples`)

| 메서드 | 경로 | 설명 | UC |
|--------|------|------|----|
| GET | `/api/couples` | 전체 목록 조회 | — |
| POST | `/api/couples` | 부부 등록 | UC-08 |
| GET | `/api/couples/{id}` | 단건 조회 | UC-09 |
| PATCH | `/api/couples/{id}/income` | 소득 갱신 | UC-09 |

### 모기지 (`/api/mortgages`)

| 메서드 | 경로 | 설명 | UC |
|--------|------|------|----|
| GET | `/api/mortgages` | 전체 목록 | UC-06 |
| POST | `/api/mortgages` | 신규 등록 | UC-03 |
| PATCH | `/api/mortgages/{id}/escrow` | 부동산세·보험료 갱신 | UC-10 |

### 주간 자금 (`/api/weekly-funds`)

| 메서드 | 경로 | 설명 | UC |
|--------|------|------|----|
| POST | `/api/weekly-funds/calculate` | 주간 자금 계산 | UC-01 |
| POST | `/api/weekly-funds/remaining` | 잔여 자금 기록 | UC-02 |
| GET | `/api/weekly-funds/report?weekStart=YYYY-MM-DD` | 결산서 출력 | UC-04 |
| GET | `/api/weekly-funds/summary?weekStart=YYYY-MM-DD` | 요약 조회 | — |

### 상환 (`/api/repayments`)

| 메서드 | 경로 | 설명 | UC |
|--------|------|------|----|
| POST | `/api/repayments` | 실제 상환액 입력 | UC-11 |
| GET | `/api/repayments/expected?weekStart=YYYY-MM-DD` | 기대 상환액 조회 | — |

### 투자 (`/api/investments`)

| 메서드 | 경로 | 설명 | UC |
|--------|------|------|----|
| GET | `/api/investments` | 전체 목록 | UC-05 |
| POST | `/api/investments` | 신규 등록 | UC-13 |
| PATCH | `/api/investments/{id}` | 수익 갱신 | UC-13 |

### 운영비 (`/api/operating-expense`)

| 메서드 | 경로 | 설명 | UC |
|--------|------|------|----|
| GET | `/api/operating-expense` | 조회 | — |
| PUT | `/api/operating-expense` | 갱신 | UC-12 |

### 시스템 설정 (`/api/system-config`)

| 메서드 | 경로 | 설명 | UC |
|--------|------|------|----|
| GET | `/api/system-config` | 조회 | — |
| PATCH | `/api/system-config` | 이자율 변경 | UC-07 |

---

## 핵심 계산 공식

### P&I 주간 지불액

```
월 P&I = P × [r(1+r)^360] / [(1+r)^360 − 1]
주간 P&I = 월 P&I × 12 ÷ 52
```
- `P`: 주택 구매 가격
- `r`: 월 이자율 (연이자율 ÷ 12)
- 지수 계산은 `MathContext(10)` 적용

### 주간 에스크로 (세금 + 보험)

```
주간 에스크로 = (연간 부동산세 + 연간 보험료) ÷ 52
```

### 기대 상환액 (Couple CAP)

```
Couple CAP = 주간 합산 총소득 × 0.28
기대 상환액 = min(전액 주간지불, Couple CAP)
MSG 보조금  = max(0, 전액 주간지불 − Couple CAP)
```

### UC-01 주간 가용 자금

```
가용 자금 = 주간 투자수익 + 주간 상환수입 − 주간 운영비 − 주간 보조금지출
```

---

## 데이터 유의사항

- **인메모리 저장**: 서버 재시작 시 모든 데이터 초기화됩니다.
- **금액**: `BigDecimal` scale=2, HALF_UP 반올림
- **날짜**: `LocalDate` ISO 형식 (`YYYY-MM-DD`)
- **ID**: `AtomicLong` 자동 증가 정수
