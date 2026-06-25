package com.wellcalm.common.dto;

import java.util.List;

public class MatchingQuestionOptionDTO {

    private Long id;
    private String label;
    private String optionValue;
    private Integer orderIndex;
    private List<Long> specializationIds;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getOptionValue() { return optionValue; }
    public void setOptionValue(String optionValue) { this.optionValue = optionValue; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }

    public List<Long> getSpecializationIds() { return specializationIds; }
    public void setSpecializationIds(List<Long> specializationIds) { this.specializationIds = specializationIds; }
}
