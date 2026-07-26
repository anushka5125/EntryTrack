package com.agl.vms.exceptions;

import com.agl.vms.payload.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(InvalidUserCredentialsException.class)
	public ResponseEntity<String> handle(InvalidUserCredentialsException exp) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(exp.getMessage());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException exp) {
		var errors = new HashMap<String, String>();
		exp.getBindingResult().getAllErrors().forEach(error -> {
			var fieldName = ((FieldError) error).getField();
			var errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(errors));
	}

	@ExceptionHandler(VisitorNotFoundException.class)
	public ResponseEntity<String> visitorNotFoundExceptionHandler(VisitorNotFoundException exp) {
		return ResponseEntity.status(HttpStatus.NO_CONTENT).body(exp.getMessage());
	}
}
