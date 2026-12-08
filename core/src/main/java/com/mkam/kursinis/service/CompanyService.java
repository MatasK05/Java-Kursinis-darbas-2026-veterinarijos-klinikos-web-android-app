package com.mkam.kursinis.service;

import com.mkam.kursinis.db.Transactions;
import com.mkam.kursinis.model.*;
import java.util.List;

//what a company manager can do with own services and caretakers
public class CompanyService {
    private final DataStore store = new DataStore();

    public List<Company> companiesFor(User user) {
        if (AccessRules.isAdmin(user)) return store.list(Company.class, "");
        Company company = AccessRules.companyOf(user);
        return company == null ? List.of() : List.of(company);
    }

    public List<Service> services(User user) {
        return Transactions.read(em -> {
            if (AccessRules.isAdmin(user))
                return em.createQuery("select s from Service s order by s.company.name, s.name", Service.class).getResultList();
            return em.createQuery("select s from Service s where s.company.id = :id order by s.name", Service.class)
                    .setParameter("id", requireCompany(user).getId())
                    .getResultList();
        });
    }

    //public list for the provider profile
    public List<Service> activeServicesOf(Long companyId) {
        return Transactions.read(em -> em.createQuery("select s from Service s where s.company.id = :id and s.active = true"
                        + " order by s.name", Service.class)
                .setParameter("id", companyId)
                .getResultList());
    }

    public List<Employee> caretakers(User user) {
        return Transactions.read(em -> {
            if (AccessRules.isAdmin(user))
                return em.createQuery("select e from Employee e order by e.surname", Employee.class).getResultList();
            return em.createQuery("select e from Employee e where e.company.id = :id order by e.surname", Employee.class)
                    .setParameter("id", requireCompany(user).getId())
                    .getResultList();
        });
    }

    public List<Employee> caretakersOfCompany(Long companyId) {
        return Transactions.read(em -> em.createQuery("select e from Employee e where e.company.id = :id order by e.surname", Employee.class)
                .setParameter("id", companyId)
                .getResultList());
    }

    public Service saveService(User user, Service service) {
        AccessRules.requireCompany(user, service.getCompany().getId());
        if (service.getId() != null) {
            //manager can not move a foreign service into his company
            Service existing = store.find(Service.class, service.getId());
            AccessRules.requireCompany(user, existing.getCompany().getId());
        }
        return store.save(service);
    }

    //returns false when the service was only deactivated
    public boolean deleteService(User user, Long serviceId) {
        Service service = store.find(Service.class, serviceId);
        AccessRules.requireCompany(user, service.getCompany().getId());
        return store.delete(Service.class, serviceId);
    }

    public void setUnavailable(User user, Long serviceId, boolean unavailable) {
        Transactions.run(em -> {
            Service service = Transactions.required(em, Service.class, serviceId, "Paslauga");
            AccessRules.requireCompany(user, service.getCompany().getId());
            service.setTemporarilyUnavailable(unavailable);
        });
    }

    public Employee saveCaretaker(User user, Employee employee) {
        AccessRules.requireCompany(user, employee.getCompany().getId());
        if (employee.getId() != null) {
            Employee existing = store.find(Employee.class, employee.getId());
            AccessRules.requireCompany(user, existing.getCompany().getId());
        }
        return store.save(employee);
    }

    public Company saveCompany(User user, Company company) {
        if (company.getId() == null) AccessRules.requireAdmin(user);
        else AccessRules.requireCompany(user, company.getId());
        if (company.getAddress() != null) store.save(company.getAddress());
        return store.save(company);
    }

    private Company requireCompany(User user) {
        Company company = AccessRules.companyOf(user);
        if (company == null) throw new IllegalArgumentException("Naudotojas nepriskirtas įmonei.");
        return company;
    }
}
