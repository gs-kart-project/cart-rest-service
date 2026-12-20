package com.gskart.cart.exceptionHandlers;

import com.gskart.cart.exceptions.CartAccessDeniedException;
import com.gskart.cart.exceptions.CartNotFoundException;
import com.gskart.cart.exceptions.DeleteCartException;
import com.gskart.cart.exceptions.UpdateCartException;
import com.gskart.commons.web.ProblemDetailExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ProblemDetailExceptionHandler {

    @ExceptionHandler(CartNotFoundException.class)
    public ProblemDetail handleCartNotFound(CartNotFoundException exception) {
        log.warn("Cart not found: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Cart not found.");
    }

    @ExceptionHandler({UpdateCartException.class, DeleteCartException.class})
    public ProblemDetail handleCartModificationFailure(Exception exception) {
        log.warn("Cart modification failed: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "The cart could not be modified.");
    }

    @ExceptionHandler(CartAccessDeniedException.class)
    public ProblemDetail handleCartAccessDenied(CartAccessDeniedException exception) {
        log.warn("Cart access denied: {}", exception.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "You do not have permission to access this cart.");
    }
}
