package sn.uam.exam.aiservice.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.uam.exam.aiservice.domain.GenerationRequest;
import sn.uam.exam.aiservice.repository.GenerationRequestRepository;
import sn.uam.exam.aiservice.service.dto.GenerationRequestDTO;
import sn.uam.exam.aiservice.service.mapper.GenerationRequestMapper;

/**
 * Service Implementation for managing {@link sn.uam.exam.aiservice.domain.GenerationRequest}.
 */
@Service
@Transactional
public class GenerationRequestService {

    private static final Logger LOG = LoggerFactory.getLogger(GenerationRequestService.class);

    private final GenerationRequestRepository generationRequestRepository;

    private final GenerationRequestMapper generationRequestMapper;

    public GenerationRequestService(
        GenerationRequestRepository generationRequestRepository,
        GenerationRequestMapper generationRequestMapper
    ) {
        this.generationRequestRepository = generationRequestRepository;
        this.generationRequestMapper = generationRequestMapper;
    }

    /**
     * Save a generationRequest.
     *
     * @param generationRequestDTO the entity to save.
     * @return the persisted entity.
     */
    public GenerationRequestDTO save(GenerationRequestDTO generationRequestDTO) {
        LOG.debug("Request to save GenerationRequest : {}", generationRequestDTO);
        GenerationRequest generationRequest = generationRequestMapper.toEntity(generationRequestDTO);
        generationRequest = generationRequestRepository.save(generationRequest);
        return generationRequestMapper.toDto(generationRequest);
    }

    /**
     * Update a generationRequest.
     *
     * @param generationRequestDTO the entity to save.
     * @return the persisted entity.
     */
    public GenerationRequestDTO update(GenerationRequestDTO generationRequestDTO) {
        LOG.debug("Request to update GenerationRequest : {}", generationRequestDTO);
        GenerationRequest generationRequest = generationRequestMapper.toEntity(generationRequestDTO);
        generationRequest = generationRequestRepository.save(generationRequest);
        return generationRequestMapper.toDto(generationRequest);
    }

    /**
     * Partially update a generationRequest.
     *
     * @param generationRequestDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<GenerationRequestDTO> partialUpdate(GenerationRequestDTO generationRequestDTO) {
        LOG.debug("Request to partially update GenerationRequest : {}", generationRequestDTO);

        return generationRequestRepository
            .findById(generationRequestDTO.getId())
            .map(existingGenerationRequest -> {
                generationRequestMapper.partialUpdate(existingGenerationRequest, generationRequestDTO);

                return existingGenerationRequest;
            })
            .map(generationRequestRepository::save)
            .map(generationRequestMapper::toDto);
    }

    /**
     * Get all the generationRequests.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<GenerationRequestDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all GenerationRequests");
        return generationRequestRepository.findAll(pageable).map(generationRequestMapper::toDto);
    }

    /**
     * Get one generationRequest by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<GenerationRequestDTO> findOne(Long id) {
        LOG.debug("Request to get GenerationRequest : {}", id);
        return generationRequestRepository.findById(id).map(generationRequestMapper::toDto);
    }

    /**
     * Delete the generationRequest by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete GenerationRequest : {}", id);
        generationRequestRepository.deleteById(id);
    }
}
