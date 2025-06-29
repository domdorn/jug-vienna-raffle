package com.dominikdorn.javavienna.portal.application.usecase.base;

import com.dominikdorn.javavienna.portal.domain.exception.ValidationException;
import com.dominikdorn.javavienna.portal.domain.model.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base class for query use cases (read operations).
 * Provides common error handling and validation flow.
 *
 * @param <I> Input type for the query
 * @param <O> Output type for the query
 */
public abstract class QueryUseCase<I, O> implements UseCase<I, O> {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    @Override
    public Result<O> execute(I input) {
        try {
            logger.debug("Executing {} with input: {}", getClass().getSimpleName(), input);
            
            // Validate input
            validateInput(input);
            
            // Execute the query
            O output = doExecute(input);
            
            logger.debug("Successfully executed {} with output: {}", getClass().getSimpleName(), output);
            return Result.success(output);
            
        } catch (ValidationException e) {
            logger.error("Validation error in {}: {}", getClass().getSimpleName(), e.getMessage());
            return Result.failure(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error in {}", getClass().getSimpleName(), e);
            return Result.failure("An unexpected error occurred: " + e.getMessage());
        }
    }
    
    /**
     * Validates the input before execution.
     * Override this method to add specific validation logic.
     *
     * @param input The input to validate
     * @throws ValidationException if validation fails
     */
    protected void validateInput(I input) throws ValidationException {
        if (input == null) {
            throw new ValidationException("Input cannot be null");
        }
    }
    
    /**
     * Executes the actual query logic.
     * This method should contain the core business logic.
     *
     * @param input The validated input
     * @return The query result
     * @throws Exception if the query fails
     */
    protected abstract O doExecute(I input) throws Exception;
}