package com.dominikdorn.javavienna.portal.usecase;

/**
 * Base interface for all use cases in the application.
 * Each use case represents a specific user action or system feature.
 * 
 * @param <I> Input type
 * @param <O> Output type
 */
public interface UseCase<I, O> {
    /**
     * Executes the use case with the given input.
     * 
     * @param input the input data required for this use case
     * @return the output data produced by this use case
     */
    O execute(I input);
}