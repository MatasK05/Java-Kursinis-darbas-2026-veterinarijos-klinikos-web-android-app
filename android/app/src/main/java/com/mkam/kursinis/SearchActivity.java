package com.mkam.kursinis;

import static com.mkam.kursinis.Utils.SERVICES_URL;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.google.gson.reflect.TypeToken;
import com.mkam.kursinis.model.ServiceItem;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;
import java.util.Locale;

//service search with all filters, the server filters and sorts
public class SearchActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_search, "Paslaugų paieška", "Atstumas skaičiuojamas nuo jūsų adreso");
        if (!requireLogin()) return;
        Option.fill(this, findViewById(R.id.typeSpinner), Options.serviceTypes());
        Option.fill(this, findViewById(R.id.speciesSpinner), Options.species(true));
        Option.fill(this, findViewById(R.id.sizeSpinner), Options.sizes(true));
        Option.fill(this, findViewById(R.id.locationSpinner), Options.locations());
        Option.fill(this, findViewById(R.id.sortSpinner), Options.sorts());
        search(null);
    }

    public void toggleFilters(View view) {
        View filters = findViewById(R.id.filters);
        boolean visible = filters.getVisibility() == View.VISIBLE;
        filters.setVisibility(visible ? View.GONE : View.VISIBLE);
        ((Button) view).setText(visible ? "Rodyti filtrus" : "Slėpti filtrus");
    }

    public void search(View view) {
        StringBuilder url = new StringBuilder(SERVICES_URL + "search?sort=" + Option.selected((Spinner) findViewById(R.id.sortSpinner)));
        addSpinner(url, "type", R.id.typeSpinner);
        addSpinner(url, "species", R.id.speciesSpinner);
        addSpinner(url, "size", R.id.sizeSpinner);
        addSpinner(url, "location", R.id.locationSpinner);
        addField(url, "city", R.id.cityField);
        addField(url, "minPrice", R.id.minPriceField);
        addField(url, "maxPrice", R.id.maxPriceField);
        addField(url, "maxDistanceKm", R.id.distanceField);
        addField(url, "minRating", R.id.ratingField);
        addField(url, "date", R.id.dateField);
        addField(url, "time", R.id.timeField);
        addField(url, "maxDuration", R.id.durationField);
        url.append("&availableOnly=").append(((CheckBox) findViewById(R.id.availableCheck)).isChecked());
        Utils.request(this, url.toString(), null, "GET", response -> {
            List<ServiceItem> services = Utils.GSON.fromJson(response, new TypeToken<List<ServiceItem>>() {}.getType());
            showResults(services);
        });
    }

    private void addSpinner(StringBuilder url, String name, int spinnerId) {
        String value = Option.selected((Spinner) findViewById(spinnerId));
        if (value != null) url.append("&").append(name).append("=").append(value);
    }

    private void addField(StringBuilder url, String name, int fieldId) {
        String value = text(fieldId).replace(',', '.');
        if (value.isEmpty()) return;
        try {
            url.append("&").append(name).append("=").append(URLEncoder.encode(value, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
            //utf-8 always exists
        }
    }

    private void showResults(List<ServiceItem> services) {
        setText(R.id.resultCount, "Rasta paslaugų: " + services.size());
        LinearLayout list = findViewById(R.id.list);
        list.removeAllViews();
        if (services.isEmpty()) Cards.empty(list, "Pagal šiuos filtrus paslaugų nerasta. Pabandykite juos sušvelninti.");
        for (ServiceItem service : services) {
            String distance = service.distanceKm == null ? "" : String.format(Locale.ROOT, " · %.1f km", service.distanceKm);
            String rating = service.ratingCount == 0 ? "dar nevertinta" : String.format(Locale.ROOT, "★ %.1f (%d)", service.rating, service.ratingCount);
            String text = service.companyName + " · " + service.city + distance + "\n"
                    + service.typeLabel + " · " + service.durationMinutes + " min. · " + service.locationLabel + "\n"
                    + rating + " · užsakyta " + service.popularity + " k." + (service.available ? "" : "\nLaikinai neteikiama");
            String price = String.format(Locale.ROOT, "%.2f €", service.price);
            Cards.add(list, service.name, price, text, false, v -> {
                Intent intent = new Intent(this, ServiceActivity.class);
                intent.putExtra("serviceId", service.id);
                startActivity(intent);
            });
        }
    }
}
