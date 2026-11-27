import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.time.LocalDate;

public class ServidorMetricasUDP {

    static void main() {
    Boolean fin = false;
       try( DatagramSocket servidor = new DatagramSocket(7070)){
           byte[] buffer =new byte[1024];
           while(true) {
               DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
               servidor.receive(peticion);
               String mensaje = new String(peticion.getData(),0, peticion.getLength());
               System.out.println("peticion recibida de "+peticion.getAddress() +" -> "+mensaje);
               String respuesta;
               switch (mensaje){
                   case "TIME": respuesta= LocalDate.now().toString(); break;
                   case "RAM" : respuesta= "memoria libre: "+ Runtime.getRuntime().freeMemory() + ", memoria instalada: "+(Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory())+", memoria total: "+ Runtime.getRuntime().totalMemory(); break;
                   case "PING": respuesta = "PONG"; break;
                   case "FIN":  respuesta="FIN";fin=true ;break;
                   default: respuesta = "Error: comando no reconocido";
               }

               byte[] resBytes = respuesta.getBytes();
               DatagramPacket respuestaPacket = new DatagramPacket(
                 resBytes,resBytes.length,peticion.getAddress(),peticion.getPort()
               );
               servidor.send(respuestaPacket);
               if (fin){
                   servidor.receive(peticion);
                   System.out.println("servidor desconectandose");
                    servidor.close();
                   System.exit(0);
               }

           }

       }catch (Exception e) {

       }
    }
}
