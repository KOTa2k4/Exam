package RMI;

import java.rmi.Naming;

public class RMIClient {
    public static void main(String[] args) {
        // Thông tin sinh viên và mã câu hỏi
        String studentCode = "B15DCCN999"; // thay bằng mã của bạn
        String qCode = "2u1uQLwU";

        try {
            // 1. Kết nối tới Registry Server
            CharacterService service = (CharacterService) Naming.lookup("rmi://localhost/RMICharacterService");

            // 2. Gọi requestCharacter để nhận chuỗi đầu vào
            String input = service.requestCharacter(studentCode, qCode);
            System.out.println("Chuỗi nhận từ server: " + input);

            // 3. Xử lý: đếm tần suất ký tự theo thứ tự xuất hiện
            String result = encodeFrequency(input);
            System.out.println("Chuỗi kết quả: " + result);

            // 4. Gửi chuỗi kết quả lên server
            service.submitCharacter(studentCode, qCode, result);

            System.out.println("Đã gửi kết quả lên server. Hoàn tất!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm đếm tần suất ký tự theo thứ tự xuất hiện
    private static String encodeFrequency(String input) {
        if (input == null || input.isEmpty())
            return "";

        StringBuilder result = new StringBuilder();
        boolean[] visited = new boolean[256]; // theo mã ASCII

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (!visited[c]) {
                int count = 0;
                for (int j = 0; j < input.length(); j++) {
                    if (input.charAt(j) == c)
                        count++;
                }
                result.append(c).append(count);
                visited[c] = true;
            }
        }
        return result.toString();
    }
}
