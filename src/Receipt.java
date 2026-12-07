import java.time.LocalDateTime;

/**
 * 출차 결과(영수증). Backend가 만들어 UI에 돌려주는 읽기 전용 객체.
 */
public class Receipt
{
    private final int spotNumber;
    private final String plateNumber;
    private final VehicleType vehicleType;
    private final LocalDateTime entryTime;
    private final LocalDateTime exitTime;
    private final long parkedMinutes;
    private final int fee;

    public Receipt(int spotNumber, String plateNumber, VehicleType vehicleType,
                   LocalDateTime entryTime, LocalDateTime exitTime,
                   long parkedMinutes, int fee)
    {
        this.spotNumber = spotNumber;
        this.plateNumber = plateNumber;
        this.vehicleType = vehicleType;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.parkedMinutes = parkedMinutes;
        this.fee = fee;
    }

    public int getSpotNumber()            { return spotNumber; }
    public String getPlateNumber()        { return plateNumber; }
    public VehicleType getVehicleType()   { return vehicleType; }
    public LocalDateTime getEntryTime()   { return entryTime; }
    public LocalDateTime getExitTime()    { return exitTime; }
    public long getParkedMinutes()        { return parkedMinutes; }
    public int getFee()                   { return fee; }
}
