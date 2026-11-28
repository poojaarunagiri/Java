B4 migration decision:
Implement a streaming reader over the existing text file, validate each row, add valid rows to a PreparedStatement batch of 1,000, execute batches inside a transaction, and record rejected rows with line number and reason. Use DatabaseMetaData.getDatabaseProductName(), getDriverVersion(), and getTables() to report environment details.

Engineering decision: for 12 campuses and 100x the current volume, a shared relational database is generally the strongest choice for concurrent counters, indexed searches, constraints, transactions, centralized backup and access control. Text files remain useful for interchange/import; Java serialization is unsuitable as the primary shared store. Support this decision with measured results from your environment.
