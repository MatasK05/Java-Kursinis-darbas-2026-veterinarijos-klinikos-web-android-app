package com.mkam.kursinis.desktop;

import com.mkam.kursinis.model.Company;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.ArrayList;
import java.util.List;

//main window, tabs depend on the role
public class MainController {
    @FXML private TabPane tabs;
    @FXML private Menu sectionsMenu;
    @FXML private MenuItem companyMenuItem;
    @FXML private Label userLabel;
    @FXML private Label roleLabel;
    private final List<RefreshableTab> sections = new ArrayList<>();

    @FXML
    private void initialize() {
        userLabel.setText(Session.getUser().getFullName() + " (" + Session.getUser().getUsername() + ")");
        roleLabel.setText(Session.getUser().getRole() + (Session.getCompany() == null ? "" : " · " + Session.getCompany()));
        if (Session.isAdmin()) addSection(new DataTab());
        addSection(new ServicesTab());
        addSection(new StaffTab());
        addSection(new ReservationsTab());
        addSection(new CalendarTab());
        addSection(new CommentsTab());
        addSection(new ReviewsTab());
        companyMenuItem.setVisible(!Session.isAdmin());
        //refresh a tab when it is opened
        tabs.getSelectionModel().selectedIndexProperty().addListener((observable, before, index) -> {
            if (index.intValue() >= 0) sections.get(index.intValue()).refresh();
        });
        sections.get(0).refresh();
    }

    private void addSection(RefreshableTab section) {
        sections.add(section);
        Tab tab = section.getTab();
        tabs.getTabs().add(tab);
        MenuItem item = new MenuItem(tab.getText());
        item.setOnAction(event -> tabs.getSelectionModel().select(tab));
        sectionsMenu.getItems().add(item);
    }

    @FXML
    private void refreshTab() {
        sections.get(tabs.getSelectionModel().getSelectedIndex()).refresh();
    }

    @FXML
    private void editCompany() {
        Company company = Session.getCompany();
        if (company != null && CompanyEditor.open(company, false)) refreshTab();
    }

    @FXML
    private void logout() {
        try {
            Session.setUser(null);
            MainApplication.showLogin();
        } catch (Exception error) {
            Ui.error(error);
        }
    }

    @FXML
    private void exit() {
        Platform.exit();
    }

    @FXML
    private void about() {
        Ui.info("Gyvūnų paslaugų sistema.\nDarbalaukio programa administratoriams ir paslaugų įmonių vadovams.\n"
                + "Matas Kaminskas, PRIf-24/3.");
    }
}
