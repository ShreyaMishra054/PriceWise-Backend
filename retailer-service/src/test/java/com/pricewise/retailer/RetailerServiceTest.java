package com.pricewise.retailer;

import com.pricewise.common.events.KafkaTopics;
import com.pricewise.common.events.ProductPriceUpdatedEvent;
import com.pricewise.retailer.dto.RetailerFetchResponse;
import com.pricewise.retailer.entity.ProductListing;
import com.pricewise.retailer.entity.Retailer;
import com.pricewise.retailer.repository.ProductListingRepository;
import com.pricewise.retailer.repository.RetailerRepository;
import com.pricewise.retailer.service.RetailerIntegrationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class RetailerServiceTest {

    @Autowired
    private RetailerIntegrationService retailerService;

    @Autowired
    private RetailerRepository retailerRepository;

    @Autowired
    private ProductListingRepository listingRepository;

    @MockitoBean
    private KafkaTemplate<String, Object> kafkaTemplate;

    private ProductListing myntraListing;
    private Retailer ajio;

    @BeforeEach
    void setup() {
        listingRepository.deleteAll();
        retailerRepository.deleteAll();

        when(kafkaTemplate.send(anyString(), anyString(), any()))
                .thenReturn(CompletableFuture.completedFuture(null));

        Retailer myntra = retailerRepository.save(Retailer.builder()
                .code("MYNTRA")
                .retailerName("Myntra")
                .websiteUrl("https://www.myntra.com")
                .supportedCategory("FASHION")
                .integrationStatus("ACTIVE_MOCK")
                .build());

        ajio = retailerRepository.save(Retailer.builder()
                .code("AJIO")
                .retailerName("AJIO")
                .websiteUrl("https://www.ajio.com")
                .supportedCategory("FASHION")
                .integrationStatus("MAINTENANCE")
                .build());

        myntraListing = listingRepository.save(ProductListing.builder()
                .productId(1L)
                .productSku("PW-FASH-HOOD-001")
                .retailer(myntra)
                .retailerProductId("MYN-1")
                .matchedBrand("UrbanThread")
                .matchedModel("UT-HD-BLK-400")
                .price(BigDecimal.valueOf(1299))
                .originalPrice(BigDecimal.valueOf(2499))
                .discountPercentage(BigDecimal.valueOf(48.02))
                .deliveryCharge(BigDecimal.ZERO)
                .purchaseUrl("https://www.myntra.com/test")
                .inStock(true)
                .isMockData(true)
                .build());

        listingRepository.save(ProductListing.builder()
                .productId(1L)
                .productSku("PW-FASH-HOOD-001")
                .retailer(ajio)
                .retailerProductId("AJIO-1")
                .matchedBrand("UrbanThread")
                .matchedModel("UT-HD-BLK-400")
                .price(BigDecimal.valueOf(1199))
                .originalPrice(BigDecimal.valueOf(2499))
                .deliveryCharge(BigDecimal.ZERO)
                .purchaseUrl("https://www.ajio.com/test")
                .inStock(true)
                .isMockData(true)
                .build());
    }

    @Test
    void unavailableRetailerDoesNotBreakOtherRetailerResults() {
        RetailerFetchResponse response = retailerService.fetchNormalizedListings(1L);

        assertThat(response.getListings()).hasSize(1);
        assertThat(response.getListings().get(0).getRetailerCode()).isEqualTo("MYNTRA");
        assertThat(response.getUnavailableRetailers()).contains("AJIO");
    }

    @Test
    void updatingListingPriceRecalculatesDiscountAndPublishesKafkaEvent() {
        var updated = retailerService.updateListingPrice(myntraListing.getId(), BigDecimal.valueOf(999), "Men's Black Hoodie");

        assertThat(updated.getPrice()).isEqualByComparingTo("999");
        assertThat(updated.getDiscountPercentage()).isEqualByComparingTo("60.02");

        ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
        verify(kafkaTemplate, atLeastOnce())
                .send(eq(KafkaTopics.PRODUCT_PRICE_UPDATED), eq("1"), eventCaptor.capture());

        ProductPriceUpdatedEvent event = (ProductPriceUpdatedEvent) eventCaptor.getValue();
        assertThat(event.getNewPrice()).isEqualByComparingTo("999");
        assertThat(event.getPreviousPrice()).isEqualByComparingTo("1299");
    }
}
