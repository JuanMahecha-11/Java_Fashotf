package com.example.demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(annotations = Controller.class)
public class GlobalErrorHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalErrorHandler.class);

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView fileTooLarge(MaxUploadSizeExceededException exception) {
        return error(HttpStatus.PAYLOAD_TOO_LARGE, "El archivo supera el límite permitido de 5 MB.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ModelAndView invalidRequest(IllegalArgumentException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView unexpected(Exception exception) {
        logger.error("Error inesperado al procesar una solicitud web.", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno. Inténtalo nuevamente más tarde.");
    }

    private ModelAndView error(HttpStatus status, String message) {
        ModelAndView modelAndView = new ModelAndView("error", status);
        modelAndView.addObject("message", message);
        modelAndView.addObject("status", status.value());
        return modelAndView;
    }
}
