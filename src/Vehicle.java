public class Vehicle
{
    private int weight;
    private String plateNumber;     // [추가] 주차장에서 차량을 구분하는 차량번호

    public Vehicle()
    {
        weight = 0;
    }

    public Vehicle(int w)
    {
        weight = w;
    }

    // [추가] 차량번호를 지정해 만드는 생성자
    public Vehicle(String plateNumber)
    {
        this.plateNumber = plateNumber;
        weight = 0;
    }

    public void goForward(int speed)
    {
        System.out.println("Going forward at the speed of " + speed + "km/h");
    }
    
    public int getWeight()
    {
        return weight;
    }

    public void setWeight(int updateWeight)
    {
        weight = updateWeight;
    }

    // [추가] 차량번호 조회. 차량번호는 바뀌면 안 되므로 setter는 두지 않는다.
    public String getPlateNumber()
    {
        return plateNumber;
    }

    // [추가] 주차 요금 계수. 기본값 1.0이며 차종별로 자식 클래스가 오버라이드한다.
    public double getFeeRate()
    {
        return 1.0;
    }

    // [추가] 차종. 일반 Vehicle은 주차장 차종이 정해지지 않았으므로 null.
    //        실제로 주차되는 Car, Truck이 각자 오버라이드한다.
    public VehicleType getType()
    {
        return null;
    }

    public static void main(String[] args)
    {
        Vehicle testVehicle = new Vehicle(1000);
        testVehicle.goForward(50);
    }
}
