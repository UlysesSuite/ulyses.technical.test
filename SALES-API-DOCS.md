# Sales API Documentation

## Endpoints Overview

The Sales API provides access to sales data with various filtering and pagination options. This document covers all endpoints in the Sales Controller, with a special focus on the Best Selling Vehicles feature.

## Base URL

```
http://localhost:8080/api/sales
```

## Available Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/` | Get all sales with pagination |
| GET | `/{id}` | Get a specific sale by ID |
| GET | `/brands/{brandId}` | Get all sales for a specific brand with pagination |
| GET | `/vehicles/{vehicleId}` | Get all sales for a specific vehicle with pagination |
| GET | `/vehicles/bestSelling` | Get top 5 best-selling vehicles with optional date filtering |

## Pagination

All list endpoints support pagination with the following query parameters:

- `page`: Page number (0-based), defaults to 0
- `size`: Page size, defaults to 10

## GET /api/sales/vehicles/bestSelling

Returns the top 5 best-selling vehicles sorted by sales count in descending order.

### Request Parameters

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| startDate | String | No | Filter sales after this date (format: yyyy-MM-dd) |
| endDate | String | No | Filter sales before this date (format: yyyy-MM-dd) |

### Response Format

```json
[
  {
    "vehicleId": 3,
    "model": "Model S",
    "brandName": "Tesla",
    "salesCount": 42
  },
  {
    "vehicleId": 1,
    "model": "Civic",
    "brandName": "Honda",
    "salesCount": 38
  },
  ...
]
```

### Examples

#### Get Best Selling Vehicles (No Filters)

```
GET /api/sales/vehicles/bestSelling
```

Returns the top 5 best-selling vehicles across all time.

#### Get Best Selling Vehicles for 2023

```
GET /api/sales/vehicles/bestSelling?startDate=2023-01-01&endDate=2023-12-31
```

Returns the top 5 best-selling vehicles for the year 2023.

#### Get Best Selling Vehicles Since January 2023

```
GET /api/sales/vehicles/bestSelling?startDate=2023-01-01
```

Returns the top 5 best-selling vehicles from January 1, 2023, to present.

#### Get Best Selling Vehicles Until December 2022

```
GET /api/sales/vehicles/bestSelling?endDate=2022-12-31
```

Returns the top 5 best-selling vehicles from the beginning of records until December 31, 2022.

### Error Handling

| Status Code | Description |
|-------------|-------------|
| 200 | Successful operation |
| 400 | Invalid date format |
| 500 | Server error |

### Implementation Details

The `/vehicles/bestSelling` endpoint uses a specialized radix trie data structure to efficiently determine the top 5 vehicles. This approach:

1. Retrieves all sales from the database
2. Applies date filtering if specified
3. Counts sales per vehicle using a hash map
4. Uses a radix trie to efficiently find the top 5 without traditional sorting
5. Returns the result in descending order by sales count

This implementation has O(n) time complexity where n is the number of sales records, making it highly efficient even with millions of records.

## Other Endpoints

### GET /api/sales

Returns a paginated list of all sales.

#### Example

```
GET /api/sales?page=0&size=10
```

### GET /api/sales/{id}

Returns a specific sale by ID.

#### Example

```
GET /api/sales/42
```

### GET /api/sales/brands/{brandId}

Returns a paginated list of sales for a specific brand.

#### Example

```
GET /api/sales/brands/5?page=0&size=10
```

### GET /api/sales/vehicles/{vehicleId}

Returns a paginated list of sales for a specific vehicle.

#### Example

```
GET /api/sales/vehicles/3?page=0&size=10
```


Ihave use a specialized sorting logic used in the Best Selling Vehicles endpoint.

## Advanced Sorting Logic in the Best Selling Vehicles Implementation

The implementation uses a radix trie data structure to efficiently find the top 5 best-selling vehicles without using traditional sorting algorithms. Here's how it works:

### 1. Vehicle Sales Counting
First, the code processes all sales records and counts them by vehicle:
- A `HashMap` maps each vehicle ID to a `VehicleNode` object
- As sales are processed, counters are incremented for each vehicle

### 2. Radix Trie Structure
Instead of sorting the full dataset, the code uses a binary radix trie:

- Each vehicle's sales count is represented as a path in the trie
- The most significant bits of the count are closer to the root
- Each node in the trie can have two children (0 and 1 bits)
- Vehicles with the same count are stored together in the same leaf node

### 3. Bit-by-Bit Insertion
For each vehicle, its count is inserted into the trie bit by bit:
```java
for (int i = 20; i >= 0; i--) { // 20 bits covers counts up to ~1M
    int bit = (count >> i) & 1;
    if (current.children[bit] == null) {
        current.children[bit] = new TrieNode();
    }
    current = current.children[bit];
}
```
This creates paths where the most significant digits come first, effectively organizing vehicles by their sales count.

### 4. Automatic Ordering During Traversal
The key innovation is how the trie is traversed:
- The DFS traversal visits the '1' child before the '0' child at each level
- This naturally creates a descending order traversal
- No explicit sorting is needed to find the top K elements

### 5. Time and Space Complexity
- Time complexity: O(n) where n is the number of sales records
- Space complexity: O(m) where m is the number of unique vehicles
- Extraction complexity: O(k) where k is the number of top elements needed (5 in this case)

This approach is significantly more efficient than traditional sorting (O(n log n)) or heap-based (O(n log k)) approaches, especially for large datasets with millions of records.

The major advantage is that we avoid comparing full objects or using comparators. Instead, we use the binary representation of counts to create an implicitly sorted structure.