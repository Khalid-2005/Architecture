# P2P Test Cases — Original vs Refactored FoodApp

Run the same business scenarios against the original starter application and the refactored microservices.

| # | Scenario | Original expected behavior | Refactored expected behavior |
|---|---|---|---|
| 1 | Order pizza | `Order for pizza costs 120.0 EGP` | Same response |
| 2 | Order burger | `Order for burger costs 90.0 EGP` | Same response |
| 3 | Order an unknown dish | `Error: not on the menu` | Same response |
| 4 | Valid order is placed | Order is added to the in-memory list | Order is saved in Orders Database |
| 5 | Restaurant changes pizza price to 135 | Original starter has no menu-update endpoint | Restaurant API updates price; new order uses 135 |
| 6 | Restaurant service is stopped | Not applicable to the original single-process app | Order is not saved; service-unavailable message is returned |

## Manual P2P procedure

1. Start the original starter app and record the responses for pizza, burger, and sushi.
2. Start Restaurant Service and Orders Service.
3. Send the same order requests.
4. Compare the response text and verify valid orders are saved.
5. Change the pizza price through Restaurant Service.
6. Place a new pizza order and verify it uses the new price.
7. Inspect `GET /orders` and verify older orders retain their original price.

## Automated tests

- Restaurant Service: `mvn test`
- Orders Service: `mvn test`

The unit tests verify the menu lookup and checkout rules without requiring the full web server.
