## Spot Trader 

## Description 
- A simple RESTFul API for placing and managing spot trading orders for cryptocurrencies. 
- The application supports basic order matching functionality, 
  - Allowing users to place buy and sell orders for supported trading symbols (BTC, ETH, SOL). These trading symbols are configured in the application.yaml file.
  - When a new order is placed, the system checks for matching orders and executes trades accordingly.

## Technologies involved 

- Spring Boot
- Java 21
- Gradle

## How to run the application

- Prerequisites: Ensure you have Java 21 and Gradle installed on your machine.
- Clone the repository: `git clone <repository-url>`
- Navigate to the project directory: `cd spot-trader`
- Build the project: `./gradlew build`
- Run the application: `./gradlew bootRun`
- The application will start on `http://localhost:8080`
- You can test the API using tools like Postman or curl.
- The supported trading symbols can be configured in the `application.yaml` file.
- API Endpoints:
  - `POST /orders`: Place a new order.
  - `GET /orders/{id}`: Retrieve an order by its ID.
- For quick testing the curls are provided below.



### Various Curls I have tested to check the functionality of the API

1. Place Orders

- Sell Order (BTC)

    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"BTC","price":50000.00,"amount":1.0,"direction":"SELL"}'
    ```

- Buy Order (ETH)
    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"ETH","price":3000.00,"amount":2.0,"direction":"BUY"}'
    
    ```
- Buy Order that Matches (BTC)

    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"BTC","price":51000.00,"amount":0.5,"direction":"BUY"}'
    
    ```
- SOL Orders (for testing all symbols)

    - SOL Sell Order

    ```  
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"SOL","price":150.00,"amount":10.0,"direction":"SELL"}'
    
    ```
  
    - SOL Buy Order (will match)
  
    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"SOL","price":155.00,"amount":5.0,"direction":"BUY"}'
    
    ```
  
2. Retrieve Orders

- Get Order by ID

    ```
    curl -X GET http://localhost:8080/orders/1
    curl -X GET http://localhost:8080/orders/2
    curl -X GET http://localhost:8080/orders/3
    ```


4. Error Scenarios

- Invalid Asset Symbol

    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"INVALID","price":100.00,"amount":1.0,"direction":"BUY"}'
    Expected: {"error":"Trading Symbol not supported: INVALID","status":"400"}
    ```
  
- Non-existent Order

    ```
    curl -X GET http://localhost:8080/orders/999
    Expected: {"error":"Order not found with ID: 999","status":"404"}
    ```
- Blank Asset Validation

    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"","price":100.00,"amount":1.0,"direction":"BUY"}'
    Expected: {"error":"Invalid request data","status":"400"}
    
    ```

- Negative Price Validation

    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"BTC","price":-100.00,"amount":1.0,"direction":"BUY"}'
    Expected: {"error":"Invalid request data","status":"400"}
    ```
- Zero Amount Validation

    ```
    curl -X POST http://localhost:8080/orders \
    -H "Content-Type: application/json" \
    -d '{"asset":"BTC","price":100.00,"amount":0,"direction":"BUY"}'
    Expected: {"error":"Invalid request data","status":"400"}
    
    ```
  
### Screenshots for Test coverage

![coverage.png](images/coverage.png)

### Screenshots from Postman showing the requests and responses for the above curl commands
![img.png](images/img.png)
![img_1.png](images/img_1.png)
![img_2.png](images/img_2.png)
![img_3.png](images/img_3.png)
![img_4.png](images/img_4.png)
![img_5.png](images/img_5.png)
![img_6.png](images/img_6.png)
![img_7.png](images/img_7.png)
![img_8.png](images/img_8.png)
![img_9.png](images/img_9.png)
![img_10.png](images/img_10.png)
![img_11.png](images/img_11.png)
![img_12.png](images/img_12.png)
