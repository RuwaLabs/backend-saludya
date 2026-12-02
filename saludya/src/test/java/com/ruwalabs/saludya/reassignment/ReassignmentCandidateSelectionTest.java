package com.ruwalabs.saludya.reassignment;

import com.ruwalabs.saludya.reassignment.application.commands.SendReassignmentOfferCommand;
import com.ruwalabs.saludya.reassignment.application.internal.commandservices.ReassignmentCommandServiceImpl;
import com.ruwalabs.saludya.reassignment.application.internal.outboundservices.acl.AppointmentLookupService;
import com.ruwalabs.saludya.reassignment.application.internal.outboundservices.acl.HospitalConfigurationService;
import com.ruwalabs.saludya.reassignment.application.internal.outboundservices.acl.PatientAccessService;
import com.ruwalabs.saludya.reassignment.domain.model.aggregates.ReassignmentOffer;
import com.ruwalabs.saludya.reassignment.domain.repositories.ReassignmentOfferRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReassignmentCandidateSelectionTest {

    @Test
    void rejectsPreviouslyOfferedCandidateAndStopsWhenNoOtherCandidateExists() {
        var repository = mock(ReassignmentOfferRepository.class);
        var appointments = mock(AppointmentLookupService.class);
        var config = mock(HospitalConfigurationService.class);
        var patients = mock(PatientAccessService.class);
        var service = new ReassignmentCommandServiceImpl(repository, appointments, config, patients);
        when(repository.findOfferedAppointmentIds(11L, 21L)).thenReturn(Set.of(31L));
        when(appointments.findNextCandidateByBookingOrder(21L, 11L, Set.of(31L)))
                .thenReturn(Optional.empty());

        assertTrue(service.sendReassignmentOffer(new SendReassignmentOfferCommand(11L, 21L)).isEmpty());

        verify(appointments).findNextCandidateByBookingOrder(21L, 11L, Set.of(31L));
        verify(repository, never()).save(any(ReassignmentOffer.class));
    }

    @Test
    void advancesToTheNextEligibleCandidateInTheSameChain() {
        var repository = mock(ReassignmentOfferRepository.class);
        var appointments = mock(AppointmentLookupService.class);
        var config = mock(HospitalConfigurationService.class);
        var patients = mock(PatientAccessService.class);
        var service = new ReassignmentCommandServiceImpl(repository, appointments, config, patients);
        when(repository.findOfferedAppointmentIds(11L, 21L)).thenReturn(Set.of(31L));
        when(appointments.findNextCandidateByBookingOrder(21L, 11L, Set.of(31L)))
                .thenReturn(Optional.of(32L));
        when(appointments.timeSlotOfAppointment(32L)).thenReturn(22L);
        when(config.reassignmentResponseTimeoutMinutes()).thenReturn(10);
        when(repository.save(any(ReassignmentOffer.class))).thenAnswer(invocation -> {
            ReassignmentOffer offer = invocation.getArgument(0);
            return new ReassignmentOffer(50L, offer.getAppointmentId(), offer.getOriginalAppointmentId(),
                    offer.getFreedTimeSlotId(), offer.getCandidateTimeSlotId(), offer.getStatus(),
                    offer.getOfferedAt(), offer.getRespondedAt(), offer.getExpiresAt());
        });

        assertEquals(Optional.of(50L), service.sendReassignmentOffer(new SendReassignmentOfferCommand(11L, 21L)));
        verify(repository).save(any(ReassignmentOffer.class));
    }
}
