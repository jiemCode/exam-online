package sn.uam.exam.aiservice.service.mapper;

import org.mapstruct.*;
import sn.uam.exam.aiservice.domain.GenerationRequest;
import sn.uam.exam.aiservice.service.dto.GenerationRequestDTO;

/**
 * Mapper for the entity {@link GenerationRequest} and its DTO {@link GenerationRequestDTO}.
 */
@Mapper(componentModel = "spring")
public interface GenerationRequestMapper extends EntityMapper<GenerationRequestDTO, GenerationRequest> {}
