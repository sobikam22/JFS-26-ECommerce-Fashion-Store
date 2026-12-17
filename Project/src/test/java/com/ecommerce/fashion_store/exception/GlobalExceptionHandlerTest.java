package com.ecommerce.fashion_store.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    private void check(ResponseEntity<ProblemDetail> response, int status, String detail) {
        assertThat(response.getStatusCode().value()).isEqualTo(status);
        assertThat(response.getBody().getStatus()).isEqualTo(status);
        assertThat(response.getBody().getDetail()).isEqualTo(detail);
    }

    @Test
    void notFound_is404() {
        check(handler.handleNotFound(new ResourceNotFoundException("Product not found with ID: 9")),
                404, "Product not found with ID: 9");
    }

    @Test
    void badRequest_is400() {
        check(handler.handleBadRequest(new BadRequestException("Unknown shipping method: drone")),
                400, "Unknown shipping method: drone");
    }

    @Test
    void paymentFailed_is402() {
        check(handler.handlePaymentFailed(new PaymentFailedException("Card declined (code 05)")),
                402, "Card declined (code 05)");
    }

    @Test
    void conflicts_are409() {
        check(handler.handleInsufficientStock(new InsufficientStockException("Only 2 left")), 409, "Only 2 left");
        check(handler.handleDuplicate(new DuplicateResourceException("SKU already exists: A")), 409, "SKU already exists: A");
        check(handler.handleInvalidTransition(new InvalidStatusTransitionException("Cannot change")), 409, "Cannot change");
        check(handler.handleOptimisticLock(new ObjectOptimisticLockingFailureException("Variant", 1L)),
                409, "Stock changed while you were ordering. Please try again.");
    }

    @Test
    void everyAnswerCarriesATimestampAndATitle() {
        ProblemDetail problem = handler.handleNotFound(new ResourceNotFoundException("x")).getBody();

        assertThat(problem.getTitle()).isEqualTo("Resource not found");
        assertThat(problem.getProperties().containsKey("timestamp")).isTrue();
    }

    @Test
    void validationFailure_is400_withOneMessagePerField() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("request", "price", "Price must be greater than zero"),
                new FieldError("request", "sku", "SKU is required")));

        ProblemDetail problem = handler.handleValidation(ex).getBody();

        assertThat(problem.getStatus()).isEqualTo(400);
        assertThat(problem.getTitle()).isEqualTo("Validation failed");
        Object errors = problem.getProperties().get("errors");
        assertThat(((Map<?, ?>) errors).get("price")).isEqualTo("Price must be greater than zero");
        assertThat(((Map<?, ?>) errors).get("sku")).isEqualTo("SKU is required");
    }

    @Test
    void wrongHttpMethod_is405_notAServerError() {
        ResponseEntity<ProblemDetail> response =
                handler.handleMethodNotAllowed(new HttpRequestMethodNotSupportedException("DELETE"));

        assertThat(response.getStatusCode().value()).isEqualTo(405);
        assertThat(response.getBody().getDetail()).isEqualTo("This URL does not support DELETE.");
    }

    @Test
    void unexpectedError_is500_andNeverLeaksTheRealMessage() {
        ResponseEntity<ProblemDetail> response =
                handler.handleUnexpected(new RuntimeException("jdbc password is hunter2"));

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().getDetail()).isEqualTo("Something went wrong. Please try again later.");
    }
}
