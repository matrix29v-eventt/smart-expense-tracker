package com.smartexpense.mapper;

import com.smartexpense.dto.ExpenseResponse;
import com.smartexpense.entity.Expense;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ExpenseMapper {

    @Mapping(source = "category.name", target = "categoryName")
    ExpenseResponse toExpenseResponse(Expense expense);

    List<ExpenseResponse> toExpenseResponseList(List<Expense> expenses);
}
