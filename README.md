# SPX Truck Planner

Ứng dụng web Spring Boot để lập kế hoạch xe tải tối ưu cho dữ liệu đầu vào Excel.

## Mục đích

Dự án này cho phép người dùng upload file `Exercise.xlsx`, hệ thống sẽ đọc dữ liệu hub và tính toán kế hoạch xe tải tối ưu theo các điều kiện:

- phân bổ tải First Miles / Last Miles
- tối ưu chi phí theo quãng đường và loại xe
- xuất kết quả chi tiết ra trang web
- cung cấp tùy chọn xuất file Excel kết quả

## Công nghệ sử dụng

- Java 17
- Spring Boot 3.2.x
- Thymeleaf
- Apache POI (đọc/ghi file Excel)

## Cấu trúc chính

- `pom.xml` - cấu hình Maven
- `src/main/java/com/spx/truckplanner/TruckPlannerApplication.java` - entry point Spring Boot
- `src/main/java/com/spx/truckplanner/controller/TruckPlannerController.java` - xử lý upload và download
- `src/main/java/com/spx/truckplanner/service/TruckPlanService.java` - business logic đọc Excel và tính toán kế hoạch
- `src/main/resources/templates/index.html` - giao diện upload file
- `src/main/resources/templates/result.html` - giao diện hiển thị kết quả

## Chạy dự án

1. Mở terminal tại thư mục gốc của dự án `c:\SPX`.
2. Chạy lệnh:

```bash
mvn spring-boot:run
```

3. Mở trình duyệt và truy cập:

```
http://localhost:8080
```

4. Upload file `Exercise.xlsx` và chờ kết quả.

## Tính năng nổi bật

- Upload file Excel trực tiếp trên web
- Tính toán lộ trình và chi phí xe tải
- Hiển thị dashboard kết quả và bảng chi tiết
- Phân trang bảng chi tiết tuyến
- Xuất file kết quả ra Excel

## Gợi ý cải tiến

- thêm xác thực file upload và thông báo lỗi rõ ràng
- cải thiện giao diện cho mobile/tablet
- thêm lọc/sắp xếp cho bảng chi tiết chuyến
- tối ưu bộ nhớ nếu dữ liệu lớn

## Lưu ý

File dữ liệu mẫu phải có cấu trúc tương tự `Exercise.xlsx`, gồm cột hub id, first miles, last miles, tỉnh/thành và tọa độ GPS.
