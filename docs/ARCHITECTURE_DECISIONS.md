# HotelHub – Final Architecture Decisions

This document records the canonical implementations used by the integrated application.

## Observer and notifications

- `notification` is the only booking-event/observer implementation.
- `BookingService` publishes `notification.BookingEvent` through `notification.BookingEventPublisher`.
- Email, SMS, audit, and housekeeping are listeners subscribed to that publisher.
- The parallel `observer` package was removed. Command history writes command audit messages to the same `notification.InMemoryAuditLog` through a `Consumer<String>`; it does not publish a second booking-event stream.

## Housekeeping

- `service.HousekeepingService` is the single application service used by `BookingService`, the console menu, and `HousekeepingUser`.
- `model.HousekeepingTask` is the single task entity stored by `TaskRepository`.
- `housekeeping.HousekeepingStaff` remains the staff model and is used by the canonical service for task assignment.
- Checkout notifications invoke the `CheckoutTaskHandler` interface implemented by `service.HousekeepingService`.
- The parallel housekeeping service/task/status implementation was removed. Task assignment, start, completion, and room availability now use the same repository-backed task entity.

## Pricing

- `PriceCalculator` plus `BasePriceCalculator` and the three `PriceDecorator` implementations form the single extra-service calculation chain.
- `PricingStrategy` is the single pricing-policy abstraction.
- `PricingPolicyManager` owns the active strategy and supports runtime switching.
- `StandardPricingStrategy` and `RamadanPricingStrategy` are the only pricing policies.
- `PricingService` calculates the unrounded room/extras subtotal and delegates all policy adjustments, VAT, and final HALF_UP rounding to the active strategy.
- Duplicate `PricingPolicy`, `StandardPricing`, `RamadanPricing`, `*Price` decorator classes, and `RoomPriceCalculator` were removed in favor of the UML-named strategy/decorator classes.

## Refunds

- `refund.RefundService` and `refund.RefundStrategy` are the single refund calculation path.
- Standard and GOLD behavior are implemented by `StandardRefundStrategy` and `GoldRefundStrategy`.
- `BookingService` uses the receipt's original payment information through `PaymentService` when issuing a refund, so a provider switch does not redirect an old payment's refund.
- The parallel `pricing.RefundPolicy` implementation was removed.

## Integration boundaries

- `BookingService` coordinates booking lifecycle and delegates pricing, payment, refund calculation, event publication, and housekeeping.
- Repositories own persistence abstractions; services do not create alternate in-memory task or booking stores.
- `docs/HotelHub_Final_Architecture.puml` is the updated PlantUML architecture source for the integrated implementation.
