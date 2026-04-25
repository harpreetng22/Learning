package com.library.service;

import com.library.model.Patron;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

public class PatronService {
    private static final Logger logger = Logger.getLogger(PatronService.class.getName());
    private final List<Patron> patrons;

    public PatronService() {
        this.patrons = new ArrayList<>();
    }

    public void addPatron(Patron patron) {
        if (patron == null) {
            throw new IllegalArgumentException("Patron cannot be null");
        }
        if (findById(patron.getId()) != null) {
            throw new IllegalArgumentException("A patron with ID " + patron.getId() + " already exists");
        }
        patrons.add(patron);
        logger.info("Patron registered: " + patron.getName());
    }

    public void updatePatron(String id, String newName, String newEmail, String newPhone) {
        Patron patron = findById(id);
        if (patron == null) {
            throw new IllegalArgumentException("No patron found with ID: " + id);
        }
        patron.setName(newName);
        patron.setEmail(newEmail);
        patron.setPhone(newPhone);
        logger.info("Patron updated: " + patron);
    }

    public Patron findById(String id) {
        return patrons.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    public List<Patron> getAllPatrons() {
        return Collections.unmodifiableList(patrons);
    }
}
