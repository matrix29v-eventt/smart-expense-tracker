package com.smartexpense.mapper;

import com.smartexpense.dto.SavingsGoalResponse;
import com.smartexpense.entity.SavingsGoal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SavingsGoalMapper {

    SavingsGoalResponse toSavingsGoalResponse(SavingsGoal savingsGoal);

    List<SavingsGoalResponse> toSavingsGoalResponseList(List<SavingsGoal> savingsGoals);
}
