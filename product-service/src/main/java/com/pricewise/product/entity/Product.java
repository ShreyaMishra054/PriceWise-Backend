package com.pricewise.product.entity;

import com.pricewise.common.enums.MainCategory;
import com.pricewise.product.config.JsonConverters;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "products")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String sku;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 120)
    private String brand;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(name = "main_category", nullable = false, length = 30)
    private MainCategory mainCategory;

    @Column(name = "model_number", length = 120)
    private String modelNumber;

    @Column(name = "variant_group", length = 120)
    private String variantGroup;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @Convert(converter = JsonConverters.StringListConverter.class)
    @Column(name = "gallery_urls", columnDefinition = "JSON")
    private List<String> galleryUrls;

    @Convert(converter = JsonConverters.StringMapConverter.class)
    @Column(name = "specifications", columnDefinition = "JSON")
    private Map<String, String> specifications;

    @Convert(converter = JsonConverters.StringListConverter.class)
    @Column(name = "available_sizes", columnDefinition = "JSON")
    private List<String> availableSizes;

    @Convert(converter = JsonConverters.StringListConverter.class)
    @Column(name = "available_colours", columnDefinition = "JSON")
    private List<String> availableColours;

    @Column(name = "material_info", length = 255)
    private String materialInfo;

    @Column(name = "average_rating", precision = 3, scale = 2)
    private BigDecimal averageRating;

    @Column(name = "review_count")
    private Integer reviewCount;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
