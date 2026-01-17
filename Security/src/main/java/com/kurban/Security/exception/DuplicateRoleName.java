package com.kurban.Security.exception;

public class DuplicateRoleName extends  Exception{
    public DuplicateRoleName(){
        super("The role you are trying to add already exists.");
    }
}
