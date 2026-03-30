# Questions

Here are 2 questions related to the codebase. There's no right or wrong answer - we want to understand your reasoning.

## Question 1: API Specification Approaches

When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded everything directly. 

What are your thoughts on the pros and cons of each approach? Which would you choose and why?

**Answer:**

OpenAPI-Generated (Warehouse API)
Pros:
Type Safety: Auto-generated client/server code with compile-time validation
Contract-First: API design drives implementation, ensuring consistency
Documentation: Auto-generated Swagger/OpenAPI docs always in sync
Standardization: Follows industry best practices for API design

Cons:
Requires understanding OpenAPI specification and tooling :-
Flexibility: More rigid for custom logic or non-standard patterns
Build Complexity: Additional build step for code generation
Debugging: Generated code can be harder to debug

Hand-Coded (Product/Store APIs)
Pros:
Flexibility: Complete control over implementation details
Custom Logic: Easy to implement business-specific requirements
Performance: No generated overhead or abstractions
Debugging: Easier to trace and debug issues

Cons:
Manual Effort: More boilerplate code to write
Documentation: Manual maintenance of API docs
Error-Prone: Human error in request/response handling
Standardization: Harder to enforce consistent patterns


My Choice: Hybrid Approach
I would choose OpenAPI-Generated for complex/domain APIs and Hand-Coded for simple/utility APIs:

Warehouse API - Perfect for OpenAPI:
   Complex business domain with many operations
   Requires strict contract enforcement
   Benefits from auto-documentation
   Multiple consumers need consistent interface

Product/Store APIs - Fine as hand-coded:
   Simpler CRUD operations
   Fewer endpoints, straightforward logic
   Easy to maintain and understand
   Quick to implement changes

Project-Specific Factors:
Team Skill Level: Hand-coded is more accessible
Timeline: Hand-coded faster for initial development
Maintenance: Simpler codebase for long-term maintenance
Testing: Easier to write focused unit tests


## Question 2: Testing Strategy

Given the need to balance thorough testing with time and resource constraints, how would you prioritize tests for this project? 

Which types of tests (unit, integration, parameterized, etc.) would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
Testing Strategy for Resource-Constrained Development
Priority Pyramid - Highest to Lowest Impact

1. Critical Integration Tests (Highest Priority)
Business Logic Flows: Archive warehouse, create store with legacy sync
Database Operations: CRUD operations across all entities
Transaction Boundaries: Ensure proper commit/rollback behavior

2. Core Unit Tests
Domain Logic: Use case validation and business rules
Repository Operations: Database interaction patterns
Service Layer: Business logic without external dependencies
Focus: WarehouseValidationTest, individual use cases

3. Concurrency Tests (Medium Priority)
Optimistic Locking: Concurrent warehouse operations
Race Conditions: Multiple users modifying same data
Focus: WarehouseOptimisticLockingTest

4. API Endpoint Tests (Lower Priority)
Happy Path: Basic CRUD operations
Error Handling: Validation and exception scenarios
Focus: ProductEndpointTest, basic warehouse operations

Coverage Strategy Over Time
Initial Phase :
Smoke Tests: Basic functionality verification
Critical Path Tests: Core business flows
Regression Tests: Prevent breaking existing features

Growth Phase:
Test Automation: CI/CD integration
Coverage Monitoring: Track test coverage trends
Bug-Driven Testing: Add tests for every bug found

Maintenance Phase:
Test Review: Remove redundant tests
Coverage Targets: Maintain around 80% critical code coverage
Performance Baselines: Monitor degradation