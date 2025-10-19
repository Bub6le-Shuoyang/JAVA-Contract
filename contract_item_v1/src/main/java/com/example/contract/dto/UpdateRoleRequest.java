package com.example.contract.dto;

import lombok.Data;

@Data
public class UpdateRoleRequest {
    private String role;

    public String getRole() {
        return role;
    }
    private String username;
    public void setRole(String role) {
        this.role = role;
    }

}
