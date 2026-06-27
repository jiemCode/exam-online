package sn.uam.exam.examservice.service.mapper;

import org.mapstruct.*;
import sn.uam.exam.examservice.domain.Question;
import sn.uam.exam.examservice.domain.Quiz;
import sn.uam.exam.examservice.service.dto.QuestionDTO;
import sn.uam.exam.examservice.service.dto.QuizDTO;

/**
 * Mapper for the entity {@link Question} and its DTO {@link QuestionDTO}.
 */
@Mapper(componentModel = "spring")
public interface QuestionMapper extends EntityMapper<QuestionDTO, Question> {
    @Mapping(target = "quiz", source = "quiz", qualifiedByName = "quizTitle")
    QuestionDTO toDto(Question s);

    @Named("quizTitle")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    QuizDTO toDtoQuizTitle(Quiz quiz);
}
