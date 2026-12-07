/**
 * 자리 하나의 상태. 주차 현황 화면에 쓰는 읽기 전용 객체.
 * 빈 자리는 plateNumber와 vehicleType이 null이다.
 */
public class SpotStatus
{
    private final int spotNumber;
    private final String plateNumber;
    private final VehicleType vehicleType;

    public SpotStatus(int spotNumber, String plateNumber, VehicleType vehicleType)
    {
        this.spotNumber = spotNumber;
        this.plateNumber = plateNumber;
        this.vehicleType = vehicleType;
    }

    public int getSpotNumber()            { return spotNumber; }
    public String getPlateNumber()        { return plateNumber; }
    public VehicleType getVehicleType()   { return vehicleType; }

    public boolean isEmpty()
    {
        return plateNumber == null;
    }
}
