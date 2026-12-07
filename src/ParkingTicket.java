import java.time.LocalDateTime;

/**
 * 입차 결과(주차권). Backend가 만들어 UI에 돌려주는 읽기 전용 객체.
 * 필드가 모두 final이고 setter가 없으므로, UI는 값을 읽기만 할 수 있다.
 */
public class ParkingTicket
{
    private final int spotNumber;
    private final String plateNumber;
    private final VehicleType vehicleType;
    private final LocalDateTime entryTime;

    public ParkingTicket(int spotNumber, String plateNumber,
                         VehicleType vehicleType, LocalDateTime entryTime)
    {
        this.spotNumber = spotNumber;
        this.plateNumber = plateNumber;
        this.vehicleType = vehicleType;
        this.entryTime = entryTime;
    }

    public int getSpotNumber()            { return spotNumber; }
    public String getPlateNumber()        { return plateNumber; }
    public VehicleType getVehicleType()   { return vehicleType; }
    public LocalDateTime getEntryTime()   { return entryTime; }
}
