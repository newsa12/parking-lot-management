/**
 * 주차장에서 다루는 차종.
 * UI가 사용자 입력(1, 2)을 이 값으로 바꿔 ParkingService에 넘긴다.
 */
public enum VehicleType
{
    CAR("승용차"),
    TRUCK("트럭");

    private final String displayName;   // 화면에 보여줄 한글 이름

    VehicleType(String displayName)
    {
        this.displayName = displayName;
    }

    public String getDisplayName()
    {
        return displayName;
    }
}
