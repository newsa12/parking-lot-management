/**
 * 프로그램 시작점. 필요한 객체를 만들고 연결한 뒤 화면을 실행한다.
 */
public class Main
{
    public static void main(String[] args)
    {
        // 개발 초기에는 StubParkingService, Backend 완성 후에는 ParkingServiceImpl을 연결한다.
        ParkingService service = new ParkingServiceImpl();
        new ConsoleUI(service).run();
    }
}
