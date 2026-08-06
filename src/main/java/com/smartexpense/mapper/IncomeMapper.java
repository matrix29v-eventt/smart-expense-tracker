package com.smartexpense.mapper;

import com.smartexpense.dto.IncomeResponse;
import com.smartexpense.entity.Income;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IncomeMapper {

    IncomeResponse toIncomeResponse(Income income);

    List<IncomeResponse> toIncomeResponseList(List<Income> incomes);
}
