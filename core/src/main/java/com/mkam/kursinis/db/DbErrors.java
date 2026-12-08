package com.mkam.kursinis.db;

import java.util.Locale;
import java.sql.SQLException;
import org.hibernate.exception.JDBCConnectionException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DbErrors {
    private DbErrors() {
    }

    //connection errors
    public static boolean isConnectionFailure(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof JDBCConnectionException) return true;
            if (cause instanceof SQLException sql && sql.getSQLState() != null
                    && sql.getSQLState().startsWith("08")) return true;
        }
        return false;
    }

    //explain errors
    public static String message(Throwable error) {
        if (error instanceof IllegalArgumentException || error instanceof IllegalStateException
                || error instanceof AccessDeniedException)
            return error.getMessage();
        Logger.getLogger(DbErrors.class.getName()).log(Level.WARNING, "Duomenų bazės operacija nepavyko", error);
        StringBuilder detail = new StringBuilder();
        for (Throwable e = error; e != null; e = e.getCause()) detail.append(e.getMessage()).append(' ');
        String text = detail.toString().toLowerCase(Locale.ROOT);
        if (text.contains("access denied")) return "Neteisingas DB naudotojas arba slaptažodis. Patikrinkite database.properties.";
        if (text.contains("unknown database")) return "Duomenų bazės nėra. Importuokite sql/01_database.sql ir sql/02_schema.sql.";
        if (text.contains("schema-validation") || text.contains("missing table") || text.contains("missing column"))
            return "DB schema nesutampa. Importuokite projekto sql/02_schema.sql į pasirinktą bazę.";
        if (text.contains("duplicate") || text.contains("unique"))
            return "Toks įrašas jau yra (pvz., prisijungimo vardas, įmonės kodas arba atsiliepimas).";
        if (text.contains("foreign key") || text.contains("constraint"))
            return "Įrašas susietas su kitais duomenimis. Pirmiausia pakeiskite jų ryšius arba juos pašalinkite.";
        return "Nepavyko pasiekti DB. Patikrinkite XAMPP MySQL tarnybą, prievadą ir database.properties, tada prisijunkite iš naujo.";
    }
}

