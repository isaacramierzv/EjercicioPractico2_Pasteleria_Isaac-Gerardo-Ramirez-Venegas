package com.ramirez.pasteleria.service;

public interface EmailService {

    void enviarActivacion(String destino, String username, String token);
}
