Il faut une connexion Internet au démarrage de config-service(Git).

# Eureka
GET http://localhost:8761

# Config Server
GET http://localhost:8889/customer-service/default
GET http://localhost:8889/product-service/default
GET http://localhost:8889/order-service/default

# Actuator
GET http://localhost:8081/actuator/health
GET http://localhost:8082/actuator/health
GET http://localhost:8083/actuator/health
GET http://localhost:8081/actuator/info
GET http://localhost:8082/actuator/info
GET http://localhost:8083/actuator/info

# Customers (via la Gateway)
GET    http://localhost:8080/customers
GET    http://localhost:8080/customers/1
POST   http://localhost:8080/customers
PUT    http://localhost:8080/customers/1
DELETE http://localhost:8080/customers/1

# Products (via la Gateway)
GET    http://localhost:8080/products
GET    http://localhost:8080/products/1
POST   http://localhost:8080/products
PUT    http://localhost:8080/products/1
DELETE http://localhost:8080/products/1
PUT    http://localhost:8080/products/1/decrease-stock?quantity=2
PUT    http://localhost:8080/products/1/increase-stock?quantity=2

# Orders (via la Gateway)
POST http://localhost:8080/orders
GET  http://localhost:8080/orders
GET  http://localhost:8080/orders/1

# Accès direct aux services (sans Gateway)
GET http://localhost:8081/customers
GET http://localhost:8082/products
GET http://localhost:8083/orders

-Exemple de POST:
POST /customers
{"firstName":"Imane","lastName":"Saad","email":"imane@mail.dz"}

POST /products
{"name":"Clavier","price":4500.0,"stock":10}

POST /orders
{"customerId":1,"details":[{"productId":1,"quantity":2}]}
