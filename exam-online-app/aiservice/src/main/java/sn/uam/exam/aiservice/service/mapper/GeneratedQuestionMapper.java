package sn.uam.exam.aiservice.service.mapper;

import org.mapstruct.*;
import sn.uam.exam.aiservice.domain.GeneratedQuestion;
import sn.uam.exam.aiservice.domain.GenerationRequest;
import sn.uam.exam.aiservice.service.dto.GeneratedQuestionDTO;
import sn.uam.exam.aiservice.service.dto.GenerationRequestDTO;

/**
 * Mapper for the entity {@link GeneratedQuestion} and its DTO {@link GeneratedQuestionDTO}.
 */
@Mapper(componentModel = "spring")
public interface GeneratedQuestionMapper extends EntityMapper<GeneratedQuestionDTO, GeneratedQuestion> {
    @Mapping(target = "request", source = "request", qualifiedByName = "generationRequestId")
    GeneratedQuestionDTO toDto(GeneratedQuestion s);

    @Named("generationRequestId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    GenerationRequestDTO toDtoGenerationRequestId(GenerationRequest generationRequest);
}
