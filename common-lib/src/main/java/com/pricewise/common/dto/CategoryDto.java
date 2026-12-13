package com.pricewise.common.dto;

import com.pricewise.common.enums.MainCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDto implements Serializable {
    private Long id;
    private String name;
    private String slug;
    private MainCategory mainCategory;
    private String description;
    private String icon;
    private Integer displayOrder;
    private Boolean active;
}
