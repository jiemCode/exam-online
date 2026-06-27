package sn.uam.exam.aiservice.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import sn.uam.exam.aiservice.web.rest.TestUtil;

class GeneratedQuestionDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(GeneratedQuestionDTO.class);
        GeneratedQuestionDTO generatedQuestionDTO1 = new GeneratedQuestionDTO();
        generatedQuestionDTO1.setId(1L);
        GeneratedQuestionDTO generatedQuestionDTO2 = new GeneratedQuestionDTO();
        assertThat(generatedQuestionDTO1).isNotEqualTo(generatedQuestionDTO2);
        generatedQuestionDTO2.setId(generatedQuestionDTO1.getId());
        assertThat(generatedQuestionDTO1).isEqualTo(generatedQuestionDTO2);
        generatedQuestionDTO2.setId(2L);
        assertThat(generatedQuestionDTO1).isNotEqualTo(generatedQuestionDTO2);
        generatedQuestionDTO1.setId(null);
        assertThat(generatedQuestionDTO1).isNotEqualTo(generatedQuestionDTO2);
    }
}
