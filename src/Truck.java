public class Truck extends Car
{
    private int load;

    public Truck()
    {
        load = 0;
    }

    public Truck(int l)
    {
        load = l;
    }

    // [추가] 차량번호를 지정해 만드는 생성자 (주차장 입차용)
    public Truck(String plateNumber)
    {
        super(plateNumber);
        load = 0;
    }

    public void takeLoad(int cargoWeight)
    {
        load = cargoWeight;
    }

    public void goForward(int speed)
    {
        super.goForward(speed);
        System.out.println("With cargo load: " + getLoad() + "kg");
    }

    // [추가] 트럭 차종
    @Override
    public VehicleType getType()
    {
        return VehicleType.TRUCK;
    }

    // [추가] 트럭은 승용차보다 요금 1.5배
    @Override
    public double getFeeRate()
    {
        return 1.5;
    }

    public int getLoad()
    {
        return load;
    }
    
    public void setLoad(int updateLoad)
    {
        load = updateLoad;
    }

    public static void main(String[] args)
    {
        Truck t = new Truck();
        t.putPeople(2);
        t.takeLoad(2000);
        t.goForward(80);
    }
}
