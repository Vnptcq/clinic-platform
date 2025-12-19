package com.hustle.clinic.modules.appointment.mapper;

import com.hustle.clinic.modules.appointment.dto.AppointmentResponse;
import com.hustle.clinic.modules.appointment.dto.CreateAppointmentRequest;
import com.hustle.clinic.modules.appointment.dto.UpdateAppointmentRequest;
import com.hustle.clinic.modules.appointment.entity.Appointment;
import org.mapstruct.*;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AppointmentMapper {

    /**
     * Map CreateAppointmentRequest to Appointment entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clinicId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "checkedInAt", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "cancellationReason", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    Appointment toEntity(CreateAppointmentRequest request);

    /**
     * Map Appointment entity to AppointmentResponse
     */
    AppointmentResponse toResponse(Appointment appointment);

    /**
     * Update existing Appointment entity with data from UpdateAppointmentRequest
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "clinicId", ignore = true)
    @Mapping(target = "patientId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "checkedInAt", ignore = true)
    @Mapping(target = "startedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "cancelledAt", ignore = true)
    @Mapping(target = "cancellationReason", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntity(UpdateAppointmentRequest request, @MappingTarget Appointment appointment);
}
