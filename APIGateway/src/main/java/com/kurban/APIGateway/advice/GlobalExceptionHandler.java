package com.kurban.APIGateway.advice;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(UsernameNotFoundException.class)
    public HashMap<String,String> handleUsernameNotFoundException(UsernameNotFoundException exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error",exception.getMessage());
        return errorMap;
    }
}
