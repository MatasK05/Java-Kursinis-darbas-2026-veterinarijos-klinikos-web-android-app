package com.mkam.kursinis;

import com.mkam.kursinis.db.AccessDeniedException;
import com.mkam.kursinis.db.Database;
import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.*;
import com.mkam.kursinis.service.*;
import com.mkam.kursinis.service.AvailabilityService.TimeSlot;
import com.mkam.kursinis.service.CommentService.CommentNode;
import com.mkam.kursinis.service.ServiceSearch.ServiceResult;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

//runs only with -Dkursinis.integration=true on a separate test DB with demo data
@EnabledIfSystemProperty(named = "kursinis.integration", matches = "true")
class DatabaseIT {
    private final AuthService auth = new AuthService();

    @BeforeAll
    static void connect() {
        Database.connect();
    }

    @AfterAll
    static void disconnect() {
        Database.disconnect();
    }

    private User login(String username) {
        return auth.login(username, "Demo12345!");
    }

    private Service service(String name) {
        return Transactions.read(em -> em.createQuery("select s from Service s where s.name = :name", Service.class)
                .setParameter("name", name).getSingleResult());
    }

    private Pet pet(String name) {
        return Transactions.read(em -> em.createQuery("select p from Pet p where p.name = :name", Pet.class)
                .setParameter("name", name).getSingleResult());
    }

    private LocalDate nextMonday() {
        return LocalDate.now().plusWeeks(3).with(TemporalAdjusters.next(DayOfWeek.MONDAY));
    }

    @Test
    void loginChecksPasswordAndBlock() {
        User jonas = login("demo_jonas");
        assertEquals(UserRole.OWNER, jonas.getRole());
        assertThrows(AccessDeniedException.class, () -> auth.login("demo_jonas", "blogas"));
        assertThrows(AccessDeniedException.class, () -> login("demo_blokuotas"));
        assertEquals(UserRole.ADMIN, login("demo_admin").getRole());
        assertEquals(UserRole.MANAGER, login("demo_vadovas1").getRole());
        assertEquals(UserRole.CARETAKER, login("demo_rasa").getRole());
    }

    @Test
    void searchFiltersAndSorts() {
        ServiceFilter filter = new ServiceFilter();
        filter.species = PetSpecies.CAT;
        filter.size = PetSize.SMALL;
        List<ServiceResult> results = new ServiceSearch().search(filter);
        assertFalse(results.isEmpty());
        for (ServiceResult result : results) assertTrue(result.service().getAllowedSpecies().contains(PetSpecies.CAT));
        for (int i = 1; i < results.size(); i++)
            assertTrue(results.get(i - 1).service().getPrice().compareTo(results.get(i).service().getPrice()) <= 0);

        ServiceFilter byCity = new ServiceFilter();
        byCity.city = "Kaunas";
        for (ServiceResult result : new ServiceSearch().search(byCity))
            assertEquals("Sveikas snukutis", result.service().getCompany().getName());

        ServiceFilter byDistance = new ServiceFilter();
        byDistance.latitude = 54.69;
        byDistance.longitude = 25.27;
        byDistance.maxDistanceKm = 20.0;
        byDistance.sort = SortOption.DISTANCE;
        List<ServiceResult> near = new ServiceSearch().search(byDistance);
        assertFalse(near.isEmpty());
        for (ServiceResult result : near) assertTrue(result.distanceKm() <= 20.0);

        ServiceFilter byRating = new ServiceFilter();
        byRating.minRating = 4.5;
        for (ServiceResult result : new ServiceSearch().search(byRating)) assertTrue(result.rating().average() >= 4.5);
    }

    @Test
    void slotsRespectBreakAndCapacity() {
        Service bath = service("Kačių maudymas");
        LocalDate monday = nextMonday();
        List<TimeSlot> slots = new AvailabilityService().freeSlots(bath.getId(), monday);
        assertFalse(slots.isEmpty());
        for (TimeSlot slot : slots) {
            boolean inBreak = slot.start().toLocalTime().isBefore(java.time.LocalTime.of(13, 0))
                    && slot.end().toLocalTime().isAfter(java.time.LocalTime.of(12, 0));
            assertFalse(inBreak, "slot in break " + slot);
        }
        //caretaker takes one pet at a time, so the same slot can be booked once
        User jonas = login("demo_jonas");
        ReservationService reservations = new ReservationService();
        TimeSlot first = slots.get(0);
        Reservation created = reservations.create(jonas, pet("Murka").getId(), bath.getId(), null, first.start(), "testas");
        assertEquals(ReservationStatus.PENDING, created.getStatus());
        assertThrows(IllegalArgumentException.class,
                () -> reservations.create(jonas, pet("Murka").getId(), bath.getId(), null, first.start(), "antras"));
        //rabbit is not allowed for this service
        User ieva = login("demo_ieva");
        assertThrows(IllegalArgumentException.class,
                () -> reservations.create(ieva, pet("Pūkis").getId(), bath.getId(), null, slots.get(1).start(), null));
        //other owner can not see it
        assertThrows(AccessDeniedException.class, () -> reservations.find(ieva, created.getId()));
        //owner can not confirm, manager can
        assertThrows(AccessDeniedException.class,
                () -> reservations.changeStatus(jonas, created.getId(), ReservationStatus.CONFIRMED));
        User manager = login("demo_vadovas1");
        assertEquals(ReservationStatus.CONFIRMED,
                reservations.changeStatus(manager, created.getId(), ReservationStatus.CONFIRMED).getStatus());
        assertThrows(IllegalArgumentException.class,
                () -> reservations.changeStatus(manager, created.getId(), ReservationStatus.COMPLETED));
        reservations.changeStatus(jonas, created.getId(), ReservationStatus.CANCELLED);
        //place is free again
        assertTrue(new AvailabilityService().freeSlots(bath.getId(), monday).contains(first));
    }

    @Test
    void managerSeesOnlyOwnCompany() {
        User manager = login("demo_vadovas2");
        for (Reservation reservation : new ReservationService().listFor(manager, null))
            assertEquals("Sveikas snukutis", reservation.getService().getCompany().getName());
        for (Service item : new CompanyService().services(manager))
            assertEquals("Sveikas snukutis", item.getCompany().getName());
        Service foreign = service("Šuns kirpimas");
        assertThrows(AccessDeniedException.class, () -> new ReservationService().historyForService(manager, foreign.getId()));
    }

    @Test
    void serviceWithReservationsIsOnlyDeactivated() {
        User manager = login("demo_vadovas3");
        Service training = service("Šunų dresūra");
        assertFalse(new CompanyService().deleteService(manager, training.getId()));
        assertFalse(new DataStore().find(Service.class, training.getId()).isActive());
        Service restored = new DataStore().find(Service.class, training.getId());
        restored.setActive(true);
        new CompanyService().saveService(manager, restored);
    }

    @Test
    void reviewsOnlyOnceAndAfterCompletion() {
        User jonas = login("demo_jonas");
        ReviewService reviews = new ReviewService();
        List<Reservation> mine = new ReservationService().listFor(jonas, null);
        Reservation completed = null;
        Reservation confirmed = null;
        for (Reservation reservation : mine) {
            if (reservation.getStatus() == ReservationStatus.COMPLETED && reservation.getService().getName().equals("Šuns kirpimas"))
                completed = reservation;
            if (reservation.getStatus() == ReservationStatus.CONFIRMED) confirmed = reservation;
        }
        Long completedId = completed.getId();
        Long confirmedId = confirmed.getId();
        assertThrows(IllegalArgumentException.class, () -> reviews.create(jonas, completedId, 5, null, "dar kartą"));
        assertThrows(IllegalArgumentException.class, () -> reviews.create(jonas, confirmedId, 5, null, "per anksti"));
        RatingService.Rating rating = new RatingService().companyRating(completed.getService().getCompany().getId());
        assertTrue(rating.count() > 0);
    }

    @Test
    void commentTreeIsRecursive() {
        Company company = Transactions.read(em -> em.createQuery("select c from Company c where c.name = 'Laiminga letena'", Company.class)
                .getSingleResult());
        List<CommentNode> tree = new CommentService().tree(company.getId());
        CommentNode root = null;
        for (CommentNode node : tree) if (node.comment().getText().startsWith("Ar kerpate")) root = node;
        assertNotNull(root);
        assertEquals(2, root.replies().size());
        assertEquals("Kaina ta pati - 35 €.", root.replies().get(0).replies().get(0).replies().get(0).comment().getText());
        User ieva = login("demo_ieva");
        Comment reply = new CommentService().add(ieva, company.getId(), root.comment().getId(), "Testinis atsakymas");
        assertThrows(AccessDeniedException.class, () -> new CommentService().edit(login("demo_jonas"), reply.getId(), "ne mano"));
        assertTrue(new CommentService().edit(ieva, reply.getId(), "Pataisytas").isEdited());
        new CommentService().remove(login("demo_admin"), reply.getId());
        assertTrue(new DataStore().find(Comment.class, reply.getId()).isRemoved());
    }

    @Test
    void chatMarksMessagesAsRead() {
        User jonas = login("demo_jonas");
        MessageService messages = new MessageService();
        Reservation today = null;
        for (Reservation reservation : new ReservationService().listFor(jonas, ReservationStatus.IN_PROGRESS)) today = reservation;
        Long reservationId = today.getId();
        assertTrue(messages.unreadCounts(jonas).getOrDefault(reservationId, 0L) > 0);
        List<Message> chat = messages.openChat(jonas, reservationId);
        assertTrue(messages.isUnreadFor(jonas, chat.get(0)));
        assertEquals(0L, messages.unreadCounts(jonas).getOrDefault(reservationId, 0L));
        Message sent = messages.send(jonas, reservationId, null, "Ačiū už žinią");
        assertThrows(AccessDeniedException.class, () -> messages.edit(login("demo_tomas"), sent.getId(), "ne mano"));
        assertThrows(AccessDeniedException.class, () -> messages.openChat(login("demo_ieva"), reservationId));
    }
}
