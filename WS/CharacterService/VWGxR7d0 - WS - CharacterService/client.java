import client.CharacterService;
import client.CharacterServiceService;

import java.util.*;

public class WSClientCharacter {
    public static void main(String[] args) {
        String studentCode = "B21DCCN123"; // thay bằng mã sinh viên
        String qCode = "VWGxR7d0";         // mã câu hỏi

        try {
            // a. Tạo service stub
            CharacterServiceService service = new CharacterServiceService();
            CharacterService port = service.getCharacterServicePort();

            // Gọi requestCharacter
            List<Integer> chars = port.requestCharacter(studentCode, qCode);
            System.out.println("Nhận từ server (ASCII): " + chars);

            if (chars == null || chars.isEmpty()) {
                System.out.println("Danh sách rỗng, thoát.");
                return;
            }

            // b. Tính số lần xoay vòng = ASCII của phần tử đầu tiên
            int k = chars.get(0);
            int n = chars.size();
            k = k % n; // xoay k lần, nhưng chỉ cần k mod n

            // Xoay vòng phải k lần
            List<Integer> rotated = new ArrayList<>(Collections.nCopies(n, 0));
            for (int i = 0; i < n; i++) {
                rotated.set((i + k) % n, chars.get(i));
            }

            System.out.println("Kết quả sau khi xoay: " + rotated);

            // c. Gửi kết quả về server
            port.submitCharacterCharArray(studentCode, qCode, rotated);
            System.out.println("Đã gửi kết quả về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
