package com.manacommunity.insurance;

import com.manacommunity.insurance.dto.InsuranceDtos.CatalogueItem;
import com.manacommunity.insurance.entity.InsuranceEnums.Category;
import com.manacommunity.insurance.entity.InsuranceEnums.PartnerStatus;
import com.manacommunity.insurance.entity.InsuranceEnums.VerificationStatus;
import com.manacommunity.insurance.entity.InsurancePartner;
import com.manacommunity.insurance.entity.InsuranceProduct;
import com.manacommunity.insurance.entity.InsuranceProductVersion;
import com.manacommunity.insurance.repository.InsurancePartnerRepository;
import com.manacommunity.insurance.repository.InsuranceProductRepository;
import com.manacommunity.insurance.repository.InsuranceProductVersionRepository;
import com.manacommunity.insurance.service.InsuranceCatalogueService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsuranceCatalogueServiceTest {

    @Mock
    private InsuranceProductRepository products;

    @Mock
    private InsuranceProductVersionRepository versions;

    @Mock
    private InsurancePartnerRepository partners;

    @InjectMocks
    private InsuranceCatalogueService catalogueService;

    private InsuranceProduct product;
    private InsurancePartner partner;
    private InsuranceProductVersion version;

    @BeforeEach
    void setUp() {
        partner = InsurancePartner.builder()
                .id(1L)
                .code("ACKO")
                .legalName("Acko General Insurance Ltd")
                .partnerType("INSURER")
                .authorisationVerified(true)
                .status(PartnerStatus.ACTIVE)
                .build();

        product = InsuranceProduct.builder()
                .id(10L)
                .partnerId(1L)
                .category(Category.HOME)
                .name("Home Secure Comprehensive")
                .status("ACTIVE")
                .build();

        version = InsuranceProductVersion.builder()
                .id(100L)
                .productId(10L)
                .versionNo(1)
                .dataSource("PARTNER_API")
                .verificationStatus(VerificationStatus.VERIFIED)
                .build();
    }

    @Test
    void testList_returnsVerifiedProducts() {
        when(products.findByCategoryAndStatus(Category.HOME, "ACTIVE")).thenReturn(List.of(product));
        when(partners.findById(1L)).thenReturn(Optional.of(partner));
        when(versions.findByProductIdAndVerificationStatusOrderByVersionNoDesc(10L, VerificationStatus.VERIFIED))
                .thenReturn(List.of(version));

        List<CatalogueItem> items = catalogueService.list(Category.HOME);

        assertNotNull(items);
        assertEquals(1, items.size());
        assertEquals("Home Secure Comprehensive", items.get(0).name());
        assertEquals("Acko General Insurance Ltd", items.get(0).insurerName());
    }

    @Test
    void testList_skipsUnverifiedPartner() {
        partner.setStatus(PartnerStatus.SUSPENDED);
        when(products.findByCategoryAndStatus(Category.HOME, "ACTIVE")).thenReturn(List.of(product));
        when(partners.findById(1L)).thenReturn(Optional.of(partner));

        List<CatalogueItem> items = catalogueService.list(Category.HOME);

        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    @Test
    void testList_skipsProductWithoutVerifiedVersion() {
        when(products.findByCategoryAndStatus(Category.HOME, "ACTIVE")).thenReturn(List.of(product));
        when(partners.findById(1L)).thenReturn(Optional.of(partner));
        when(versions.findByProductIdAndVerificationStatusOrderByVersionNoDesc(10L, VerificationStatus.VERIFIED))
                .thenReturn(List.of());

        List<CatalogueItem> items = catalogueService.list(Category.HOME);

        assertNotNull(items);
        assertTrue(items.isEmpty());
    }
}
