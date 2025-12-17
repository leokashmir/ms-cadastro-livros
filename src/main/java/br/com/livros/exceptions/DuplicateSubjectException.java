package br.com.livros.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateSubjectException extends RuntimeException  {
    public DuplicateSubjectException(String message) {
        super(message);
    }
}
