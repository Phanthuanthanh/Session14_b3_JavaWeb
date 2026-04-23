# Báo cáo phân tích và thiết kế giải pháp: Flash Sale iPhone 15

## 1. Phân tích bài toán (I/O)
- **Dữ liệu đầu vào (Input)**: 
  - ID của sản phẩm (ví dụ ID iPhone 15).
  - Yêu cầu mua hàng ("Mua ngay").
- **Kết quả mong đợi (Output)**: 
  - Nếu đủ hàng: Trừ 1 vào tồn kho của sản phẩm trong CSDL, tạo mới một record cho đơn hàng. Phản hồi "Mua thành công".
  - Nếu hết hàng: Phản hồi "Hết hàng".
  - Nếu hệ thống bị tranh chấp (hai luồng cùng thao tác trên 1 bản ghi tồn kho): Phản hồi "Hệ thống đang bận, vui lòng thử lại sau" và hủy việc trừ kho.

## 2. Đề xuất giải pháp
- **Vấn đề bán lố (Over-selling)**: Khi nhiều người cùng click mua, nhiều luồng cùng đọc số lượng kho tại một thời điểm rồi cùng trừ, dẫn đến bán vượt quá số lượng 5 chiếc.
- **Giải pháp**: Sử dụng **Optimistic Locking** thông qua annotation `@Version` trong Hibernate.
- **Cơ chế**:
  - Thêm một trường `version` trong bảng Sản phẩm (`Product`).
  - Khi luồng 1 muốn cập nhật tồn kho, nó kiểm tra nếu `version` trong bản ghi vừa sửa bằng với `version` nó đã đọc lên lúc đầu. Nếu đúng, cho qua và tăng `version` lên 1.
  - Nếu luồng 2 cũng muốn cập nhật nhưng tại lúc lưu nó phát hiện `version` đã lớn hơn `version` nó đọc (vừa bị cập nhật bởi luồng 1), Hibernate sẽ văng ra `OptimisticLockException` (hoặc `ObjectOptimisticLockingFailureException` ở mức Spring).
  - Bắt Exception này và thông báo "Hệ thống hiện bận" thay vì để tạo đơn hàng thành công, từ đó ngăn chặn tình trạng "bán lố".

## 3. Thiết kế các bước (Flow)
1. **Bắt đầu Transaction**.
2. Tìm sản phẩm theo ProductId từ Database.
3. Kiểm tra số lượng (`stock >= 1`):
   - Nếu `stock < 1`: Báo lỗi "Sản phẩm đã hết hàng". Dừng tại đây.
4. Nếu đủ tồn kho:
   - Giảm `stock` đi 1.
   - Gọi `save/update` sản phẩm đó => **Nếu có Thread tranh chấp ở bước này, DB sẽ báo lỗi Optimistic Lock Exception**.
5. Nếu quá trình cập nhật kho không bị Exception:
   - Tạo đối tượng `Order` mới.
   - Lưu `Order` vào CSDL.
6. **Kết thúc Transaction**.
7. Phản hồi "Đã đặt hàng thành công".

