package sn.uam.exam.examservice.service.mapper;

import org.mapstruct.*;
import sn.uam.exam.examservice.domain.Quiz;
import sn.uam.exam.examservice.domain.Submission;
import sn.uam.exam.examservice.service.dto.QuizDTO;
import sn.uam.exam.examservice.service.dto.SubmissionDTO;

/**
 * Mapper for the entity {@link Submission} and its DTO {@link SubmissionDTO}.
 */
@Mapper(componentModel = "spring")
public interface SubmissionMapper extends EntityMapper<SubmissionDTO, Submission> {
    @Mapping(target = "quiz", source = "quiz", qualifiedByName = "quizTitle")
    SubmissionDTO toDto(Submission s);

    @Named("quizTitle")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "title", source = "title")
    QuizDTO toDtoQuizTitle(Quiz quiz);
}
