
package com.example.mirrorimage_sender;




import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.graphics.PixelFormat;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;




public class MediaProjectionService extends Service {




    private static final String TAG = "MirrorService";
    private static final String CHANNEL_ID = "mirror_channel";




    private MediaProjection mediaProjection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;
    private TcpSender tcpSender;
    private long lastSent = 0;


    private boolean running = false;




    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(1, createNotification());
        Log.d(TAG, "Service created");
    }






    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {


        if (running) {
            Log.w(TAG, "Service already running");
            return START_STICKY;
        }
        running = true;


        String ip = intent.getStringExtra("ip");
        int port = intent.getIntExtra("port", 5000);


        MediaProjectionManager mpm =
                (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);


        int resultCode = intent.getIntExtra("resultCode", Activity.RESULT_CANCELED);
        Intent data = intent.getParcelableExtra("data");


        mediaProjection = mpm.getMediaProjection(resultCode, data);


        if (mediaProjection == null) {
            Log.e(TAG, "MediaProjection is null");
            stopSelf();
            return START_NOT_STICKY;
        }




        mediaProjection.registerCallback(
                new MediaProjection.Callback() {
                    @Override
                    public void onStop() {
                        Log.e(TAG, "MediaProjection stopped");
                        stopSelf();
                    }
                },
                new Handler(Looper.getMainLooper())
        );


        tcpSender = new TcpSender(ip, port);
        tcpSender.start();


        setupCapture();
        Log.d(TAG, "Service started successfully");


        return START_STICKY;
    }






    private void setupCapture() {
        Log.d("MirrorService", "Frame captured in setupcapture");
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int width = metrics.widthPixels;
        int height = metrics.heightPixels;
        int density = metrics.densityDpi;




        imageReader = ImageReader.newInstance(
                width/2,
                height/2,
                PixelFormat.RGBA_8888,
                2
        );




        virtualDisplay = mediaProjection.createVirtualDisplay(
                "MirrorDisplay",
//                width,
//                height,
                width / 2,
                height / 2,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.getSurface(),
                null,
                null
        );




        imageReader.setOnImageAvailableListener(reader -> {
            Image image = reader.acquireLatestImage();
            if (image == null) return;


            long now = System.currentTimeMillis();
            if (now - lastSent < 45) { // 15 FPS (FPS factor)
//                30 FPS → 33 ms  20 FPS → 50 ms  15 FPS → 66 ms
                image.close();
                return;
            }
            lastSent = now;
            Bitmap bitmap = imageToBitmap(image);
            image.close();
            byte[] jpeg = bitmapToJpeg(bitmap);
            tcpSender.sendFrame(jpeg);
            bitmap.recycle();
        }, null);


    }




    private Bitmap imageToBitmap(Image image) {
        Image.Plane plane = image.getPlanes()[0];
        ByteBuffer buffer = plane.getBuffer();


//
        int width = image.getWidth();
        int height = image.getHeight();
//        int targetW = width / 2;
//        int targetH = height / 2;
        int pixelStride = plane.getPixelStride();
        int rowStride = plane.getRowStride();
        int rowPadding = rowStride - pixelStride * width;




        Bitmap bmp = Bitmap.createBitmap(
                width + rowPadding / pixelStride,
                height,
                Bitmap.Config.ARGB_8888
        );




        bmp.copyPixelsFromBuffer(buffer);
        return Bitmap.createBitmap(bmp, 0, 0, width, height);
    }




    private byte[] bitmapToJpeg(Bitmap bmp) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 45, out);   //50 was 70 before
//        30 FPS → 33 ms   //        20 FPS → 50 ms     //        15 FPS → 66 ms
        return out.toByteArray();
    }




    @Override
    public void onDestroy() {
        Log.d(TAG, "Service destroyed");




        running = false;




        if (virtualDisplay != null) {
            virtualDisplay.release();
            virtualDisplay = null;
        }




        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }




        if (mediaProjection != null) {
            mediaProjection.stop();
            mediaProjection = null;
        }




        if (tcpSender != null) {
            tcpSender.stopSender();
            tcpSender = null;
        }




        super.onDestroy();
    }




    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }




    // Notification helpers




    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel =
                    new NotificationChannel(
                            CHANNEL_ID,
                            "Screen Mirroring",
                            NotificationManager.IMPORTANCE_LOW
                    );
            NotificationManager nm = getSystemService(NotificationManager.class);
            nm.createNotificationChannel(channel);
        }
    }




    private Notification createNotification() {
        return new Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Screen Mirroring Active")
                .setSmallIcon(android.R.drawable.presence_video_online)
                .build();
    }
}
