package com.pricewise.comparison;

import com.pricewise.common.dto.ApiResponse;
import com.pricewise.common.dto.ComparisonResultDto;
import com.pricewise.common.dto.ProductDto;
import com.pricewise.common.dto.ProductListingDto;
import com.pricewise.common.enums.MainCategory;
import com.pricewise.comparison.client.ProductClient;
import com.pricewise.comparison.client.RetailerClient;
import com.pricewise.comparison.service.PriceComparisonService;
import com.pricewise.comparison.service.ProductMatchingEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class ComparisonServiceTest {

    @Autowired
    private ProductMatchingEngine matchingEngine;

    @Autowired
    private PriceComparisonService comparisonService;

    @MockitoBean
    private ProductClient productClient;

    @MockitoBean
    private RetailerClient retailerClient;

    @Test
    void matchingEngineRejectsUnrelatedOrMismatchedProducts() {
        ProductDto hoodie = ProductDto.builder()
                .id(1L)
                .sku("PW-FASH-HOOD-001")
                .brand("UrbanThread")
                .modelNumber("UT-HD-BLK-400")
                .mainCategory(MainCategory.FASHION)
                .build();

        ProductListingDto exactMatch = ProductListingDto.builder()
                .matchedBrand("UrbanThread")
                .productSku("PW-FASH-HOOD-001")
                .matchedModel("UT-HD-BLK-400")
                .size("L")
                .colour("Jet Black")
                .price(BigDecimal.valueOf(1249))
                .build();

        ProductListingDto wrongBrandDifferentProduct = ProductListingDto.builder()
                .matchedBrand("GenericWear")
                .productSku("GW-HOOD-999")
                .matchedModel("GW-999")
                .price(BigDecimal.valueOf(499))
                .build();

        assertThat(matchingEngine.isExactProductMatch(hoodie, exactMatch, "L", "Black")).isTrue();
        assertThat(matchingEngine.isExactProductMatch(hoodie, wrongBrandDifferentProduct, null, null)).isFalse();
        assertThat(matchingEngine.isExactProductMatch(hoodie, exactMatch, "S", null)).isFalse();
    }

    @Test
    void comparisonCalculatesLowestFinalPriceIncludingDeliveryAndSavings() {
        ProductDto hoodie = ProductDto.builder()
                .id(1L)
                .sku("PW-FASH-HOOD-001")
                .name("Men's Black Hoodie")
                .brand("UrbanThread")
                .modelNumber("UT-HD-BLK-400")
                .mainCategory(MainCategory.FASHION)
                .build();

        ProductListingDto meesho = ProductListingDto.builder()
                .id(10L)
                .productId(1L)
                .productSku("PW-FASH-HOOD-001")
                .retailerCode("MEESHO")
                .retailerName("Meesho")
                .matchedBrand("UrbanThread")
                .matchedModel("UT-HD-BLK-400")
                .price(BigDecimal.valueOf(1199))
                .originalPrice(BigDecimal.valueOf(2499))
                .discountPercentage(BigDecimal.valueOf(52))
                .deliveryCharge(BigDecimal.valueOf(65)) // Final = 1264
                .rating(BigDecimal.valueOf(4.2))
                .inStock(true)
                .build();

        ProductListingDto myntra = ProductListingDto.builder()
                .id(11L)
                .productId(1L)
                .productSku("PW-FASH-HOOD-001")
                .retailerCode("MYNTRA")
                .retailerName("Myntra")
                .matchedBrand("UrbanThread")
                .matchedModel("UT-HD-BLK-400")
                .price(BigDecimal.valueOf(1249))
                .originalPrice(BigDecimal.valueOf(2499))
                .discountPercentage(BigDecimal.valueOf(50))
                .deliveryCharge(BigDecimal.ZERO) // Final = 1249 (cheapest!)
                .rating(BigDecimal.valueOf(4.7))
                .inStock(true)
                .build();

        ProductListingDto mismatched = ProductListingDto.builder()
                .id(12L)
                .productId(1L)
                .productSku("OTHER-SKU")
                .retailerName("FakeStore")
                .matchedBrand("OtherBrand")
                .matchedModel("OTHER")
                .price(BigDecimal.valueOf(500))
                .inStock(true)
                .build();

        RetailerClient.RetailerListingsPayload payload = new RetailerClient.RetailerListingsPayload();
        payload.setProductId(1L);
        payload.setListings(List.of(meesho, myntra, mismatched));
        payload.setUnavailableRetailers(List.of("Tata CLiQ"));

        when(productClient.getProduct(1L)).thenReturn(ApiResponse.ok(hoodie));
        when(retailerClient.getListingsForProduct(1L)).thenReturn(ApiResponse.ok(payload));

        ComparisonResultDto result = comparisonService.compareProduct(1L, null, null);

        assertThat(result.getListings()).hasSize(2); // mismatched excluded!
        assertThat(result.getLowestPriceListing().getRetailerCode()).isEqualTo("MYNTRA");
        assertThat(result.getLowestFinalPrice()).isEqualByComparingTo("1249");
        assertThat(result.getHighestFinalPrice()).isEqualByComparingTo("1264");
        assertThat(result.getSavingsAmount()).isEqualByComparingTo("15");
        assertThat(result.getPartialResult()).isTrue();
        assertThat(result.getUnavailableRetailers()).containsExactly("Tata CLiQ");
    }
}
