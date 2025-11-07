package com.fauzan_naufal_hisyam.suratdispensasi;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.loader.content.CursorLoader;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class MainActivity extends AppCompatActivity {

    EditText nm, matkul, kelompok;
    Button btn_aju, btnFilePdf, btnPassFoto;

    private static final int PICK_PDF_REQUEST = 1;
    private static final int PICK_IMAGE_REQUEST = 2;

    private Uri pdfUri, imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        nm = findViewById(R.id.nm);
        matkul = findViewById(R.id.matkul);
        kelompok = findViewById(R.id.kelompok);
        btn_aju = findViewById(R.id.btn_aju);
        btnFilePdf = findViewById(R.id.file_pdf);
        btnPassFoto = findViewById(R.id.pass_foto);

        btnFilePdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickFile(PICK_PDF_REQUEST);
            }
        });

        btnPassFoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickFile(PICK_IMAGE_REQUEST);
            }
        });

        btn_aju.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String strnm = nm.getText().toString();
                String strmatkul = matkul.getText().toString();
                String strkelompok = kelompok.getText().toString();

                try {
                    String pdfFilePath = (pdfUri != null) ? getPathFromUri(pdfUri) : "";
                    String imageFilePath = (imageUri != null) ? getPathFromUri(imageUri) : "";


                    // Log values for debugging
                    Log.d("DEBUG", "strnm: " + strnm);
                    Log.d("DEBUG", "strmatkul: " + strmatkul);
                    Log.d("DEBUG", "strkelompok: " + strkelompok);
                    Log.d("DEBUG", "pdfFilePath: " + pdfFilePath);
                    Log.d("DEBUG", "imageFilePath: " + imageFilePath);

                    new SendDataToServer().execute(strnm, strmatkul, strkelompok, pdfFilePath, imageFilePath);

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void pickFile(int requestCode) {
        Intent intent;
        if (requestCode == PICK_PDF_REQUEST) {
            intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("application/pdf");
        } else {
            intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
        }
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && data != null) {
            if (requestCode == PICK_PDF_REQUEST) {
                pdfUri = data.getData();
            } else if (requestCode == PICK_IMAGE_REQUEST) {
                imageUri = data.getData();
            }

            // Log URI values for debugging
            Log.d("DEBUG", "pdfUri: " + pdfUri);
            Log.d("DEBUG", "imageUri: " + imageUri);
        }
    }

    private String getPathFromUri(Uri uri) {
        String filePath = null;
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                File file = new File(getCacheDir(), "temp_file");
                filePath = file.getAbsolutePath();

                try (FileOutputStream out = new FileOutputStream(file)) {
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = inputStream.read(buffer)) != -1) {
                        out.write(buffer, 0, length);
                    }
                } finally {
                    inputStream.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return filePath;
    }





    private class SendDataToServer extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            try {
                // Pastikan semua parameter tidak null
                if (params == null || params.length < 5) {
                    return "Error: One or more parameters are null.";
                }

                // Pastikan setiap parameter tidak null
                for (String param : params) {
                    if (param == null) {
                        return "Error: One or more parameters are null.";
                    }
                }

                String strnm = params[0];
                String strmatkul = params[1];
                String strkelompok = params[2];
                String pdfFilePath = params[3];
                String imageFilePath = params[4];

                // Log values for debugging
                Log.d("DEBUG", "strnm: " + strnm);
                Log.d("DEBUG", "strmatkul: " + strmatkul);
                Log.d("DEBUG", "strkelompok: " + strkelompok);
                Log.d("DEBUG", "pdfFilePath: " + pdfFilePath);
                Log.d("DEBUG", "imageFilePath: " + imageFilePath);

                if (TextUtils.isEmpty(pdfFilePath) || TextUtils.isEmpty(imageFilePath)) {
                    return "Error: File path is null or empty.";
                }

                String url = "http://192.168.18.43/mpl/uas/koneksi.php";
                URL serverUrl = new URL(url);
                HttpURLConnection httpURLConnection = (HttpURLConnection) serverUrl.openConnection();
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setDoOutput(true);

                OutputStream os = httpURLConnection.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));

                String postData = URLEncoder.encode("nama", "UTF-8") + "=" + URLEncoder.encode(strnm, "UTF-8") + "&" +
                        URLEncoder.encode("matkul", "UTF-8") + "=" + URLEncoder.encode(strmatkul, "UTF-8") + "&" +
                        URLEncoder.encode("kelompok", "UTF-8") + "=" + URLEncoder.encode(strkelompok, "UTF-8") + "&" +
                        URLEncoder.encode("pdf_file_name", "UTF-8") + "=" + URLEncoder.encode(pdfFilePath, "UTF-8") + "&" +
                        URLEncoder.encode("image_file_name", "UTF-8") + "=" + URLEncoder.encode(imageFilePath, "UTF-8");

                writer.write(postData);
                writer.flush();
                writer.close();
                os.close();

                int responseCode = httpURLConnection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    InputStream is = httpURLConnection.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    is.close();
                    return response.toString();
                } else {
                    return "Error: " + responseCode;
                }
            } catch (IOException e) {
                e.printStackTrace();
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            // Handle the result (e.g., display a toast or update UI)
            Toast.makeText(MainActivity.this, result, Toast.LENGTH_SHORT).show();
        }
    }
}