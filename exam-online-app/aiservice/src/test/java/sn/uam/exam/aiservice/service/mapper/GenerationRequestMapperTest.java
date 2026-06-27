package sn.uam.exam.aiservice.service.mapper;

import static sn.uam.exam.aiservice.domain.GenerationRequestAsserts.*;
import static sn.uam.exam.aiservice.domain.GenerationRequestTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GenerationRequestMapperTest {

    private GenerationRequestMapper generationRequestMapper;

    @BeforeEach
    void setUp() {
        generationRequestMapper = new GenerationRequestMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getGenerationRequestSample1();
        var actual = generationRequestMapper.toEntity(generationRequestMapper.toDto(expected));
        assertGenerationRequestAllPropertiesEquals(expected, actual);
    }
}
