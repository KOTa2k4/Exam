package WebService.B21DCCN021;

import vn.medianews.*;
import java.util.*;

public class BinToDec {
    public static void main(String[] args) throws Exception {

        String msv = "B21DCCN021";
        String qCode = "YOUR_QCODE"; // đổi qCode đề thi

        // 1. Kết nối WebService
        DataService_Service service = new DataService_Service();
        DataService port = service.getDataServicePort();

        // 2. Nhận dữ liệu nhị phân từ server
        List<String> binList = port.getData(msv, qCode);
        System.out.println("Binary data: " + binList);

        // 3. Chuyển nhị phân -> thập phân
        List<Integer> ans = new ArrayList<>();
        for (String bin : binList) {
            int dec = Integer.parseInt(bin, 2);
            ans.add(dec);
        }

        System.out.println("Decimal result: " + ans);

        // 4. Gửi kết quả về server
        port.submitDataIntArray(msv, qCode, ans);
    }
}
