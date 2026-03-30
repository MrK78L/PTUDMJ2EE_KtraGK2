package com.example.PTUDJ2EE_bai5.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
@Entity
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên sản phẩm là bắt buộc")
    @Column(nullable = false, length = 255)
    private String name;

    @NotNull(message = "Giá là bắt buộc")
    @Min(value = 1, message = "Giá phải lớn hơn 0")
    @Max(value = 9999999, message = "Giá không được vượt quá 9.999.999")
    @Column(nullable = false)
    private Double price;

    /**
     * Số lượng tồn kho - giảm khi đặt hàng thành công
     */
    @Min(value = 0, message = "Số lượng không được âm")
    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
    private Integer stock = 0;

    /**
     * URL hình ảnh - có thể là:
     * - URL hình từ internet (https://...)
     * - Đường dẫn file đã upload (/uploads/filename.jpg)
     */
    @Column(length = 500)
    private String image;

    /**
     * Tên file đã upload vào /uploads/ (chỉ lưu filename, không có path)
     */
    @Column(length = 255)
    private String imageFileName;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /**
     * Lấy URL hiển thị ảnh - ưu tiên field image, nếu không có thì
     * tự xây dựng từ imageFileName (upload), nếu không có gì thì null
     */
    @Transient
    public String getDisplayImage() {
        if (image != null && !image.isEmpty()) {
            return image;
        }
        if (imageFileName != null && !imageFileName.isEmpty()) {
            return "/uploads/" + imageFileName;
        }
        return null;
    }
}
