package com.hrrms.application.service.impl;

import com.hrrms.application.feign.HireOfferClient;
import com.hrrms.common.constant.SystemConstants;
import com.hrrms.common.exception.BusinessException;
import com.hrrms.common.result.Result;
import com.hrrms.common.result.ResultCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferServiceImplTest {

    @Mock
    private HireOfferClient hireOfferClient;

    private OfferServiceImpl offerService;

    @BeforeEach
    void setUp() {
        offerService = new OfferServiceImpl(hireOfferClient);
    }

    @Test
    void shouldDelegateOfferStatusUpdateToHireService() {
        when(hireOfferClient.updateOfferStatus(1L, SystemConstants.OfferStatus.ACCEPTED, 9L, SystemConstants.UserType.CANDIDATE))
                .thenReturn(Result.success());

        offerService.updateOfferStatus(1L, SystemConstants.OfferStatus.ACCEPTED, 9L, SystemConstants.UserType.CANDIDATE);

        verify(hireOfferClient).updateOfferStatus(1L, SystemConstants.OfferStatus.ACCEPTED, 9L, SystemConstants.UserType.CANDIDATE);
    }

    @Test
    void shouldRejectInvalidOfferStatusBeforeCallingHireService() {
        BusinessException exception = assertThrows(BusinessException.class,
                () -> offerService.updateOfferStatus(1L, SystemConstants.OfferStatus.PENDING, 9L, SystemConstants.UserType.CANDIDATE));

        assertEquals(ResultCode.PARAM_ERROR.getCode(), exception.getCode());
        verify(hireOfferClient, never()).updateOfferStatus(any(), any(), any(), any());
    }

    @Test
    void shouldPropagateHireServiceBusinessFailure() {
        when(hireOfferClient.updateOfferStatus(1L, SystemConstants.OfferStatus.REJECTED, 9L, SystemConstants.UserType.CANDIDATE))
                .thenReturn(Result.error(ResultCode.OFFER_STATUS_ERROR.getCode(), "录用已进入终态，不能再次变更状态"));

        BusinessException exception = assertThrows(BusinessException.class,
                () -> offerService.updateOfferStatus(1L, SystemConstants.OfferStatus.REJECTED, 9L, SystemConstants.UserType.CANDIDATE));

        assertEquals(ResultCode.OFFER_STATUS_ERROR.getCode(), exception.getCode());
        assertEquals("录用已进入终态，不能再次变更状态", exception.getMessage());
    }
}
