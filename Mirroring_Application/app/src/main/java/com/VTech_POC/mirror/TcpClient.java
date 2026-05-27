package org.qtproject.example;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class TcpClient {
    private Socket socket;
    private DataOutputStream out;

    public TcpClient(String ip, int port) throws IOException {
        socket = new Socket(ip, port);
        out = new DataOutputStream(socket.getOutputStream());
    }

    public synchronized void sendFrame(byte[] data) throws IOException {
        out.writeInt(data.length);
        out.write(data);
        out.flush();
    }
}
