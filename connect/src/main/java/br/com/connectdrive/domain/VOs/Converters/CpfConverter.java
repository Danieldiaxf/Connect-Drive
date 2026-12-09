package br.com.connectdrive.domain.VOs.Converters;

import br.com.connectdrive.domain.VOs.Cpf;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CpfConverter implements AttributeConverter<Cpf, String> {


    @Override
    public String convertToDatabaseColumn( Cpf cpf ) {
        return ( cpf == null ) ? null : cpf.valor( );
    }

    @Override
    public Cpf convertToEntityAttribute(String dbData ) {
        return ( dbData == null || dbData.isBlank( ) ) ? null : new Cpf( dbData );
    }
}
