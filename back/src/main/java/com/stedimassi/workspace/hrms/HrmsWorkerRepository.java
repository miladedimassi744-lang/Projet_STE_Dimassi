package com.stedimassi.workspace.hrms;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface HrmsWorkerRepository extends JpaRepository<HrmsWorker, Long> {
    List<HrmsWorker> findAllByOrderByNameAsc();

    List<HrmsWorker> findAllByActiveTrueOrderByNameAsc();
}
