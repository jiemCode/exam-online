package sn.uam.exam.examservice.service.mapper;

import org.mapstruct.*;
import sn.uam.exam.examservice.domain.Quiz;
import sn.uam.exam.examservice.service.dto.QuizDTO;

/**
 * Mapper for the entity {@link Quiz} and its DTO {@link QuizDTO}.
 */
@Mapper(componentModel = "spring")
public interface QuizMapper extends EntityMapper<QuizDTO, Quiz> {}
