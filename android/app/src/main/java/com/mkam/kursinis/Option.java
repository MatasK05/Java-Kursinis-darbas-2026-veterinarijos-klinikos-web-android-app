package com.mkam.kursinis;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import java.util.List;

//value for the server and lithuanian text for the spinner
public class Option {
    public final String value;
    public final String label;

    public Option(String value, String label) {
        this.value = value;
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

    public static void fill(Context context, Spinner spinner, List<Option> options) {
        ArrayAdapter<Option> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    public static String selected(Spinner spinner) {
        Option option = (Option) spinner.getSelectedItem();
        return option == null ? null : option.value;
    }

    public static void select(Spinner spinner, String value) {
        for (int index = 0; index < spinner.getCount(); index++) {
            Option option = (Option) spinner.getItemAtPosition(index);
            if (option.value != null && option.value.equals(value)) spinner.setSelection(index);
        }
    }
}
