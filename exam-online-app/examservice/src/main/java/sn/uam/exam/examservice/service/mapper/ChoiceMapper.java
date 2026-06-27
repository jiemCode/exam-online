package sn.uam.exam.examservice.service.mapper;

import org.mapstruct.*;
import sn.uam.exam.examservice.domain.Choice;
import sn.uam.exam.examservice.domain.Question;
import sn.uam.exam.examservice.service.dto.ChoiceDTO;
import sn.uam.exam.examservice.service.dto.QuestionDTO;

/**
 * Mapper for the entity {@link Choice} and its DTO {@link ChoiceDTO}.
 */
@Mapper(componentModel = "spring")
public interface ChoiceMapper extends EntityMapper<ChoiceDTO, Choice> {
    @Mapping(target = "question", source = "question", qualifiedByName = "questionId")
    ChoiceDTO toDto(Choice s);

    @Named("questionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    QuestionDTO toDtoQuestionId(Question question);
}
