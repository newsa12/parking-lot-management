import java.time.LocalDateTime;
import java.util.List;

/**
 * ParkingServiceImpl 테스트 (SRS 13장 테스트 시나리오).
 * 외부 라이브러리(JUnit) 없이 실행할 수 있도록 main()과 간단한 검사 메서드로 작성했다.
 *
 * 실행 (레포 최상위 폴더에서):
 *   javac -encoding UTF-8 -d out src/*.java test/*.java
 *   java -cp out ParkingServiceTest
 */
public class ParkingServiceTest
{
    private static int passed = 0;
    private static int failed = 0;

    // 테스트마다 같은 날짜를 쓰고, 시각만 바꿔 사용한다.
    private static LocalDateTime at(int hour, int minute)
    {
        return LocalDateTime.of(2026, 12, 1, hour, minute);
    }

    public static void main(String[] args)
    {
        System.out.println("===== ParkingServiceImpl 테스트 =====");

        tc01_firstParkGetsSpot1();
        tc02_emptySpotIsReused();
        tc03_carFee();
        tc04_feeRoundsUpTo10Minutes();
        tc05_truckFee();
        tc06_truckFeeRoundUpAndRate();
        tc07_parkingFull();
        tc08_duplicateEntry();
        tc09_exitNotParkedVehicle();
        tc10_exitBeforeEntry();
        tc11_revenueTotal();
        tc12_invalidPlate();
        tc13_findByPlate();
        tc14_failedExitKeepsState();
        tc15_spotListIsReadOnly();

        System.out.println();
        System.out.println("결과: " + passed + "개 통과, " + failed + "개 실패");
        if (failed > 0)
        {
            System.exit(1);     // 실패가 있으면 종료 코드 1 (자동화 도구가 실패를 알 수 있도록)
        }
    }

    /* ===== 테스트 케이스 ===== */

    static void tc01_firstParkGetsSpot1()
    {
        ParkingService s = new ParkingServiceImpl();
        ParkingTicket t = s.parkVehicle("12가3456", VehicleType.CAR, at(9, 0));
        check("TC-01 빈 주차장의 첫 입차는 1번 자리", 1, t.getSpotNumber());
    }

    static void tc02_emptySpotIsReused()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("11가1111", VehicleType.CAR, at(9, 0));
        s.parkVehicle("22가2222", VehicleType.CAR, at(9, 0));
        s.parkVehicle("33가3333", VehicleType.CAR, at(9, 0));
        s.exitVehicle("22가2222", at(10, 0));
        ParkingTicket t = s.parkVehicle("44가4444", VehicleType.TRUCK, at(10, 0));
        check("TC-02 2번 자리가 비면 다음 차량이 2번에 배정", 2, t.getSpotNumber());
    }

    static void tc03_carFee()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("12가3456", VehicleType.CAR, at(9, 0));
        Receipt r = s.exitVehicle("12가3456", at(10, 0));
        check("TC-03 승용차 1시간 = 3,000원", 3000, r.getFee());
    }

    static void tc04_feeRoundsUpTo10Minutes()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("12가3456", VehicleType.CAR, at(9, 0));
        Receipt r = s.exitVehicle("12가3456", at(10, 5));
        check("TC-04 승용차 65분 = 7단위(올림) = 3,500원", 3500, r.getFee());
    }

    static void tc05_truckFee()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("80바1234", VehicleType.TRUCK, at(9, 0));
        Receipt r = s.exitVehicle("80바1234", at(10, 0));
        check("TC-05 트럭 1시간 = 3,000 × 1.5 = 4,500원", 4500, r.getFee());
    }

    static void tc06_truckFeeRoundUpAndRate()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("80바1234", VehicleType.TRUCK, at(9, 0));
        Receipt r = s.exitVehicle("80바1234", at(9, 25));
        check("TC-06 트럭 25분 = 3단위 × 500 × 1.5 = 2,250원", 2250, r.getFee());
    }

    static void tc07_parkingFull()
    {
        ParkingService s = new ParkingServiceImpl();
        for (int i = 0; i < 10; i++)
        {
            s.parkVehicle("1" + i + "가000" + i, VehicleType.CAR, at(9, 0));
        }
        checkThrows("TC-07 10대 주차 후 11번째 입차는 만차",
                "만차", () -> s.parkVehicle("99가9999", VehicleType.CAR, at(9, 0)));
    }

    static void tc08_duplicateEntry()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("12가3456", VehicleType.CAR, at(9, 0));
        checkThrows("TC-08 주차 중인 차량번호로 다시 입차",
                "이미", () -> s.parkVehicle("12가3456", VehicleType.CAR, at(9, 10)));
    }

    static void tc09_exitNotParkedVehicle()
    {
        ParkingService s = new ParkingServiceImpl();
        checkThrows("TC-09 주차하지 않은 차량 출차",
                "주차되어 있지 않습니다", () -> s.exitVehicle("12가3456", at(10, 0)));
    }

    static void tc10_exitBeforeEntry()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("12가3456", VehicleType.CAR, at(10, 0));
        checkThrows("TC-10 출차 시각이 입차 시각보다 빠름",
                "출차 시각", () -> s.exitVehicle("12가3456", at(9, 0)));
    }

    static void tc11_revenueTotal()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("12가3456", VehicleType.CAR, at(9, 0));
        s.parkVehicle("80바1234", VehicleType.TRUCK, at(9, 0));
        s.exitVehicle("12가3456", at(10, 0));     // 3,000원
        s.exitVehicle("80바1234", at(10, 0));     // 4,500원
        check("TC-11 출차 대수 2대", 2, s.getExitCount());
        check("TC-11 총매출 7,500원", 7500, s.getTotalRevenue());
    }

    static void tc12_invalidPlate()
    {
        ParkingService s = new ParkingServiceImpl();
        checkThrows("TC-12 차량번호 형식 오류 (ABC123)",
                "형식", () -> s.parkVehicle("ABC123", VehicleType.CAR, at(9, 0)));
    }

    static void tc13_findByPlate()
    {
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("11가1111", VehicleType.CAR, at(9, 0));
        s.parkVehicle("80바1234", VehicleType.TRUCK, at(9, 30));
        ParkingTicket t = s.findByPlate("80바1234");
        check("TC-13 조회: 자리 번호", 2, t.getSpotNumber());
        check("TC-13 조회: 차종", VehicleType.TRUCK, t.getVehicleType());
        check("TC-13 조회: 입차 시각", at(9, 30), t.getEntryTime());
    }

    static void tc14_failedExitKeepsState()
    {
        // 출차가 실패하면 자리·매출이 바뀌면 안 된다 (계산 후 상태 변경 원칙)
        ParkingService s = new ParkingServiceImpl();
        s.parkVehicle("12가3456", VehicleType.CAR, at(10, 0));
        try
        {
            s.exitVehicle("12가3456", at(9, 0));   // 시각 역전 → 실패
        }
        catch (ParkingException e)
        {
            // 예상된 실패
        }
        check("TC-14 출차 실패 후에도 차량은 그대로 주차 중", 1, s.findByPlate("12가3456").getSpotNumber());
        check("TC-14 출차 실패 후 매출 변화 없음", 0, s.getTotalRevenue());
    }

    static void tc15_spotListIsReadOnly()
    {
        ParkingService s = new ParkingServiceImpl();
        List<SpotStatus> spots = s.getAllSpots();
        check("TC-15 자리 목록은 10개", 10, spots.size());
        boolean blocked = false;
        try
        {
            spots.clear();      // UI가 목록을 바꾸려 하면 막혀야 한다
        }
        catch (UnsupportedOperationException e)
        {
            blocked = true;
        }
        check("TC-15 자리 목록은 수정 불가 (읽기 전용)", true, blocked);
    }

    /* ===== 검사 도구 ===== */

    // 기대값과 실제값이 같은지 확인
    static void check(String name, Object expected, Object actual)
    {
        if (expected.equals(actual))
        {
            passed++;
            System.out.println("[PASS] " + name);
        }
        else
        {
            failed++;
            System.out.println("[FAIL] " + name + " → 기대: " + expected + ", 실제: " + actual);
        }
    }

    // 실행했을 때 ParkingException이 나고, 메시지에 특정 단어가 들어 있는지 확인
    static void checkThrows(String name, String messagePart, Runnable action)
    {
        try
        {
            action.run();
            failed++;
            System.out.println("[FAIL] " + name + " → 예외가 발생하지 않음");
        }
        catch (ParkingException e)
        {
            if (e.getMessage().contains(messagePart))
            {
                passed++;
                System.out.println("[PASS] " + name + " (메시지: " + e.getMessage() + ")");
            }
            else
            {
                failed++;
                System.out.println("[FAIL] " + name + " → 메시지가 다름: " + e.getMessage());
            }
        }
    }
}
