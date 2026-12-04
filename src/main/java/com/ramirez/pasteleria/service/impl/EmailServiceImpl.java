package com.ramirez.pasteleria.service.impl;

import com.ramirez.pasteleria.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String remitente;

    @Value("${app.base-url:http://localhost:8087}")
    private String urlBase;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void enviarActivacion(String destino, String username, String token) {
        String enlace = urlBase + "/registro/activar?token=" + token;

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destino);
        mensaje.setSubject("Activa tu cuenta - Dulce Antojo");
        mensaje.setText("Hola " + username + ",\n\n"
                + "Gracias por registrarte en Dulce Antojo. Para activar tu cuenta abre este enlace:\n\n"
                + enlace + "\n\n"
                + "Si no fuiste tú, ignora este mensaje.");
        mailSender.send(mensaje);
    }
}
