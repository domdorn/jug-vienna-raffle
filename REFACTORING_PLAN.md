# Comprehensive Refactoring Plan for JUG Vienna Raffle

## Executive Summary

This document outlines a systematic refactoring plan to address critical code quality issues identified in the codebase. The primary goals are to improve maintainability, testability, and adherence to clean architecture principles.

## Critical Issues Identified

### 1. **Massive Constructor Injection (Critical)**
- **Problem**: EventDetailView has 32 constructor dependencies
- **Impact**: Violates Single Responsibility Principle, difficult to test and maintain
- **Solution**: Decompose into smaller, focused components using composition

### 2. **Insufficient Test Coverage (Critical)**
- **Problem**: Less than 10% test coverage
- **Impact**: High risk of regression during refactoring
- **Solution**: Implement test-first refactoring approach

### 3. **Architecture Violations (High)**
- **Problem**: Views contain business logic and use JPA entities directly
- **Impact**: Violates hexagonal architecture, tight coupling
- **Solution**: Enforce proper layer boundaries

## Refactoring Phases

### Phase 1: Foundation (Week 1-2)
**Goal**: Establish patterns and infrastructure for safe refactoring

#### 1.1 Create Base Classes and Interfaces

```java
// Base use case interface
public interface UseCase<I, O> {
    Result<O> execute(I input);
}

// Base query use case
public abstract class QueryUseCase<I, O> implements UseCase<I, O> {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    
    @Override
    public Result<O> execute(I input) {
        try {
            validateInput(input);
            return Result.success(doExecute(input));
        } catch (ValidationException e) {
            logger.error("Validation error: {}", e.getMessage());
            return Result.failure(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error", e);
            return Result.failure("An unexpected error occurred");
        }
    }
    
    protected abstract void validateInput(I input);
    protected abstract O doExecute(I input);
}

// Base command use case
public abstract class CommandUseCase<I, O> extends QueryUseCase<I, O> {
    // Add transaction handling, audit logging, etc.
}
```

#### 1.2 Standardize Error Handling

```java
// Domain-specific exceptions
public class DomainException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Map<String, Object> context;
}

public enum ErrorCode {
    VALIDATION_ERROR("VALIDATION_ERROR", "Validation failed"),
    NOT_FOUND("NOT_FOUND", "Resource not found"),
    DUPLICATE_ENTRY("DUPLICATE_ENTRY", "Duplicate entry"),
    BUSINESS_RULE_VIOLATION("BUSINESS_RULE_VIOLATION", "Business rule violated");
}
```

#### 1.3 Create Component Factory Pattern

```java
// Component factory to manage dependencies
@Component
public class ViewComponentFactory {
    private final ApplicationContext context;
    
    public EventDetailsComponent createEventDetails() {
        return new EventDetailsComponent(
            context.getBean(GetEventDraftByIdUseCase.class),
            context.getBean(SaveEventDraftUseCase.class)
        );
    }
    
    public ParticipantManagementComponent createParticipantManagement() {
        return new ParticipantManagementComponent(
            context.getBean(GetEventParticipantsUseCase.class),
            context.getBean(DrawWinnersUseCase.class)
        );
    }
}
```

### Phase 2: View Layer Refactoring (Week 3-4)
**Goal**: Decompose large views and remove business logic

#### 2.1 Decompose EventDetailView

```java
// Before: 32 dependencies
public class EventDetailView extends VerticalLayout {
    // 2000+ lines of code
}

// After: Composed of focused components
public class EventDetailView extends VerticalLayout {
    private final EventDetailsComponent eventDetails;
    private final ParticipantManagementComponent participants;
    private final PrizeManagementComponent prizes;
    private final SponsorManagementComponent sponsors;
    
    public EventDetailView(ViewComponentFactory factory) {
        this.eventDetails = factory.createEventDetails();
        this.participants = factory.createParticipantManagement();
        this.prizes = factory.createPrizeManagement();
        this.sponsors = factory.createSponsorManagement();
        
        compose();
    }
}
```

#### 2.2 Extract Common Dialog Patterns

```java
// Base dialog class
public abstract class BaseFormDialog<T> extends Dialog {
    protected final Binder<T> binder;
    protected final Button saveButton;
    protected final Button cancelButton;
    
    protected BaseFormDialog(String title) {
        setHeaderTitle(title);
        this.binder = new Binder<>(getFormClass());
        initializeForm();
        setupButtons();
        setupValidation();
    }
    
    protected abstract Class<T> getFormClass();
    protected abstract Component createFormContent();
    protected abstract void onSave(T entity);
}
```

### Phase 3: Use Case Standardization (Week 5-6)
**Goal**: Consistent patterns and naming conventions

#### 3.1 Rename Use Cases

```
Before:
- DisplaySpeakerListUseCase
- GetSpeakerByIdUseCase
- CreateNewSpeakerUseCase

After:
- GetAllSpeakersUseCase
- GetSpeakerByIdUseCase  
- CreateSpeakerUseCase
```

#### 3.2 Implement Standard Use Case Pattern

```java
@Component
@RequiredArgsConstructor
public class CreateSpeakerUseCase extends CommandUseCase<CreateSpeakerCommand, Speaker> {
    private final SpeakerPort speakerPort;
    private final EventPublisher eventPublisher;
    
    @Override
    protected void validateInput(CreateSpeakerCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new ValidationException("Speaker name is required");
        }
        // Additional validation
    }
    
    @Override
    @Transactional
    protected Speaker doExecute(CreateSpeakerCommand command) {
        // Check for duplicates
        if (speakerPort.existsByEmail(command.getEmail())) {
            throw new DuplicateEntryException("Speaker with email already exists");
        }
        
        // Create and save
        Speaker speaker = Speaker.create(command);
        Speaker saved = speakerPort.save(speaker);
        
        // Publish event
        eventPublisher.publish(new SpeakerCreatedEvent(saved));
        
        return saved;
    }
}
```

### Phase 4: Testing Infrastructure (Ongoing)
**Goal**: Achieve 80% test coverage for critical paths

#### 4.1 Test Templates

```java
// Use case test template
@SpringBootTest
@Transactional
class CreateSpeakerUseCaseTest {
    @Autowired
    private CreateSpeakerUseCase useCase;
    
    @MockBean
    private EventPublisher eventPublisher;
    
    @Test
    void shouldCreateSpeakerSuccessfully() {
        // Given
        CreateSpeakerCommand command = CreateSpeakerCommand.builder()
            .name("John Doe")
            .email("john@example.com")
            .build();
        
        // When
        Result<Speaker> result = useCase.execute(command);
        
        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getValue().getName()).isEqualTo("John Doe");
        verify(eventPublisher).publish(any(SpeakerCreatedEvent.class));
    }
}
```

### Phase 5: Security Refactoring (Week 7-8)
**Goal**: Implement policy-based security

```java
// Security policy interface
public interface SecurityPolicy {
    boolean isAllowed(Authentication auth, String action, Object resource);
}

// Implementation
@Component
public class EventSecurityPolicy implements SecurityPolicy {
    @Override
    public boolean isAllowed(Authentication auth, String action, Object resource) {
        return switch (action) {
            case "VIEW" -> true; // Public events
            case "EDIT" -> hasRole(auth, "ADMIN");
            case "DELETE" -> hasRole(auth, "ADMIN");
            default -> false;
        };
    }
}
```

## Implementation Strategy

### 1. **Test-First Approach**
- Write tests before refactoring
- Ensure existing functionality is preserved
- Use tests as documentation

### 2. **Incremental Changes**
- Small, focused pull requests
- One refactoring type at a time
- Frequent integration

### 3. **Feature Flags**
- Use feature flags for large changes
- Gradual rollout
- Easy rollback

### 4. **Code Reviews**
- Mandatory reviews for all changes
- Focus on architecture compliance
- Knowledge sharing

## Success Metrics

1. **Test Coverage**: Increase from <10% to 80% for critical paths
2. **Code Complexity**: Reduce cyclomatic complexity by 50%
3. **Dependencies**: No class with >10 constructor dependencies
4. **Build Time**: Maintain or improve build times
5. **Bug Rate**: Reduce production bugs by 40%

## Timeline

- **Weeks 1-2**: Foundation and patterns
- **Weeks 3-4**: View layer refactoring
- **Weeks 5-6**: Use case standardization
- **Weeks 7-8**: Security and final cleanup
- **Ongoing**: Testing and documentation

## Risk Mitigation

1. **Regression Risk**: Comprehensive test suite before major changes
2. **Team Buy-in**: Training sessions and pair programming
3. **Production Issues**: Feature flags and gradual rollout
4. **Timeline Delays**: Prioritize high-impact changes first

## Next Steps

1. Review and approve this plan
2. Set up refactoring branch strategy
3. Schedule team training on new patterns
4. Begin with EventDetailView decomposition
5. Track progress weekly

## Appendix: Refactoring Checklist

For each refactoring task:
- [ ] Write tests for existing functionality
- [ ] Create new implementation
- [ ] Verify tests pass
- [ ] Update documentation
- [ ] Code review
- [ ] Performance testing
- [ ] Deploy behind feature flag
- [ ] Monitor for issues
- [ ] Remove old code