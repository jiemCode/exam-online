package sn.uam.exam.aiservice.service;

import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.uam.exam.aiservice.domain.GeneratedQuestion;
import sn.uam.exam.aiservice.repository.GeneratedQuestionRepository;
import sn.uam.exam.aiservice.service.dto.GeneratedQuestionDTO;
import sn.uam.exam.aiservice.service.mapper.GeneratedQuestionMapper;

/**
 * Service Implementation for managing {@link sn.uam.exam.aiservice.domain.GeneratedQuestion}.
 */
@Service
@Transactional
public class GeneratedQuestionService {

    private static final Logger LOG = LoggerFactory.getLogger(GeneratedQuestionService.class);

    private final GeneratedQuestionRepository generatedQuestionRepository;

    private final GeneratedQuestionMapper generatedQuestionMapper;

    public GeneratedQuestionService(
        GeneratedQuestionRepository generatedQuestionRepository,
        GeneratedQuestionMapper generatedQuestionMapper
    ) {
        this.generatedQuestionRepository = generatedQuestionRepository;
        this.generatedQuestionMapper = generatedQuestionMapper;
    }

    /**
     * Save a generatedQuestion.
     *
     * @param generatedQuestionDTO the entity to save.
     * @return the persisted entity.
     */
    public GeneratedQuestionDTO save(GeneratedQuestionDTO generatedQuestionDTO) {
        LOG.debug("Request to save GeneratedQuestion : {}", generatedQuestionDTO);
        GeneratedQuestion generatedQuestion = generatedQuestionMapper.toEntity(generatedQuestionDTO);
        generatedQuestion = generatedQuestionRepository.save(generatedQuestion);
        return generatedQuestionMapper.toDto(generatedQuestion);
    }

    /**
     * Update a generatedQuestion.
     *
     * @param generatedQuestionDTO the entity to save.
     * @return the persisted entity.
     */
    public GeneratedQuestionDTO update(GeneratedQuestionDTO generatedQuestionDTO) {
        LOG.debug("Request to update GeneratedQuestion : {}", generatedQuestionDTO);
        GeneratedQuestion generatedQuestion = generatedQuestionMapper.toEntity(generatedQuestionDTO);
        generatedQuestion = generatedQuestionRepository.save(generatedQuestion);
        return generatedQuestionMapper.toDto(generatedQuestion);
    }

    /**
     * Partially update a generatedQuestion.
     *
     * @param generatedQuestionDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<GeneratedQuestionDTO> partialUpdate(GeneratedQuestionDTO generatedQuestionDTO) {
        LOG.debug("Request to partially update GeneratedQuestion : {}", generatedQuestionDTO);

        return generatedQuestionRepository
            .findById(generatedQuestionDTO.getId())
            .map(existingGeneratedQuestion -> {
                generatedQuestionMapper.partialUpdate(existingGeneratedQuestion, generatedQuestionDTO);

                return existingGeneratedQuestion;
            })
            .map(generatedQuestionRepository::save)
            .map(generatedQuestionMapper::toDto);
    }

    /**
     * Get all the generatedQuestions.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<GeneratedQuestionDTO> findAll() {
        LOG.debug("Request to get all GeneratedQuestions");
        return generatedQuestionRepository
            .findAll()
            .stream()
            .map(generatedQuestionMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one generatedQuestion by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<GeneratedQuestionDTO> findOne(Long id) {
        LOG.debug("Request to get GeneratedQuestion : {}", id);
        return generatedQuestionRepository.findById(id).map(generatedQuestionMapper::toDto);
    }

    /**
     * Delete the generatedQuestion by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete GeneratedQuestion : {}", id);
        generatedQuestionRepository.deleteById(id);
    }
}
