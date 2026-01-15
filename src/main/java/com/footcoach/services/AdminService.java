package com.footcoach.services;

import com.footcoach.dao.PersonneDAO;
import com.footcoach.models.Coach;
import com.footcoach.models.Staff;
import java.util.List;

/**
 * Service pour les actions d'administration (création/listing de coachs et staffs)
 */
public class AdminService {

    private final PersonneDAO personneDAO;

    public AdminService() {
        this.personneDAO = new PersonneDAO();
    }

    public List<Coach> listCoachs() {
        return personneDAO.getAllCoachs();
    }

    public List<Staff> listStaffs() {
        return personneDAO.getAllStaffs();
    }

    public void createCoach(Coach coach) {
        personneDAO.create(coach);
    }

    public void createStaff(Staff staff) {
        personneDAO.create(staff);
    }

    public void updateCoach(Coach coach) {
        personneDAO.updateCoach(coach);
    }

    public void updateStaff(Staff staff) {
        personneDAO.updateStaff(staff);
    }

    public void deletePersonne(int idPersonne) {
        personneDAO.delete(idPersonne);
    }
}
