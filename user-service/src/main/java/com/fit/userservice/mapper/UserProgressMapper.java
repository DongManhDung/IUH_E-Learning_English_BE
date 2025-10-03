package com.fit.userservice.mapper;

import com.fit.userservice.dto.UserProgressDTO;
import com.fit.userservice.entity.UserProgress;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserProgressMapper {
    @Mapping(target="studyDates",ignore=true)
    UserProgress toUserProgress(UserProgressDTO progressDTO);
    UserProgressDTO toUserProgressDTO(UserProgress userProgress);
}
