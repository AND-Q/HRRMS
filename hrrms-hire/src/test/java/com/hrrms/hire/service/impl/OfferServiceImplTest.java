package com.hrrms.hire.service.impl;

import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.ResultCode;
import com.hrrms.hire.dto.OfferUpdateRequest;
import com.hrrms.hire.entity.Offer;
import com.hrrms.hire.feign.InterviewServiceClient;
import com.hrrms.hire.feign.JobServiceClient;
import com.hrrms.hire.feign.ResumeServiceClient;
import com.hrrms.hire.mapper.OfferMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferServiceImplTest {

    @Mock
    private InterviewServiceClient interviewServiceClient;
    @Mock
    private ResumeServiceClient resumeServiceClient;
    @Mock
    private JobServiceClient jobServiceClient;
    @Mock
    private OfferMapper offerMapper;

    private OfferServiceImpl offerService;

    @BeforeEach
    void setUp() {
        offerService = new OfferServiceImpl(interviewServiceClient, resumeServiceClient, jobServiceClient);
        ReflectionTestUtils.setField(offerService, "baseMapper", offerMapper);
    }

    @Test
    void shouldRejectChangingAcceptedOfferToRejected() {
        Offer offer = offer(SystemConstants.OfferStatus.ACCEPTED);
        when(offerMapper.selectById(1L)).thenReturn(offer);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> offerService.updateOfferStatus(1L, SystemConstants.OfferStatus.REJECTED, 1L, SystemConstants.UserType.HR));

        assertEquals(ResultCode.OFFER_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("录用已进入终态，不能再次变更状态", exception.getMessage());
        verify(offerMapper, never()).updateById(any(Offer.class));
    }

    @Test
    void shouldAllowCandidateAcceptPendingOffer() {
        Offer offer = offer(SystemConstants.OfferStatus.PENDING);
        when(offerMapper.selectById(1L)).thenReturn(offer);
        when(offerMapper.belongsToCandidate(1L, 9L)).thenReturn(true);

        offerService.updateOfferStatus(1L, SystemConstants.OfferStatus.ACCEPTED, 9L, SystemConstants.UserType.CANDIDATE);

        verify(offerMapper).updateById(org.mockito.ArgumentMatchers.<Offer>argThat(update ->
                Long.valueOf(1L).equals(update.getId())
                        && SystemConstants.OfferStatus.ACCEPTED.equals(update.getOfferStatus())));
    }

    @Test
    void shouldRejectContractSigningBeforeOfferAccepted() {
        Offer offer = offer(SystemConstants.OfferStatus.PENDING);
        when(offerMapper.selectById(1L)).thenReturn(offer);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> offerService.updateContractStatus(1L, SystemConstants.ContractStatus.SIGNED));

        assertEquals(ResultCode.OFFER_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("只有候选人接受录用后才能更新合同签署状态", exception.getMessage());
        verify(offerMapper, never()).updateById(any(Offer.class));
    }

    @Test
    void shouldRejectResettingSignedContract() {
        Offer offer = offer(SystemConstants.OfferStatus.ACCEPTED);
        offer.setContractSigned(SystemConstants.ContractStatus.SIGNED);
        when(offerMapper.selectById(1L)).thenReturn(offer);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> offerService.updateContractStatus(1L, SystemConstants.ContractStatus.NOT_SIGNED));

        assertEquals(ResultCode.OPERATION_NOT_ALLOWED.getCode(), exception.getCode());
        assertEquals("合同已签署，不能重置为未签署", exception.getMessage());
        verify(offerMapper, never()).updateById(any(Offer.class));
    }

    @Test
    void shouldRejectDocumentSubmissionBeforeOfferAccepted() {
        Offer offer = offer(SystemConstants.OfferStatus.REJECTED);
        when(offerMapper.selectById(1L)).thenReturn(offer);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> offerService.updateDocumentsStatus(1L, SystemConstants.DocumentStatus.SUBMITTED));

        assertEquals(ResultCode.OFFER_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("只有候选人接受录用后才能更新入职材料提交状态", exception.getMessage());
        verify(offerMapper, never()).updateById(any(Offer.class));
    }

    @Test
    void shouldRejectStatusFieldsInGeneralUpdate() {
        Offer offer = offer(SystemConstants.OfferStatus.PENDING);
        when(offerMapper.selectById(1L)).thenReturn(offer);
        OfferUpdateRequest request = new OfferUpdateRequest();
        request.setId(1L);
        request.setOfferStatus(SystemConstants.OfferStatus.ACCEPTED);
        request.setIdCard("110101199001011234");
        request.setSalary(new BigDecimal("20000"));
        request.setStartDate(LocalDate.now().plusDays(10));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> offerService.updateOffer(request));

        assertEquals(ResultCode.OPERATION_NOT_ALLOWED.getCode(), exception.getCode());
        assertEquals("录用状态、合同签署和材料提交必须通过状态接口更新", exception.getMessage());
        verify(offerMapper, never()).updateById(any(Offer.class));
    }

    private Offer offer(Integer offerStatus) {
        Offer offer = new Offer();
        offer.setId(1L);
        offer.setOfferStatus(offerStatus);
        offer.setContractSigned(SystemConstants.ContractStatus.NOT_SIGNED);
        offer.setDocumentsSubmitted(SystemConstants.DocumentStatus.NOT_SUBMITTED);
        return offer;
    }
}
