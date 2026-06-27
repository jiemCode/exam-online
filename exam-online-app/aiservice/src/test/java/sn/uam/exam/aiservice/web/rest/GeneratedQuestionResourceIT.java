package sn.uam.exam.aiservice.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.uam.exam.aiservice.domain.GeneratedQuestionAsserts.*;
import static sn.uam.exam.aiservice.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import sn.uam.exam.aiservice.IntegrationTest;
import sn.uam.exam.aiservice.domain.GeneratedQuestion;
import sn.uam.exam.aiservice.domain.GenerationRequest;
import sn.uam.exam.aiservice.repository.GeneratedQuestionRepository;
import sn.uam.exam.aiservice.service.dto.GeneratedQuestionDTO;
import sn.uam.exam.aiservice.service.mapper.GeneratedQuestionMapper;

/**
 * Integration tests for the {@link GeneratedQuestionResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GeneratedQuestionResourceIT {

    private static final String DEFAULT_STATEMENT = "AAAAAAAAAA";
    private static final String UPDATED_STATEMENT = "BBBBBBBBBB";

    private static final String DEFAULT_PROPOSED_CHOICES = "AAAAAAAAAA";
    private static final String UPDATED_PROPOSED_CHOICES = "BBBBBBBBBB";

    private static final String DEFAULT_CORRECT_ANSWER = "AAAAAAAAAA";
    private static final String UPDATED_CORRECT_ANSWER = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/generated-questions";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private GeneratedQuestionRepository generatedQuestionRepository;

    @Autowired
    private GeneratedQuestionMapper generatedQuestionMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGeneratedQuestionMockMvc;

    private GeneratedQuestion generatedQuestion;

    private GeneratedQuestion insertedGeneratedQuestion;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GeneratedQuestion createEntity(EntityManager em) {
        GeneratedQuestion generatedQuestion = new GeneratedQuestion()
            .statement(DEFAULT_STATEMENT)
            .proposedChoices(DEFAULT_PROPOSED_CHOICES)
            .correctAnswer(DEFAULT_CORRECT_ANSWER);
        // Add required entity
        GenerationRequest generationRequest;
        if (TestUtil.findAll(em, GenerationRequest.class).isEmpty()) {
            generationRequest = GenerationRequestResourceIT.createEntity();
            em.persist(generationRequest);
            em.flush();
        } else {
            generationRequest = TestUtil.findAll(em, GenerationRequest.class).get(0);
        }
        generatedQuestion.setRequest(generationRequest);
        return generatedQuestion;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GeneratedQuestion createUpdatedEntity(EntityManager em) {
        GeneratedQuestion updatedGeneratedQuestion = new GeneratedQuestion()
            .statement(UPDATED_STATEMENT)
            .proposedChoices(UPDATED_PROPOSED_CHOICES)
            .correctAnswer(UPDATED_CORRECT_ANSWER);
        // Add required entity
        GenerationRequest generationRequest;
        if (TestUtil.findAll(em, GenerationRequest.class).isEmpty()) {
            generationRequest = GenerationRequestResourceIT.createUpdatedEntity();
            em.persist(generationRequest);
            em.flush();
        } else {
            generationRequest = TestUtil.findAll(em, GenerationRequest.class).get(0);
        }
        updatedGeneratedQuestion.setRequest(generationRequest);
        return updatedGeneratedQuestion;
    }

    @BeforeEach
    public void initTest() {
        generatedQuestion = createEntity(em);
    }

    @AfterEach
    public void cleanup() {
        if (insertedGeneratedQuestion != null) {
            generatedQuestionRepository.delete(insertedGeneratedQuestion);
            insertedGeneratedQuestion = null;
        }
    }

    @Test
    @Transactional
    void createGeneratedQuestion() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the GeneratedQuestion
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);
        var returnedGeneratedQuestionDTO = om.readValue(
            restGeneratedQuestionMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generatedQuestionDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            GeneratedQuestionDTO.class
        );

        // Validate the GeneratedQuestion in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedGeneratedQuestion = generatedQuestionMapper.toEntity(returnedGeneratedQuestionDTO);
        assertGeneratedQuestionUpdatableFieldsEquals(returnedGeneratedQuestion, getPersistedGeneratedQuestion(returnedGeneratedQuestion));

        insertedGeneratedQuestion = returnedGeneratedQuestion;
    }

    @Test
    @Transactional
    void createGeneratedQuestionWithExistingId() throws Exception {
        // Create the GeneratedQuestion with an existing ID
        generatedQuestion.setId(1L);
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restGeneratedQuestionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generatedQuestionDTO)))
            .andExpect(status().isBadRequest());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkStatementIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        generatedQuestion.setStatement(null);

        // Create the GeneratedQuestion, which fails.
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        restGeneratedQuestionMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generatedQuestionDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllGeneratedQuestions() throws Exception {
        // Initialize the database
        insertedGeneratedQuestion = generatedQuestionRepository.saveAndFlush(generatedQuestion);

        // Get all the generatedQuestionList
        restGeneratedQuestionMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(generatedQuestion.getId().intValue())))
            .andExpect(jsonPath("$.[*].statement").value(hasItem(DEFAULT_STATEMENT)))
            .andExpect(jsonPath("$.[*].proposedChoices").value(hasItem(DEFAULT_PROPOSED_CHOICES)))
            .andExpect(jsonPath("$.[*].correctAnswer").value(hasItem(DEFAULT_CORRECT_ANSWER)));
    }

    @Test
    @Transactional
    void getGeneratedQuestion() throws Exception {
        // Initialize the database
        insertedGeneratedQuestion = generatedQuestionRepository.saveAndFlush(generatedQuestion);

        // Get the generatedQuestion
        restGeneratedQuestionMockMvc
            .perform(get(ENTITY_API_URL_ID, generatedQuestion.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(generatedQuestion.getId().intValue()))
            .andExpect(jsonPath("$.statement").value(DEFAULT_STATEMENT))
            .andExpect(jsonPath("$.proposedChoices").value(DEFAULT_PROPOSED_CHOICES))
            .andExpect(jsonPath("$.correctAnswer").value(DEFAULT_CORRECT_ANSWER));
    }

    @Test
    @Transactional
    void getNonExistingGeneratedQuestion() throws Exception {
        // Get the generatedQuestion
        restGeneratedQuestionMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGeneratedQuestion() throws Exception {
        // Initialize the database
        insertedGeneratedQuestion = generatedQuestionRepository.saveAndFlush(generatedQuestion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the generatedQuestion
        GeneratedQuestion updatedGeneratedQuestion = generatedQuestionRepository.findById(generatedQuestion.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedGeneratedQuestion are not directly saved in db
        em.detach(updatedGeneratedQuestion);
        updatedGeneratedQuestion
            .statement(UPDATED_STATEMENT)
            .proposedChoices(UPDATED_PROPOSED_CHOICES)
            .correctAnswer(UPDATED_CORRECT_ANSWER);
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(updatedGeneratedQuestion);

        restGeneratedQuestionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, generatedQuestionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(generatedQuestionDTO))
            )
            .andExpect(status().isOk());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedGeneratedQuestionToMatchAllProperties(updatedGeneratedQuestion);
    }

    @Test
    @Transactional
    void putNonExistingGeneratedQuestion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generatedQuestion.setId(longCount.incrementAndGet());

        // Create the GeneratedQuestion
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGeneratedQuestionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, generatedQuestionDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(generatedQuestionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchGeneratedQuestion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generatedQuestion.setId(longCount.incrementAndGet());

        // Create the GeneratedQuestion
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGeneratedQuestionMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(generatedQuestionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGeneratedQuestion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generatedQuestion.setId(longCount.incrementAndGet());

        // Create the GeneratedQuestion
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGeneratedQuestionMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generatedQuestionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateGeneratedQuestionWithPatch() throws Exception {
        // Initialize the database
        insertedGeneratedQuestion = generatedQuestionRepository.saveAndFlush(generatedQuestion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the generatedQuestion using partial update
        GeneratedQuestion partialUpdatedGeneratedQuestion = new GeneratedQuestion();
        partialUpdatedGeneratedQuestion.setId(generatedQuestion.getId());

        partialUpdatedGeneratedQuestion.proposedChoices(UPDATED_PROPOSED_CHOICES).correctAnswer(UPDATED_CORRECT_ANSWER);

        restGeneratedQuestionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGeneratedQuestion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGeneratedQuestion))
            )
            .andExpect(status().isOk());

        // Validate the GeneratedQuestion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGeneratedQuestionUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedGeneratedQuestion, generatedQuestion),
            getPersistedGeneratedQuestion(generatedQuestion)
        );
    }

    @Test
    @Transactional
    void fullUpdateGeneratedQuestionWithPatch() throws Exception {
        // Initialize the database
        insertedGeneratedQuestion = generatedQuestionRepository.saveAndFlush(generatedQuestion);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the generatedQuestion using partial update
        GeneratedQuestion partialUpdatedGeneratedQuestion = new GeneratedQuestion();
        partialUpdatedGeneratedQuestion.setId(generatedQuestion.getId());

        partialUpdatedGeneratedQuestion
            .statement(UPDATED_STATEMENT)
            .proposedChoices(UPDATED_PROPOSED_CHOICES)
            .correctAnswer(UPDATED_CORRECT_ANSWER);

        restGeneratedQuestionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGeneratedQuestion.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGeneratedQuestion))
            )
            .andExpect(status().isOk());

        // Validate the GeneratedQuestion in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGeneratedQuestionUpdatableFieldsEquals(
            partialUpdatedGeneratedQuestion,
            getPersistedGeneratedQuestion(partialUpdatedGeneratedQuestion)
        );
    }

    @Test
    @Transactional
    void patchNonExistingGeneratedQuestion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generatedQuestion.setId(longCount.incrementAndGet());

        // Create the GeneratedQuestion
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGeneratedQuestionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, generatedQuestionDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(generatedQuestionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGeneratedQuestion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generatedQuestion.setId(longCount.incrementAndGet());

        // Create the GeneratedQuestion
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGeneratedQuestionMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(generatedQuestionDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGeneratedQuestion() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generatedQuestion.setId(longCount.incrementAndGet());

        // Create the GeneratedQuestion
        GeneratedQuestionDTO generatedQuestionDTO = generatedQuestionMapper.toDto(generatedQuestion);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGeneratedQuestionMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(generatedQuestionDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GeneratedQuestion in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteGeneratedQuestion() throws Exception {
        // Initialize the database
        insertedGeneratedQuestion = generatedQuestionRepository.saveAndFlush(generatedQuestion);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the generatedQuestion
        restGeneratedQuestionMockMvc
            .perform(delete(ENTITY_API_URL_ID, generatedQuestion.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return generatedQuestionRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected GeneratedQuestion getPersistedGeneratedQuestion(GeneratedQuestion generatedQuestion) {
        return generatedQuestionRepository.findById(generatedQuestion.getId()).orElseThrow();
    }

    protected void assertPersistedGeneratedQuestionToMatchAllProperties(GeneratedQuestion expectedGeneratedQuestion) {
        assertGeneratedQuestionAllPropertiesEquals(expectedGeneratedQuestion, getPersistedGeneratedQuestion(expectedGeneratedQuestion));
    }

    protected void assertPersistedGeneratedQuestionToMatchUpdatableProperties(GeneratedQuestion expectedGeneratedQuestion) {
        assertGeneratedQuestionAllUpdatablePropertiesEquals(
            expectedGeneratedQuestion,
            getPersistedGeneratedQuestion(expectedGeneratedQuestion)
        );
    }
}
