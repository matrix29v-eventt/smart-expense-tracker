package com.smartexpense.service;

import com.smartexpense.dto.IncomeRequest;
import com.smartexpense.dto.IncomeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface IncomeService {

    IncomeResponse createIncome(String email, IncomeRequest request);

    Page<IncomeResponse> getIncomesByUser(String email, Pageable pageable);

    IncomeResponse getIncomeById(String email, Long id);

    IncomeResponse updateIncome(String email, Long id, IncomeRequest request);

    void deleteIncome(String email, Long id);

    List<IncomeResponse> getIncomesByDateRange(String email, LocalDate start, LocalDate end);
}
