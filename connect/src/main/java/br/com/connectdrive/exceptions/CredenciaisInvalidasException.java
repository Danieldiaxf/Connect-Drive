package br.com.connectdrive.exceptions;

public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException(){
        super("CPF ou senha inválidos.");
    }
}
