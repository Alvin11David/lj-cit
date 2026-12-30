# Exercise 4: Cache It or Not?

For a school fees system, cache each item or not? Suggest a TTL where you would.

## 12. The list of classes and their fees for this term
- **Cache?** Yes.
- **TTL:** 24 hours (or until end of term), with cache invalidation when fees/classes are updated.
- **Why:** This data changes rarely during a term and is read often (fee lookup, registration, invoices). Caching reduces DB load; a 24-hour TTL keeps it fresh enough while allowing admins to force-refresh on changes.

## 13. A parent's outstanding balance before paying via mobile money
- **Cache?** No (do not cache for the payment decision).
- **TTL:** 0 / no-cache (always read from the source of truth). If needed only for non-payment display, at most 30-60 seconds with mandatory re-check before confirming payment.
- **Why:** Balance is money-sensitive and can change due to recent payments, reversals, or fee adjustments. Stale data can cause overpayment, underpayment, or duplicate payment. Before mobile-money payment, fetch the current balance in real time and validate again in the payment transaction.

## 14. The school's public contact details
- **Cache?** Yes.
- **TTL:** 24 hours (can be up to 7 days) with invalidation on update.
- **Why:** Public contact info changes very rarely but is requested frequently. Long TTL is safe and improves performance.

## 15. The bursar's end-of-day collections report
- **Cache?** Yes, once the report is finalized for that day.
- **TTL:** Until the next end-of-day run (or 24 hours) for a finalized daily report; if viewed as a "live" running total during the day, use a short TTL like 1-5 minutes or no cache.
- **Why:** An end-of-day report is a snapshot that should not change after close-of-day, so it is safe to cache. During collection hours the totals are still changing, so a live view needs fresh data or a very short TTL to avoid misleading the bursar.
