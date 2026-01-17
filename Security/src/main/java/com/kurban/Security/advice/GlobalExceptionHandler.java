package com.kurban.Security.advice;

import com.kurban.Security.exception.DuplicateRoleName;
import com.kurban.Security.exception.DuplicateUsernameException;
import com.kurban.Security.exception.InvalidLoginCredentials;
import com.kurban.Security.exception.InvalidRoleException;
import io.jsonwebtoken.ExpiredJwtException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;

// This class will define how different kind of exceptions are going to be handled.
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(DuplicateUsernameException.class)
    public HashMap<String,String> handleDuplicateUsernameException(DuplicateUsernameException exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error",exception.getMessage());
        return errorMap;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InvalidRoleException.class)
    public HashMap<String,String> handleInvalidRoleException(InvalidRoleException exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error",exception.getMessage());
        return errorMap;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(UsernameNotFoundException.class)
    public HashMap<String,String> handleUsernameNotFound(UsernameNotFoundException exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error",exception.getMessage());
        return errorMap;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InvalidLoginCredentials.class)
    public HashMap<String,String> handleInvalidLoginCredentials( InvalidLoginCredentials exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error",exception.getMessage());
        return errorMap;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(DuplicateRoleName.class)
    public HashMap<String,String> handleDuplicateRoleName(DuplicateRoleName exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error",exception.getMessage());
        return errorMap;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ExpiredJwtException.class)
    public HashMap<String,String> handleExpiredJwtException(ExpiredJwtException exception){
        HashMap<String,String> errorMap = new HashMap<>();
        errorMap.put("Error","Your jwt token has expired");
        return errorMap;
    }
}
