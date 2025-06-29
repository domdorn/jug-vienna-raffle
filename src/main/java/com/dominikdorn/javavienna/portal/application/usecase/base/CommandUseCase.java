package com.dominikdorn.javavienna.portal.application.usecase.base;

import com.dominikdorn.javavienna.portal.domain.exception.ValidationException;
import com.dominikdorn.javavienna.portal.domain.model.Result;
import org.springframework.transaction.annotation.Transactional;

/**
 * Base class for command use cases (write operations).
 * Extends QueryUseCase and adds transaction support.
 *
 * @param <I> Input type for the command
 * @param <O> Output type for the command
 */
public abstract class CommandUseCase<I, O> extends QueryUseCase<I, O> {
    
    @Override
    @Transactional
    public Result<O> execute(I input) {
        logger.info("Executing command {} with input: {}", getClass().getSimpleName(), input);
        
        try {
            // Pre-execution hook for commands
            preExecute(input);
            
            // Execute using parent's error handling
            Result<O> result = super.execute(input);
            
            // Post-execution hook for successful commands
            if (result.isSuccess()) {
                postExecute(input, result.getValue());
            }
            
            return result;
        } catch (Exception e) {
            logger.error("Command execution failed for {}", getClass().getSimpleName(), e);
            // Transaction will be rolled back automatically
            throw e;
        }
    }
    
    /**
     * Hook method called before command execution.
     * Override to add pre-processing logic like audit logging.
     *
     * @param input The command input
     */
    protected void preExecute(I input) {
        // Default implementation does nothing
    }
    
    /**
     * Hook method called after successful command execution.
     * Override to add post-processing logic like event publishing.
     *
     * @param input The command input
     * @param output The command output
     */
    protected void postExecute(I input, O output) {
        // Default implementation does nothing
    }
}