package com.duri.duricore.community.exception;

import com.duri.duricore.common.exception.CoreException;

public class CommunityException extends CoreException {

    public CommunityException(CommunityErrorCode errorCode) {
        super(errorCode);
    }
}
