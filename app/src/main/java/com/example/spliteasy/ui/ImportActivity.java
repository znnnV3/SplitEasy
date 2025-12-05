package com.example.spliteasy.ui;

import android.os.AsyncTask;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spliteasy.data.Repository;
import com.example.spliteasy.databinding.ActivityImportBinding;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class ImportActivity extends AppCompatActivity {
    private ActivityImportBinding vb; private Repository repo;

    private final ActivityResultLauncher<ScanOptions> scanner =
            registerForActivityResult(new ScanContract(), result -> {
                if (result.getContents()!=null){
                    String contents = result.getContents();
                    AsyncTask.execute(() -> {
                        try { new Repository(this).importMerge(contents); } catch (Exception e) { e.printStackTrace(); }
                        finish();
                    });
                }
            });

    @Override protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        vb = ActivityImportBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());
        repo = new Repository(this);

        vb.btnScan.setOnClickListener(v -> {
            ScanOptions opt = new ScanOptions();
            opt.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
            opt.setPrompt("Align with the QR code");
            opt.setBeepEnabled(false);
            opt.setOrientationLocked(false);
            scanner.launch(opt);
        });
    }
}
