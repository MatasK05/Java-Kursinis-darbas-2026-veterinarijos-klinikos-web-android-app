package com.mkam.kursinis;

import java.util.ArrayList;
import java.util.List;

//same values as the enums in the core module
public final class Options {
    private Options() {
    }

    private static List<Option> list(boolean withAny, String... pairs) {
        List<Option> options = new ArrayList<>();
        if (withAny) options.add(new Option(null, "Bet koks"));
        for (int index = 0; index < pairs.length; index += 2) {
            options.add(new Option(pairs[index], pairs[index + 1]));
        }
        return options;
    }

    public static List<Option> species(boolean withAny) {
        return list(withAny, "DOG", "Šuo", "CAT", "Katė", "RABBIT", "Triušis", "BIRD", "Paukštis", "RODENT", "Graužikas", "OTHER", "Kita");
    }

    public static List<Option> sizes(boolean withAny) {
        return list(withAny, "SMALL", "Mažas", "MEDIUM", "Vidutinis", "LARGE", "Didelis");
    }

    public static List<Option> serviceTypes() {
        return list(true, "VETERINARY", "Veterinarija", "GROOMING", "Kirpimas ir priežiūra", "SITTING", "Auklė",
                "WALKING", "Vedžiojimas", "TRAINING", "Dresūra", "BOARDING", "Gyvūnų viešbutis");
    }

    public static List<Option> locations() {
        return list(true, "AT_PROVIDER", "Teikėjo vietoje", "AT_CLIENT_HOME", "Kliento namuose", "OUTDOORS", "Lauke");
    }

    public static List<Option> sorts() {
        return list(false, "PRICE", "Pagal kainą", "DISTANCE", "Pagal atstumą", "RATING", "Pagal įvertinimą",
                "POPULARITY", "Pagal populiarumą");
    }

    public static List<Option> statuses() {
        List<Option> options = list(false, "PENDING", "Laukia patvirtinimo", "CONFIRMED", "Patvirtinta",
                "IN_PROGRESS", "Vykdoma", "COMPLETED", "Įvykdyta", "CANCELLED", "Atšaukta", "REJECTED", "Atmesta");
        options.add(0, new Option(null, "Visos būsenos"));
        return options;
    }

    public static List<Option> days() {
        return list(false, "MONDAY", "Pirmadienis", "TUESDAY", "Antradienis", "WEDNESDAY", "Trečiadienis",
                "THURSDAY", "Ketvirtadienis", "FRIDAY", "Penktadienis", "SATURDAY", "Šeštadienis", "SUNDAY", "Sekmadienis");
    }

    public static List<Option> timeOffTypes() {
        return list(false, "VACATION", "Atostogos", "UNAVAILABLE", "Paslaugos neteikiamos");
    }
}
