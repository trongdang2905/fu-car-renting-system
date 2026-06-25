package com.trongdang.fucarrentingsystem.entity;

public enum StatusRental {
    PENDING,      // Đã tạo đơn nhưng chưa xác nhận
    CONFIRMED,    // Đã xác nhận đặt xe
    ACTIVE,       // Đang thuê xe
    COMPLETED,    // Đã trả xe, hoàn thành
    CANCELLED,
    DELETED
}
