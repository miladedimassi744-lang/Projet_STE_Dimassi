package com.stedimassi.workspace.hrms;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyMoneyMovementRepository extends JpaRepository<CompanyMoneyMovement, Long> {
    List<CompanyMoneyMovement> findAllByCategoryOrderByOccurredOnDescCreatedAtDesc(String category);
}
