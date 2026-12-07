public class Car extends Vehicle
{
    private int occupied;

    public Car()
    {
        occupied = 0;
    }

    public Car(int numberOfPeople)
    {
        occupied = numberOfPeople;
    }

    // [추가] 차량번호를 지정해 만드는 생성자 (주차장 입차용)
    public Car(String plateNumber)
    {
        super(plateNumber);
        occupied = 0;
    }

    public void putPeople(int numberOfPeople)
    {
        setOccupied(numberOfPeople);
    }

    public void goForward(int speed)
    {
        super.goForward(speed);
        System.out.println("With " + getOccupied() + " people inside");
    }

    // [추가] 승용차 차종. 요금 계수는 Vehicle의 기본값 1.0을 그대로 쓴다.
    @Override
    public VehicleType getType()
    {
        return VehicleType.CAR;
    }

    public int getOccupied()
    {
        return occupied;
    }

    public void setOccupied(int updateOccupied)
    {
        occupied = updateOccupied;
    }

    public static void main(String[] args)
    {
        Car c = new Car();
        c.putPeople(4);
        c.goForward(100);
    }
}
