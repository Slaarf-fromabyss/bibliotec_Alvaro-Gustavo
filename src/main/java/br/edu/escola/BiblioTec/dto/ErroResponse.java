
package br.edu.escola.BiblioTec.dto;

import org.springframework.http.HttpStatus;
import java.time.LocalDateTime;

public record ErroResponse(
        int status,
        String erro,
        LocalDateTime timestamp) {

    public static ErroResponse de(
            HttpStatus status,
            String erro) {

        return new ErroResponse(
                status.value(),
                erro,
                LocalDateTime.now()
        );
    }
}
