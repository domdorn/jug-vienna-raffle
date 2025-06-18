# Hexagonal Architecture Refactoring Plan

This document outlines the plan to refactor the application to properly adhere to hexagonal architecture principles. We've already started this process with the PrizesCrudSubView, but there are still several components that directly use JPA entities, violating the architecture's boundaries.

## Core Principles

1. **Domain Model Independence**: Domain records should be pure Java records with no dependencies on frameworks.
2. **UI Independence**: UI components should not directly use JPA entities from the data package.
3. **Clear Boundaries**: Communication between layers should happen through well-defined interfaces (ports) or immutable data objects.

## Already Implemented

- `PrizeFormRecord` as a domain object for use in the UI layer
- `PrizeFormDialog` as a UI component that works with domain records instead of JPA entities
- Refactored `PrizesCrudSubView` to use domain records and form dialogs

## Files to Refactor

### 1. PrizeTemplatesView.java

- Create a `PrizeTemplateFormRecord` to represent a template in the UI
- Create a `PrizeTemplateFormDialog` component
- Update the application service to handle conversion between domain records and entities
- Remove all direct dependencies on JPA entities

### 2. PrizeDialog.java (deprecated)

- Replace with `PrizeFormDialog` which has already been implemented
- Update any remaining usage in other components

### 3. RaffleAdminView.java

- Create a `RaffleFormRecord` for representing raffles in the UI
- Create a `RaffleFormDialog` component if needed
- Update the application service to handle conversion between domain records and entities
- Remove all direct dependencies on JPA entities

### 4. MasterDetailView.java

- Create a `SamplePersonFormRecord` for the UI
- Create a `SamplePersonFormDialog` if needed
- Update the services to work with domain records
- Remove all direct dependencies on JPA entities

## Testing Strategy

For each refactored component:

1. Run the ArchUnit test for that specific package or class to verify correct architecture
2. Ensure UI functionality is preserved after refactoring
3. Verify that the application service properly converts between domain records and JPA entities

## Expected Benefits

1. **Improved Testability**: Domain logic becomes easier to test in isolation
2. **Better Maintainability**: Clear separation of concerns makes the code easier to understand and modify
3. **Enhanced Flexibility**: The domain model can evolve independently of the persistence mechanism
4. **Simplified UI Components**: UI components work with simpler, focused domain records

## Next Steps

1. Begin with the highest-priority component (likely `PrizeTemplatesView.java` as it's closely related to the already refactored `PrizesCrudSubView`)
2. Check remaining usages after each refactoring to prevent broken references
3. Update the architecture tests as needed to ensure compliance
4. Document the new patterns for future developers to follow