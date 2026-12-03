package com.stedimassi.workspace.hrms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import com.stedimassi.workspace.hrms.HrmsDtos.AdvanceRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.WorkerRequest;
import com.stedimassi.workspace.user.AppUser;
import com.stedimassi.workspace.user.AppUserRepository;
import org.junit.jupiter.api.Test;

class HrmsServiceTest {
    private final HrmsWorkerRepository workers = mock(HrmsWorkerRepository.class);
    private final AttendanceRecordRepository attendance = mock(AttendanceRecordRepository.class);
    private final CompanyMoneyMovementRepository movements = mock(CompanyMoneyMovementRepository.class);
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final HrmsService service = new HrmsService(workers, attendance, movements, users);

    @Test
    void createsWorkerWithNormalizedProfileFields() {
        when(workers.save(any(HrmsWorker.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.createWorker(new WorkerRequest(
                "  Amina Ben Ali  ",
                "  Soudeuse ",
                null,
                new BigDecimal("600.000")
        ));

        var saved = org.mockito.ArgumentCaptor.forClass(HrmsWorker.class);
        verify(workers).save(saved.capture());
        assertEquals("Amina Ben Ali", saved.getValue().getName());
        assertEquals("Soudeuse", saved.getValue().getRole());
        assertEquals("", saved.getValue().getPhone());
        assertEquals(new BigDecimal("600.000"), saved.getValue().getWeeklySalary());
    }

    @Test
    void recordsAdvanceAsAnOutgoingCompanyMovement() {
        HrmsWorker worker = mock(HrmsWorker.class);
        AppUser user = mock(AppUser.class);
        when(workers.findById(3L)).thenReturn(Optional.of(worker));
        when(worker.isActive()).thenReturn(true);
        when(worker.getId()).thenReturn(3L);
        when(worker.getName()).thenReturn("Amina Ben Ali");
        when(users.findById(7L)).thenReturn(Optional.of(user));
        when(movements.save(any(CompanyMoneyMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.createAdvance(
                new AdvanceRequest(3L, new BigDecimal("50.000"), LocalDate.of(2026, 12, 2), "Mid-week advance"),
                7L
        );

        var saved = org.mockito.ArgumentCaptor.forClass(CompanyMoneyMovement.class);
        verify(movements).save(saved.capture());
        assertEquals(CashDirection.OUTFLOW, saved.getValue().getDirection());
        assertEquals(CompanyMoneyMovement.WORKER_ADVANCE_CATEGORY, saved.getValue().getCategory());
        assertEquals(new BigDecimal("50.000"), response.amount());
        assertEquals("Amina Ben Ali", response.workerName());
        assertEquals(LocalDate.of(2026, 11, 30), response.weekStart());
    }

    @Test
    void updatesAnExistingAttendanceRecordInsteadOfAddingADuplicate() {
        HrmsWorker worker = mock(HrmsWorker.class);
        AttendanceRecord existing = mock(AttendanceRecord.class);
        LocalDate workDate = LocalDate.of(2026, 12, 2);
        when(workers.findById(3L)).thenReturn(Optional.of(worker));
        when(worker.isActive()).thenReturn(true);
        when(attendance.findByWorker_IdAndWorkDate(3L, workDate)).thenReturn(Optional.of(existing));

        service.setAttendance(3L, workDate, AttendanceStatus.HALF_DAY);

        verify(existing).setStatus(AttendanceStatus.HALF_DAY);
        verify(attendance).save(existing);
    }
}
