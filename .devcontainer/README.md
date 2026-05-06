# Devcontainer Spring Boot + PostgreSQL

- Variables de conexión:
  - host: db
  - port: 5432
  - database: devdb
  - user: devuser
  - password: devpass

- Para usar:
  1. Abre la carpeta en VS Code.
  2. Ejecuta "Reopen in Container" (Dev Containers).
  3. En el contenedor, ejecuta tu app Spring Boot:

```
mvn spring-boot:run
```

  4. La app estará disponible en http://localhost:8080

- Nota: Ajusta application.properties para usar host `db` y las credenciales anteriores.
