package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.PHOTOS_URL;
import static com.mkam.kursinis.Utils.RESERVATIONS_URL;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.Incident;
import com.mkam.kursinis.model.Report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

//caretaker fills the execution log, owner only reads it
public class ReportActivity extends BaseActivity {
    private static final int PHOTO_SIZE = 1024;
    private long reservationId;
    private ActivityResultLauncher<String> photoPicker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        reservationId = getIntent().getLongExtra("reservationId", 0);
        setScreen(R.layout.activity_report, "Vykdymo žurnalas", "Rezervacija #" + reservationId);
        photoPicker = registerForActivityResult(new ActivityResultContracts.GetContent(), this::uploadPhoto);
        if (!requireLogin()) return;
        if (!session().isCaretaker()) readOnly();
        load();
    }

    private void readOnly() {
        findViewById(R.id.descriptionField).setEnabled(false);
        findViewById(R.id.kmField).setEnabled(false);
        findViewById(R.id.fedCheck).setEnabled(false);
        findViewById(R.id.saveButton).setVisibility(View.GONE);
        findViewById(R.id.photoButton).setVisibility(View.GONE);
        findViewById(R.id.incidentButton).setVisibility(View.GONE);
    }

    private void load() {
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/report", null, "GET", response -> {
            Report report = Utils.GSON.fromJson(response, Report.class);
            showReport(report);
        });
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/incidents", null, "GET", response -> {
            List<Incident> incidents = Utils.GSON.fromJson(response, new TypeToken<List<Incident>>() {}.getType());
            showIncidents(incidents);
        });
    }

    private void showReport(Report report) {
        setText(R.id.timesText, "Faktinė pradžia: " + Utils.date(report.actualStart) + "\nFaktinė pabaiga: " + Utils.date(report.actualEnd));
        setText(R.id.descriptionField, report.description);
        setText(R.id.kmField, report.walkedKm == null ? "" : String.valueOf(report.walkedKm));
        ((CheckBox) findViewById(R.id.fedCheck)).setChecked(report.fed);
        //kilometres only for walking services
        findViewById(R.id.kmLabel).setVisibility(report.walking ? View.VISIBLE : View.GONE);
        findViewById(R.id.kmField).setVisibility(report.walking ? View.VISIBLE : View.GONE);
        LinearLayout photos = findViewById(R.id.photoList);
        photos.removeAllViews();
        List<Long> photoIds = report.photoIds;
        findViewById(R.id.noPhotos).setVisibility(photoIds.isEmpty() ? View.VISIBLE : View.GONE);
        for (Long photoId : photoIds) loadPhoto(photos, photoId);
    }

    private void loadPhoto(LinearLayout photos, Long photoId) {
        ImageView image = new ImageView(this);
        int size = (int) (140 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
        params.setMarginEnd(8);
        image.setLayoutParams(params);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackgroundResource(R.drawable.card);
        photos.addView(image);
        Utils.requestBytes(this, PHOTOS_URL + photoId, data -> image.setImageBitmap(BitmapFactory.decodeByteArray(data, 0, data.length)));
    }

    private void showIncidents(List<Incident> incidents) {
        LinearLayout list = findViewById(R.id.incidentList);
        list.removeAllViews();
        if (incidents.isEmpty()) Cards.empty(list, "Incidentų nėra.");
        for (Incident incident : incidents) {
            Cards.add(list, incident.description, incident.statusLabel, incident.reportedBy + " · " + Utils.date(incident.created), false, null);
        }
    }

    public void save(View view) {
        JsonObject json = new JsonObject();
        json.addProperty("description", text(R.id.descriptionField));
        String km = text(R.id.kmField).replace(',', '.');
        try {
            json.addProperty("walkedKm", km.isEmpty() ? null : Double.parseDouble(km));
        } catch (NumberFormatException e) {
            Utils.toast(this, "Kilometrai turi būti skaičius, pvz., 2.5.");
            return;
        }
        json.addProperty("fed", ((CheckBox) findViewById(R.id.fedCheck)).isChecked());
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/report", Utils.GSON.toJson(json), "PUT", response -> {
            Utils.toast(this, "Žurnalas išsaugotas.");
            showReport(Utils.GSON.fromJson(response, Report.class));
        });
    }

    public void pickPhoto(View view) {
        photoPicker.launch("image/*");
    }

    //photo is made smaller so it fits the 700 KB limit, then sent as base64
    private void uploadPhoto(Uri uri) {
        if (uri == null) return;
        String base64;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            if (bitmap == null) {
                Utils.toast(this, "Šio failo nepavyko atidaryti kaip nuotraukos.");
                return;
            }
            float scale = Math.min(1f, (float) PHOTO_SIZE / Math.max(bitmap.getWidth(), bitmap.getHeight()));
            Bitmap smaller = Bitmap.createScaledBitmap(bitmap, Math.round(bitmap.getWidth() * scale), Math.round(bitmap.getHeight() * scale), true);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            smaller.compress(Bitmap.CompressFormat.JPEG, 80, output);
            base64 = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
        } catch (IOException e) {
            Utils.toast(this, "Nepavyko perskaityti nuotraukos.");
            return;
        }
        JsonObject json = new JsonObject();
        json.addProperty("fileName", "nuotrauka.jpg");
        json.addProperty("base64", base64);
        Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/photos", Utils.GSON.toJson(json), "POST", response -> {
            Utils.toast(this, "Nuotrauka įkelta.");
            load();
        });
    }

    public void addIncident(View view) {
        EditText field = new EditText(this);
        field.setHint("Kas nutiko?");
        new AlertDialog.Builder(this)
                .setTitle("Naujas incidentas")
                .setView(field)
                .setPositiveButton("Pranešti", (dialog, which) -> {
                    JsonObject json = new JsonObject();
                    json.addProperty("description", field.getText().toString());
                    Utils.request(this, RESERVATIONS_URL + "/" + reservationId + "/incidents", Utils.GSON.toJson(json), "POST", response -> load());
                })
                .setNegativeButton("Atšaukti", null)
                .show();
    }
}
