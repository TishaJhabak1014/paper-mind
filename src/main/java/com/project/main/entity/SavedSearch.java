package com.project.main.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "saved_search")
public class SavedSearch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private UserAccount account;

    @Column(nullable = false, length = 1000)
    private String prompt;

    @Column(name = "graph_view_type", nullable = false, length = 24)
    private String graphViewType;

    @Column(name = "selected_filter", length = 24)
    private String selectedFilter;

    @Column(name = "graph_id", length = 255)
    private String graphId;

    @Column(name = "result_json", nullable = false, columnDefinition = "TEXT")
    private String resultJson;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    protected SavedSearch() {}

    public SavedSearch(UserAccount account, String prompt, String graphViewType, String selectedFilter,
            String graphId, String resultJson) {
        this.account = account;
        this.prompt = prompt;
        this.graphViewType = graphViewType;
        this.selectedFilter = selectedFilter;
        this.graphId = graphId;
        this.resultJson = resultJson;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public UserAccount getAccount() { return account; }
    public String getPrompt() { return prompt; }
    public String getGraphViewType() { return graphViewType; }
    public String getSelectedFilter() { return selectedFilter; }
    public String getGraphId() { return graphId; }
    public String getResultJson() { return resultJson; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
