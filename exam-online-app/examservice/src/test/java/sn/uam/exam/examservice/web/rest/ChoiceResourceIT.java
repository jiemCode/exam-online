package sn.uam.exam.examservice.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static sn.uam.exam.examservice.domain.ChoiceAsserts.*;
import static sn.uam.exam.examservice.web.rest.TestUtil.createUpdateProxyForBean;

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
import sn.uam.exam.examservice.IntegrationTest;
import sn.uam.exam.examservice.domain.Choice;
import sn.uam.exam.examservice.domain.Question;
import sn.uam.exam.examservice.repository.ChoiceRepository;
import sn.uam.exam.examservice.service.dto.ChoiceDTO;
import sn.uam.exam.examservice.service.mapper.ChoiceMapper;

/**
 * Integration tests for the {@link ChoiceResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ChoiceResourceIT {

    private static final String DEFAULT_LABEL = "AAAAAAAAAA";
    private static final String UPDATED_LABEL = "BBBBBBBBBB";

    private static final Boolean DEFAULT_CORRECT = false;
    private static final Boolean UPDATED_CORRECT = true;

    private static final String ENTITY_API_URL = "/api/choices";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ChoiceRepository choiceRepository;

    @Autowired
    private ChoiceMapper choiceMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restChoiceMockMvc;

    private Choice choice;

    private Choice insertedChoice;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Choice createEntity(EntityManager em) {
        Choice choice = new Choice().label(DEFAULT_LABEL).correct(DEFAULT_CORRECT);
        // Add required entity
        Question question;
        if (TestUtil.findAll(em, Question.class).isEmpty()) {
            question = QuestionResourceIT.createEntity(em);
            em.persist(question);
            em.flush();
        } else {
            question = TestUtil.findAll(em, Question.class).get(0);
        }
        choice.setQuestion(question);
        return choice;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Choice createUpdatedEntity(EntityManager em) {
        Choice updatedChoice = new Choice().label(UPDATED_LABEL).correct(UPDATED_CORRECT);
        // Add required entity
        Question question;
        if (TestUtil.findAll(em, Question.class).isEmpty()) {
            question = QuestionResourceIT.createUpdatedEntity(em);
            em.persist(question);
            em.flush();
        } else {
            question = TestUtil.findAll(em, Question.class).get(0);
        }
        updatedChoice.setQuestion(question);
        return updatedChoice;
    }

    @BeforeEach
    public void initTest() {
        choice = createEntity(em);
    }

    @AfterEach
    public void cleanup() {
        if (insertedChoice != null) {
            choiceRepository.delete(insertedChoice);
            insertedChoice = null;
        }
    }

    @Test
    @Transactional
    void createChoice() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Choice
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);
        var returnedChoiceDTO = om.readValue(
            restChoiceMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(choiceDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ChoiceDTO.class
        );

        // Validate the Choice in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedChoice = choiceMapper.toEntity(returnedChoiceDTO);
        assertChoiceUpdatableFieldsEquals(returnedChoice, getPersistedChoice(returnedChoice));

        insertedChoice = returnedChoice;
    }

    @Test
    @Transactional
    void createChoiceWithExistingId() throws Exception {
        // Create the Choice with an existing ID
        choice.setId(1L);
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restChoiceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(choiceDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkLabelIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        choice.setLabel(null);

        // Create the Choice, which fails.
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        restChoiceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(choiceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCorrectIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        choice.setCorrect(null);

        // Create the Choice, which fails.
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        restChoiceMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(choiceDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllChoices() throws Exception {
        // Initialize the database
        insertedChoice = choiceRepository.saveAndFlush(choice);

        // Get all the choiceList
        restChoiceMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(choice.getId().intValue())))
            .andExpect(jsonPath("$.[*].label").value(hasItem(DEFAULT_LABEL)))
            .andExpect(jsonPath("$.[*].correct").value(hasItem(DEFAULT_CORRECT.booleanValue())));
    }

    @Test
    @Transactional
    void getChoice() throws Exception {
        // Initialize the database
        insertedChoice = choiceRepository.saveAndFlush(choice);

        // Get the choice
        restChoiceMockMvc
            .perform(get(ENTITY_API_URL_ID, choice.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(choice.getId().intValue()))
            .andExpect(jsonPath("$.label").value(DEFAULT_LABEL))
            .andExpect(jsonPath("$.correct").value(DEFAULT_CORRECT.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingChoice() throws Exception {
        // Get the choice
        restChoiceMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingChoice() throws Exception {
        // Initialize the database
        insertedChoice = choiceRepository.saveAndFlush(choice);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the choice
        Choice updatedChoice = choiceRepository.findById(choice.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedChoice are not directly saved in db
        em.detach(updatedChoice);
        updatedChoice.label(UPDATED_LABEL).correct(UPDATED_CORRECT);
        ChoiceDTO choiceDTO = choiceMapper.toDto(updatedChoice);

        restChoiceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, choiceDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(choiceDTO))
            )
            .andExpect(status().isOk());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedChoiceToMatchAllProperties(updatedChoice);
    }

    @Test
    @Transactional
    void putNonExistingChoice() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        choice.setId(longCount.incrementAndGet());

        // Create the Choice
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChoiceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, choiceDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(choiceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchChoice() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        choice.setId(longCount.incrementAndGet());

        // Create the Choice
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChoiceMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(choiceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamChoice() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        choice.setId(longCount.incrementAndGet());

        // Create the Choice
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChoiceMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(choiceDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateChoiceWithPatch() throws Exception {
        // Initialize the database
        insertedChoice = choiceRepository.saveAndFlush(choice);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the choice using partial update
        Choice partialUpdatedChoice = new Choice();
        partialUpdatedChoice.setId(choice.getId());

        partialUpdatedChoice.label(UPDATED_LABEL);

        restChoiceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChoice.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChoice))
            )
            .andExpect(status().isOk());

        // Validate the Choice in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChoiceUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedChoice, choice), getPersistedChoice(choice));
    }

    @Test
    @Transactional
    void fullUpdateChoiceWithPatch() throws Exception {
        // Initialize the database
        insertedChoice = choiceRepository.saveAndFlush(choice);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the choice using partial update
        Choice partialUpdatedChoice = new Choice();
        partialUpdatedChoice.setId(choice.getId());

        partialUpdatedChoice.label(UPDATED_LABEL).correct(UPDATED_CORRECT);

        restChoiceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedChoice.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedChoice))
            )
            .andExpect(status().isOk());

        // Validate the Choice in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertChoiceUpdatableFieldsEquals(partialUpdatedChoice, getPersistedChoice(partialUpdatedChoice));
    }

    @Test
    @Transactional
    void patchNonExistingChoice() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        choice.setId(longCount.incrementAndGet());

        // Create the Choice
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restChoiceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, choiceDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(choiceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchChoice() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        choice.setId(longCount.incrementAndGet());

        // Create the Choice
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChoiceMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(choiceDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamChoice() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        choice.setId(longCount.incrementAndGet());

        // Create the Choice
        ChoiceDTO choiceDTO = choiceMapper.toDto(choice);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restChoiceMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(choiceDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Choice in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteChoice() throws Exception {
        // Initialize the database
        insertedChoice = choiceRepository.saveAndFlush(choice);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the choice
        restChoiceMockMvc
            .perform(delete(ENTITY_API_URL_ID, choice.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return choiceRepository.count();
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

    protected Choice getPersistedChoice(Choice choice) {
        return choiceRepository.findById(choice.getId()).orElseThrow();
    }

    protected void assertPersistedChoiceToMatchAllProperties(Choice expectedChoice) {
        assertChoiceAllPropertiesEquals(expectedChoice, getPersistedChoice(expectedChoice));
    }

    protected void assertPersistedChoiceToMatchUpdatableProperties(Choice expectedChoice) {
        assertChoiceAllUpdatablePropertiesEquals(expectedChoice, getPersistedChoice(expectedChoice));
    }
}
