package com.smartexpense.mapper;

import com.smartexpense.dto.BudgetResponse;
import com.smartexpense.entity.Budget;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.YearMonth;
import java.util.List;

@Mapper(componentModel = "spring")
public interface BudgetMapper {

    @Mapping(source = "category.name", target = "categoryName", defaultValue = "Overall")
    @Mapping(source = "month", target = "month", qualifiedByName = "yearMonthToString")
    BudgetResponse toBudgetResponse(Budget budget);

    List<BudgetResponse> toBudgetResponseList(List<Budget> budgets);

    @Named("yearMonthToString")
    default String yearMonthToString(YearMonth month) {
        return month != null ? month.toString() : null;
    }
}
