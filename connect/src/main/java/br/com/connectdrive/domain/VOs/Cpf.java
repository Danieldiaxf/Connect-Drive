package br.com.connectdrive.domain.VOs;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public record Cpf( @JsonValue String valor ) {

    @JsonCreator
    public Cpf{
        if( valor == null ){
            throw new IllegalArgumentException( "Por favor, informe o seu CPF!" );
        }

        if( !valor.matches( "\\d{11}" ) ){
            throw new IllegalArgumentException( "O CPF deve conter o total de 11 caracteres!" );
        }

        if( !isCpfValido( valor ) ){
            throw new IllegalArgumentException( "Por favor, informe um CPF válido!" );
        }
    }

    private static boolean isCpfValido(String cpf) {

        if ( cpf.chars( ).distinct( ).count( ) == 1 ) {
            return false;
        }

        try {
            int d1 = 0, d2 = 0;
            for ( int i = 0; i < 9; i++ ) {
                int digito = cpf.charAt( i ) - '0';
                d1 += digito * ( 10 - i );
                d2 += digito * ( 11 - i );
            }
            int resto1 = ( d1 * 10 ) % 11;
            if ( resto1 == 10 ) resto1 = 0;
            if ( resto1 != ( cpf.charAt( 9 ) - '0' ) ) return false;

            d2 += resto1 * 2;
            int resto2 = ( d2 * 10 ) % 11;
            if ( resto2 == 10 ) resto2 = 0;
            return resto2 == ( cpf.charAt(10) - '0' );
        } catch ( Exception e ) {
            return false;
        }
    }
}
