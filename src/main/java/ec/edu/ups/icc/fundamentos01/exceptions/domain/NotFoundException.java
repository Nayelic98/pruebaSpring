package ec.edu.ups.icc.fundamentos01.exceptions.domain;

import ec.edu.ups.icc.fundamentos01.exceptions.base.ApplicationException;
import org.springframework.http.HttpStatus;

public class NotFoundException extends ApplicationException {
    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}