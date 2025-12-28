import TCP.Address;
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 2209;

        try (Socket socket = new Socket(host, port)) {
            socket.setSoTimeout(5000); // 5s max per request

            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());

            // a. Send "studentCode;qCode"
            String studentCode = "B15DCCN999"; // replace with your code
            String qCode = "DMjKfDQ1";
            String request = studentCode + ";" + qCode;

            oos.writeObject(request);
            oos.flush();

            // b. Receive Address object from server
            Address addr = (Address) ois.readObject();
            System.out.println("Received from server: " + addr);

            // Normalize fields
            addr.setAddressLine(normalizeAddressLine(addr.getAddressLine()));
            addr.setPostalCode(normalizePostalCode(addr.getPostalCode()));

            System.out.println("After normalization: " + addr);

            // c. Send back normalized object
            oos.writeObject(addr);
            oos.flush();

            System.out.println("Normalized Address sent back to server.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Capitalize first letter of each word, remove special chars & extra spaces
    private static String normalizeAddressLine(String raw) {
        if (raw == null)
            return null;
        // Keep letters, digits and spaces only
        String cleaned = raw.replaceAll("[^a-zA-Z0-9\\s]", " ").replaceAll("\\s+", " ").trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        for (String word : cleaned.split(" ")) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }

    // Keep only digits and hyphen
    private static String normalizePostalCode(String raw) {
        if (raw == null)
            return null;
        return raw.replaceAll("[^0-9-]", "");
    }
}
