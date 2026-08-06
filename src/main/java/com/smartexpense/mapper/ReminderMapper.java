package com.smartexpense.mapper;

import com.smartexpense.dto.ReminderResponse;
import com.smartexpense.entity.Reminder;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReminderMapper {

    ReminderResponse toReminderResponse(Reminder reminder);

    List<ReminderResponse> toReminderResponseList(List<Reminder> reminders);
}
