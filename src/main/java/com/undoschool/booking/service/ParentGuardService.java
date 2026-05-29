package com.undoschool.booking.service;

import com.undoschool.booking.domain.ParentBookingGuard;
import com.undoschool.booking.repository.ParentBookingGuardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ParentGuardService {

    private final ParentBookingGuardRepository guardRepository;

    public ParentGuardService(ParentBookingGuardRepository guardRepository) {
        this.guardRepository = guardRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void createIfMissing(UUID parentId) {
        if (!guardRepository.existsById(parentId)) {
            guardRepository.saveAndFlush(new ParentBookingGuard(parentId));
        }
    }
}
