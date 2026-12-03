package com.stedimassi.workspace.hrms;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class HrmsDtos {
    private HrmsDtos() {
    }

    public record WorkerRequest(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 80) String role,
            @Size(max = 30) String phone,
            @NotNull @DecimalMin("0.000") @Digits(integer = 10, fraction = 3) BigDecimal weeklySalary
    ) {
    }

    public record WorkerResponse(
            Long id,
            String name,
            String role,
            String phone,
            BigDecimal weeklySalary,
            boolean active,
            Map<String, AttendanceStatus> attendance
    ) {
    }

    public record AttendanceRequest(@NotNull AttendanceStatus status) {
    }

    public record ActiveRequest(@NotNull Boolean active) {
    }

    public record AdvanceRequest(
            @NotNull @Positive Long workerId,
            @NotNull @DecimalMin(value = "0.001") @Digits(integer = 10, fraction = 3) BigDecimal amount,
            @NotNull LocalDate date,
            @Size(max = 160) String note
    ) {
    }

    public record AdvanceResponse(
            Long id,
            Long workerId,
            String workerName,
            BigDecimal amount,
            LocalDate date,
            LocalDate weekStart,
            String note,
            CashDirection direction,
            String category
    ) {
    }
}
