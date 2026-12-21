package com.christianmagnani.bibliotech.services;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.christianmagnani.bibliotech.entities.User;
import com.christianmagnani.bibliotech.enums.Role;
import com.christianmagnani.bibliotech.exceptions.ForbiddenException;

/**
 * Regola ricorrente: un'operazione e' permessa a chi possiede la risorsa
 * oppure a chi lavora in biblioteca. Scritta una volta sola.
 */
@Component
public class OwnershipChecker {

    public boolean isStaff(User user) {
        return user.getRole() == Role.LIBRARIAN || user.getRole() == Role.ADMIN;
    }

    public void requireOwnerOrStaff(User current, UUID ownerId, String cosa) {
        if (!isStaff(current) && !current.getId().equals(ownerId))
            throw new ForbiddenException("Non puoi accedere " + cosa + " di un altro utente");
    }

    public void requireOwner(User current, UUID ownerId, String cosa) {
        if (!current.getId().equals(ownerId))
            throw new ForbiddenException("Non puoi modificare " + cosa + " di un altro utente");
    }
}
