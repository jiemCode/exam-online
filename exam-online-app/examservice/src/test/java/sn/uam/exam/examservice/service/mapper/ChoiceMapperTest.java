package sn.uam.exam.examservice.service.mapper;

import static sn.uam.exam.examservice.domain.ChoiceAsserts.*;
import static sn.uam.exam.examservice.domain.ChoiceTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChoiceMapperTest {

    private ChoiceMapper choiceMapper;

    @BeforeEach
    void setUp() {
        choiceMapper = new ChoiceMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getChoiceSample1();
        var actual = choiceMapper.toEntity(choiceMapper.toDto(expected));
        assertChoiceAllPropertiesEquals(expected, actual);
    }
}
