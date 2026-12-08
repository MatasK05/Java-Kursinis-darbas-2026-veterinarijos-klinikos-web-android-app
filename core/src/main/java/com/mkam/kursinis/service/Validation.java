package com.mkam.kursinis.service;

import com.mkam.kursinis.model.*;
import java.math.BigDecimal;

//all input checks in one place, used by desktop and backend
public final class Validation {
    private static final String EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");
    public static final int MAX_PHOTO_BYTES = 700 * 1024;

    private Validation() {
    }

    public static void validate(Object value) {
        if (value == null) fail("Nenurodytas įrašas.");
        if (value instanceof User user) checkUser(user);
        else if (value instanceof Address address) checkAddress(address);
        else if (value instanceof Company company) checkCompany(company);
        else if (value instanceof Pet pet) checkPet(pet);
        else if (value instanceof Service service) checkService(service);
        else if (value instanceof WorkingHours hours) checkHours(hours);
        else if (value instanceof TimeOff timeOff) checkTimeOff(timeOff);
        else if (value instanceof Reservation reservation) checkReservation(reservation);
        else if (value instanceof Message message) checkMessage(message);
        else if (value instanceof ServiceReport report) checkReport(report);
        else if (value instanceof ReportPhoto photo) checkPhoto(photo);
        else if (value instanceof Incident incident) checkIncident(incident);
        else if (value instanceof Review review) checkReview(review);
        else if (value instanceof Comment comment) checkComment(comment);
    }

    private static void checkUser(User user) {
        user.setUsername(text(user.getUsername(), "Prisijungimo vardas", 50, true));
        if (!user.getUsername().matches("[A-Za-z0-9_.]{3,50}"))
            fail("Prisijungimo vardą gali sudaryti 3-50 lotyniškų raidžių, skaičių, _ ar . simbolių.");
        user.setName(text(user.getName(), "Vardas", 80, true));
        user.setSurname(text(user.getSurname(), "Pavardė", 80, true));
        user.setEmail(text(user.getEmail(), "El. paštas", 120, false));
        if (user.getEmail() != null && !user.getEmail().matches(EMAIL)) fail("Neteisingas el. pašto formatas.");
        user.setPhoneNumber(text(user.getPhoneNumber(), "Telefonas", 30, false));
        String password = user.getNewPassword();
        boolean hasPassword = password != null && !password.isBlank();
        if (user.getId() == null && !hasPassword) fail("Naujam naudotojui įveskite slaptažodį.");
        if (hasPassword && (password.length() < 8 || password.length() > 72))
            fail("Slaptažodis turi būti nuo 8 iki 72 simbolių.");
        if (user instanceof Employee employee && employee.getCompany() == null) fail("Pasirinkite darbuotojo įmonę.");
        if (user instanceof Manager manager && manager.getCompany() == null) fail("Pasirinkite vadovo įmonę.");
        if (user instanceof Client client) client.setCity(text(client.getCity(), "Miestas", 80, false));
    }

    private static void checkAddress(Address address) {
        address.setStreet(text(address.getStreet(), "Gatvė", 120, true));
        address.setCity(text(address.getCity(), "Miestas", 80, true));
        address.setPostalCode(text(address.getPostalCode(), "Pašto kodas", 20, false));
        address.setCountry(text(address.getCountry(), "Šalis", 80, true));
        checkCoordinates(address.getLatitude(), address.getLongitude());
    }

    public static void checkCoordinates(Double latitude, Double longitude) {
        if ((latitude == null) != (longitude == null)) fail("Įveskite abi koordinates arba nė vienos.");
        if (latitude != null && (latitude < -90 || latitude > 90)) fail("Platuma turi būti nuo -90 iki 90.");
        if (longitude != null && (longitude < -180 || longitude > 180)) fail("Ilguma turi būti nuo -180 iki 180.");
    }

    private static void checkCompany(Company company) {
        company.setName(text(company.getName(), "Įmonės pavadinimas", 120, true));
        company.setCompanyCode(text(company.getCompanyCode(), "Įmonės kodas", 30, true));
        company.setDescription(text(company.getDescription(), "Aprašymas", 2000, false));
        company.setWebSite(text(company.getWebSite(), "Svetainė", 200, false));
        company.setPhoneNumber(text(company.getPhoneNumber(), "Telefonas", 30, false));
    }

    private static void checkPet(Pet pet) {
        pet.setName(text(pet.getName(), "Gyvūno vardas", 80, true));
        pet.setBreed(text(pet.getBreed(), "Veislė", 80, false));
        if (pet.getOwner() == null) fail("Pasirinkite gyvūno savininką.");
        if (pet.getSpecies() == null) fail("Pasirinkite gyvūno rūšį.");
        if (pet.getSize() == null) fail("Pasirinkite gyvūno dydį.");
        if (pet.getBirthday() != null && pet.getBirthday().isAfter(java.time.LocalDate.now()))
            fail("Gimimo data negali būti ateityje.");
    }

    private static void checkService(Service service) {
        service.setName(text(service.getName(), "Paslaugos pavadinimas", 120, true));
        service.setDescription(text(service.getDescription(), "Aprašymas", 2000, false));
        if (service.getCompany() == null) fail("Pasirinkite paslaugos įmonę.");
        if (service.getType() == null) fail("Pasirinkite paslaugos tipą.");
        if (service.getLocation() == null) fail("Pasirinkite paslaugos teikimo vietą.");
        BigDecimal price = service.getPrice();
        if (price == null || price.signum() < 0 || price.compareTo(MAX_PRICE) > 0 || price.scale() > 2)
            fail("Kaina turi būti nuo 0 iki 99999999,99 su ne daugiau kaip 2 skaičiais po kablelio.");
        if (service.getDurationMinutes() <= 0 || service.getDurationMinutes() > 24 * 60)
            fail("Trukmė turi būti nuo 1 iki 1440 minučių.");
        if (service.getAllowedSpecies().isEmpty()) fail("Pažymėkite bent vieną gyvūnų rūšį.");
        if (service.getAllowedSizes().isEmpty()) fail("Pažymėkite bent vieną gyvūno dydį.");
        for (Employee caretaker : service.getCaretakers()) {
            if (!caretaker.getCompany().getId().equals(service.getCompany().getId()))
                fail("Prižiūrėtojas " + caretaker.getFullName() + " dirba kitoje įmonėje.");
        }
    }

    private static void checkHours(WorkingHours hours) {
        if (hours.getEmployee() == null) fail("Pasirinkite darbuotoją.");
        if (hours.getDayOfWeek() == null) fail("Pasirinkite savaitės dieną.");
        if (hours.getStartTime() == null || hours.getEndTime() == null) fail("Įveskite darbo pradžią ir pabaigą.");
        if (!hours.getEndTime().isAfter(hours.getStartTime())) fail("Darbo pabaiga turi būti vėliau nei pradžia.");
        if ((hours.getBreakStart() == null) != (hours.getBreakEnd() == null))
            fail("Įveskite abu pertraukos laikus arba nė vieno.");
        if (hours.getBreakStart() != null) {
            boolean inside = !hours.getBreakStart().isBefore(hours.getStartTime())
                    && !hours.getBreakEnd().isAfter(hours.getEndTime())
                    && hours.getBreakEnd().isAfter(hours.getBreakStart());
            if (!inside) fail("Pertrauka turi būti darbo laiko viduje.");
        }
        if (hours.getMaxPets() < 1 || hours.getMaxPets() > 50) fail("Gyvūnų skaičius vienu metu turi būti nuo 1 iki 50.");
    }

    private static void checkTimeOff(TimeOff timeOff) {
        if (timeOff.getEmployee() == null) fail("Pasirinkite darbuotoją.");
        if (timeOff.getType() == null) fail("Pasirinkite laikotarpio tipą.");
        if (timeOff.getStartTime() == null || timeOff.getEndTime() == null) fail("Įveskite laikotarpio pradžią ir pabaigą.");
        if (!timeOff.getEndTime().isAfter(timeOff.getStartTime())) fail("Pabaiga turi būti vėliau nei pradžia.");
        timeOff.setReason(text(timeOff.getReason(), "Priežastis", 255, false));
    }

    private static void checkReservation(Reservation reservation) {
        if (reservation.getClient() == null || reservation.getPet() == null) fail("Pasirinkite klientą ir gyvūną.");
        if (reservation.getService() == null || reservation.getEmployee() == null) fail("Pasirinkite paslaugą ir prižiūrėtoją.");
        if (reservation.getStartTime() == null || reservation.getEndTime() == null) fail("Įveskite rezervacijos laiką.");
        if (!reservation.getEndTime().isAfter(reservation.getStartTime())) fail("Pabaiga turi būti vėliau nei pradžia.");
        if (reservation.getStatus() == null) fail("Pasirinkite rezervacijos būseną.");
        if (!reservation.getPet().getOwner().getId().equals(reservation.getClient().getId()))
            fail("Gyvūnas nepriklauso pasirinktam klientui.");
        reservation.setNotes(text(reservation.getNotes(), "Pastabos", 2000, false));
    }

    private static void checkMessage(Message message) {
        if (message.getReservation() == null || message.getSender() == null) fail("Žinutei trūksta rezervacijos arba siuntėjo.");
        message.setText(text(message.getText(), "Žinutės tekstas", 4000, true));
    }

    private static void checkReport(ServiceReport report) {
        if (report.getReservation() == null) fail("Pasirinkite rezervaciją.");
        report.setDescription(text(report.getDescription(), "Atliktų veiksmų aprašymas", 4000, false));
        if (report.getWalkedKm() != null && (report.getWalkedKm().signum() < 0 || report.getWalkedKm().compareTo(new BigDecimal("999")) > 0))
            fail("Nueitas atstumas turi būti nuo 0 iki 999 km.");
        if (report.getActualStart() != null && report.getActualEnd() != null && report.getActualEnd().isBefore(report.getActualStart()))
            fail("Paslaugos pabaiga negali būti anksčiau nei pradžia.");
    }

    private static void checkPhoto(ReportPhoto photo) {
        if (photo.getReport() == null) fail("Nuotrauka turi būti priskirta ataskaitai.");
        photo.setFileName(text(photo.getFileName(), "Failo pavadinimas", 200, true));
        if (photo.getData() == null || photo.getData().length == 0) fail("Nuotraukos failas tuščias.");
        if (photo.getData().length > MAX_PHOTO_BYTES) fail("Nuotrauka per didelė. Didžiausias dydis 700 KB.");
    }

    private static void checkIncident(Incident incident) {
        if (incident.getReservation() == null || incident.getReportedBy() == null) fail("Incidentui trūksta rezervacijos arba autoriaus.");
        incident.setDescription(text(incident.getDescription(), "Incidento aprašymas", 4000, true));
        if (incident.getStatus() == null) fail("Pasirinkite incidento būseną.");
    }

    private static void checkReview(Review review) {
        if (review.getReservation() == null || review.getAuthor() == null) fail("Atsiliepimui trūksta rezervacijos arba autoriaus.");
        if (review.getRating() < 1 || review.getRating() > 5) fail("Įvertinimas turi būti nuo 1 iki 5.");
        Integer petRating = review.getPetBehaviourRating();
        if (petRating != null && (petRating < 1 || petRating > 5)) fail("Gyvūno elgesio įvertinimas turi būti nuo 1 iki 5.");
        review.setComment(text(review.getComment(), "Komentaras", 2000, false));
    }

    private static void checkComment(Comment comment) {
        if (comment.getCompany() == null || comment.getAuthor() == null) fail("Komentarui trūksta įmonės arba autoriaus.");
        comment.setText(text(comment.getText(), "Komentaro tekstas", 2000, true));
        if (comment.getParent() != null && !comment.getParent().getCompany().getId().equals(comment.getCompany().getId()))
            fail("Atsakymas turi būti tos pačios įmonės profilyje.");
    }

    //trim and check length
    public static String text(String value, String label, int maxLength, boolean required) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            if (required) fail("Užpildykite lauką: " + label + ".");
            return null;
        }
        if (trimmed.length() > maxLength) fail(label + ": ne daugiau kaip " + maxLength + " simbolių.");
        return trimmed;
    }

    public static void fail(String message) {
        throw new IllegalArgumentException(message);
    }
}
