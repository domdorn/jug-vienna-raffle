# Hexagonal Architecture Implementation Guide

This guide explains the hexagonal architecture pattern as implemented in this project. Use this as a reference to refactor other projects to follow these architectural principles.

## Core Concepts

Hexagonal Architecture (also known as Ports & Adapters) organizes code to isolate the core business logic from external concerns like databases, web frameworks, and other infrastructure.

### The Four Layers

```
┌─────────────────────────────────────────────────────────┐
│                      Bootstrap                          │
│  (Wiring, Configuration, Application Startup)           │
├─────────────────────────────────────────────────────────┤
│                       Adapters                          │
│  Input Adapters (REST)  │  Output Adapters (DB)        │
├─────────────────────────────────────────────────────────┤
│                     Application                         │
│  Use Cases (Services)   │   Ports (Interfaces)         │
├─────────────────────────────────────────────────────────┤
│                        Model                            │
│          (Domain Entities, Business Logic)              │
└─────────────────────────────────────────────────────────┘
```

**Dependency Rule**: Dependencies only point inward. Inner layers know nothing about outer layers.

## Module Structure

### 1. Model Module - The Domain Core

**Purpose**: Contains pure business logic and domain entities.

**What goes here**:
- Domain entities (e.g., `Cart`, `Product`)
- Value objects (e.g., `Money`, `ProductId`, `CustomerId`)
- Domain exceptions (e.g., `NotEnoughItemsInStockException`)
- Business rules and calculations

**Example Domain Entity**:
```java
@Value
@Builder
public class Cart {
    @NonNull CustomerId customerId;
    @Builder.Default
    List<CartLineItem> lineItems = new ArrayList<>();

    public void addProduct(Product product, int quantity) 
            throws NotEnoughItemsInStockException {
        // Business rule: Check stock
        if (product.getItemsInStock() < quantity) {
            throw new NotEnoughItemsInStockException(
                "Product " + product.getName() + " has less items in stock (" 
                + product.getItemsInStock() + ") than requested (" + quantity + ")");
        }
        
        // Business logic: Add or update line items
        findLineItem(product.getId())
            .ifPresentOrElse(
                lineItem -> lineItem.increaseQuantityBy(quantity),
                () -> lineItems.add(new CartLineItem(product, quantity)));
    }
    
    public int getTotalNumberOfItems() {
        return lineItems.stream()
            .mapToInt(CartLineItem::getQuantity)
            .sum();
    }
}
```

**Rules**:
- NO framework dependencies
- NO annotations except Lombok
- NO knowledge of databases, REST, or any infrastructure
- Pure Java with business logic only

### 2. Application Module - Use Cases and Ports

**Purpose**: Orchestrates the flow of data and invokes domain logic.

**Package Structure**:
```
application/
├── port/
│   ├── in/          # Input ports (use case interfaces)
│   └── out/         # Output ports (repository interfaces)
└── service/         # Use case implementations
```

#### 2.1 Input Ports (Use Case Interfaces)

**What**: Interfaces that define what the application can do.

**Location**: `application.port.in`

**Example Use Case Interface**:
```java
public interface AddToCartUseCase {
    Cart addToCart(CustomerId customerId, ProductId productId, int quantity)
            throws ProductNotFoundException, NotEnoughItemsInStockException;
}
```

**Naming Convention**: `<Action>UseCase` (e.g., `AddToCartUseCase`, `FindProductsUseCase`)

#### 2.2 Output Ports (Repository Interfaces)

**What**: Interfaces for external dependencies that the application needs.

**Location**: `application.port.out`

**Example Repository Interface**:
```java
public interface ProductRepository {
    Optional<Product> findById(ProductId productId);
    List<Product> findByNameOrDescription(String query);
}
```

**Rules**:
- Return domain objects, not database entities
- Use `Optional` for single results that might not exist
- No persistence-specific annotations or types

#### 2.3 Use Case Implementations (Services)

**What**: Implementations of use case interfaces that orchestrate the business flow.

**Location**: `application.service`

**Example Use Case Implementation**:
```java
@RequiredArgsConstructor
public class AddToCartService implements AddToCartUseCase {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Override
    public Cart addToCart(CustomerId customerId, ProductId productId, int quantity)
            throws ProductNotFoundException, NotEnoughItemsInStockException {
        // 1. Load data from repositories
        Product product = productRepository
            .findById(productId)
            .orElseThrow(() -> new ProductNotFoundException(
                "Product with ID " + productId + " could not be found"));

        Cart cart = cartRepository
            .findByCustomerId(customerId)
            .orElseGet(() -> new Cart(customerId));

        // 2. Execute domain logic
        cart.addProduct(product, quantity);

        // 3. Persist changes
        cartRepository.save(cart);

        // 4. Return result
        return cart;
    }
}
```

**Pattern for Use Case Implementation**:
1. Validate inputs (if needed)
2. Load required data from repositories
3. Execute domain logic on domain entities
4. Persist changes through repositories
5. Return results

### 3. Adapter Module - External Interfaces

**Purpose**: Implements the ports and handles all external communication.

**Package Structure**:
```
adapter/
├── in/
│   └── rest/        # REST controllers (input adapters)
└── out/
    └── persistence/ # Repository implementations (output adapters)
        ├── inmemory/
        └── jpa/
```

#### 3.1 Input Adapters (REST Controllers)

**What**: Convert external requests into use case calls.

**Example REST Controller**:
```java
@Path("/carts")
@Produces(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class AddToCartController {
    private final AddToCartUseCase addToCartUseCase;

    @POST
    @Path("/{customerId}/line-items")
    public CartWebModel addLineItem(
            @PathParam("customerId") String customerId,
            @QueryParam("productId") String productId,
            @QueryParam("quantity") int quantity) {
        try {
            // 1. Convert web inputs to domain types
            Cart cart = addToCartUseCase.addToCart(
                new CustomerId(customerId),
                new ProductId(productId),
                quantity);
            
            // 2. Convert domain result to web model
            return CartWebModel.fromDomainModel(cart);
        } catch (ProductNotFoundException e) {
            throw new WebApplicationException(
                Response.status(400)
                    .entity(new ErrorEntity(e.getMessage()))
                    .build());
        } catch (NotEnoughItemsInStockException e) {
            throw new WebApplicationException(
                Response.status(409)
                    .entity(new ErrorEntity(e.getMessage()))
                    .build());
        }
    }
}
```

**Responsibilities**:
- Parse and validate HTTP inputs
- Convert to domain types
- Call use cases
- Handle exceptions and map to HTTP responses
- Convert domain objects to web representations

#### 3.2 Output Adapters (Repository Implementations)

**What**: Implement the repository interfaces defined in application ports.

**Example In-Memory Repository**:
```java
public class InMemoryCartRepository implements CartRepository {
    private final Map<CustomerId, Cart> carts = new ConcurrentHashMap<>();

    @Override
    public void save(Cart cart) {
        carts.put(cart.getCustomerId(), cart);
    }

    @Override
    public Optional<Cart> findByCustomerId(CustomerId customerId) {
        return Optional.ofNullable(carts.get(customerId));
    }

    @Override
    public void deleteByCustomerId(CustomerId customerId) {
        carts.remove(customerId);
    }
}
```

**Example JPA Repository**:
```java
@RequiredArgsConstructor
public class JpaCartRepository implements CartRepository {
    private final EntityManager entityManager;

    @Override
    public void save(Cart cart) {
        CartJpaEntity cartJpaEntity = CartJpaEntity.fromDomainModel(cart);
        entityManager.merge(cartJpaEntity);
    }

    @Override
    public Optional<Cart> findByCustomerId(CustomerId customerId) {
        String query = "SELECT c FROM CartJpaEntity c WHERE c.customerId = :customerId";
        return entityManager
            .createQuery(query, CartJpaEntity.class)
            .setParameter("customerId", customerId.getValue())
            .getResultStream()
            .findFirst()
            .map(CartJpaEntity::toDomainModel);
    }
}
```

**Key Points**:
- Convert between domain models and persistence models
- Handle persistence-specific concerns (transactions, queries)
- Multiple implementations can exist (in-memory, JPA, MongoDB, etc.)

### 4. Bootstrap Module - Wiring Everything Together

**Purpose**: Application startup, dependency injection, and configuration.

**Example Bootstrap Class**:
```java
public class RestEasyUndertowShopApplication {
    private CartRepository cartRepository;
    private ProductRepository productRepository;

    public void start() {
        // 1. Create output adapters (repositories)
        initializePersistence();

        // 2. Create use cases with dependencies
        AddToCartUseCase addToCartUseCase = 
            new AddToCartService(cartRepository, productRepository);
        GetCartUseCase getCartUseCase = 
            new GetCartService(cartRepository);
        EmptyCartUseCase emptyCartUseCase = 
            new EmptyCartService(cartRepository);
        FindProductsUseCase findProductsUseCase = 
            new FindProductsService(productRepository);

        // 3. Create input adapters (controllers) with use cases
        Set<Object> controllers = Set.of(
            new AddToCartController(addToCartUseCase),
            new GetCartController(getCartUseCase),
            new EmptyCartController(emptyCartUseCase),
            new FindProductsController(findProductsUseCase)
        );

        // 4. Start the application
        startRestServer(controllers);
    }

    private void initializePersistence() {
        String persistence = System.getProperty("persistence", "inmemory");
        
        if ("inmemory".equals(persistence)) {
            cartRepository = new InMemoryCartRepository();
            productRepository = new InMemoryProductRepository();
        } else if ("mysql".equals(persistence)) {
            EntityManager em = createEntityManager();
            cartRepository = new JpaCartRepository(em);
            productRepository = new JpaProductRepository(em);
        }
    }
}
```

## Refactoring Guidelines

### Step 1: Identify and Extract Domain Model

1. Find core business entities in your existing code
2. Extract them to a separate `model` module
3. Remove all framework dependencies
4. Move business logic from services into domain entities
5. Create value objects for type safety (IDs, Money, etc.)

### Step 2: Define Use Cases

1. Identify the main actions your application performs
2. Create use case interfaces in `application.port.in`
3. One interface per use case, named `<Action>UseCase`
4. Methods should accept domain types and return domain types
5. Throw domain-specific exceptions

### Step 3: Define Repository Interfaces

1. Create repository interfaces in `application.port.out`
2. Methods work with domain objects only
3. No persistence-specific types or annotations
4. Use `Optional` for single results

### Step 4: Implement Use Cases

1. Create service classes in `application.service`
2. Implement the use case interfaces
3. Inject repository interfaces via constructor
4. Orchestrate: load → execute domain logic → save

### Step 5: Create Adapters

1. **Input Adapters**: 
   - Move REST controllers to `adapter.in.rest`
   - Inject use case interfaces
   - Handle HTTP concerns and error mapping
   
2. **Output Adapters**:
   - Move repository implementations to `adapter.out.persistence`
   - Implement repository interfaces
   - Handle persistence concerns

### Step 6: Wire Everything in Bootstrap

1. Create bootstrap module
2. Initialize repositories
3. Create use cases with repositories
4. Create controllers with use cases
5. Start application

## Architecture Rules to Enforce

1. **Model** has zero dependencies on other modules
2. **Application** depends only on Model
3. **Adapter** depends on Application (not on other adapters)
4. **Bootstrap** can depend on all modules (it wires them)
5. Use cases don't know about:
   - HTTP/REST details
   - Database/persistence details
   - External frameworks
6. Controllers don't know about:
   - Repository implementations
   - Domain logic (just orchestration)
7. Repositories return domain objects, not entities

## Benefits of This Architecture

1. **Testability**: Each layer can be tested in isolation
2. **Flexibility**: Easy to swap implementations
3. **Maintainability**: Changes don't cascade across layers
4. **Clear boundaries**: Well-defined contracts
5. **Business focus**: Domain logic is protected and central

## Common Pitfalls to Avoid

1. Don't put business logic in use cases - it belongs in domain entities
2. Don't let framework annotations leak into domain model
3. Don't return database entities from repositories
4. Don't put validation logic in controllers - use domain exceptions
5. Don't create anemic domain models - entities should have behavior
6. Don't skip the use case layer - even for simple CRUD operations