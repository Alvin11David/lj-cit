Exercise 2: Diagnose the Symptoms
Name the likely cause and a first fix:
4. "The members list was fine last month, but now it takes 6 seconds."
 Ans: Missing index - Add an index on the filtered column
5. The SQL log shows 101 queries when I open the loans page.
 Ans: N+1 query - use a JOIN fetch
6. Borrowing a book sometimes hangs for 10 seconds while the SMS sends.
 Ans: Slow remote call - Set timeouts on the SMS gateway move it to asynchronous
7. The books endpoint returns 4 MB of JSON to the mobile app.
 Ans: Fetching too much