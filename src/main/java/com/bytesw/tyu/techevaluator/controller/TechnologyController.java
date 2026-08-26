package com.bytesw.tyu.techevaluator.controller;

import com.bytesw.tyu.techevaluator.domain.ExternalTechnology;
import com.bytesw.tyu.techevaluator.domain.InternalTechnology;
import com.bytesw.tyu.techevaluator.domain.Technology;
import com.bytesw.tyu.techevaluator.dto.AppInfoDTO;
import com.bytesw.tyu.techevaluator.dto.EvaluationReportDTO;
import com.bytesw.tyu.techevaluator.dto.TechnologyRequestDTO;
import com.bytesw.tyu.techevaluator.dto.TechnologyResponseDTO;
import com.bytesw.tyu.techevaluator.exception.CustomException;
import com.bytesw.tyu.techevaluator.exception.TechnologyNotFoundException;
import com.bytesw.tyu.techevaluator.service.TechnologyService;
import com.bytesw.tyu.techevaluator.strategy.FilterStrategyFactory;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TechnologyController {
    private final TechnologyService service;
    private final FilterStrategyFactory filterStrategyFactory;
    private final String appName;
    private final String appVersion;

    public TechnologyController(
            TechnologyService service,
            FilterStrategyFactory filterStrategyFactory,
            @Value("${app.name}") String appName,
            @Value("${app.version}") String appVersion) {
        this.service = service;
        this.filterStrategyFactory = filterStrategyFactory;
        this.appName = appName;
        this.appVersion = appVersion;
    }

    @GetMapping("/info")
    public AppInfoDTO getInfo() {
        return new AppInfoDTO(appName, appVersion);
    }

    @GetMapping("/technologies")
    public List<TechnologyResponseDTO> getAll() {
        return toResponseList(service.findAll());
    }

    @GetMapping("/technologies/{id}")
    public TechnologyResponseDTO getById(@PathVariable Long id) {
        return service.findById(id)
                .map(TechnologyResponseDTO::from)
                .orElseThrow(() -> new TechnologyNotFoundException(id));
    }

    @PostMapping("/technologies/internal")
    @ResponseStatus(HttpStatus.CREATED)
    public TechnologyResponseDTO createInternal(@Valid @RequestBody TechnologyRequestDTO request) {
        String teamOwner = requireText(request.teamOwner(), "teamOwner");
        Technology technology = new InternalTechnology.Builder()
                .id(request.id())
                .name(request.name())
                .description(request.description())
                .type(request.type())
                .status(request.status())
                .evaluationCost(request.evaluationCost())
                .teamOwner(teamOwner)
                .build();
        return TechnologyResponseDTO.from(service.save(technology));
    }

    @PostMapping("/technologies/external")
    @ResponseStatus(HttpStatus.CREATED)
    public TechnologyResponseDTO createExternal(@Valid @RequestBody TechnologyRequestDTO request) {
        String vendor = requireText(request.vendor(), "vendor");
        String licenseType = requireText(request.licenseType(), "licenseType");
        Technology technology = new ExternalTechnology.Builder()
                .id(request.id())
                .name(request.name())
                .description(request.description())
                .type(request.type())
                .status(request.status())
                .evaluationCost(request.evaluationCost())
                .vendor(vendor)
                .licenseType(licenseType)
                .build();
        return TechnologyResponseDTO.from(service.save(technology));
    }

    @GetMapping("/technologies/summary")
    public List<String> getSummaries() {
        return service.getSummaries();
    }

    @GetMapping("/technologies/report")
    public EvaluationReportDTO getReport() {
        return new EvaluationReportDTO(service.getEvaluationReport());
    }

    @GetMapping("/technologies/filter")
    public List<TechnologyResponseDTO> filter(
            @RequestParam String strategy,
            @RequestParam String value) {
        return toResponseList(service.applyFilter(filterStrategyFactory.create(strategy, value)));
    }

    private List<TechnologyResponseDTO> toResponseList(List<Technology> technologies) {
        return technologies.stream()
                .map(TechnologyResponseDTO::from)
                .toList();
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new CustomException("The " + fieldName + " field is required");
        }
        return value.trim();
    }
}
