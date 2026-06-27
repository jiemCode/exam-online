package sn.uam.exam.aiservice.service.mapper;

import static sn.uam.exam.aiservice.domain.GeneratedQuestionAsserts.*;
import static sn.uam.exam.aiservice.domain.GeneratedQuestionTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GeneratedQuestionMapperTest {

    private GeneratedQuestionMapper generatedQuestionMapper;

    @BeforeEach
    void setUp() {
        generatedQuestionMapper = new GeneratedQuestionMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getGeneratedQuestionSample1();
        var actual = generatedQuestionMapper.toEntity(generatedQuestionMapper.toDto(expected));
        assertGeneratedQuestionAllPropertiesEquals(expected, actual);
    }
}
