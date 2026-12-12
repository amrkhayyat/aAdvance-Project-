# Part C – Design Pattern Justification

This document explains the six required patterns in the current HotelHub implementation. The examples below describe the design problem, the design before the pattern, the resulting design, and the consequence of omitting the pattern.

## 1. Factory Method – Room Creation

**Problem solved:** The application must create different room subtypes without placing subtype-selection logic throughout the application.

**Before:** The application composition code directly instantiated `SingleRoom`, `DoubleRoom`, and `SuiteRoom`. Adding another room subtype would require changing every location that creates rooms and could lead to conditional type checks.

**After:** `RoomCreator` defines the creation method, and `SingleRoomCreator`, `DoubleRoomCreator`, and `SuiteRoomCreator` provide the concrete creation implementations. `Main.createSession` creates rooms through these creator objects and stores them through the `Room` abstraction.

**If omitted:** Room construction becomes coupled to concrete room classes. Adding a room type spreads changes into application setup and risks duplicated creation rules.

## 2. Builder – Booking Creation

**Problem solved:** A booking has several required and optional values: guest, room, dates, extras, and special requests. A long constructor is difficult to read and easy to misuse.

**Before:** Booking creation would require passing many positional arguments or constructing a partially initialized booking and setting fields afterward.

**After:** `BookingBuilder` provides readable methods such as `guest`, `room`, `stay`, `addExtra`, and `specialRequests`. `validate` checks required information and date validity before `build` creates the immutable booking.

**If omitted:** Call sites become harder to understand, optional parameters become error-prone, and invalid partially initialized bookings become more likely.

## 3. Strategy – Pricing Policy

**Problem solved:** Pricing rules can vary (for example, standard and Ramadan pricing) and should be replaceable without changing the booking workflow.

**Before:** Pricing conditions could be embedded in booking creation with branches for each policy, making the service grow whenever a new policy is introduced.

**After:** `PricingStrategy` defines the pricing contract. `StandardPricingStrategy` and `RamadanPricingStrategy` implement separate policies, while `PricingService` receives and uses the selected strategy. Optional booking extras are composed through `PriceCalculator` decorators. Monetary values use `Money` backed by `BigDecimal`.

**If omitted:** Every new pricing policy would require modifying existing booking/pricing logic, increasing coupling and regression risk.

## 4. Observer – Notifications and Audit Events

**Problem solved:** Booking lifecycle events must notify multiple independent consumers without making booking logic depend directly on email, SMS, audit, or housekeeping implementations.

**Before:** Booking operations would need direct calls to each notification and audit service. Adding a new consumer would require changing booking workflow code.

**After:** `BookingEventPublisher` publishes typed events to subscribed `BookingListener` implementations. Email, SMS, audit, and housekeeping listeners react independently. Their sender/logging dependencies are supplied through constructors. SMS delivery is conditional on the availability of a phone number.

**If omitted:** Booking services become tightly coupled to notification channels, and failures or changes in one channel can affect unrelated booking logic.

## 5. State – Booking Lifecycle

**Problem solved:** A booking permits different operations depending on its current lifecycle state. Valid transitions must be enforced consistently.

**Before:** Lifecycle rules would be represented by repeated conditionals in booking services, with the risk that different operations implement different transition rules.

**After:** `BookingState` defines the lifecycle operations, and concrete states such as `PendingState`, `ConfirmedState`, `CheckedInState`, `CheckedOutState`, `CancelledState`, and `NoShowState` implement the allowed transitions. Invalid transitions raise explicit `InvalidStateTransitionException` errors.

**If omitted:** State checks become scattered, invalid transitions become easier to introduce, and adding a new state requires editing multiple conditional blocks.

## 6. Command – Receptionist Actions, Cancellation and Undo/Redo

**Problem solved:** Receptionist operations need a consistent execution contract and a history that supports undo/redo where reversal is safe.

**Before:** Actions would be invoked directly from the console, leaving no common way to record, undo, or redo them.

**After:** `Command` defines `execute`, `undo`, and `getDescription`. Booking creation, check-in, check-out, and cancellation are represented by command objects. `CommandHistory` records successful commands, supports undo/redo, and reports failures explicitly. Cancellation delegates to the booking service, which applies the applicable refund policy. A cancellation that has issued a paid refund cannot be undone because the external financial action cannot safely be reversed by restoring only in-memory state.

**If omitted:** Receptionist actions would be coupled to the UI, action history would be difficult to audit, and reversal behavior would be inconsistent or unsafe.

## Part C implementation checks

- No `instanceof` expressions or `switch` statements remain in the Java application or test sources. Polymorphic contracts and lookup-based menu dispatch are used instead.
- Dependencies used by services, adapters, listeners, repositories, and the console menu are supplied through constructors.
- All declared fields are private. Public constants were replaced with polymorphic provider-key methods.
- Currency and price calculations use `BigDecimal` through the `Money` value object. The report occupancy percentage is a non-monetary measurement.
- Invalid input, missing entities, invalid lifecycle transitions, provider declines, and unsafe undo operations produce explicit exceptions or clear failure messages.
- Acceptance scenarios print the expected result beside the actual result. The acceptance and comprehensive test commands and their latest results are documented in `README.md`.
