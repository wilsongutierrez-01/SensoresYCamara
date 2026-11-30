package com.example.sensores;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.icu.util.LocaleData;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sensores.dao.FotoDao;
import com.example.sensores.model.Foto;
import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements SensorEventListener {
    private SensorManager sensorManager;
    private Button btnCapturar;
    private Sensor sensor;
    private TextView tvLux;
    private TextView tvNivel;
    private final float NIVEL_MINIMO = 50.0F;
    private float luzActual;

    private FotoDao fotoDao;

    //tomar foto
    private PreviewView previewView;
    private TextView tvEstado;
    private Button btnPermiso, btnFoto;
    private int lente = CameraSelector.LENS_FACING_BACK;
    private ImageCapture imageCapture;   // caso de uso para capturar fotos

    //PERMISOS
    // Permiso de camara
    private final ActivityResultLauncher<String> solicitarPermisos =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    iniciarCamara();
                } else {
                    tvEstado.setText("Permiso de camara denegado");
                    btnPermiso.setVisibility(View.VISIBLE);
                }
            });

    // Permiso de almacenamiento (solo Android 9 o menor)
    private final ActivityResultLauncher<String> solicitarAlmacenamiento =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    tomarFoto();
                } else {
                    Toast.makeText(this, "Sin permiso de almacenamiento no se puede guardar la foto",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });
        fotoDao = new FotoDao(this);
        previewView = findViewById(R.id.previewView);
        tvEstado = findViewById(R.id.tvEstado);
        btnFoto = findViewById(R.id.btnFoto);
        tvEstado = findViewById(R.id.tvEstado);


        tvLux = findViewById(R.id.tvLux);
        tvNivel = findViewById(R.id.tvNivel);
        btnCapturar = findViewById(R.id.btnFoto);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        sensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        if(sensor == null)
        {
            tvNivel.setText("No tiene sensor de lux.");
        }

        btnCapturar.setEnabled(false);

        pedirPermiso();
        /*findViewById(R.id.btnCambiar).setOnClickListener(v -> {
            lente = (lente == CameraSelector.LENS_FACING_BACK
                    ? CameraSelector.LENS_FACING_FRONT : CameraSelector.LENS_FACING_BACK);
            if (tienePermiso()) iniciarCamara();
        });

         */

        btnFoto.setOnClickListener(v -> {
            boolean necesitaPermiso = Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED;
            if (necesitaPermiso) {
                solicitarAlmacenamiento.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            } else {
                tomarFoto();
            }
        });


    }

    @Override
    protected void onResume()
    {
        super.onResume();
        if(sensor != null){
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {
        float lux = sensorEvent.values[0];
        tvLux.setText(String.format(Locale.US, "%.1f lx", lux));

        luzActual = lux;

        if(lux > NIVEL_MINIMO) {
            btnCapturar.setEnabled(true);
        } else {
            btnCapturar.setEnabled(false);
        }
    }

    //Tomar foto
    private void iniciarCamara() {
        //btnPermiso.setVisibility(View.GONE);
        tvEstado.setText(lente == CameraSelector.LENS_FACING_BACK ? "Camara trasera" : "Camara delantera");

        ListenableFuture<ProcessCameraProvider> futuro = ProcessCameraProvider.getInstance(this);
        futuro.addListener(() -> {
            try {
                ProcessCameraProvider proveedor = futuro.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                CameraSelector selector = new CameraSelector.Builder().requireLensFacing(lente).build();

                proveedor.unbindAll();
                // Ahora se enlazan DOS casos de uso: vista previa + captura
                proveedor.bindToLifecycle(this, selector, preview, imageCapture);

                btnFoto.setEnabled(true);
            } catch (Exception ex) {
                tvEstado.setText("No se pudo abrir la camara: " + ex.getMessage());
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void tomarFoto() {
        LocalDate localDate = LocalDate.now();
        LocalTime localTime = LocalTime.now();
        if (imageCapture == null) return;

        // Nombre unico con fecha y hora
        String nombre = "foto_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());

        ContentValues valores = new ContentValues();
        valores.put(MediaStore.MediaColumns.DISPLAY_NAME, nombre);
        valores.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
            valores.put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/SensoresAndroid");
        }

        ImageCapture.OutputFileOptions opciones = new ImageCapture.OutputFileOptions.Builder(
                getContentResolver(),
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                valores).build();

        btnFoto.setEnabled(false);   // evita pulsar dos veces mientras guarda

        imageCapture.takePicture(opciones, ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults resultado) {
                        btnFoto.setEnabled(true);
                        fotoDao.Insert(new Foto(0, nombre, luzActual, localTime, localDate));
                        Toast.makeText(MainActivity.this,
                                "Foto guardada en Pictures/SensoresAndroid\n" + nombre + ".jpg",
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException ex) {
                        btnFoto.setEnabled(true);
                        Toast.makeText(MainActivity.this,
                                "Error al guardar la foto: " + ex.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    //PERMISOS
    private boolean tienePermiso() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void pedirPermiso() {
        if (tienePermiso()) {
            iniciarCamara();
        } else {
            solicitarPermisos.launch(Manifest.permission.CAMERA);
        }
    }
}