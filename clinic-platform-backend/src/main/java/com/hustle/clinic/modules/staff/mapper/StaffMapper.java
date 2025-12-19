package com.hustle.clinic.modules.staff.mapper;

import com.hustle.clinic.modules.staff.dto.DoctorResponse;
import com.hustle.clinic.modules.staff.dto.NurseResponse;
import com.hustle.clinic.modules.staff.dto.StaffResponse;
import com.hustle.clinic.modules.staff.entity.Doctor;
import com.hustle.clinic.modules.staff.entity.Nurse;
import com.hustle.clinic.modules.staff.entity.Staff;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper for Staff entity and DTOs
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface StaffMapper {
    
    /**
     * Convert staff entity to response DTO
     * 
     * @param staff Staff entity
     * @return Staff response DTO
     */
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "clinic.id", target = "clinicId")
    @Mapping(source = "clinic.name", target = "clinicName")
    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    StaffResponse toResponse(Staff staff);
    
    /**
     * Convert doctor entity to response DTO
     * 
     * @param doctor Doctor entity
     * @return Doctor response DTO
     */
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "clinic.id", target = "clinicId")
    @Mapping(source = "clinic.name", target = "clinicName")
    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    DoctorResponse toDoctorResponse(Doctor doctor);
    
    /**
     * Convert nurse entity to response DTO
     * 
     * @param nurse Nurse entity
     * @return Nurse response DTO
     */
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "clinic.id", target = "clinicId")
    @Mapping(source = "clinic.name", target = "clinicName")
    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    NurseResponse toNurseResponse(Nurse nurse);
}
