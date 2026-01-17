package com.kurban.CompanyService.advice;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.HashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(AccessDeniedException.class)
    public HashMap<String,String> handleUsernameAndRolesNotFoundException(AccessDeniedException exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error",exception.getMessage());
        return errorMap;
    }
}
