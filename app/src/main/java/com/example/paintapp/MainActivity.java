package com.example.paintapp;

import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.SeekBar;
import android.widget.Toast;
import android.Manifest;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {

    private Paintview paintview;
    private static final int STORAGE_PERMISSION_CODE=100;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        paintview=findViewById(R.id.paintview);

        findViewById(R.id.red).setOnClickListener(v -> paintview.setBrushColor(Color.RED));
        findViewById(R.id.black).setOnClickListener(v -> paintview.setBrushColor(Color.BLACK));
        findViewById(R.id.green).setOnClickListener(v -> paintview.setBrushColor(Color.GREEN));
        findViewById(R.id.blue).setOnClickListener(v -> paintview.setBrushColor(Color.BLUE));

        SeekBar seekBar=findViewById(R.id.brushsize);
        seekBar.setProgress(10);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                paintview.setBrushSize(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        findViewById(R.id.erase).setOnClickListener(v -> paintview.setEraserMode(true));
        findViewById(R.id.reset).setOnClickListener(v -> paintview.clearCanvas());
        findViewById(R.id.save).setOnClickListener(v -> {
            if(checkPermission())
            {
                saveDrawingToGallery();
            }
            else{
                requestPermission();
            }
        });
    }
    private boolean checkPermission()
    {
        return Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(this,Manifest.permission.WRITE_EXTERNAL_STORAGE)== PackageManager.PERMISSION_GRANTED;
    }
    private void requestPermission(){
        ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},STORAGE_PERMISSION_CODE);
    }
    private void saveDrawingToGallery(){
        Bitmap bitmap=paintview.getBitmap();
        ContentValues contentValues=new ContentValues();
        contentValues.put(MediaStore.Images.Media.DISPLAY_NAME,"image_+"+System.currentTimeMillis()+".png");
        contentValues.put(MediaStore.Images.Media.MIME_TYPE,"image/png");
        contentValues.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Paintapp");

        Uri imageUri=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,contentValues);
        if(imageUri!=null)
        {
            try {
                OutputStream outputStream = getContentResolver().openOutputStream(
                        imageUri, "w");
                if (outputStream != null) {
                    bitmap.compress(Bitmap.CompressFormat.PNG,100,outputStream);
                    outputStream.close();
                    Toast.makeText(this,"Saved to Gallery",Toast.LENGTH_SHORT).show();

                }
            }catch (Exception e)
            {
                Toast.makeText(this,"Failed to save",Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }
    }
}