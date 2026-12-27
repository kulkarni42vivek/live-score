package com.livescore.match_service.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.livescore.match_service.dtos.ApiResponse;
import com.livescore.match_service.dtos.ErrorModel;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
		return ResponseEntity.badRequest().body(errors);
	}

	@ExceptionHandler(MatchCustomException.class)
	public ResponseEntity<ApiResponse<ErrorModel>> matchException(MatchCustomException ex) {
		Map<String, String> errors = new HashMap<>();
		ApiResponse<ErrorModel> error = ApiResponse.<ErrorModel>builder()
				 .data(ErrorModel.builder().errorCode("MatchOperationException").errorMessage(ex.getMessage()).build())
				 .errorCode("MATCH_EXCEPTION")
				 .errorMessage(ex.getMessage())
				 .build();
				 

	        return ResponseEntity.status(HttpStatus.OK)
	                .body(error);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<ErrorModel>> excpetion(Exception ex) {
		Map<String, String> errors = new HashMap<>();
		ApiResponse<ErrorModel> error = ApiResponse.<ErrorModel>builder()
				 .data(ErrorModel.builder().errorCode("MatchOperationException").errorMessage(ex.getMessage()).build())
				 .errorCode("MATCH_EXCEPTION")
				 .errorMessage(ex.getMessage())
				 .build();
				 

	        return ResponseEntity.status(HttpStatus.OK)
	                .body(error);
	}

}
