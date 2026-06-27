package sn.uam.exam.examservice.service.mapper;

import org.mapstruct.*;
import sn.uam.exam.examservice.domain.Answer;
import sn.uam.exam.examservice.domain.Submission;
import sn.uam.exam.examservice.service.dto.AnswerDTO;
import sn.uam.exam.examservice.service.dto.SubmissionDTO;

/**
 * Mapper for the entity {@link Answer} and its DTO {@link AnswerDTO}.
 */
@Mapper(componentModel = "spring")
public interface AnswerMapper extends EntityMapper<AnswerDTO, Answer> {
    @Mapping(target = "submission", source = "submission", qualifiedByName = "submissionId")
    AnswerDTO toDto(Answer s);

    @Named("submissionId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    SubmissionDTO toDtoSubmissionId(Submission submission);
}
