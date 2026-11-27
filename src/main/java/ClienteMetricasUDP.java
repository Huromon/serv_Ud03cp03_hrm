import javax.imageio.IIOException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeoutException;

public class ClienteMetricasUDP {
    static void main() {
        while (true) {
            try (DatagramSocket cliente = new DatagramSocket()) {

                BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
                InetAddress destino = InetAddress.getByName("localhost");
                byte[] buffer = new byte[1024];


                String linea;
                System.out.println("servidor: "+ destino);
                while ((linea = teclado.readLine()) != null) {
                    try {
                        cliente.setSoTimeout(3000);
                        byte[] datos = linea.getBytes();
                        DatagramPacket paqueteSalida = new DatagramPacket(datos, datos.length, destino, 7070);
                        cliente.send(paqueteSalida);
                        DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);

                        cliente.receive(respuesta);



                    String texto = new String(respuesta.getData(), 0, respuesta.getLength());
                    if(texto.equals("FIN")){
                        System.out.println("Desconectando");
                        cliente.send(paqueteSalida);
                        cliente.close();
                        System.exit(0);
                    }else {
                        System.out.println("Servidor: " + texto);
                    }
                    }catch (SocketTimeoutException e){
                        System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                    }

                }


            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }
}
