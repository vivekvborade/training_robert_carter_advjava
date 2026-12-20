# Inventory Management

A small Maven console application for managing store products.

## Features

- Product validation and builder/factory creation
- In-memory product repository
- Add, update, delete, search, restock, and sell operations
- Low-stock reports using streams
- Custom product and stock exceptions
- Percentage discount and report strategies
- SLF4J with Logback diagnostics

## Run

```bash
mvn clean test
mvn exec:java -Dexec.mainClass=com.coursework.App
```
