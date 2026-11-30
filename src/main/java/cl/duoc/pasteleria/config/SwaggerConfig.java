package cl.duoc.pasteleria.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem.HttpMethod;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    private static final String JWT = "bearerAuth";
    private static final String PRODUCTOS = "/api/v1/productos";
    private static final String CATEGORIAS = "/api/v1/categorias";
    private static final String ORDENES = "/api/v1/ordenes";
    private static final String REGISTRO = "/api/v1/auth/registro";
    private static final String LOGIN = "/api/v1/auth/login";
    private static final String RENOVAR = "/api/v1/auth/renovar";
    private static final String LOGOUT = "/api/v1/auth/logout";

    @Bean
    OpenApiCustomizer documentarApi() {
        return api -> {
            api.setInfo(new Info()
                    .title("Pastelería Mil Sabores API")
                    .version("v1")
                    .description("Para probar una ruta protegida, inicia sesión, copia el campo token y pégalo en Authorize."));

            if (api.getComponents() == null) {
                api.setComponents(new Components());
            }
            api.getComponents().addSecuritySchemes(JWT, new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Pega solamente el token. Swagger agrega el prefijo Bearer."));

            api.getPaths().forEach((ruta, item) -> item.readOperationsMap()
                    .forEach((metodo, operacion) -> documentarOperacion(ruta, metodo, operacion)));
        };
    }

    private void documentarOperacion(String ruta, HttpMethod metodo, Operation operacion) {
        ApiResponses respuestas = operacion.getResponses();
        if (respuestas == null) {
            respuestas = new ApiResponses();
            operacion.setResponses(respuestas);
        }

        if (esPublica(ruta, metodo)) {
            operacion.setSecurity(List.of());
        } else {
            operacion.setSecurity(List.of(new SecurityRequirement().addList(JWT)));
            respuestas.addApiResponse("401", new ApiResponse().description("Token ausente, inválido o vencido."));
            if (!ruta.equals("/api/v1/usuarios/yo")) {
                respuestas.addApiResponse("403", new ApiResponse().description("El rol no tiene permiso para esta operación."));
            }
        }

        if (metodo == HttpMethod.POST && List.of(REGISTRO, PRODUCTOS, CATEGORIAS, ORDENES).contains(ruta)) {
            ApiResponse creada = respuestas.remove("200");
            if (creada == null) {
                creada = respuestas.getOrDefault("201", new ApiResponse());
            }
            respuestas.addApiResponse("201", creada.description("Registro creado correctamente."));
        }

        if (metodo == HttpMethod.DELETE || (metodo == HttpMethod.POST && ruta.equals(LOGOUT))) {
            respuestas.remove("200");
            String descripcion = ruta.equals(LOGOUT) ? "Sesión cerrada." : "Registro eliminado correctamente.";
            respuestas.addApiResponse("204", new ApiResponse().description(descripcion));
        }

        if (ruta.equals(LOGIN) && metodo == HttpMethod.POST) {
            respuestas.addApiResponse("401", new ApiResponse().description("Correo o contraseña incorrectos."));
        }
        if (ruta.equals(RENOVAR) && metodo == HttpMethod.POST) {
            operacion.setDescription("Usa la cookie de renovación que entrega el registro o el login.");
            respuestas.addApiResponse("401", new ApiResponse().description("Cookie de renovación ausente, inválida o vencida."));
        }
    }

    private boolean esPublica(String ruta, HttpMethod metodo) {
        if (metodo == HttpMethod.POST) {
            return List.of(REGISTRO, LOGIN, RENOVAR, LOGOUT).contains(ruta);
        }

        return metodo == HttpMethod.GET
                && (ruta.equals(PRODUCTOS) || ruta.startsWith(PRODUCTOS + "/")
                || ruta.equals(CATEGORIAS) || ruta.startsWith(CATEGORIAS + "/"));
    }
}
