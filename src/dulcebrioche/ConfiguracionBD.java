package dulcebrioche;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConfiguracionBD {

//* Método para obtener la contraseña de root (DB_PASSWORD), la usa Conectar()
    public static String obtenerPassword() throws IOException {
        return obtenerValor("DB_PASSWORD");
    }

//* Arma la URL de conexion con DB_HOST, DB_PORT y DB_NAME del .env
//* (si no estan definidos usa localhost:3306/reposteria, como antes)
    public static String obtenerUrl() throws IOException {
        String host = obtenerValor("DB_HOST");
        String puerto = obtenerValor("DB_PORT");
        String baseDatos = obtenerValor("DB_NAME");

        if (host == null || host.isBlank()) {
            host = "localhost";
        }
        if (puerto == null || puerto.isBlank()) {
            puerto = "3306";
        }
        if (baseDatos == null || baseDatos.isBlank()) {
            baseDatos = "reposteria";
        }

        return "jdbc:mysql://" + host + ":" + puerto + "/" + baseDatos
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

//* Obtiene cualquier valor (ej. DB_ADMIN_USER, DB_CLIENTE_PASSWORD) desde variables de entorno o archivo .env
    public static String obtenerValor(String clave) throws IOException {
        String valor = System.getenv(clave);
        if (valor != null && !valor.isBlank()) {
            return valor;
        }

        Path archivoEnv = buscarArchivoEnv();
        if (archivoEnv == null) {
            return null;
        }

        for (String linea : Files.readAllLines(archivoEnv, StandardCharsets.UTF_8)) {
            String contenido = linea.replace("﻿", "").trim(); // quita el BOM que a veces pone Windows
            if (contenido.isEmpty() || contenido.startsWith("#")) {
                continue;
            }

            int separador = contenido.indexOf('=');
            if (separador < 0 || !clave.equals(contenido.substring(0, separador).trim())) {
                continue;
            }

            valor = contenido.substring(separador + 1).trim();
            if (valor.length() >= 2
                    && ((valor.startsWith("\"") && valor.endsWith("\""))
                    || (valor.startsWith("'") && valor.endsWith("'")))) {
                valor = valor.substring(1, valor.length() - 1);
            }
            return valor;
        }

        return null;
    }

//* Busca el .env subiendo carpetas desde donde se ejecuta y desde donde estan las clases
    private static Path buscarArchivoEnv() {
        Path encontrado = buscarHaciaArriba(Paths.get("").toAbsolutePath());
        if (encontrado != null) {
            return encontrado;
        }
        try {
            Path clases = Paths.get(ConfiguracionBD.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            return buscarHaciaArriba(clases);
        } catch (URISyntaxException | SecurityException | NullPointerException e) {
            return null;
        }
    }

    private static Path buscarHaciaArriba(Path inicio) {
        Path carpeta = inicio;
        while (carpeta != null) {
            Path candidato = carpeta.resolve(".env");
            if (Files.isRegularFile(candidato)) {
                return candidato;
            }
            carpeta = carpeta.getParent();
        }
        return null;
    }
}
