
package RMI;

import java.rmi.Naming;
import java.util.Base64;

public class RMIClient {
    public static void main(String[] args) {
        String studentCode = "B23DCCN007";   // thay mã sinh viên của bạn
        String qCode = "Me8XEcIW";           // mã câu hỏi

        try {
            // a. Kết nối tới RMI server và lookup đối tượng
            CharacterService service = (CharacterService) Naming.lookup("rmi://localhost:1099/RMICharacterService");

            // Gọi requestCharacter để nhận chuỗi
            String input = service.requestCharacter(studentCode, qCode);
            System.out.println("Nhận từ server: " + input);

            // b. Mã hóa Base64 chuỗi nhận được
            String encoded = Base64.getEncoder().encodeToString(input.getBytes());
            System.out.println("Chuỗi mã hóa Base64: " + encoded);

            // c. Gửi lại chuỗi đã mã hóa về server
            service.submitCharacter(studentCode, qCode, encoded);
            System.out.println("Đã gửi chuỗi đã mã hóa trở lại server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

