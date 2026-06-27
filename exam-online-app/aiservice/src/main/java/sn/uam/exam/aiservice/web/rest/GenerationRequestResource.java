package sn.uam.exam.aiservice.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import sn.uam.exam.aiservice.repository.GenerationRequestRepository;
import sn.uam.exam.aiservice.service.GenerationRequestService;
import sn.uam.exam.aiservice.service.dto.GenerationRequestDTO;
import sn.uam.exam.aiservice.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.PaginationUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.uam.exam.aiservice.domain.GenerationRequest}.
 */
@RestController
@RequestMapping("/api/generation-requests")
public class GenerationRequestResource {

    private static final Logger LOG = LoggerFactory.getLogger(GenerationRequestResource.class);

    private static final String ENTITY_NAME = "aiserviceGenerationRequest";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GenerationRequestService generationRequestService;

    private final GenerationRequestRepository generationRequestRepository;

    public GenerationRequestResource(
        GenerationRequestService generationRequestService,
        GenerationRequestRepository generationRequestRepository
    ) {
        this.generationRequestService = generationRequestService;
        this.generationRequestRepository = generationRequestRepository;
    }

    /**
     * {@code POST  /generation-requests} : Create a new generationRequest.
     *
     * @param generationRequestDTO the generationRequestDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new generationRequestDTO, or with status {@code 400 (Bad Request)} if the generationRequest has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<GenerationRequestDTO> createGenerationRequest(@Valid @RequestBody GenerationRequestDTO generationRequestDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save GenerationRequest : {}", generationRequestDTO);
        if (generationRequestDTO.getId() != null) {
            throw new BadRequestAlertException("A new generationRequest cannot already have an ID", ENTITY_NAME, "idexists");
        }
        generationRequestDTO = generationRequestService.save(generationRequestDTO);
        return ResponseEntity.created(new URI("/api/generation-requests/" + generationRequestDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, generationRequestDTO.getId().toString()))
            .body(generationRequestDTO);
    }

    /**
     * {@code PUT  /generation-requests/:id} : Updates an existing generationRequest.
     *
     * @param id the id of the generationRequestDTO to save.
     * @param generationRequestDTO the generationRequestDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated generationRequestDTO,
     * or with status {@code 400 (Bad Request)} if the generationRequestDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the generationRequestDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<GenerationRequestDTO> updateGenerationRequest(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GenerationRequestDTO generationRequestDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update GenerationRequest : {}, {}", id, generationRequestDTO);
        if (generationRequestDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, generationRequestDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!generationRequestRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        generationRequestDTO = generationRequestService.update(generationRequestDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, generationRequestDTO.getId().toString()))
            .body(generationRequestDTO);
    }

    /**
     * {@code PATCH  /generation-requests/:id} : Partial updates given fields of an existing generationRequest, field will ignore if it is null
     *
     * @param id the id of the generationRequestDTO to save.
     * @param generationRequestDTO the generationRequestDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated generationRequestDTO,
     * or with status {@code 400 (Bad Request)} if the generationRequestDTO is not valid,
     * or with status {@code 404 (Not Found)} if the generationRequestDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the generationRequestDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GenerationRequestDTO> partialUpdateGenerationRequest(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GenerationRequestDTO generationRequestDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update GenerationRequest partially : {}, {}", id, generationRequestDTO);
        if (generationRequestDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, generationRequestDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!generationRequestRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GenerationRequestDTO> result = generationRequestService.partialUpdate(generationRequestDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, generationRequestDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /generation-requests} : get all the generationRequests.
     *
     * @param pageable the pagination information.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of generationRequests in body.
     */
    @GetMapping("")
    public ResponseEntity<List<GenerationRequestDTO>> getAllGenerationRequests(
        @org.springdoc.core.annotations.ParameterObject Pageable pageable
    ) {
        LOG.debug("REST request to get a page of GenerationRequests");
        Page<GenerationRequestDTO> page = generationRequestService.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /generation-requests/:id} : get the "id" generationRequest.
     *
     * @param id the id of the generationRequestDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the generationRequestDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GenerationRequestDTO> getGenerationRequest(@PathVariable("id") Long id) {
        LOG.debug("REST request to get GenerationRequest : {}", id);
        Optional<GenerationRequestDTO> generationRequestDTO = generationRequestService.findOne(id);
        return ResponseUtil.wrapOrNotFound(generationRequestDTO);
    }

    /**
     * {@code DELETE  /generation-requests/:id} : delete the "id" generationRequest.
     *
     * @param id the id of the generationRequestDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGenerationRequest(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete GenerationRequest : {}", id);
        generationRequestService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
