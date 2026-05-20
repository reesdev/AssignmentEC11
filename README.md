Mie Gacoan POS API
Description

A. REST API untuk mengelola produk dan transaksi penjualan dengan sistem manajemen stok otomatis.

Features
- Product CRUD (Create, Read, Update, Delete)
- Sales Transaction (multi-item)
- Automatic stock update
- Validation & Exception Handling
- Caching (product list)
- Logging
- Authentication & Authorize

B. Database Design

![ERD](/MIE_ERD.png)

ERD ini menggambarkan relasi antara Product, Sale, dan SaleItem dalam sistem transaksi penjualan.

- Product menyimpan data produk dan stok
- Sale merepresentasikan transaksi
- SaleItem menyimpan detail produk dalam setiap transaksi

Relasi:
- Satu Product dapat muncul di banyak SaleItem (1:N)
- Satu Sale memiliki banyak SaleItem (1:N)

Struktur ini memungkinkan sistem menangani transaksi dengan banyak produk sekaligus serta menjaga konsistensi stok.

C. Tech Stack
- Java Spring Boot
- Spring Data JPA
- MySQL
- Swagger (OpenAPI)
- Lombok

D. API Endpoints
  
Product 
- POST /products
- GET /products
- GET /products/{id}
- PUT /products/{id}
- DELETE /products/{id} 

Sales
- POST /sales 

Example Request 
    
{
   
     "items": [{ "productId": 1, "quantity": 2 }]

}

E. How to Run

1. Clone repository
2. Setup database:
3. CREATE DATABASE mie_gacoan;
4. Run application
5. Open Swagger: http://localhost:8080/swagger-ui/index.html

F. Key Concept
- Stock hanya berubah melalui transaksi
- Menggunakan @Transactional untuk menjaga konsistensi data
- Menggunakan cache untuk optimasi performa

G. Testing

Project ini sudah dilengkapi unit test dan integration test untuk memastikan fitur utama berjalan sesuai kebutuhan.

Unit test dibuat untuk layer service dengan JUnit 5 dan Mockito. Repository dibuat sebagai mock agar pengujian fokus pada business logic tanpa bergantung pada database asli.

Test yang dicakup:
- ProductService
  - Create product
  - Get all products
  - Get product by id
  - Update product
  - Delete product
  - Product not found

- SaleService
  - Create sale dengan request valid
  - Perhitungan total transaksi
  - Pengurangan stok produk
  - Request items kosong
  - Product tidak ditemukan
  - Stock tidak mencukupi
  - Mapping Sale ke SaleResponse

- ProductController
  - GET /products
  - GET /products/{id}
  - POST /products
  - PUT /products/{id}
  - DELETE /products/{id}

- SaleController
  - POST /sales

- Exception Handling
  - ProductNotFoundException
  - BadRequestException
  - InsufficientStockException
  - GlobalExceptionHandler

Entity dan DTO tidak dibuatkan unit test karena hanya digunakan sebagai struktur data.

Cara menjalankan test:

```bash
./mvnw clean verify
```

Untuk Windows PowerShell:

```bash
.\mvnw.cmd clean verify
```

Setelah test selesai, report coverage JaCoCo dapat dilihat di:

```text
target/site/jacoco/index.html
```
