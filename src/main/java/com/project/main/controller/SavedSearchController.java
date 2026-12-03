package com.project.main.controller;

import com.project.main.entity.SavedSearch;
import com.project.main.entity.UserAccount;
import com.project.main.repository.SavedSearchRepo;
import com.project.main.repository.UserAccountRepo;
import com.project.main.service.SessionTokenService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/history")
public class SavedSearchController {
    private final SavedSearchRepo searches;
    private final UserAccountRepo accounts;
    private final SessionTokenService tokens;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SavedSearchController(SavedSearchRepo searches, UserAccountRepo accounts, SessionTokenService tokens) {
        this.searches = searches;
        this.accounts = accounts;
        this.tokens = tokens;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<SearchSummary> list(HttpServletRequest request) {
        Long accountId = requireAccountId(request);
        return searches.findTop100ByAccount_IdOrderByCreatedAtDesc(accountId).stream().map(this::summary).toList();
    }

    @PostMapping
    @Transactional
    public SearchSummary save(@RequestBody SaveSearchRequest request, HttpServletRequest servletRequest) {
        Long accountId = requireAccountId(servletRequest);
        String prompt = request.prompt() == null ? "" : request.prompt().trim();
        String graphViewType = request.graphViewType() == null ? "CITATION" : request.graphViewType().trim().toUpperCase();
        if (prompt.isBlank() || prompt.length() > 1000 || request.result() == null || !request.result().isObject()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A prompt and search result are required.");
        }
        if (!graphViewType.equals("CITATION") && !graphViewType.equals("OPINION")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown search type.");
        }
        try {
            UserAccount account = accounts.getReferenceById(accountId);
            String result = objectMapper.writeValueAsString(request.result());
            SavedSearch saved = searches.save(new SavedSearch(account, prompt, graphViewType,
                    request.selectedFilter(), request.graphId(), result));
            return summary(saved);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The search result could not be saved.");
        }
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public SearchDetails get(@PathVariable Long id, HttpServletRequest request) {
        Long accountId = requireAccountId(request);
        SavedSearch saved = searches.findByIdAndAccount_Id(id, accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved search not found."));
        try {
            return new SearchDetails(summary(saved), objectMapper.readTree(saved.getResultJson()));
        } catch (JacksonException exception) {
            throw new IllegalStateException("A saved search contains invalid result data.", exception);
        }
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        Long accountId = requireAccountId(request);
        if (searches.findByIdAndAccount_Id(id, accountId).isEmpty()) return ResponseEntity.notFound().build();
        searches.deleteByIdAndAccount_Id(id, accountId);
        return ResponseEntity.noContent().build();
    }

    private Long requireAccountId(HttpServletRequest request) {
        if (request.getCookies() == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to use saved history.");
        Long id = Arrays.stream(request.getCookies())
                .filter(cookie -> "papermind_session".equals(cookie.getName()))
                .map(Cookie::getValue).map(tokens::accountId).filter(value -> value != null).findFirst().orElse(null);
        if (id == null || !accounts.existsById(id)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to use saved history.");
        return id;
    }

    private SearchSummary summary(SavedSearch saved) {
        return new SearchSummary(saved.getId(), saved.getPrompt(), saved.getGraphViewType(), saved.getSelectedFilter(),
                saved.getGraphId(), saved.getCreatedAt().toString());
    }

    public record SaveSearchRequest(String prompt, String graphViewType, String selectedFilter, String graphId, JsonNode result) {}
    public record SearchSummary(Long id, String prompt, String graphViewType, String selectedFilter, String graphId, String createdAt) {}
    public record SearchDetails(SearchSummary search, JsonNode result) {}
}
