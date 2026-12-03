package com.example.demo;

import com.example.demo.controller.GlobalErrorHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalErrorHandlerTest {

    private final GlobalErrorHandler errorHandler = new GlobalErrorHandler();

    @Test
    void unexpectedErrorsReturnGenericMessageWithoutLeakingTechnicalDetails() {
        var response = errorHandler.unexpected(new IllegalStateException("database password"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatus());
        assertEquals("Ocurrió un error interno. Inténtalo nuevamente más tarde.",
                response.getModel().get("message"));
    }

    @Test
    void oversizedUploadsReturnPayloadTooLarge() {
        var response = errorHandler.fileTooLarge(
                new org.springframework.web.multipart.MaxUploadSizeExceededException(5L * 1024 * 1024));

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, response.getStatus());
        assertEquals(413, response.getModel().get("status"));
    }
}
