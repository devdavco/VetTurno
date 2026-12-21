# Imagen base con Java 17 (solo el entorno de ejecución, más liviana)
FROM eclipse-temurin:17-jre

# Carpeta de trabajo dentro del contenedor
WORKDIR /app

# Copiamos el .jar ya empaquetado
COPY target/veterinaria-0.0.1-SNAPSHOT.jar app.jar

# La app escucha en el puerto 8080
EXPOSE 8080

# Comando que arranca la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]