package sn.uam.exam.aiservice.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.uam.exam.aiservice.web.rest.TestUtil;

class GenerationRequestDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GenerationRequestDTO.class);
        GenerationRequestDTO generationRequestDTO1 = new GenerationRequestDTO();
        generationRequestDTO1.setId(1L);
        GenerationRequestDTO generationRequestDTO2 = new GenerationRequestDTO();
        assertThat(generationRequestDTO1).isNotEqualTo(generationRequestDTO2);
        generationRequestDTO2.setId(generationRequestDTO1.getId());
        assertThat(generationRequestDTO1).isEqualTo(generationRequestDTO2);
        generationRequestDTO2.setId(2L);
        assertThat(generationRequestDTO1).isNotEqualTo(generationRequestDTO2);
        generationRequestDTO1.setId(null);
        assertThat(generationRequestDTO1).isNotEqualTo(generationRequestDTO2);
    }
}
