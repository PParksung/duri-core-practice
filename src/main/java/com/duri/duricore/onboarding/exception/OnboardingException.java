package com.duri.duricore.onboarding.exception;

import com.duri.duricore.common.exception.CoreException;
import com.duri.duricore.common.exception.BaseErrorCode;

/**
 * Onboarding 관련 모든 예외를 처리하는 통합 예외 클래스
 */
public class OnboardingException extends CoreException {
    
    public OnboardingException(BaseErrorCode errorCode) {
        super(errorCode);
    }
}

