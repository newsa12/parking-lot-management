import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 개발 초기용 임시 구현.
 * Backend가 완성되기 전에 UI 화면을 먼저 만들고 확인하기 위해, 항상 정해진 값을 돌려준다.
 */
public class StubParkingService implements ParkingService
{
    @Override
    public ParkingTicket parkVehicle(String plateNumber, VehicleType type, LocalDateTime entryTime)
    {
        return new ParkingTicket(1, plateNumber, type, entryTime);
    }

    @Override
    public Receipt exitVehicle(String plateNumber, LocalDateTime exitTime)
    {
        LocalDateTime entryTime = exitTime.minusMinutes(60);
        return new Receipt(1, plateNumber, VehicleType.CAR, entryTime, exitTime, 60, 3000);
    }

    @Override
    public ParkingTicket findByPlate(String plateNumber)
    {
        return new ParkingTicket(1, plateNumber, VehicleType.CAR,
                LocalDateTime.of(2026, 12, 1, 9, 0));
    }

    @Override
    public List<SpotStatus> getAllSpots()
    {
        List<SpotStatus> spots = new ArrayList<>();
        spots.add(new SpotStatus(1, "12가3456", VehicleType.CAR));
        spots.add(new SpotStatus(2, "80바1234", VehicleType.TRUCK));
        for (int i = 3; i <= 10; i++)
        {
            spots.add(new SpotStatus(i, null, null));
        }
        return spots;
    }

    @Override
    public int getExitCount()
    {
        return 0;
    }

    @Override
    public int getTotalRevenue()
    {
        return 0;
    }
}
