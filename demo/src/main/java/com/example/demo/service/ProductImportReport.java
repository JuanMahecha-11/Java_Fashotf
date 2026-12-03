package com.example.demo.service;

import java.util.List;

public class ProductImportReport {

    private final int guardadas;
    private final List<String> errores;

    public ProductImportReport(int guardadas, List<String> errores) {
        this.guardadas = guardadas;
        this.errores = List.copyOf(errores);
    }

    public int getGuardadas() {
        return guardadas;
    }

    public List<String> getErrores() {
        return errores;
    }
}
