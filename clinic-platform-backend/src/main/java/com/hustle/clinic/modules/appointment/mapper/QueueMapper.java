package com.hustle.clinic.modules.appointment.mapper;

import com.hustle.clinic.modules.appointment.dto.QueueResponse;
import com.hustle.clinic.modules.appointment.entity.Queue;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QueueMapper {

    /**
     * Map Queue entity to QueueResponse
     */
    @Mapping(target = "formattedQueueNumber", expression = "java(queue.getFormattedQueueNumber())")
    QueueResponse toResponse(Queue queue);
}
