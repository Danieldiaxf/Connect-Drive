package br.com.connectdrive.exceptions;

public class RecursoDuplicadoException extends RuntimeException {

    private final String campo;

    public RecursoDuplicadoException( String message ) {
        super( message );
        this.campo = null;
    }

    public RecursoDuplicadoException( String campo, String message ) {
        super( message );
        this.campo = campo;
    }

    public String getCampo( ) {
        return campo;
    }
}
