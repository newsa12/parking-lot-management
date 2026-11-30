import java.util.Scanner;

public class ConsoleUI
{
    private Scanner scan;

    public ConsoleUI()
    {
        scan = new Scanner(System.in);
    }

    /* 메인 루프: 0을 입력할 때까지 메뉴를 반복해서 보여준다 */
    public void run()
    {
        String choice = "";

        while (!choice.equals("0"))
        {
            printMainMenu();
            System.out.print("선택 > ");
            choice = scan.next();

            if (choice.equals("1"))
            {
                handleEntry();
            }
            else if (choice.equals("2"))
            {
                handleExit();
            }
            else if (choice.equals("3"))
            {
                handleSearch();
            }
            else if (choice.equals("4"))
            {
                printFloorMap();
            }
            else if (choice.equals("5"))
            {
                handleMembership();
            }
            else if (choice.equals("6"))
            {
                printReport();
            }
            else if (choice.equals("7"))
            {
                handleSave();
            }
            else if (choice.equals("0"))
            {
                System.out.println("프로그램을 종료합니다.");
            }
            else
            {
                System.out.println("없는 메뉴입니다. 다시 입력하세요.");
            }
        }
    }

    private void printMainMenu()
    {
        System.out.println();
        System.out.println("========== 주차장 관리 시스템 ==========");
        System.out.println(" 1. 입차         2. 출차/정산   3. 차량 조회");
        System.out.println(" 4. 주차 현황    5. 정기권 관리 6. 매출 리포트");
        System.out.println(" 7. 저장         0. 종료");
        System.out.println("========================================");
    }

    /* ---- 아래는 아직 빈 화면. 기능을 붙일 때 하나씩 채운다 ---- */

    private void handleEntry()
    {
        System.out.println("[입차] 준비 중입니다.");
    }

    private void handleExit()
    {
        System.out.println("[출차/정산] 준비 중입니다.");
    }

    private void handleSearch()
    {
        System.out.println("[차량 조회] 준비 중입니다.");
    }

    private void printFloorMap()
    {
        System.out.println("[주차 현황] 준비 중입니다.");
    }

    private void handleMembership()
    {
        System.out.println("[정기권 관리] 준비 중입니다.");
    }

    private void printReport()
    {
        System.out.println("[매출 리포트] 준비 중입니다.");
    }

    private void handleSave()
    {
        System.out.println("[저장] 준비 중입니다.");
    }
}
