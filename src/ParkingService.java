import java.time.LocalDateTime;
import java.util.List;

/**
 * Frontend(UI)와 Backend(주차 로직) 사이의 약속.
 * UI는 이 인터페이스의 메서드만 호출하고, Backend는 이 인터페이스를 구현한다.
 * 실패하면 반환값 대신 ParkingException을 던진다.
 */
public interface ParkingService
{
    /** 입차: 1번 자리부터 확인해 첫 번째 빈 자리에 배정하고 주차권을 돌려준다. */
    ParkingTicket parkVehicle(String plateNumber, VehicleType type, LocalDateTime entryTime);

    /** 출차: 요금을 계산하고 자리를 비운 뒤 영수증을 돌려준다. */
    Receipt exitVehicle(String plateNumber, LocalDateTime exitTime);

    /** 차량 조회: 주차 중인 차량의 주차권 정보를 돌려준다. */
    ParkingTicket findByPlate(String plateNumber);

    /** 1번 자리부터 순서대로 모든 자리의 상태를 돌려준다. */
    List<SpotStatus> getAllSpots();

    /** 지금까지 출차한 차량 수 */
    int getExitCount();

    /** 지금까지 받은 요금 합계 */
    int getTotalRevenue();
}
