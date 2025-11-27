package com.mfs.walletservice.responses;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GenericResponse {
    private Object data;
    private String message;

    public GenericResponse(String message) {
        this.message = message;
    }

    public GenericResponse(Object data) {
        this.data = data;
    }
}
