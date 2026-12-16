package br.ifrn.edu.sici.dtos.responses;

public record TokenResponseDTO(String token, String type, long expiresIn) {}
