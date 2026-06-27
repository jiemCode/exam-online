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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sn.uam.exam.aiservice.repository.GeneratedQuestionRepository;
import sn.uam.exam.aiservice.service.GeneratedQuestionService;
import sn.uam.exam.aiservice.service.dto.GeneratedQuestionDTO;
import sn.uam.exam.aiservice.web.rest.errors.BadRequestAlertException;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link sn.uam.exam.aiservice.domain.GeneratedQuestion}.
 */
@RestController
@RequestMapping("/api/generated-questions")
public class GeneratedQuestionResource {

    private static final Logger LOG = LoggerFactory.getLogger(GeneratedQuestionResource.class);

    private static final String ENTITY_NAME = "aiserviceGeneratedQuestion";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final GeneratedQuestionService generatedQuestionService;

    private final GeneratedQuestionRepository generatedQuestionRepository;

    public GeneratedQuestionResource(
        GeneratedQuestionService generatedQuestionService,
        GeneratedQuestionRepository generatedQuestionRepository
    ) {
        this.generatedQuestionService = generatedQuestionService;
        this.generatedQuestionRepository = generatedQuestionRepository;
    }

    /**
     * {@code POST  /generated-questions} : Create a new generatedQuestion.
     *
     * @param generatedQuestionDTO the generatedQuestionDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new generatedQuestionDTO, or with status {@code 400 (Bad Request)} if the generatedQuestion has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<GeneratedQuestionDTO> createGeneratedQuestion(@Valid @RequestBody GeneratedQuestionDTO generatedQuestionDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save GeneratedQuestion : {}", generatedQuestionDTO);
        if (generatedQuestionDTO.getId() != null) {
            throw new BadRequestAlertException("A new generatedQuestion cannot already have an ID", ENTITY_NAME, "idexists");
        }
        generatedQuestionDTO = generatedQuestionService.save(generatedQuestionDTO);
        return ResponseEntity.created(new URI("/api/generated-questions/" + generatedQuestionDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, generatedQuestionDTO.getId().toString()))
            .body(generatedQuestionDTO);
    }

    /**
     * {@code PUT  /generated-questions/:id} : Updates an existing generatedQuestion.
     *
     * @param id the id of the generatedQuestionDTO to save.
     * @param generatedQuestionDTO the generatedQuestionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated generatedQuestionDTO,
     * or with status {@code 400 (Bad Request)} if the generatedQuestionDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the generatedQuestionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<GeneratedQuestionDTO> updateGeneratedQuestion(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody GeneratedQuestionDTO generatedQuestionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update GeneratedQuestion : {}, {}", id, generatedQuestionDTO);
        if (generatedQuestionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, generatedQuestionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!generatedQuestionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        generatedQuestionDTO = generatedQuestionService.update(generatedQuestionDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, generatedQuestionDTO.getId().toString()))
            .body(generatedQuestionDTO);
    }

    /**
     * {@code PATCH  /generated-questions/:id} : Partial updates given fields of an existing generatedQuestion, field will ignore if it is null
     *
     * @param id the id of the generatedQuestionDTO to save.
     * @param generatedQuestionDTO the generatedQuestionDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated generatedQuestionDTO,
     * or with status {@code 400 (Bad Request)} if the generatedQuestionDTO is not valid,
     * or with status {@code 404 (Not Found)} if the generatedQuestionDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the generatedQuestionDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<GeneratedQuestionDTO> partialUpdateGeneratedQuestion(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody GeneratedQuestionDTO generatedQuestionDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update GeneratedQuestion partially : {}, {}", id, generatedQuestionDTO);
        if (generatedQuestionDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, generatedQuestionDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!generatedQuestionRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<GeneratedQuestionDTO> result = generatedQuestionService.partialUpdate(generatedQuestionDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, generatedQuestionDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /generated-questions} : get all the generatedQuestions.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of generatedQuestions in body.
     */
    @GetMapping("")
    public List<GeneratedQuestionDTO> getAllGeneratedQuestions() {
        LOG.debug("REST request to get all GeneratedQuestions");
        return generatedQuestionService.findAll();
    }

    /**
     * {@code GET  /generated-questions/:id} : get the "id" generatedQuestion.
     *
     * @param id the id of the generatedQuestionDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the generatedQuestionDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<GeneratedQuestionDTO> getGeneratedQuestion(@PathVariable("id") Long id) {
        LOG.debug("REST request to get GeneratedQuestion : {}", id);
        Optional<GeneratedQuestionDTO> generatedQuestionDTO = generatedQuestionService.findOne(id);
        return ResponseUtil.wrapOrNotFound(generatedQuestionDTO);
    }

    /**
     * {@code DELETE  /generated-questions/:id} : delete the "id" generatedQuestion.
     *
     * @param id the id of the generatedQuestionDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGeneratedQuestion(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete GeneratedQuestion : {}", id);
        generatedQuestionService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
