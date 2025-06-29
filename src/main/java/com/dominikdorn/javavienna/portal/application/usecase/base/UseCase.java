package com.dominikdorn.javavienna.portal.application.usecase.base;

import com.dominikdorn.javavienna.portal.domain.model.Result;

/**
 * Base interface for all use cases in the application.
 * Follows the Command pattern to ensure consistent execution flow.
 *
 * @param <I> Input type for the use case
 * @param <O> Output type for the use case
 */
public interface UseCase<I, O> {
    /**
     * Executes the use case with the given input.
     *
     * @param input The input data for the use case
     * @return Result containing either the successful output or error information
     */
    Result<O> execute(I input);
}