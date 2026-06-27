package sn.uam.exam.aiservice.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.uam.exam.aiservice.domain.GenerationRequestAsserts.*;
import static sn.uam.exam.aiservice.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
import sn.uam.exam.aiservice.domain.GenerationRequest;
import sn.uam.exam.aiservice.domain.enumeration.Difficulty;
import sn.uam.exam.aiservice.domain.enumeration.RequestStatus;
import sn.uam.exam.aiservice.repository.GenerationRequestRepository;
import sn.uam.exam.aiservice.service.dto.GenerationRequestDTO;
import sn.uam.exam.aiservice.service.mapper.GenerationRequestMapper;

/**
 * Integration tests for the {@link GenerationRequestResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class GenerationRequestResourceIT {

    private static final String DEFAULT_TOPIC = "AAAAAAAAAA";
    private static final String UPDATED_TOPIC = "BBBBBBBBBB";

    private static final Integer DEFAULT_NUMBER_OF_QUESTIONS = 1;
    private static final Integer UPDATED_NUMBER_OF_QUESTIONS = 2;

    private static final Difficulty DEFAULT_DIFFICULTY = Difficulty.EASY;
    private static final Difficulty UPDATED_DIFFICULTY = Difficulty.MEDIUM;

    private static final String DEFAULT_REQUESTED_BY = "AAAAAAAAAA";
    private static final String UPDATED_REQUESTED_BY = "BBBBBBBBBB";

    private static final Instant DEFAULT_REQUESTED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_REQUESTED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final RequestStatus DEFAULT_STATUS = RequestStatus.PENDING;
    private static final RequestStatus UPDATED_STATUS = RequestStatus.SUCCESS;

    private static final String ENTITY_API_URL = "/api/generation-requests";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private GenerationRequestRepository generationRequestRepository;

    @Autowired
    private GenerationRequestMapper generationRequestMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restGenerationRequestMockMvc;

    private GenerationRequest generationRequest;

    private GenerationRequest insertedGenerationRequest;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GenerationRequest createEntity() {
        return new GenerationRequest()
            .topic(DEFAULT_TOPIC)
            .numberOfQuestions(DEFAULT_NUMBER_OF_QUESTIONS)
            .difficulty(DEFAULT_DIFFICULTY)
            .requestedBy(DEFAULT_REQUESTED_BY)
            .requestedAt(DEFAULT_REQUESTED_AT)
            .status(DEFAULT_STATUS);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static GenerationRequest createUpdatedEntity() {
        return new GenerationRequest()
            .topic(UPDATED_TOPIC)
            .numberOfQuestions(UPDATED_NUMBER_OF_QUESTIONS)
            .difficulty(UPDATED_DIFFICULTY)
            .requestedBy(UPDATED_REQUESTED_BY)
            .requestedAt(UPDATED_REQUESTED_AT)
            .status(UPDATED_STATUS);
    }

    @BeforeEach
    public void initTest() {
        generationRequest = createEntity();
    }

    @AfterEach
    public void cleanup() {
        if (insertedGenerationRequest != null) {
            generationRequestRepository.delete(insertedGenerationRequest);
            insertedGenerationRequest = null;
        }
    }

    @Test
    @Transactional
    void createGenerationRequest() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the GenerationRequest
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);
        var returnedGenerationRequestDTO = om.readValue(
            restGenerationRequestMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generationRequestDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            GenerationRequestDTO.class
        );

        // Validate the GenerationRequest in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedGenerationRequest = generationRequestMapper.toEntity(returnedGenerationRequestDTO);
        assertGenerationRequestUpdatableFieldsEquals(returnedGenerationRequest, getPersistedGenerationRequest(returnedGenerationRequest));

        insertedGenerationRequest = returnedGenerationRequest;
    }

    @Test
    @Transactional
    void createGenerationRequestWithExistingId() throws Exception {
        // Create the GenerationRequest with an existing ID
        generationRequest.setId(1L);
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restGenerationRequestMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generationRequestDTO)))
            .andExpect(status().isBadRequest());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTopicIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        generationRequest.setTopic(null);

        // Create the GenerationRequest, which fails.
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        restGenerationRequestMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generationRequestDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNumberOfQuestionsIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        generationRequest.setNumberOfQuestions(null);

        // Create the GenerationRequest, which fails.
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        restGenerationRequestMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generationRequestDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllGenerationRequests() throws Exception {
        // Initialize the database
        insertedGenerationRequest = generationRequestRepository.saveAndFlush(generationRequest);

        // Get all the generationRequestList
        restGenerationRequestMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(generationRequest.getId().intValue())))
            .andExpect(jsonPath("$.[*].topic").value(hasItem(DEFAULT_TOPIC)))
            .andExpect(jsonPath("$.[*].numberOfQuestions").value(hasItem(DEFAULT_NUMBER_OF_QUESTIONS)))
            .andExpect(jsonPath("$.[*].difficulty").value(hasItem(DEFAULT_DIFFICULTY.toString())))
            .andExpect(jsonPath("$.[*].requestedBy").value(hasItem(DEFAULT_REQUESTED_BY)))
            .andExpect(jsonPath("$.[*].requestedAt").value(hasItem(DEFAULT_REQUESTED_AT.toString())))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())));
    }

    @Test
    @Transactional
    void getGenerationRequest() throws Exception {
        // Initialize the database
        insertedGenerationRequest = generationRequestRepository.saveAndFlush(generationRequest);

        // Get the generationRequest
        restGenerationRequestMockMvc
            .perform(get(ENTITY_API_URL_ID, generationRequest.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(generationRequest.getId().intValue()))
            .andExpect(jsonPath("$.topic").value(DEFAULT_TOPIC))
            .andExpect(jsonPath("$.numberOfQuestions").value(DEFAULT_NUMBER_OF_QUESTIONS))
            .andExpect(jsonPath("$.difficulty").value(DEFAULT_DIFFICULTY.toString()))
            .andExpect(jsonPath("$.requestedBy").value(DEFAULT_REQUESTED_BY))
            .andExpect(jsonPath("$.requestedAt").value(DEFAULT_REQUESTED_AT.toString()))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()));
    }

    @Test
    @Transactional
    void getNonExistingGenerationRequest() throws Exception {
        // Get the generationRequest
        restGenerationRequestMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingGenerationRequest() throws Exception {
        // Initialize the database
        insertedGenerationRequest = generationRequestRepository.saveAndFlush(generationRequest);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the generationRequest
        GenerationRequest updatedGenerationRequest = generationRequestRepository.findById(generationRequest.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedGenerationRequest are not directly saved in db
        em.detach(updatedGenerationRequest);
        updatedGenerationRequest
            .topic(UPDATED_TOPIC)
            .numberOfQuestions(UPDATED_NUMBER_OF_QUESTIONS)
            .difficulty(UPDATED_DIFFICULTY)
            .requestedBy(UPDATED_REQUESTED_BY)
            .requestedAt(UPDATED_REQUESTED_AT)
            .status(UPDATED_STATUS);
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(updatedGenerationRequest);

        restGenerationRequestMockMvc
            .perform(
                put(ENTITY_API_URL_ID, generationRequestDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(generationRequestDTO))
            )
            .andExpect(status().isOk());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedGenerationRequestToMatchAllProperties(updatedGenerationRequest);
    }

    @Test
    @Transactional
    void putNonExistingGenerationRequest() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generationRequest.setId(longCount.incrementAndGet());

        // Create the GenerationRequest
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGenerationRequestMockMvc
            .perform(
                put(ENTITY_API_URL_ID, generationRequestDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(generationRequestDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchGenerationRequest() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generationRequest.setId(longCount.incrementAndGet());

        // Create the GenerationRequest
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGenerationRequestMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(generationRequestDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamGenerationRequest() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generationRequest.setId(longCount.incrementAndGet());

        // Create the GenerationRequest
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGenerationRequestMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(generationRequestDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateGenerationRequestWithPatch() throws Exception {
        // Initialize the database
        insertedGenerationRequest = generationRequestRepository.saveAndFlush(generationRequest);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the generationRequest using partial update
        GenerationRequest partialUpdatedGenerationRequest = new GenerationRequest();
        partialUpdatedGenerationRequest.setId(generationRequest.getId());

        partialUpdatedGenerationRequest.numberOfQuestions(UPDATED_NUMBER_OF_QUESTIONS).status(UPDATED_STATUS);

        restGenerationRequestMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGenerationRequest.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGenerationRequest))
            )
            .andExpect(status().isOk());

        // Validate the GenerationRequest in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGenerationRequestUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedGenerationRequest, generationRequest),
            getPersistedGenerationRequest(generationRequest)
        );
    }

    @Test
    @Transactional
    void fullUpdateGenerationRequestWithPatch() throws Exception {
        // Initialize the database
        insertedGenerationRequest = generationRequestRepository.saveAndFlush(generationRequest);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the generationRequest using partial update
        GenerationRequest partialUpdatedGenerationRequest = new GenerationRequest();
        partialUpdatedGenerationRequest.setId(generationRequest.getId());

        partialUpdatedGenerationRequest
            .topic(UPDATED_TOPIC)
            .numberOfQuestions(UPDATED_NUMBER_OF_QUESTIONS)
            .difficulty(UPDATED_DIFFICULTY)
            .requestedBy(UPDATED_REQUESTED_BY)
            .requestedAt(UPDATED_REQUESTED_AT)
            .status(UPDATED_STATUS);

        restGenerationRequestMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedGenerationRequest.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedGenerationRequest))
            )
            .andExpect(status().isOk());

        // Validate the GenerationRequest in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertGenerationRequestUpdatableFieldsEquals(
            partialUpdatedGenerationRequest,
            getPersistedGenerationRequest(partialUpdatedGenerationRequest)
        );
    }

    @Test
    @Transactional
    void patchNonExistingGenerationRequest() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generationRequest.setId(longCount.incrementAndGet());

        // Create the GenerationRequest
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restGenerationRequestMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, generationRequestDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(generationRequestDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchGenerationRequest() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generationRequest.setId(longCount.incrementAndGet());

        // Create the GenerationRequest
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGenerationRequestMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(generationRequestDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamGenerationRequest() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        generationRequest.setId(longCount.incrementAndGet());

        // Create the GenerationRequest
        GenerationRequestDTO generationRequestDTO = generationRequestMapper.toDto(generationRequest);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restGenerationRequestMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(generationRequestDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the GenerationRequest in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteGenerationRequest() throws Exception {
        // Initialize the database
        insertedGenerationRequest = generationRequestRepository.saveAndFlush(generationRequest);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the generationRequest
        restGenerationRequestMockMvc
            .perform(delete(ENTITY_API_URL_ID, generationRequest.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return generationRequestRepository.count();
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

    protected GenerationRequest getPersistedGenerationRequest(GenerationRequest generationRequest) {
        return generationRequestRepository.findById(generationRequest.getId()).orElseThrow();
    }

    protected void assertPersistedGenerationRequestToMatchAllProperties(GenerationRequest expectedGenerationRequest) {
        assertGenerationRequestAllPropertiesEquals(expectedGenerationRequest, getPersistedGenerationRequest(expectedGenerationRequest));
    }

    protected void assertPersistedGenerationRequestToMatchUpdatableProperties(GenerationRequest expectedGenerationRequest) {
        assertGenerationRequestAllUpdatablePropertiesEquals(
            expectedGenerationRequest,
            getPersistedGenerationRequest(expectedGenerationRequest)
        );
    }
}
