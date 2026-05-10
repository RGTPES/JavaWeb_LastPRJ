package org.example.javaweb_lastprj.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "medicines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên thuốc không được để trống")
    @Size(max = 150, message = "Tên thuốc không được vượt quá 150 ký tự")
    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @NotBlank(message = "Đơn vị thuốc không được để trống")
    @Size(max = 50, message = "Đơn vị thuốc không được vượt quá 50 ký tự")
    @Column(length = 50)
    private String unit;

    @NotNull(message = "Giá thuốc không được để trống")
    @DecimalMin(value = "0.0", inclusive = false, message = "Giá thuốc phải lớn hơn 0")
    @Column(nullable = false)
    private Double price;

    @NotNull(message = "Số lượng tồn kho không được để trống")
    @Min(value = 0, message = "Số lượng tồn kho không được âm")
    @Column(nullable = false)
    private Integer stockQuantity;

    @Size(max = 255, message = "Mô tả không được vượt quá 255 ký tự")
    private String description;

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "medicine")
    private List<PrescriptionDetail> prescriptionDetails = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.active == null) {
            this.active = true;
        }

        if (this.stockQuantity == null) {
            this.stockQuantity = 0;
        }
    }
}
