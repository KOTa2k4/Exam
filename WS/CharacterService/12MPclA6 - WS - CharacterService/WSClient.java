package WSClient;

import javax.xml.namespace.QName;
import javax.xml.ws.Service;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class WSClient {
    public static void main(String[] args) {
        String studentCode = "B22DCCN472";
        String qCode = "12MPclA6";

        try {
            // 1️⃣ Khai báo URL của WSDL
            URL wsdlUrl = new URL("http://<Exam_IP>:8080/JNPWS/CharacterService?wsdl");

            // 2️⃣ Tạo QName (targetNamespace, serviceName)
            QName qname = new QName("http://RMI/", "CharacterService");

            // 3️⃣ Tạo service và lấy port (proxy đối tượng)
            Service service = Service.create(wsdlUrl, qname);
            CharacterService characterService = service.getPort(CharacterService.class);

            // 4️⃣ Gọi hàm requestString để lấy dữ liệu từ server
            String input = characterService.requestString(studentCode, qCode);
            System.out.println("Chuỗi nhận từ server: " + input);

            // 5️⃣ Chuẩn hóa chuỗi: tách theo khoảng trắng hoặc dấu gạch dưới
            String[] words = input.trim().split("[ _]+");

            // 6️⃣ Tạo ba định dạng khác nhau
            String pascalCase = toPascalCase(words);
            String camelCase = toCamelCase(words);
            String snakeCase = toSnakeCase(words);

            System.out.println("PascalCase: " + pascalCase);
            System.out.println("camelCase: " + camelCase);
            System.out.println("snake_case: " + snakeCase);

            // 7️⃣ Tạo danh sách kết quả
            List<String> data = new ArrayList<>();
            data.add(pascalCase);
            data.add(camelCase);
            data.add(snakeCase);

            // 8️⃣ Gửi danh sách kết quả lên server
            characterService.submitCharacterStringArray(studentCode, qCode, data);
            System.out.println("Đã gửi mảng kết quả thành công lên server!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====== HÀM CHUYỂN ĐỔI CHUỖI ======
    private static String toPascalCase(String[] words) {
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty())
                continue;
            sb.append(Character.toUpperCase(w.charAt(0)))
                    .append(w.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    private static String toCamelCase(String[] words) {
        if (words.length == 0)
            return "";
        StringBuilder sb = new StringBuilder(words[0].toLowerCase());
        for (int i = 1; i < words.length; i++) {
            String w = words[i];
            if (w.isEmpty())
                continue;
            sb.append(Character.toUpperCase(w.charAt(0)))
                    .append(w.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    private static String toSnakeCase(String[] words) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (i > 0)
                sb.append('_');
            sb.append(words[i].toLowerCase());
        }
        return sb.toString();
    }
}
