package com.stedimassi.workspace.hrms;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.stedimassi.workspace.hrms.HrmsDtos.ActiveRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.AdvanceRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.AdvanceResponse;
import com.stedimassi.workspace.hrms.HrmsDtos.WorkerRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.WorkerResponse;
import com.stedimassi.workspace.user.AppUser;
import com.stedimassi.workspace.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HrmsService {
    private final HrmsWorkerRepository workers;
    private final AttendanceRecordRepository attendance;
    private final CompanyMoneyMovementRepository movements;
    private final AppUserRepository users;

    public HrmsService(
            HrmsWorkerRepository workers,
            AttendanceRecordRepository attendance,
            CompanyMoneyMovementRepository movements,
            AppUserRepository users
    ) {
        this.workers = workers;
        this.attendance = attendance;
        this.movements = movements;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<WorkerResponse> getWorkers(LocalDate weekStart, boolean includeInactive) {
        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The week must start on Monday.");
        }

        List<HrmsWorker> workerList = includeInactive
                ? workers.findAllByOrderByNameAsc()
                : workers.findAllByActiveTrueOrderByNameAsc();
        if (workerList.isEmpty()) {
            return List.of();
        }

        List<Long> workerIds = workerList.stream().map(HrmsWorker::getId).toList();
        Map<Long, Map<String, AttendanceStatus>> attendanceByWorker = new HashMap<>();
        attendance.findAllByWorker_IdInAndWorkDateBetween(
                        workerIds,
                        weekStart,
                        weekStart.plusDays(5)
                )
                .forEach(record -> attendanceByWorker
                        .computeIfAbsent(record.getWorker().getId(), ignored -> new HashMap<>())
                        .put(record.getWorkDate().toString(), record.getStatus()));

        return workerList.stream()
                .map(worker -> toWorkerResponse(
                        worker,
                        attendanceByWorker.getOrDefault(worker.getId(), Map.of())
                ))
                .toList();
    }

    @Transactional
    public WorkerResponse createWorker(WorkerRequest request) {
        HrmsWorker worker = workers.save(new HrmsWorker(
                request.name().trim(),
                normalize(request.role()),
                normalize(request.phone()),
                request.weeklySalary()
        ));
        return toWorkerResponse(worker, Map.of());
    }

    @Transactional
    public WorkerResponse updateWorker(Long workerId, WorkerRequest request) {
        HrmsWorker worker = findWorker(workerId);
        worker.updateProfile(
                request.name().trim(),
                normalize(request.role()),
                normalize(request.phone()),
                request.weeklySalary()
        );
        return toWorkerResponse(workers.save(worker), Map.of());
    }

    @Transactional
    public WorkerResponse setWorkerActive(Long workerId, ActiveRequest request) {
        HrmsWorker worker = findWorker(workerId);
        worker.setActive(request.active());
        return toWorkerResponse(workers.save(worker), Map.of());
    }

    @Transactional
    public void setAttendance(Long workerId, LocalDate workDate, AttendanceStatus status) {
        if (workDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Attendance is recorded Monday to Saturday.");
        }

        HrmsWorker worker = findWorker(workerId);
        if (!worker.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Archived workers cannot receive attendance.");
        }

        AttendanceRecord record = attendance.findByWorker_IdAndWorkDate(workerId, workDate)
                .map(existing -> {
                    existing.setStatus(status);
                    return existing;
                })
                .orElseGet(() -> new AttendanceRecord(worker, workDate, status));
        attendance.save(record);
    }

    @Transactional
    public void clearAttendance(Long workerId, LocalDate workDate) {
        findWorker(workerId);
        attendance.deleteByWorker_IdAndWorkDate(workerId, workDate);
    }

    @Transactional(readOnly = true)
    public List<AdvanceResponse> getAdvances() {
        return movements.findAllByCategoryOrderByOccurredOnDescCreatedAtDesc(
                        CompanyMoneyMovement.WORKER_ADVANCE_CATEGORY
                )
                .stream()
                .map(this::toAdvanceResponse)
                .toList();
    }

    @Transactional
    public AdvanceResponse createAdvance(AdvanceRequest request, Long userId) {
        HrmsWorker worker = findWorker(request.workerId());
        if (!worker.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An advance cannot be given to an archived worker.");
        }

        AppUser createdBy = users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
        CompanyMoneyMovement movement = movements.save(new CompanyMoneyMovement(
                CashDirection.OUTFLOW,
                CompanyMoneyMovement.WORKER_ADVANCE_CATEGORY,
                worker,
                request.amount(),
                request.date(),
                normalize(request.note()),
                createdBy
        ));
        return toAdvanceResponse(movement);
    }

    private HrmsWorker findWorker(Long workerId) {
        return workers.findById(workerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Worker not found."));
    }

    private WorkerResponse toWorkerResponse(
            HrmsWorker worker,
            Map<String, AttendanceStatus> workerAttendance
    ) {
        return new WorkerResponse(
                worker.getId(),
                worker.getName(),
                worker.getRole(),
                worker.getPhone(),
                worker.getWeeklySalary(),
                worker.isActive(),
                Map.copyOf(workerAttendance)
        );
    }

    private AdvanceResponse toAdvanceResponse(CompanyMoneyMovement movement) {
        HrmsWorker worker = movement.getWorker();
        return new AdvanceResponse(
                movement.getId(),
                worker == null ? null : worker.getId(),
                worker == null ? "Entreprise" : worker.getName(),
                movement.getAmount(),
                movement.getOccurredOn(),
                weekStart(movement.getOccurredOn()),
                movement.getDescription(),
                movement.getDirection(),
                movement.getCategory()
        );
    }

    private LocalDate weekStart(LocalDate date) {
        return date.minusDays(date.getDayOfWeek().getValue() - 1L);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
