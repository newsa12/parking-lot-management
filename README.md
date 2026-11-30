# 🅿️ parking-lot-management

> 2026-2학기 소프트웨어공학 기말 팀 프로젝트 — **주차장 관리 시스템** (Java 콘솔 애플리케이션)

차량의 **입차 → 빈 자리 배정 → 출차 → 요금 정산**을 처리하는 주차장 관리 프로그램입니다.

---

## 👥 Team

| 이름 | GitHub | 담당 |
|---|---|---|
| 김동형 | [@dongbro-png](https://github.com/dongbro-png) | Frontend — 콘솔 UI, 입력 처리, 화면 출력, 데이터 전달 객체(DTO)·예외 |
| 박찬영 | [@newsa12](https://github.com/newsa12) | Backend — 차량·주차장 클래스, 입출차·요금 로직 |

---

## 📄 Documents

| 문서 | 설명 | 상태 |
|---|---|---|
| [프로젝트 제안서](docs/PROPOSAL.md) | 주제, 구현 기능, 역할 분담, 일정 | ✅ 제출 |
| [작업 명세서 (SRS)](docs/SRS.md) | 기능 명세, 데이터 규격, 핵심 인터페이스, UML | ✅ 1차 제출 (계속 업데이트) |
| 최종 발표 자료 | 아키텍처, 핵심 인터페이스, 실행 데모 | ⏳ 예정 (12/8 제출, 12/9 발표) |

---

## ✨ Features

- **입차** — 10칸짜리 주차장에서 첫 번째 빈 자리에 배정
- **출차·요금 정산** — 주차 시간(10분당 500원)과 차종(승용차 1.0, 트럭 1.5)에 따른 요금 계산, 영수증 출력
- **차량 조회** — 차량번호로 자리와 입차 시각 조회
- **주차 현황** — 10개 자리의 사용 상태 표시
- **매출 합계** — 출차 대수와 총매출 확인

---

## 🛠 Tech Stack

- **Language:** Java (JDK 17+)
- **IDE:** Eclipse / IntelliJ IDEA
- **Collaboration:** GitHub (Issues, Pull Request)

---

## 🚀 How to Run

> 구현이 진행되면 실행 방법과 메뉴별 사용 설명을 이 섹션에 추가합니다.

```bash
# (예정) 소스 컴파일 및 실행
cd src
javac *.java
java Main
```

---

## 🤝 Collaboration Rules

- **브랜치:** `main` (제출용) ← `develop` (통합) ← `feature/기능명` (개인 작업)
- **코드 반영:** 기능 단위 Pull Request → 상대 팀원 리뷰 후 병합
- **커밋 메시지:** `feat:` 기능 추가 · `fix:` 버그 수정 · `docs:` 문서 · `refactor:` 구조 개선
