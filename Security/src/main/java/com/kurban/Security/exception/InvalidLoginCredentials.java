package com.kurban.Security.exception;

public class InvalidLoginCredentials  extends Exception{
    public InvalidLoginCredentials(){
        super("Invalid Login Credentials, please check your credentials");
    }
}
