package com.example.mirrorimage_sender;




import android.widget.Button;
import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.EditText;
import android.util.Log;




public class MirrorSenderActivity extends Activity {




    private static final int REQ_MEDIA_PROJECTION = 1001;
    private int width, height, dpi;
    private MediaProjectionManager projectionManager;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.e("MirrorSender", "onCreate function called");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        DisplayMetrics metrics = getResources().getDisplayMetrics();
        width = metrics.widthPixels;
        height = metrics.heightPixels;
        dpi = metrics.densityDpi;
        projectionManager =
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);




        Button startBtn = findViewById(R.id.btnStart);
        Button stopBtn = findViewById(R.id.btnStop);




        startBtn.setOnClickListener(v -> {
            Intent intent = projectionManager.createScreenCaptureIntent();
            startActivityForResult(intent, REQ_MEDIA_PROJECTION);
            startBtn.setEnabled(false);
            Log.d("MirrorSender", "Start now clicked");
        });




        stopBtn.setOnClickListener(v -> {
            stopService(new Intent(this, MediaProjectionService.class));
            startBtn.setEnabled(true);
            Log.d("MirrorSender", "Stop button clicked");
        });
    }




    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);




        if (requestCode != REQ_MEDIA_PROJECTION || resultCode != RESULT_OK) {
            Log.e("MirrorSender", "Screen capture permission denied");
            return;
        }


        startMirrorService(resultCode,data);
    }








    private void startMirrorService(int resultCode, Intent data) {
        EditText ipInput = findViewById(R.id.ipInput);
        String ip = ipInput.getText().toString().trim();


        Intent intent = new Intent(this, MediaProjectionService.class);
        intent.putExtra("resultCode", resultCode);
        intent.putExtra("data", data);
        intent.putExtra("ip", ip);
        intent.putExtra("port", 5000);


        startForegroundService(intent);
    }


}
