package com.roshan.cybertrack;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.ContactsContract;
import android.speech.RecognizerIntent;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 100;
    private static final int PERMISSION_REQUEST_CODE = 200;

    TextView statusText, resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        resultText = findViewById(R.id.resultText);

        requestNeededPermissions();

        // App khulte hi 1.5 second baad automatic sunna shuru karega
        new Handler().postDelayed(this::startVoiceRecognition, 1500);
    }

    private void requestNeededPermissions() {
        ArrayList<String> permissionsNeeded = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.RECORD_AUDIO);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CALL_PHONE);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_CONTACTS);
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    PERMISSION_REQUEST_CODE);
        }
    }

    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Sun raha hu...");

        statusText.setText("🎤 Sun raha hu...");

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
        } catch (Exception e) {
            Toast.makeText(this, "Voice recognition available nahi hai", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (results != null && !results.isEmpty()) {
                    String spokenText = results.get(0);
                    resultText.setText("Suna: " + spokenText);
                    processCommand(spokenText.toLowerCase(Locale.getDefault()));
                }
            }
            // Chahe command samjha ho ya nahi, dobara sunna shuru kar do (loop)
            new Handler().postDelayed(this::startVoiceRecognition, 1000);
        }
    }

    private void processCommand(String command) {
        if (command.contains("call karo") || command.contains("call kar")) {
            String name = command.replace("call karo", "")
                    .replace("call kar", "")
                    .replace("ko", "")
                    .trim();
            if (!name.isEmpty()) {
                makeCallToContact(name);
            } else {
                Toast.makeText(this, "Kisko call karna hai, naam nahi mila", Toast.LENGTH_SHORT).show();
            }
        }
        else if (command.contains("kholo") || command.contains("khol")) {
            String appName = command.replace("kholo", "")
                    .replace("khol", "")
                    .trim();
            openApp(appName);
        }
        else {
            statusText.setText("Samajh nahi aaya, dobara bolo");
        }
    }

    private void makeCallToContact(String name) {
        String phoneNumber = findContactNumber(name);

        if (phoneNumber == null) {
            Toast.makeText(this, name + " contact me nahi mila", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(callIntent);
        } else {
            Toast.makeText(this, "Call permission nahi hai", Toast.LENGTH_SHORT).show();
            requestNeededPermissions();
        }
    }

    private String findContactNumber(String name) {
        String phoneNumber = null;
        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?",
                new String[]{"%" + name + "%"},
                null);

        if (cursor != null && cursor.moveToFirst()) {
            int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
            phoneNumber = cursor.getString(numberIndex);
            cursor.close();
        }
        return phoneNumber;
    }

    private void openApp(String appName) {
        String packageName = null;

        if (appName.contains("whatsapp")) packageName = "com.whatsapp";
        else if (appName.contains("youtube")) packageName = "com.google.android.youtube";
        else if (appName.contains("chrome")) packageName = "com.android.chrome";
        else if (appName.contains("camera")) packageName = "com.android.camera";
        else if (appName.contains("gallery") || appName.contains("photo")) packageName = "com.google.android.apps.photos";
        else if (appName.contains("setting")) packageName = "com.android.settings";

        if (packageName != null) {
            Intent launchIntent = getPackageManager().getLaunchIntentForPackage(packageName);
            if (launchIntent != null) {
                startActivity(launchIntent);
            } else {
                Toast.makeText(this, appName + " install nahi hai", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, appName + " nahi mila list me", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            Toast.makeText(this, "Permissions update ho gayi", Toast.LENGTH_SHORT).show();
        }
    }
}0

