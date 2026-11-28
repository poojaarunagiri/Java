B3 implementation plan:
1. Add MySQL Connector/J and use DatabaseConfig from Task02.
2. Compare Statement, PreparedStatement and PreparedStatement.addBatch() for 10, 1,000, 10,000 and 100,000 rows.
3. Run each method with auto-commit and with one explicit transaction; record elapsed time.
4. Inject an invalid amount halfway through a transaction and verify rollback leaves zero rows from that batch.
5. Query SELECT * FROM bus_pass and inspect ResultSetMetaData column names/types.
Record actual timings in results.csv; do not invent measurements.
