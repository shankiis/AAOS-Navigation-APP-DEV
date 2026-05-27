package com.example.mirrorimage_sender;




import java.io.DataOutputStream;
import java.net.Socket;
import java.util.concurrent.LinkedBlockingQueue;
import android.util.Log;
import java.util.concurrent.TimeUnit;


public class TcpSender extends Thread {


    private final int port;
    private Socket socket;
    //    private OutputStream out;
    private volatile boolean running = true;
    private final String host;
    private DataOutputStream out;
    private final LinkedBlockingQueue<byte[]> queue = new LinkedBlockingQueue<>();
    public TcpSender(String host, int port) {
        this.host = host;
        this.port = port;
    }


    public void sendFrame(byte[] jpeg) {
        Log.d("TcpSender", "Frame queued");
        queue.offer(jpeg);
    }




    @Override
    public void run() {
        Log.e("TcpSender", "run() entered");


        try {
            socket = new Socket(host, port);
            Log.d("TcpSender", "Socket connecting to " + host + ":" + port);
            out = new DataOutputStream(socket.getOutputStream());


            Log.d("TcpSender", "Socket connected to " + host + ":" + port);
            while (running) {
                Log.d("TcpSender", "inside the ruuning loop");
//                byte[] frame = queue.take();
                byte[] frame = queue.poll(2, TimeUnit.SECONDS);
                if (frame == null) {
                    Log.e("TcpSender", "No frame received from queue");
                    continue;
                }
                out.writeInt(frame.length);
                out.write(frame);
                out.flush();




                Log.d("TcpSender", "Sent frame: " + frame.length + " bytes");
            }




        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void stopSender() {
        running = false;
        interrupt();
    }
}





