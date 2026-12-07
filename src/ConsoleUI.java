import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 * 콘솔 화면. 메뉴 출력, 입력 받기·검증, 결과 출력만 담당한다.
 * 주차 규칙은 모르고, ParkingService 인터페이스를 통해서만 Backend를 호출한다.
 */
public class ConsoleUI
{
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String PLATE_PATTERN = "\\d{2,3}[가-힣]\\d{4}";

    private final ParkingService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(ParkingService service)
    {
        this.service = service;
    }

    public void run()
    {
        while (true)
        {
            printMenu();
            String choice = scanner.nextLine().trim();

            try
            {
                switch (choice)
                {
                    case "1": handlePark();     break;
                    case "2": handleExit();     break;
                    case "3": handleFind();     break;
                    case "4": handleStatus();   break;
                    case "5": handleRevenue();  break;
                    case "0":
                        System.out.println("프로그램을 종료합니다.");
                        return;
                    default:
                        System.out.println("[오류] 0~5 사이의 번호를 입력하세요.");
                }
            }
            catch (ParkingException e)
            {
                // Backend가 보낸 메시지를 그대로 보여주고 메뉴로 돌아간다.
                System.out.println("[오류] " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu()
    {
        System.out.println("===== 주차장 관리 시스템 =====");
        System.out.println("1. 입차  2. 출차·정산  3. 차량 조회  4. 주차 현황  5. 매출 합계  0. 종료");
        System.out.print("선택: ");
    }

    /* ===== 메뉴별 처리 ===== */

    private void handlePark()
    {
        String plate = readPlate();
        VehicleType type = readVehicleType();
        LocalDateTime entryTime = readTime("입차 시각 (yyyy-MM-dd HH:mm): ");

        ParkingTicket ticket = service.parkVehicle(plate, type, entryTime);
        System.out.println("→ " + ticket.getPlateNumber() + " (" + ticket.getVehicleType().getDisplayName()
                + ") " + ticket.getSpotNumber() + "번 자리에 입차했습니다.");
    }

    private void handleExit()
    {
        String plate = readPlate();
        LocalDateTime exitTime = readTime("출차 시각 (yyyy-MM-dd HH:mm): ");

        Receipt r = service.exitVehicle(plate, exitTime);
        System.out.println("========== 영수증 ==========");
        System.out.println("차량번호  : " + r.getPlateNumber() + " (" + r.getVehicleType().getDisplayName() + ")");
        System.out.println("자리      : " + r.getSpotNumber() + "번");
        System.out.println("입차      : " + r.getEntryTime().format(TIME_FORMAT));
        System.out.println("출차      : " + r.getExitTime().format(TIME_FORMAT));
        System.out.println("주차 시간 : " + r.getParkedMinutes() + "분");
        System.out.println("요금      : " + String.format("%,d", r.getFee()) + "원");
        System.out.println("============================");
    }

    private void handleFind()
    {
        String plate = readPlate();

        ParkingTicket t = service.findByPlate(plate);
        System.out.println("→ " + t.getPlateNumber() + " (" + t.getVehicleType().getDisplayName() + ") "
                + t.getSpotNumber() + "번 자리, 입차 " + t.getEntryTime().format(TIME_FORMAT));
    }

    private void handleStatus()
    {
        List<SpotStatus> spots = service.getAllSpots();

        int used = 0;
        for (SpotStatus s : spots)
        {
            if (!s.isEmpty())
            {
                used++;
            }
        }

        System.out.println("===== 주차 현황 (사용 " + used + " / " + spots.size() + ") =====");
        for (SpotStatus s : spots)
        {
            if (s.isEmpty())
            {
                System.out.println("[" + s.getSpotNumber() + "] 비어 있음");
            }
            else
            {
                System.out.println("[" + s.getSpotNumber() + "] " + s.getPlateNumber()
                        + " (" + s.getVehicleType().getDisplayName() + ")");
            }
        }
    }

    private void handleRevenue()
    {
        System.out.println("출차 대수 : " + service.getExitCount() + "대");
        System.out.println("총매출    : " + String.format("%,d", service.getTotalRevenue()) + "원");
    }

    /* ===== 입력 받기 (형식이 맞을 때까지 다시 묻는다) ===== */

    private String readPlate()
    {
        while (true)
        {
            System.out.print("차량번호: ");
            String plate = scanner.nextLine().trim();
            if (plate.matches(PLATE_PATTERN))
            {
                return plate;
            }
            System.out.println("[오류] 차량번호 형식이 올바르지 않습니다. (예: 12가3456)");
        }
    }

    private VehicleType readVehicleType()
    {
        while (true)
        {
            System.out.print("차종 (1.승용차 2.트럭): ");
            String input = scanner.nextLine().trim();
            if (input.equals("1"))
            {
                return VehicleType.CAR;
            }
            if (input.equals("2"))
            {
                return VehicleType.TRUCK;
            }
            System.out.println("[오류] 1 또는 2를 입력하세요.");
        }
    }

    private LocalDateTime readTime(String prompt)
    {
        while (true)
        {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try
            {
                return LocalDateTime.parse(input, TIME_FORMAT);
            }
            catch (DateTimeParseException e)
            {
                System.out.println("[오류] 시각 형식이 올바르지 않습니다. (예: 2026-12-01 09:00)");
            }
        }
    }
}
