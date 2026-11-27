# Task 5 - Pagination, Caching and Versioning

## 1. Pagination

Request:

    curl -i "localhost:8080/api/products?page=1&size=10"

Expected:
- HTTP 200
- X-Total-Count: 33
- Link headers: first, prev, next, last
- 10 products in the response body

## 2. GET with ETag

    curl -i localhost:8080/api/products/1

Expected:
- HTTP 200
- ETag: "1"
- Cache-Control: private, no-transform, max-age=60

## 3. Conditional GET

    curl -i localhost:8080/api/products/1 \
      -H 'If-None-Match: "1"'

Expected:
- HTTP 304 Not Modified
- ETag: "1"

## 4. PUT without If-Match

    curl -i -X PUT localhost:8080/api/products/1 \
      -H 'X-Api-Key: demo-123' \
      -H 'Content-Type: application/json' \
      -d '{"name":"Kettle XL","sku":"KT-01","price":29.90,"stock":12}'

Expected: HTTP 428 Precondition Required

## 5. PUT with stale ETag

    curl -i -X PUT localhost:8080/api/products/1 \
      -H 'X-Api-Key: demo-123' \
      -H 'If-Match: "0"' \
      -H 'Content-Type: application/json' \
      -d '{"name":"Kettle XL","sku":"KT-01","price":29.90,"stock":12}'

Expected: HTTP 412 Precondition Failed

## 6. PUT with correct ETag

    curl -i -X PUT localhost:8080/api/products/1 \
      -H 'X-Api-Key: demo-123' \
      -H 'If-Match: "1"' \
      -H 'Content-Type: application/json' \
      -d '{"name":"Kettle XL","sku":"KT-01","price":29.90,"stock":12}'

Expected:
- HTTP 200
- ETag: "2"

## 7. API V1

    curl -i localhost:8080/api/products/1 \
      -H 'Accept: application/vnd.shop.v1+json'

Expected: V1 ProductDto representation.

## 8. API V2

    curl -i localhost:8080/api/products/1 \
      -H 'Accept: application/vnd.shop.v2+json'

Expected:
- HTTP 200
- Price includes amount and currency.
- available is included.

## 9. Create Review

    curl -i -X POST localhost:8080/api/products/1/reviews \
      -H 'X-Api-Key: demo-123' \
      -H 'Content-Type: application/json' \
      -d '{"stars":5,"author":"Ana","text":"Boils fast."}'

Expected:
- HTTP 201
- Location header ending in /reviews/1

## 10. Get Reviews

    curl -i localhost:8080/api/products/1/reviews

Expected: HTTP 200 with the review list.

## 11. Unknown Product Reviews

    curl -i localhost:8080/api/products/999/reviews

Expected: HTTP 404 Not Found