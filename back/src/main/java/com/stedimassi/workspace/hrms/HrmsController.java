package com.stedimassi.workspace.hrms;

import java.time.LocalDate;
import java.util.List;

import com.stedimassi.workspace.hrms.HrmsDtos.ActiveRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.AdvanceRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.AdvanceResponse;
import com.stedimassi.workspace.hrms.HrmsDtos.AttendanceRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.WorkerRequest;
import com.stedimassi.workspace.hrms.HrmsDtos.WorkerResponse;
import com.stedimassi.workspace.security.SessionAuthentication;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hrms")
public class HrmsController {
    private final HrmsService hrms;

    public HrmsController(HrmsService hrms) {
        this.hrms = hrms;
    }

    @GetMapping("/workers")
    public List<WorkerResponse> getWorkers(
            @RequestParam LocalDate weekStart,
            @RequestParam(defaultValue = "false") boolean includeInactive,
            HttpSession session
    ) {
        SessionAuthentication.requireUserId(session);
        return hrms.getWorkers(weekStart, includeInactive);
    }

    @PostMapping("/workers")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkerResponse createWorker(
            @Valid @RequestBody WorkerRequest request,
            HttpSession session
    ) {
        SessionAuthentication.requireUserId(session);
        return hrms.createWorker(request);
    }

    @PutMapping("/workers/{workerId}")
    public WorkerResponse updateWorker(
            @PathVariable Long workerId,
            @Valid @RequestBody WorkerRequest request,
            HttpSession session
    ) {
        SessionAuthentication.requireUserId(session);
        return hrms.updateWorker(workerId, request);
    }

    @PatchMapping("/workers/{workerId}/active")
    public WorkerResponse setWorkerActive(
            @PathVariable Long workerId,
            @Valid @RequestBody ActiveRequest request,
            HttpSession session
    ) {
        SessionAuthentication.requireUserId(session);
        return hrms.setWorkerActive(workerId, request);
    }

    @PutMapping("/workers/{workerId}/attendance/{workDate}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setAttendance(
            @PathVariable Long workerId,
            @PathVariable LocalDate workDate,
            @Valid @RequestBody AttendanceRequest request,
            HttpSession session
    ) {
        SessionAuthentication.requireUserId(session);
        hrms.setAttendance(workerId, workDate, request.status());
    }

    @DeleteMapping("/workers/{workerId}/attendance/{workDate}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearAttendance(
            @PathVariable Long workerId,
            @PathVariable LocalDate workDate,
            HttpSession session
    ) {
        SessionAuthentication.requireUserId(session);
        hrms.clearAttendance(workerId, workDate);
    }

    @GetMapping("/advances")
    public List<AdvanceResponse> getAdvances(HttpSession session) {
        SessionAuthentication.requireUserId(session);
        return hrms.getAdvances();
    }

    @PostMapping("/advances")
    @ResponseStatus(HttpStatus.CREATED)
    public AdvanceResponse createAdvance(
            @Valid @RequestBody AdvanceRequest request,
            HttpSession session
    ) {
        Long userId = SessionAuthentication.requireUserId(session);
        return hrms.createAdvance(request, userId);
    }
}
