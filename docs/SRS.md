# 🅿️ 주차장 관리 시스템 — 작업 명세서 (SRS)

> Software Requirements Specification · 소프트웨어공학 기말 팀 프로젝트

| 항목 | 내용 |
|---|---|
| 프로젝트 | parking-lot-management (Java 콘솔 애플리케이션) |
| 팀원 | 박찬영 (Backend) · `(팀원 이름)` (Frontend) |
| 문서 버전 | v1.0 (1차 제출, 2026-11-30) |
| 관련 문서 | [프로젝트 제안서](PROPOSAL.md) |

---

## 1. 개요

### 1.1 목적

주차장 관리자가 콘솔 메뉴로 **입차 → 빈 자리 배정 → 출차 → 요금 정산**을 처리하는 프로그램을 만든다. 이 문서는 프로그램이 해야 할 일, 주고받는 데이터의 형식, 두 개발자가 합의한 인터페이스를 정의한다.

### 1.2 범위

| 포함 | 제외 |
|---|---|
| 입차, 출차·요금 정산, 차량 조회, 주차 현황, 매출 합계 | 정기권, 할인, 층 구분, 주차면 크기 구분 |
| 승용차·트럭 차종별 요금 | 파일 저장, 데이터베이스, GUI |
| 잘못된 입력·상황에 대한 오류 안내 | **실시간 동작** (시스템 시계, 타이머, 스레드) |

> **단순화 원칙:** 꼭 필요한 주차장 관리 기능만 구현한다. 주차장은 층을 나누지 않고 **주차면 10개를 한 줄(1열)로** 둔다.
>
> **실시간 미구현 원칙:** 입차·출차 시각은 관리자가 직접 입력한다. 프로그램은 `LocalDateTime.now()`를 호출하지 않는다.

---

## 2. 제공 코드 활용

| 제공 파일 | 사용 여부 | 활용 방법 |
|---|---|---|
| `Vehicle.java` | ✅ | 모든 차량의 부모 클래스. **차량번호 필드**와 **요금 계수 메서드 `getFeeRate()`**(기본 1.0)를 추가 |
| `Car.java` | ✅ | 승용차. `Vehicle`의 요금 계수 1.0을 그대로 사용 |
| `Truck.java` | ✅ | 트럭 (`Truck extends Car`). `getFeeRate()`를 **1.5로 오버라이드** |
| `Driver.java` / `Driver_bad_example.java` | 📝 설계 근거로만 | 코드는 쓰지 않음. 아래 설계 원칙의 근거 |

**수정 원칙:** 제공 코드의 기존 필드·생성자·메서드(`weight`, `occupied`, `load`, `goForward()` 등)는 지우지 않고 **필요한 것만 추가**한다.

**`Driver` vs `Driver_bad_example`에서 얻은 원칙:** `Driver_bad_example`은 `Car`, `Truck` 필드를 따로 두고 `if-else`로 분기한다. `Driver`는 `Vehicle` 필드 하나로 모든 차량을 다룬다. 이 프로젝트도 주차면은 `Vehicle` 타입 하나로 차량을 담고, 차종별 요금 차이는 `if (vehicle instanceof Truck)` 분기가 아니라 **오버라이드한 `getFeeRate()`**로 처리한다.

---

## 3. 기능 요구사항

| ID | 기능 | 입력 | 처리 | 출력 | 오류 상황 |
|---|---|---|---|---|---|
| F-01 | 입차 | 차량번호, 차종, 입차 시각 | 1번 자리부터 확인해 **첫 번째 빈 자리**에 배정 | 배정된 자리 번호 | 만차, 이미 주차 중인 차량 |
| F-02 | 출차·정산 | 차량번호, 출차 시각 | 주차 시간 계산 → 요금 계산(5.3) → 자리 비우기 → 매출에 더하기 | 영수증 | 주차하지 않은 차량, 출차 시각이 입차 시각보다 빠름 |
| F-03 | 차량 조회 | 차량번호 | 해당 차량의 자리와 입차 시각 조회 | 자리 번호, 차종, 입차 시각 | 주차하지 않은 차량 |
| F-04 | 주차 현황 | — | 10개 자리의 상태 조회 | 자리별 차량번호 목록, 사용 대수 | — |
| F-05 | 매출 합계 | — | 지금까지 출차한 차량의 요금 합계 | 출차 대수, 총매출 | — |

모든 오류는 안내 메시지를 출력하고 메인 메뉴로 돌아간다. 프로그램은 종료되지 않는다.

---

## 4. Use Case

### 4.1 Use Case Diagram

```mermaid
flowchart LR
    admin["👤 주차장 관리자"]

    subgraph SYS["주차장 관리 시스템"]
        UC1(["UC-01 입차"])
        UC2(["UC-02 출차·정산"])
        UC3(["UC-03 차량 조회"])
        UC4(["UC-04 주차 현황 확인"])
        UC5(["UC-05 매출 합계 확인"])
        UB(["요금 계산"])
    end

    admin --- UC1
    admin --- UC2
    admin --- UC3
    admin --- UC4
    admin --- UC5
    UC2 -. include .-> UB
```

출차할 때는 **항상** 요금 계산이 함께 일어나므로 `include` 관계로 표시했다.

### 4.2 Use Case 명세

| UC | 기본 흐름 | 대안 흐름 (오류) |
|---|---|---|
| UC-01 입차 | 차량번호·차종·입차 시각 입력 → 첫 번째 빈 자리 배정 → 자리 번호 출력 | 빈 자리 없음 → "만차" 안내 / 이미 주차 중 → "중복 입차" 안내 |
| UC-02 출차·정산 | 차량번호·출차 시각 입력 → 요금 계산 → 자리 비우기 → 영수증 출력 | 주차 기록 없음 → 안내 / 출차 시각 < 입차 시각 → 안내 |
| UC-03 차량 조회 | 차량번호 입력 → 자리·차종·입차 시각 출력 | 주차 기록 없음 → 안내 |
| UC-04 주차 현황 | 10개 자리 상태를 한 줄씩 출력 | — |
| UC-05 매출 합계 | 출차 대수와 총매출 출력 | — |

---

## 5. 데이터 규격

### 5.1 차종

| 값 (`VehicleType`) | 표시 | 클래스 | 요금 계수 |
|---|---|---|---|
| `CAR` | 승용차 | `Car` | 1.0 |
| `TRUCK` | 트럭 | `Truck` | 1.5 |

### 5.2 주차장 구성

- 주차면 **10개를 한 줄로** 둔다. 자리 번호는 **1 ~ 10**이다.
- 내부적으로 `ParkingSpot[] spots = new ParkingSpot[10]` 배열 하나로 관리한다.
- 입차하면 1번 자리부터 순서대로 확인해 처음 나오는 빈 자리에 배정한다.

### 5.3 요금 규칙

| 항목 | 값 |
|---|---|
| 기본 요금 | 10분당 500원 (10분 미만은 올림) |
| 차종 계수 | 승용차 1.0, 트럭 1.5 |

$$
\text{요금} = \left\lfloor \left\lceil \frac{\text{주차 분}}{10} \right\rceil \times 500 \times \text{요금 계수} \right\rfloor
$$

| 차종 | 주차 시간 | 계산 | 요금 |
|---|---|---|---|
| 승용차 | 1시간 | 6단위 × 500 | 3,000원 |
| 승용차 | 1시간 5분 | 7단위(올림) × 500 | 3,500원 |
| 트럭 | 1시간 | 3,000 × 1.5 | 4,500원 |
| 트럭 | 25분 | 3단위 × 500 × 1.5 | 2,250원 |
| 승용차 | 0분 (입차 시각 = 출차 시각) | 0단위 | 0원 |

### 5.4 입력 형식

| 항목 | 형식 | 예시 |
|---|---|---|
| 차량번호 | 숫자 2~3자리 + 한글 1자 + 숫자 4자리 | `12가3456`, `123나4567` |
| 차종 | 메뉴 번호 (1: 승용차, 2: 트럭) | `1` |
| 시각 | `yyyy-MM-dd HH:mm` | `2026-12-01 09:00` |

### 5.5 데이터 전달 객체 (DTO)

Backend가 Frontend에 돌려주는 **읽기 전용 객체**다. 필드는 모두 `private final`이고 getter만 있다.

| DTO | 필드 | 타입 | 설명 |
|---|---|---|---|
| `ParkingTicket` | `spotNumber` | `int` | 배정된 자리 번호 (1~10) |
| | `plateNumber` | `String` | 차량번호 |
| | `vehicleType` | `VehicleType` | 차종 |
| | `entryTime` | `LocalDateTime` | 입차 시각 |
| `Receipt` | `spotNumber`, `plateNumber`, `vehicleType`, `entryTime` | | 위와 동일 |
| | `exitTime` | `LocalDateTime` | 출차 시각 |
| | `parkedMinutes` | `long` | 주차 시간(분) |
| | `fee` | `int` | 요금 |
| `SpotStatus` | `spotNumber` | `int` | 자리 번호 |
| | `plateNumber` | `String` | 주차 중인 차량번호 (비어 있으면 `null`) |
| | `vehicleType` | `VehicleType` | 주차 중인 차종 (비어 있으면 `null`) |

---

## 6. 시스템 구조와 Class Diagram

### 6.1 파일 구조와 담당

```
src/
├── Main.java                  # [Frontend] 객체 생성 후 ConsoleUI 실행
├── ConsoleUI.java             # [Frontend] 메뉴, 입력 검증, 결과 출력
├── StubParkingService.java    # [Frontend] 개발 초기용 임시 구현 (고정값 반환)
├── ParkingService.java        # [공동] Frontend ↔ Backend 인터페이스
├── ParkingServiceImpl.java    # [Backend] 주차장 로직 구현
├── ParkingSpot.java           # [Backend] 자리 하나 (차량 + 입차 시각)
├── Vehicle.java / Car.java / Truck.java   # [Backend] 제공 코드 확장
├── VehicleType.java           # [공동] 차종 enum
├── ParkingTicket.java / Receipt.java / SpotStatus.java   # [Frontend] DTO
└── ParkingException.java      # [Frontend] 오류 전달용 예외
```

규모가 작으므로 패키지를 나누지 않고 한 폴더(default package)에 둔다.

### 6.2 Class Diagram

```mermaid
classDiagram
    class ConsoleUI {
        -ParkingService service
        -Scanner scanner
        +run() void
    }
    class ParkingService {
        <<interface>>
        +parkVehicle(String plate, VehicleType type, LocalDateTime entryTime) ParkingTicket
        +exitVehicle(String plate, LocalDateTime exitTime) Receipt
        +findByPlate(String plate) ParkingTicket
        +getAllSpots() List~SpotStatus~
        +getExitCount() int
        +getTotalRevenue() int
    }
    class ParkingServiceImpl {
        -ParkingSpot[] spots
        -int exitCount
        -int totalRevenue
        -findSpotByPlate(String plate) ParkingSpot
        -createVehicle(VehicleType type, String plate) Vehicle
        -calculateFee(Vehicle v, long minutes) int
    }
    class StubParkingService
    class ParkingSpot {
        -int number
        -Vehicle vehicle
        -LocalDateTime entryTime
        +isEmpty() boolean
        +park(Vehicle v, LocalDateTime time) void
        +clear() void
    }
    class Vehicle {
        -int weight
        -String plateNumber
        +goForward(int speed) void
        +getWeight() int
        +getPlateNumber() String
        +getFeeRate() double
    }
    class Car {
        -int occupied
        +goForward(int speed) void
    }
    class Truck {
        -int load
        +goForward(int speed) void
        +getFeeRate() double
    }
    class VehicleType {
        <<enumeration>>
        CAR
        TRUCK
    }
    class ParkingException

    ConsoleUI --> ParkingService
    ParkingService <|.. ParkingServiceImpl
    ParkingService <|.. StubParkingService
    ParkingServiceImpl "1" *-- "10" ParkingSpot
    ParkingSpot o-- "0..1" Vehicle
    Vehicle <|-- Car
    Car <|-- Truck
    ParkingServiceImpl ..> ParkingException : throws
```

- `Vehicle ← Car ← Truck` 상속 구조는 **제공 코드 그대로**이고, `plateNumber`, `getPlateNumber()`, `getFeeRate()`만 추가했다.
- `ConsoleUI`는 `ParkingService` 인터페이스와 DTO만 사용하고, `ParkingSpot`이나 `Vehicle`은 직접 다루지 않는다.

---

## 7. 핵심 인터페이스 규약

### 7.1 `ParkingService` — Frontend ↔ Backend 경계

```java
public interface ParkingService {

    /** 입차: 첫 번째 빈 자리에 배정하고 주차권 반환 */
    ParkingTicket parkVehicle(String plateNumber, VehicleType type, LocalDateTime entryTime);

    /** 출차: 요금을 계산하고 자리를 비운 뒤 영수증 반환 */
    Receipt exitVehicle(String plateNumber, LocalDateTime exitTime);

    /** 차량 조회 */
    ParkingTicket findByPlate(String plateNumber);

    /** 10개 자리 상태 (1번 자리부터 순서대로) */
    List<SpotStatus> getAllSpots();

    /** 지금까지 출차한 차량 수 */
    int getExitCount();

    /** 지금까지의 요금 합계 */
    int getTotalRevenue();
}
```

| 메서드 | 정상 결과 | 오류 시 (`ParkingException` 메시지) | 상태 변경 |
|---|---|---|---|
| `parkVehicle` | `ParkingTicket` | "만차입니다." / "12가3456 차량은 이미 3번 자리에 주차 중입니다." / "차량번호 형식이 올바르지 않습니다." | 빈 자리 하나 사용 |
| `exitVehicle` | `Receipt` | "12가3456 차량은 주차되어 있지 않습니다." / "출차 시각이 입차 시각보다 빠릅니다." | 자리 비움, 출차 대수·매출 증가 |
| `findByPlate` | `ParkingTicket` | "12가3456 차량은 주차되어 있지 않습니다." | 없음 |
| `getAllSpots` | 10개짜리 `List<SpotStatus>` | — | 없음 |
| `getExitCount` / `getTotalRevenue` | `int` | — | 없음 |

### 7.2 오류 전달 방식

- 모든 오류는 **`ParkingException`(RuntimeException 상속) 하나**로 던지고, 오류 내용은 메시지로 구분한다.
- 메시지는 Backend가 **사용자에게 그대로 보여줄 수 있는 문장**으로 만든다. Frontend는 `catch (ParkingException e)`로 잡아 `e.getMessage()`를 출력하고 메뉴로 돌아간다.
- 차량번호·시각 형식은 Frontend가 입력 단계에서 먼저 검사한다. Backend도 차량번호 형식을 한 번 더 확인한다(인터페이스를 다른 곳에서 호출해도 잘못된 데이터가 들어가지 않도록).

### 7.3 병렬 개발 방법

Frontend는 처음에 `StubParkingService`(항상 고정된 주차권·영수증을 돌려주는 임시 구현)로 화면을 먼저 완성한다. Backend의 `ParkingServiceImpl`이 끝나면 `Main`에서 한 줄만 바꿔 연결한다.

```java
ParkingService service = new StubParkingService();     // 개발 초기
ParkingService service = new ParkingServiceImpl();     // 통합 후
new ConsoleUI(service).run();
```

---

## 8. 주요 동작 흐름 — 출차·정산 (UC-02)

```mermaid
sequenceDiagram
    actor A as 관리자
    participant UI as ConsoleUI
    participant S as ParkingServiceImpl
    participant Sp as ParkingSpot
    participant V as Vehicle

    A->>UI: 차량번호, 출차 시각
    UI->>S: exitVehicle(plate, exitTime)
    S->>S: findSpotByPlate(plate) — spots 배열을 1번부터 확인
    alt 차량 없음
        S-->>UI: ParkingException("주차되어 있지 않습니다")
    else 출차 시각 < 입차 시각
        S-->>UI: ParkingException("출차 시각이 입차 시각보다 빠릅니다")
    else 정상
        S->>V: getFeeRate()
        V-->>S: 1.0 (Car) 또는 1.5 (Truck)
        S->>S: calculateFee(vehicle, minutes)
        S->>Sp: clear()
        S->>S: exitCount++, totalRevenue += fee
        S-->>UI: Receipt
    end
    UI-->>A: 영수증 또는 오류 메시지 출력
```

요금 계산을 모두 마친 **뒤에** 자리를 비우고 매출을 더한다. 계산 도중 오류가 나면 상태가 바뀌지 않는다.

---

## 9. 화면(UI) 명세

```
===== 주차장 관리 시스템 =====
1. 입차  2. 출차·정산  3. 차량 조회  4. 주차 현황  5. 매출 합계  0. 종료
선택: 1
차량번호: 80바1234
차종 (1.승용차 2.트럭): 2
입차 시각 (yyyy-MM-dd HH:mm): 2026-12-01 09:00
→ 80바1234 (트럭) 2번 자리에 입차했습니다.
```

```
========== 영수증 ==========
차량번호  : 80바1234 (트럭)
자리      : 2번
입차      : 2026-12-01 09:00
출차      : 2026-12-01 10:00
주차 시간 : 60분
요금      : 4,500원
============================
```

```
===== 주차 현황 (사용 3 / 10) =====
[1] 12가3456 (승용차)
[2] 80바1234 (트럭)
[3] 34나5678 (승용차)
[4] 비어 있음
 ...
[10] 비어 있음
```

```
[오류] 만차입니다.
```

---

## 10. API 설계 타당성

| # | 설계 결정 | 이유 |
|---|---|---|
| 1 | UI는 `ParkingService` **인터페이스**만 사용 | Backend 구현이 바뀌어도 UI는 그대로. Stub으로 두 사람이 처음부터 동시에 개발 가능 |
| 2 | 시각을 **메서드 인자로** 받음 | 실시간 미구현 조건 충족. 같은 입력이면 항상 같은 요금이 나와 테스트·시연이 쉬움 |
| 3 | 차종별 요금을 `getFeeRate()` **오버라이드**로 처리 | `Driver_bad_example`처럼 `if-else`로 분기하지 않음. 차종을 추가할 때 클래스 하나만 만들면 됨 |
| 4 | UI에는 **읽기 전용 DTO**만 반환 | UI가 `ParkingSpot`을 직접 받아 `clear()`를 호출하는 식으로 상태를 망가뜨릴 수 없음. 상태 변경은 서비스 메서드를 통해서만 일어남 |
| 5 | 오류를 `null`·`-1`이 아닌 **예외 하나**로 전달 | 반환값 검사를 빠뜨려도 오류가 묻히지 않음. 예외 클래스를 하나로 통일해 UI의 오류 처리가 `catch` 한 번으로 끝남 |
| 6 | 주차장을 **크기 10인 배열 한 줄**로 관리 | 층·크기 구분이 없는 단순한 주차장에는 고정 크기 배열이 가장 직관적. 10칸이라 차량을 찾을 때 배열을 순서대로 확인해도 충분 |

---

## 11. 비기능 요구사항

| 항목 | 요구사항 |
|---|---|
| 환경 | Java 17 이상, JDK 표준 라이브러리만 사용 |
| 실행 | 콘솔에서 `javac *.java` 후 `java Main` |
| 실시간 미구현 | 시스템 시계·타이머·스레드 미사용 |
| 견고성 | 잘못된 입력이나 오류가 생겨도 종료되지 않고 메뉴로 복귀 |
| 협업 | 기능 단위 브랜치·PR, 두 팀원 모두 지속적으로 커밋 |

---

## 12. 역할 분담과 요구사항 추적표

| 기능 | 인터페이스 메서드 | Backend (박찬영) | Frontend (`팀원 이름`) |
|---|---|---|---|
| F-01 입차 | `parkVehicle` | 빈 자리 찾기, 차량 객체 생성 | 입차 메뉴, 차량번호·시각 입력 검증 |
| F-02 출차·정산 | `exitVehicle` | 요금 계산, 자리 비우기, 매출 누적 | 출차 메뉴, 영수증 출력 |
| F-03 조회 | `findByPlate` | 배열에서 차량 찾기 | 조회 메뉴, 결과 출력 |
| F-04 현황 | `getAllSpots` | 자리 상태 목록 생성 | 현황 화면 출력 |
| F-05 매출 | `getExitCount`, `getTotalRevenue` | 출차 대수·매출 누적 | 매출 화면 출력 |
| 공통 | — | `Vehicle`·`Car`·`Truck` 확장, `ParkingSpot` | DTO 3개, `ParkingException`, `Main`, `StubParkingService` |

### 12.1 파일별 담당

| 담당 | 파일 | 비고 |
|---|---|---|
| **공동** | `ParkingService`, `VehicleType` | 함께 정의하고 한 명이 커밋, 다른 한 명이 PR 리뷰 |
| **Frontend** (`팀원 이름`) | `ParkingTicket`, `Receipt`, `SpotStatus`, `ParkingException` | 데이터 전달 메커니즘 담당 |
| | `StubParkingService`, `ConsoleUI`, `Main` | 화면·입력 처리 |
| | `README.md` 사용 설명서 | |
| **Backend** (박찬영) | `Vehicle`, `Car`, `Truck` (제공 코드 확장), `ParkingSpot` | |
| | `ParkingServiceImpl` | 입차·출차·조회·현황·매출 로직, 예외 메시지 작성 |
| | 본 문서(SRS) 업데이트 | 구현 결과에 맞춰 수정 |
| **공동** | 발표 자료 | 각자 담당 모듈 설명 + 데모 |

DTO와 예외를 Frontend가 맡는 이유: 화면·입력 위주인 Frontend와 로직이 몰린 Backend의 작업량을 맞추고, 발표 필수 항목 중 "데이터 전달 메커니즘"은 Frontend가, 내부 로직은 Backend가 설명하도록 나누기 위해서다. Backend는 Frontend가 만든 DTO 생성자를 호출해 결과를 반환하고, 오류 시 `ParkingException`을 던진다.

### 12.2 일정

| 날짜 | 공동 | Frontend | Backend |
|---|---|---|---|
| 11/30 ~ 12/1 | `ParkingService`, `VehicleType` 확정 | DTO 3개, `ParkingException` | `Vehicle`·`Car`·`Truck` 확장, `ParkingSpot` |
| 12/2 ~ 12/4 | — | `StubParkingService`, `ConsoleUI` 메뉴·입력 검증 | `ParkingServiceImpl` 입차·출차·조회 |
| 12/5 ~ 12/6 | Stub → 실제 구현 교체, 13장 시나리오로 통합 테스트 | 현황·매출 화면, 오류 안내 | 현황·매출 메서드, 예외 메시지 정리 |
| 12/7 ~ 12/8 | 발표 자료 작성·제출 (12/8) | README 사용 설명서 | SRS 업데이트 |
| 12/9 | 발표 | | |

---

## 13. 테스트 시나리오

| ID | 시나리오 | 입력 | 기대 결과 |
|---|---|---|---|
| TC-01 | 첫 입차 | 빈 주차장에 승용차 입차 | 1번 자리 배정 |
| TC-02 | 빈 자리 재사용 | 1·2·3번 사용 중 2번 출차 후 새 차량 입차 | 2번 자리 배정 |
| TC-03 | 승용차 요금 | 승용차 09:00 → 10:00 | 3,000원 |
| TC-04 | 10분 단위 올림 | 승용차 09:00 → 10:05 | 3,500원 |
| TC-05 | 트럭 요금 | 트럭 09:00 → 10:00 | 4,500원 |
| TC-06 | 트럭 올림 + 계수 | 트럭 09:00 → 09:25 | 2,250원 |
| TC-07 | 만차 | 10대 주차 후 11번째 입차 | "만차입니다." |
| TC-08 | 중복 입차 | 주차 중인 차량번호로 다시 입차 | 중복 입차 오류 메시지 |
| TC-09 | 미주차 출차 | 주차하지 않은 차량번호로 출차 | "주차되어 있지 않습니다" 메시지 |
| TC-10 | 시각 역전 | 10:00 입차 차량을 09:00에 출차 | "출차 시각이 입차 시각보다 빠릅니다." |
| TC-11 | 매출 합계 | TC-03, TC-05 출차 후 매출 확인 | 출차 2대, 총매출 7,500원 |
| TC-12 | 잘못된 입력 | 메뉴에서 문자 입력, 차량번호 `ABC123` | 오류 안내 후 메뉴 복귀 |

---

## 14. 제안서 대비 변경 사항

교수님 안내에 따라 **필수 주차장 기능만 남기고 구조를 단순화**했다.

| 항목 | 제안서 | 작업 명세서 |
|---|---|---|
| 주차장 구조 | 여러 층, 주차면 크기 3종 | **한 줄 10칸**, 크기 구분 없음 |
| 차종 | 경차·승용차·전기차·트럭 | **승용차·트럭** (제공된 `Car`, `Truck` 그대로 활용) |
| 차량 상속 | `Truck extends Vehicle` | **`Truck extends Car`** (제공 코드 구조) |
| 요금 | 무료 시간, 일 최대 요금, 할인 정책 | **10분당 500원 × 차종 계수**만 적용 |
| 제외한 기능 | 정기권, 할인, 일별 리포트, CSV 저장, 배정 전략 교체 | 제외 (매출은 **누적 합계**만 제공) |
| 예외 | 예외 클래스 여러 개 | **`ParkingException` 하나** + 메시지로 구분 |
