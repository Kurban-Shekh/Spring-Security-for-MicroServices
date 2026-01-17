package com.kurban.Security.exception;

public class DuplicateUsernameException extends  Exception{
    public DuplicateUsernameException(){
        super("The username already exist, try another one.");
    }
}
