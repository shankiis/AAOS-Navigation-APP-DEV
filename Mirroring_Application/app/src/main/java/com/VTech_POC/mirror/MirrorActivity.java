package com.VTech_POC.mirror;

//package com.VTech_POC.mirror;

import android.app.Activity;
import android.content.Intent;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Surface;

import java.io.OutputStream;
import java.net.Socket;
import java.nio.ByteBuffer;

public class MirrorActivity extends Activity {

    private static final int REQ_CAPTURE = 1001;

    private MediaProjection projection;
    private ImageReader imageReader;
    private Socket socket;
    private OutputStream output;
    // public void onQtTouch(float x, float y) {
    //     Log.d("Mirror", "Touch received: " + x + "," + y);
    // }
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        MediaProjectionManager mpm =
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        startActivityForResult(mpm.createScreenCaptureIntent(), REQ_CAPTURE);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == REQ_CAPTURE && res == RESULT_OK) {
            MediaProjectionManager mpm =
                    (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);

            projection = mpm.getMediaProjection(res, data);
            startCapture();
        }
    }

    private void startCapture() {
        int width = 720;
        int height = 1280;
        int dpi = getResources().getDisplayMetrics().densityDpi;

        imageReader = ImageReader.newInstance(
                width, height,
                android.graphics.PixelFormat.RGBA_8888, 2);

        projection.createVirtualDisplay(
                "Mirror",
                width, height, dpi,
                0,
                imageReader.getSurface(),
                null,
                null
        );

        new Thread(this::connectAndStream).start();
    }

    private void connectAndStream() {
        try {
            socket = new Socket("10.0.2.2", 6000); // Emulator → Host
            output = socket.getOutputStream();

            while (true) {
                Image image = imageReader.acquireLatestImage();
                if (image == null) continue;

                Image.Plane plane = image.getPlanes()[0];
                ByteBuffer buf = plane.getBuffer();

                int size = buf.remaining();
                output.write(intToBytes(size));
                output.write(buf.array(), 0, size);
                output.flush();

                image.close();
            }
        } catch (Exception e) {
            Log.e("Mirror", "Stream error", e);
        }
    }

    private byte[] intToBytes(int v) {
        return new byte[] {
            (byte)(v >> 24),
            (byte)(v >> 16),
            (byte)(v >> 8),
            (byte)(v)
        };
    }
}
