package com.kurban.Security.exception;

public class InvalidRoleException extends Exception{
    public InvalidRoleException(){
        super("Invalid role, please give a valid role.");
    }

}
