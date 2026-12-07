/**
 * 주차장 처리 중 발생하는 모든 오류를 전달하는 예외.
 * 만차, 중복 입차 등은 예외 종류가 아니라 메시지로 구분한다.
 * 메시지는 사용자에게 그대로 보여줄 수 있는 문장이어야 한다.
 */
public class ParkingException extends RuntimeException
{
    public ParkingException(String message)
    {
        super(message);
    }
}
