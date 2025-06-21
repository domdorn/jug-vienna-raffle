package com.dominikdorn.javavienna.portal.usecase.event;

import com.dominikdorn.javavienna.portal.usecase.UseCase;
import com.dominikdorn.javavienna.portal.usecase.event.dto.EventListViewData;

/**
 * Use case for displaying the public event list.
 * Returns all events with their associated data for display.
 */
public interface DisplayEventListUseCase extends UseCase<DisplayEventListUseCase.Input, EventListViewData> {
    
    enum FilterType {
        ALL,
        UPCOMING,
        PAST
    }
    
    record Input(FilterType filter) {
        public static Input all() {
            return new Input(FilterType.ALL);
        }
        
        public static Input upcoming() {
            return new Input(FilterType.UPCOMING);
        }
        
        public static Input past() {
            return new Input(FilterType.PAST);
        }
    }
}