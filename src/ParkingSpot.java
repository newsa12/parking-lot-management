import java.time.LocalDateTime;

/**
 * 주차 자리 하나. 어떤 차량이 언제 들어왔는지 기억한다.
 * Backend 내부에서만 쓰며, UI에는 SpotStatus나 ParkingTicket으로 바꿔서 전달한다.
 */
public class ParkingSpot
{
    private final int number;           // 자리 번호 (1 ~ 10)
    private Vehicle vehicle;            // 주차 중인 차량 (비어 있으면 null)
    private LocalDateTime entryTime;    // 입차 시각 (비어 있으면 null)

    public ParkingSpot(int number)
    {
        this.number = number;
    }

    public boolean isEmpty()
    {
        return vehicle == null;
    }

    public void park(Vehicle v, LocalDateTime time)
    {
        this.vehicle = v;
        this.entryTime = time;
    }

    public void clear()
    {
        this.vehicle = null;
        this.entryTime = null;
    }

    public int getNumber()                { return number; }
    public Vehicle getVehicle()           { return vehicle; }
    public LocalDateTime getEntryTime()   { return entryTime; }
}
