package com.re.session02_02.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private List<Customer> customers = new ArrayList<>();
    private AtomicLong nextId = new AtomicLong(1);

    static class Customer {
        private Long id;
        private String name;
        private String email;

        public Customer() {
        }

        public Customer(Long id, String name, String email) {
            this.id = id;
            this.name = name;
            this.email = email;
        }

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // 1. API Tạo mới (POST) - Không nhận ID từ Client
    @PostMapping
    public ResponseEntity<Customer> createCustomer(@RequestBody Customer customer) {
        // Bỏ qua ID gửi lên (nếu có), ép buộc dùng ID tự sinh của hệ thống
        customer.setId(nextId.getAndIncrement());
        customers.add(customer);
        return new ResponseEntity<>(customer, HttpStatus.CREATED);
    }

    // 2. API Cập nhật (PUT) - ID được truyền qua URL
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customerDetails) {
        Optional<Customer> existingCustomer = customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();

        if (existingCustomer.isPresent()) {
            Customer c = existingCustomer.get();
            // Chỉ cập nhật các trường dữ liệu, giữ nguyên ID cũ
            c.setName(customerDetails.getName());
            c.setEmail(customerDetails.getEmail());
            return new ResponseEntity<>(c, HttpStatus.OK);
        } else {
            // Chuẩn RESTful: Cập nhật cái không tồn tại -> Trả về 404 Not Found
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // API Lấy thông tin (Giữ nguyên)
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .map(c -> new ResponseEntity<>(c, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

   /* 1. Sự khác biệt giữa HTTP POST và HTTP PUT (Tính chất Idempotent)

    HTTP POST (Tạo mới): Được sử dụng để tạo ra một tài nguyên mới trên máy chủ. Điểm quan trọng nhất:
    POST không có tính idempotent (bất biến). Nếu người dùng bấm nút "Lưu" quá nhanh 3 lần liên tiếp,
    hệ thống sẽ nhận 3 request POST và tạo ra 3 bản ghi trùng lặp nội dung (chỉ khác nhau cái ID tự tăng).

    HTTP PUT (Cập nhật/Thay thế): Được sử dụng để cập nhật toàn bộ thông tin của một tài nguyên đã tồn tại.
    Điểm quan trọng nhất: PUT có tính idempotent. Nghĩa là dù người dùng có bấm nút cập nhật 1 lần hay 100
    lần liên tiếp với cùng một dữ liệu, kết quả cuối cùng trên máy chủ vẫn chỉ là một bản ghi đó được cập nhật,
    không bao giờ sinh ra dữ liệu thừa.
*/
}