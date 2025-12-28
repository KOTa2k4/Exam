import RMI.ByteService;
import java.rmi.Naming;

public class Client1111 {
    public static void main(String[] args) {
        String studentCode = "B22DCCN472";
        String qCode = "hjIkWVxh";

        try {
            // ===== (1) Kết nối tới Registry và lấy đối tượng từ xa =====
            String url = "rmi://203.162.10.109/RMIByteService";
            ByteService service = (ByteService) Naming.lookup(url);
            System.out.println("Đã kết nối tới RMI server: " + url);

            // ===== (2) Triệu gọi requestData() để nhận dữ liệu nhị phân =====
            byte[] data = service.requestData(studentCode, qCode);
            if (data == null) {
                System.out.println("Không nhận được dữ liệu từ server.");
                return;
            }

            String original = new String(data, "ASCII");
            System.out.println("Dữ liệu nhận được: " + original);

            // ===== (3) Mã hóa Caesar shift =====
            int shift = data.length; // độ dịch bằng số ký tự trong mảng
            byte[] encoded = new byte[data.length];
            for (int i = 0; i < data.length; i++) {
                encoded[i] = (byte) (data[i] + shift); // dịch chuyển ký tự ASCII
            }

            String encodedStr = new String(encoded, "ASCII");
            System.out.println("Dữ liệu sau mã hóa Caesar: " + encodedStr);

            // ===== (4) Gửi dữ liệu đã mã hóa về server =====
            service.submitData(studentCode, qCode, encoded);
            System.out.println("Đã gửi dữ liệu mã hóa trở lại server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
