package com.reactive.bootcamp.capacity.domain.exceptions;

import com.reactive.bootcamp.capacity.domain.enums.TechnicalMessage;

public class TechnicalException extends ProcessorException {

    public TechnicalException(Throwable cause, TechnicalMessage technicalMessage) {
        super(cause, technicalMessage);
    }
}