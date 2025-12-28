package RMI;

import java.rmi.Naming;

public class RMIClient {
    public static void main(String[] args) {
        String studentCode = "B15DCCN001";
        String qAlias = "RRYVkAT2";

        try {
            // 1️⃣ Kết nối đến RMI Server (đăng ký tên RMIObjectService)
            ObjectService service = (ObjectService) Naming.lookup("rmi://localhost/RMIObjectService");

            // 2️⃣ Nhận đối tượng ProductX từ server
            Object obj = service.requestObject(studentCode, qAlias);
            if (!(obj instanceof ProductX)) {
                System.out.println("Dữ liệu nhận không phải là ProductX!");
                return;
            }

            ProductX product = (ProductX) obj;
            System.out.println("Đối tượng nhận từ server:");
            System.out.println(product);

            // 3️⃣ Tính tổng các chữ số trong discountCode
            int sum = 0;
            for (char c : product.getDiscountCode().toCharArray()) {
                if (Character.isDigit(c))
                    sum += Character.getNumericValue(c);
            }
            product.setDiscount(sum);

            System.out.println("\nSau khi cập nhật discount:");
            System.out.println(product);

            // 4️⃣ Gửi lại đối tượng ProductX đã cập nhật lên server
            service.submitObject(studentCode, qAlias, product);

            System.out.println("\nĐã gửi đối tượng cập nhật về server thành công!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
