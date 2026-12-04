package com.ramirez.pasteleria.session;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

// Un carrito por sesión HTTP: guarda solo id de postre -> cantidad
@Component
@SessionScope
public class CarritoSesion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Long, Integer> cantidades = new LinkedHashMap<>();

    public Map<Long, Integer> getCantidades() {
        return cantidades;
    }
}
