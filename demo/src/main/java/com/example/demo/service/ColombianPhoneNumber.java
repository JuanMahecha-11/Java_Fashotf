package com.example.demo.service;

public final class ColombianPhoneNumber {

    private ColombianPhoneNumber() {
    }

    public static String normalize(String phone) {
        if (phone == null || !phone.matches("[0-9+() .-]{7,20}")) {
            throw new IllegalArgumentException("Escribe un teléfono colombiano válido de 10 dígitos, con +57 opcional.");
        }

        String digits = phone.replaceAll("\\D", "");
        if (digits.length() == 12 && digits.startsWith("57")) {
            digits = digits.substring(2);
        }
        if (digits.length() != 10) {
            throw new IllegalArgumentException("Escribe un teléfono colombiano válido de 10 dígitos, con +57 opcional.");
        }
        return digits;
    }
}
