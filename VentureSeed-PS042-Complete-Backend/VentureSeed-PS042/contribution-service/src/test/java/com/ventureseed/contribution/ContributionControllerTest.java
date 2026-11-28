package com.ventureseed.contribution;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ContributionControllerTest {
    private static final String INTERNAL_TOKEN = "test-internal-token";
    private ContributionRepository contributions;
    private PaymentClient payments;
    private CampaignClient campaigns;
    private ContributionController controller;

    @BeforeEach
    void setUp() {
        contributions = mock(ContributionRepository.class);
        payments = mock(PaymentClient.class);
        campaigns = mock(CampaignClient.class);
        controller = new ContributionController(contributions, payments, campaigns, INTERNAL_TOKEN);
    }

    @Test
    void successfulContributionProcessesPaymentAndUpdatesCampaign() {
        when(campaigns.get(12L)).thenReturn(Map.of(
                "status", "ACTIVE",
                "minimumContribution", 100
        ));
        when(payments.process(any(), eq(INTERNAL_TOKEN))).thenReturn(Map.of(
                "id", 45L,
                "status", "SUCCESS"
        ));
        when(contributions.save(any())).thenAnswer(invocation -> {
            Contribution contribution = invocation.getArgument(0);
            ReflectionTestUtils.setField(contribution, "id", 67L);
            return contribution;
        });

        var response = controller.create(
                Map.of("campaignId", 12, "amount", 250, "backerName", "Asha"),
                8L
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        Contribution result = (Contribution) response.getBody();
        assertEquals(12L, result.getCampaignId());
        assertEquals(8L, result.getUserId());
        assertEquals(67L, result.getId());
        assertEquals(45L, result.getPaymentId());
        assertEquals(250, result.getAmount());
        assertEquals("SUCCESS", result.getStatus());
        verify(payments).process(any(), eq(INTERNAL_TOKEN));
        verify(campaigns).apply(eq(12L), any(), eq(INTERNAL_TOKEN));
    }

    @Test
    void inactiveCampaignRejectsContributionBeforeCharging() {
        when(campaigns.get(12L)).thenReturn(Map.of("status", "COMPLETED"));

        var response = controller.create(Map.of("campaignId", 12, "amount", 250), 8L);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(payments, contributions);
        verify(campaigns, never()).apply(any(), any(), any());
    }

    @Test
    void contributionBelowCampaignMinimumIsRejectedBeforeCharging() {
        when(campaigns.get(12L)).thenReturn(Map.of(
                "status", "ACTIVE",
                "minimumContribution", 500
        ));

        var response = controller.create(Map.of("campaignId", 12, "amount", 100), 8L);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verifyNoInteractions(payments, contributions);
        verify(campaigns, never()).apply(any(), any(), any());
    }

    @Test
    void failedPaymentIsRecordedButDoesNotIncreaseCampaignFunds() {
        when(campaigns.get(12L)).thenReturn(Map.of("status", "ACTIVE"));
        when(payments.process(any(), eq(INTERNAL_TOKEN))).thenReturn(Map.of("status", "FAILED"));
        when(contributions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = controller.create(
                Map.of("campaignId", 12, "amount", 100, "forceFailure", true),
                8L
        );

        assertEquals("FAILED", ((Contribution) response.getBody()).getStatus());
        verify(campaigns, never()).apply(any(), any(), any());
    }

    @Test
    void userCannotReadAnotherUsersContributions() {
        assertEquals(
                HttpStatus.FORBIDDEN,
                assertThrows(
                        ResponseStatusException.class,
                        () -> controller.user(9L, 8L, "BACKER")
                ).getStatusCode()
        );
        verify(contributions, never()).findByUserIdOrderByCreatedDateDesc(any());
    }

    @Test
    void administratorCanReadAnotherUsersContributions() {
        when(contributions.findByUserIdOrderByCreatedDateDesc(9L)).thenReturn(List.of());

        assertEquals(List.of(), controller.user(9L, 8L, "ADMIN"));

        verify(contributions).findByUserIdOrderByCreatedDateDesc(9L);
    }
}
