package com.uce.brainForge.backEnd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * Clase principal y punto de entrada para el microservicio y tambien para la parte web.
 */
@SpringBootApplication
@EnableCaching
public class Main {
    /**
     * Punto de partida de la aplicación Java.
     * Inicializa el entorno de ejecución de Spring de manera asíncrona, levanta el servidor
     * embebido y escanea todos los componentes dentro del paquete raíz.
     *
     * @param args Argumentos de la línea de comandos pasados a la aplicación al iniciar.
     */
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
}
    /**
     * Registra y configura un componente {@link RestTemplate} en el contenedor de Spring.
     * Se utiliza para realizar peticiones HTTP síncronas hacia APIs externas u otros microservicios,
     * garantizando que el cliente se construya siguiendo los estándares del builder inyectado.
     *
     * @param builder Instancia autoconfigurada de {@link RestTemplateBuilder} provista por Spring Boot.
     * @return Un cliente HTTP {@link RestTemplate} listo para ser utilizado mediante inyección de dependencias.
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
}
