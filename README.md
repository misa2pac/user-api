# User API - Prueba tecnica

RSET API desarollada con Spring Boot para la gestion de usuarios.

El proyecto implemnto opreicones CRUD, diltrado dinamico, validaciones y autentificaicon

# Tecnologias
- Java 17
- Spring Boot
- Maven
- AES Encryption
- RES API
- Windows 10
- --
# Funcionabilidades

- Crerar usuario
- Obtener lista de usuarios
- Obtener usuario por ID
- Actulziar usuario
- Eliminar usuario
- Login medinate tax_id y password
- Ordenamiento dinamico
- Filtrado dinamico
- Validaciones de datos
- Cifrado de contraseña AES
---

# Reglas implementadas

- `tax_id` debe ser **único**
- `tax_id` debe tener formato válido **RFC**
- `phone` debe tener entre **10 y 13 dígitos**
- `password` se almacena **cifrado con AES**
- `password` **no se devuelve en responses**
- `created_at` usa timezone **Indian/Antananarivo (Madagascar)**

---

# Endpoints

### Crear usuario

POST /users

Example body:

```json
{
  "email": "user@mail.com",
  "name": "User",
  "phone": "+1 55 123 456 78",
  "password": "123456",
  "taxId": "ABCD990101AAA"
}
```
# Ejecutar

- Windows: .\mvnw spring-boot:run o boton de RUN
---
# Notas

Durante el desarollo se tomaron en cuenta las indicaiciones del documento pero se notaron iconsistencias.

- La contarseña con AES, lo cual ya no es funcional, debemos usar bcrypt, argon2, etc..
- El filtro con el + pero en el http es un espacio.
- La zona horaria de Madagascar
- AdresFormat no existe, supuse usar uno propio
