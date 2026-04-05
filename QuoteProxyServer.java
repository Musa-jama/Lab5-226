import java.net.*;
import java.util.Scanner;
import java.net.URL;

public class QuoteProxyServerSimple {
    public static void main(String[] args) throws Exception {
        DatagramSocket socket = new DatagramSocket(5000);
        byte[] buffer = new byte[4096];

        System.out.println("Quote Proxy Server listening on port 5000...");

        while (true) {
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            socket.receive(packet);

            String received = new String(packet.getData(), 0, packet.getLength());
            System.out.println("Received: " + received);

            // Fetch quote from API
            Scanner s = new Scanner(new URL("http://api.quotable.io/random?tags=technology").openStream());
            String webData = s.useDelimiter("\\A").next();
            s.close();

            System.out.println("Quote fetched, sending to client...");

            // Send the quote back
            byte[] quoteData = webData.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(
                quoteData, quoteData.length, 
                packet.getAddress(), packet.getPort()
            );
            socket.send(sendPacket);
        }
    }
}