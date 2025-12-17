package br.com.livros.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateAutorException extends RuntimeException  {
    public DuplicateAutorException(String message) {
        super(message);
    }
}
