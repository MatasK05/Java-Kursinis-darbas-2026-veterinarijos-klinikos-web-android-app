package com.mkam.kursinis.api.dto;

//image is sent as base64 text inside JSON
public record PhotoRequest(String fileName, String base64) {
}
