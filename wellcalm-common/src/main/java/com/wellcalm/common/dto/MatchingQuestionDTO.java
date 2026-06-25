package com.wellcalm.common.dto;

import java.util.List;

public class MatchingQuestionDTO {

    private Long id;
    private String serviceType;
    private String title;
    private String description;
    private String questionType;
    private Integer orderIndex;
    private Boolean isRequired;
    private Boolean isActive;
    private Boolean canSkip;
    private Integer maxSelections;
    private Integer minValue;
    private Integer maxValue;
    private List<MatchingQuestionOptionDTO> options;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getQuestionType() { return questionType; }
    public void setQuestionType(String questionType) { this.questionType = questionType; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }

    public Boolean getIsRequired() { return isRequired; }
    public void setIsRequired(Boolean isRequired) { this.isRequired = isRequired; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Boolean getCanSkip() { return canSkip; }
    public void setCanSkip(Boolean canSkip) { this.canSkip = canSkip; }

    public Integer getMaxSelections() { return maxSelections; }
    public void setMaxSelections(Integer maxSelections) { this.maxSelections = maxSelections; }

    public Integer getMinValue() { return minValue; }
    public void setMinValue(Integer minValue) { this.minValue = minValue; }

    public Integer getMaxValue() { return maxValue; }
    public void setMaxValue(Integer maxValue) { this.maxValue = maxValue; }

    public List<MatchingQuestionOptionDTO> getOptions() { return options; }
    public void setOptions(List<MatchingQuestionOptionDTO> options) { this.options = options; }
}
