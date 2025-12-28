
import client.DataService;
import client.DataServiceService;

import java.util.*;

public class WSClient {
    public static void main(String[] args) {
        String studentCode = "B21DCCN123";  // thay bằng mã SV
        String qCode = "Dby4S4qp";          // mã câu hỏi

        try {
            // a. Tạo service stub từ WSDL
            DataServiceService service = new DataServiceService();
            DataService port = service.getDataServicePort();

            // Gọi getData -> List<Integer>
            List<Integer> numbers = port.getData(studentCode, qCode);
            System.out.println("Nhận mảng từ server: " + numbers);

            // b. Đếm tần suất xuất hiện
            Map<Integer, Integer> freqMap = new LinkedHashMap<>();
            for (Integer num : numbers) {
                freqMap.put(num, freqMap.getOrDefault(num, 0) + 1);
            }

            // Tạo list chuỗi "value, count"
            List<String> result = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entry : freqMap.entrySet()) {
                result.add(entry.getKey() + ", " + entry.getValue());
            }

            System.out.println("Kết quả tần suất: " + result);

            // c. Gửi kết quả về server
            port.submitDataStringArray(studentCode, qCode, result);
            System.out.println("Đã gửi kết quả về server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
