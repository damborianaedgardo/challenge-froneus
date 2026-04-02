package com.froneus.dinosaur.adapter.in.rest;

import com.froneus.dinosaur.adapter.in.rest.dto.ApiErrorResponse;
import com.froneus.dinosaur.domain.exception.BusinessRuleException;
import com.froneus.dinosaur.domain.exception.DinosaurNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void shouldHandleNotFound() {
        ApiErrorResponse response = handler.handleNotFound(new DinosaurNotFoundException(10L));

        assertThat(response.status()).isEqualTo(404);
        assertThat(response.error()).isEqualTo("Not Found");
        assertThat(response.details()).containsExactly("Dinosaur with id 10 was not found");
    }

    @Test
    void shouldHandleBusinessRule() {
        ApiErrorResponse response = handler.handleBusinessRule(new BusinessRuleException("Invalid state"));

        assertThat(response.status()).isEqualTo(422);
        assertThat(response.error()).isEqualTo("Unprocessable Entity");
        assertThat(response.details()).containsExactly("Invalid state");
    }

    @Test
    void shouldHandleValidationErrors() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "name", "must not be blank"));
        bindingResult.reject("global", "global validation message");

        Method method = DummyController.class.getDeclaredMethod("dummy", String.class);
        MethodParameter parameter = new MethodParameter(method, 0);
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(parameter, bindingResult);

        ApiErrorResponse response = handler.handleValidation(exception);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error()).isEqualTo("Bad Request");
        assertThat(response.details()).containsExactly("name: must not be blank", "global validation message");
    }

    @Test
    void shouldHandleUnreadablePayload() {
        ApiErrorResponse response = handler.handleUnreadable();
        assertThat(response.status()).isEqualTo(400);
        assertThat(response.details()).containsExactly("Malformed request body or invalid enum value");
    }

    private static class DummyController {
        @SuppressWarnings("unused")
        public void dummy(String value) {
        }
    }
}
