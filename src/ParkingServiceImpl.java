import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ParkingService의 실제 구현.
 * 주차장은 자리 10개짜리 배열 하나(1열)로 관리한다.
 */
public class ParkingServiceImpl implements ParkingService
{
    private static final int SPOT_COUNT = 10;
    private static final int FEE_PER_UNIT = 500;       // 10분당 요금
    private static final int MINUTES_PER_UNIT = 10;
    private static final String PLATE_PATTERN = "\\d{2,3}[가-힣]\\d{4}";

    private final ParkingSpot[] spots = new ParkingSpot[SPOT_COUNT];
    private int exitCount = 0;
    private int totalRevenue = 0;

    public ParkingServiceImpl()
    {
        // 자리 번호는 사람이 읽기 쉽게 1부터 시작한다. (배열 인덱스는 0부터)
        for (int i = 0; i < SPOT_COUNT; i++)
        {
            spots[i] = new ParkingSpot(i + 1);
        }
    }

    @Override
    public ParkingTicket parkVehicle(String plateNumber, VehicleType type, LocalDateTime entryTime)
    {
        validatePlate(plateNumber);

        ParkingSpot existing = findSpotByPlate(plateNumber);
        if (existing != null)
        {
            throw new ParkingException(plateNumber + " 차량은 이미 "
                    + existing.getNumber() + "번 자리에 주차 중입니다.");
        }

        ParkingSpot emptySpot = findFirstEmptySpot();
        if (emptySpot == null)
        {
            throw new ParkingException("만차입니다.");
        }

        Vehicle vehicle = createVehicle(type, plateNumber);
        emptySpot.park(vehicle, entryTime);

        return toTicket(emptySpot);
    }

    @Override
    public Receipt exitVehicle(String plateNumber, LocalDateTime exitTime)
    {
        ParkingSpot spot = findParkedSpot(plateNumber);
        Vehicle vehicle = spot.getVehicle();
        LocalDateTime entryTime = spot.getEntryTime();

        if (exitTime.isBefore(entryTime))
        {
            throw new ParkingException("출차 시각이 입차 시각보다 빠릅니다.");
        }

        // 1) 계산을 먼저 모두 끝낸다.
        long minutes = Duration.between(entryTime, exitTime).toMinutes();
        int fee = calculateFee(vehicle, minutes);
        Receipt receipt = new Receipt(spot.getNumber(), plateNumber, vehicle.getType(),
                entryTime, exitTime, minutes, fee);

        // 2) 계산이 성공한 뒤에만 상태를 바꾼다. (중간에 예외가 나면 상태는 그대로)
        spot.clear();
        exitCount++;
        totalRevenue += fee;

        return receipt;
    }

    @Override
    public ParkingTicket findByPlate(String plateNumber)
    {
        return toTicket(findParkedSpot(plateNumber));
    }

    @Override
    public List<SpotStatus> getAllSpots()
    {
        List<SpotStatus> result = new ArrayList<>();
        for (ParkingSpot spot : spots)
        {
            if (spot.isEmpty())
            {
                result.add(new SpotStatus(spot.getNumber(), null, null));
            }
            else
            {
                Vehicle v = spot.getVehicle();
                result.add(new SpotStatus(spot.getNumber(), v.getPlateNumber(), v.getType()));
            }
        }
        // UI가 받은 목록을 수정하지 못하도록 읽기 전용으로 감싼다.
        return Collections.unmodifiableList(result);
    }

    @Override
    public int getExitCount()
    {
        return exitCount;
    }

    @Override
    public int getTotalRevenue()
    {
        return totalRevenue;
    }

    /* ===== 내부에서만 쓰는 보조 메서드 ===== */

    // 요금 = 10분 단위(올림) × 500원 × 차종 요금 계수
    private int calculateFee(Vehicle vehicle, long minutes)
    {
        long units = (minutes + MINUTES_PER_UNIT - 1) / MINUTES_PER_UNIT;   // 올림 나눗셈
        return (int) (units * FEE_PER_UNIT * vehicle.getFeeRate());        // 다형성: Car 1.0, Truck 1.5
    }

    // 차종 값(enum)을 실제 차량 객체로 바꾸는 유일한 곳
    private Vehicle createVehicle(VehicleType type, String plateNumber)
    {
        switch (type)
        {
            case TRUCK:
                return new Truck(plateNumber);
            case CAR:
            default:
                return new Car(plateNumber);
        }
    }

    private ParkingSpot findSpotByPlate(String plateNumber)
    {
        for (ParkingSpot spot : spots)
        {
            if (!spot.isEmpty() && spot.getVehicle().getPlateNumber().equals(plateNumber))
            {
                return spot;
            }
        }
        return null;
    }

    // 주차 중인 차량의 자리를 찾고, 없으면 예외를 던진다.
    private ParkingSpot findParkedSpot(String plateNumber)
    {
        ParkingSpot spot = findSpotByPlate(plateNumber);
        if (spot == null)
        {
            throw new ParkingException(plateNumber + " 차량은 주차되어 있지 않습니다.");
        }
        return spot;
    }

    private ParkingSpot findFirstEmptySpot()
    {
        for (ParkingSpot spot : spots)
        {
            if (spot.isEmpty())
            {
                return spot;
            }
        }
        return null;
    }

    private void validatePlate(String plateNumber)
    {
        if (plateNumber == null || !plateNumber.matches(PLATE_PATTERN))
        {
            throw new ParkingException("차량번호 형식이 올바르지 않습니다. (예: 12가3456)");
        }
    }

    private ParkingTicket toTicket(ParkingSpot spot)
    {
        Vehicle v = spot.getVehicle();
        return new ParkingTicket(spot.getNumber(), v.getPlateNumber(), v.getType(), spot.getEntryTime());
    }
}
