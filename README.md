# prueba_newinntech
## API REST de Votaciones

API RESTful para gestionar un sistema de votaciones: registra **votantes** y **candidatos**,
garantiza que **cada votante emita un único voto** y proporciona **estadísticas** de los resultados.

| Aspecto | Tecnología |
|---|---|
| Lenguaje | Java 17 (compila también con Java 21) |
| Framework | Spring Boot 4.2.0 |
| Base de datos | MySQL 8 |
| Seguridad | JWT (JSON Web Tokens) |
| Build | Maven |
| ORM | Spring Data JPA (Hibernate) |

### Las 4 capas (patrón en capas)

```
Cliente (Postman)
      │  HTTP + JSON + token JWT
      ▼
Controller  → recibe la petición, valida @Valid, llama al servicio
      ▼
Service     → REGLAS DE NEGOCIO
      ▼
Repository  → consultas a la base de datos
      ▼
MySQL       → voters, candidates, votes
```

---

## Cómo ejecutar el proyecto

### Paso 1 — Creamos la base de datos con sus tablas 
Ejecutamos el script en la base de datos MySQL
```bash
CREATE DATABASE IF NOT EXISTS prueba_newinntech_db;

USE prueba_newinntech_db;

-- tablas
CREATE TABLE IF NOT EXISTS voters (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    has_voted  TINYINT(1)   NOT NULL DEFAULT 0,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_voters_email (email)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS candidates (
    id     BIGINT       NOT NULL AUTO_INCREMENT,
    name   VARCHAR(100) NOT NULL,
    party  VARCHAR(100) NULL, 
    votes  INT          NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS votes (
    id           BIGINT   NOT NULL AUTO_INCREMENT,
    voter_id     BIGINT   NOT NULL,
    candidate_id BIGINT   NOT NULL,
    voted_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_votes_voter (voter_id), 
    CONSTRAINT fk_votes_voter
        FOREIGN KEY (voter_id) REFERENCES voters (id) ON DELETE RESTRICT,
    CONSTRAINT fk_votes_candidate
        FOREIGN KEY (candidate_id) REFERENCES candidates (id) ON DELETE RESTRICT
) ENGINE = InnoDB;

-- Indices
CREATE INDEX idx_voters_name     ON voters (name);
CREATE INDEX idx_candidates_name ON candidates (name);
CREATE INDEX idx_candidates_party ON candidates (party);

-- datos de ejemplo
INSERT INTO candidates (name, party, votes) VALUES
    ('Ana Torres',   'Partido Azul',  0),
    ('Luis Gómez',   'Partido Verde', 0),
    ('María Ríos',   'Partido Rojo',  0);

INSERT INTO voters (name, email, has_voted) VALUES
    ('Carlos Pérez',  'carlos@email.com',  0),
    ('Laura Díaz',    'laura@email.com',   0),
    ('Pedro López',   'pedro@email.com',   0);
```
### Paso 2 — descargar archivo .env y configurar
descargamos el archivo .env su ministrado en el correo y lo pegamos al nivel del README.md y editamos las credenciales 

### Paso 3 — Arrancar

```bash
mvn spring-boot:run
```
El servidor queda en **http://localhost:4000**

## Pruebas en Postman
**Todos los endpoints requieren token JWT**, excepto `POST /auth/login`.

### - Obtener el token
**Método:** POST  
**URL:** `http://localhost:4000/auth/login`  
**Descripción:** Solicita La creacion del token.  
**Raw -> JSON**
``` JSON
{
    "username": "admin",
    "password": "admin123"
}
```

Respuesta `200`:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

### Usar el token

Guarda el `accessToken` y envíalo en **cada** petición:

```
Authorization > Bearer > eyJhbGciOiJIUzI1NiJ9...
```

> Si no envías el token → `401 Unauthorized`
> Si el token expiró (1 hora) → vuelve a hacer login.

## VOTANTES
### - Registrar votante

**Método:** POST   
**URL:** `http://localhost:4000/voters`   
**Descripción:** Registra un nuevo votante. *(Requiere token)*   
**Raw -> JSON**
```json
{
    "name": "Carlos Pérez",
    "email": "carlos@email.com"
}
```

### - Listar votantes (con filtros y paginación)

**Método:** GET  
**URL:** `http://localhost:4000/voters`   
**Descripción:** Obtiene la lista paginada de votantes. *(Requiere token)*   
**Body:** sin cuerpo

Parámetros opcionales (query params):
| Parámetro | Ejemplo | Descripción |
|---|---|---|
| `name` | `?name=car` | filtra por nombre (parcial) |
| `email` | `?email=gmail` | filtra por correo (parcial) |
| `page` | `?page=0` | número de página (desde 0) |
| `size` | `?size=10` | elementos por página |
| `sort` | `?sort=name,asc` | ordenamiento |

Ejemplo completo: `http://localhost:4000/voters?name=car&page=0&size=10&sort=name,asc`

### - Obtener votante por ID

**Método:** GET   
**URL:** `http://localhost:4000/voters/{id}`   
**Descripción:** Obtiene los detalles de un votante por su ID. *(Requiere token)*   
**Body:** sin cuerpo

Ejemplo: `http://localhost:4000/voters/1`

### - Eliminar votante

**Método:** DELETE  
**URL:** `http://localhost:4000/voters/{id}`  
**Descripción:** Elimina un votante. *(Requiere token)*  
**Nota:** 404 si no existe | 409 si ya votó   
**Body:** sin cuerpo

Ejemplo: `http://localhost:4000/voters/3`

---

## CANDIDATOS

### - Registrar candidato
**Método:** POST   
**URL:** `http://localhost:4000/candidates`   
**Descripción:** Registra un nuevo candidato (`party` es opcional). *(Requiere token)*  
**Raw -> JSON**
```json
{
    "name": "Ana Torres",
    "party": "Partido Azul"
}
```

Sin partido (también válido):
```json
{
    "name": "Ana Torres"
}
```

### - Listar candidatos (con filtros y paginación)

**Método:** GET
**URL:** `http://localhost:4000/candidates`
**Descripción:** Obtiene la lista paginada de candidatos. *(Requiere token)*
**Body:** sin cuerpo

Parámetros opcionales (query params):
| Parámetro | Ejemplo | Descripción |
|---|---|---|
| `name` | `?name=ana` | filtra por nombre (parcial) |
| `party` | `?party=azul` | filtra por partido (parcial) |
| `page` | `?page=0` | número de página (desde 0) |
| `size` | `?size=10` | elementos por página |
| `sort` | `?sort=name,asc` | ordenamiento |

Ejemplo completo: `http://localhost:4000/candidates?party=azul&page=0&size=5`

### - Obtener candidato por ID

**Método:** GET  
**URL:** `http://localhost:4000/candidates/{id}`  
**Descripción:** Obtiene los detalles de un candidato por su ID (incluye su conteo de votos). *(Requiere token)*  
**Body:** sin cuerpo

Ejemplo: `http://localhost:4000/candidates/1`

### - Eliminar candidato

**Método:** DELETE  
**URL:** `http://localhost:4000/candidates/{id}`  
**Descripción:** Elimina un candidato. *(Requiere token)*  
**Nota:** 404 si no existe | 409 si ya tiene votos  
**Body:** sin cuerpo

Ejemplo: `http://localhost:4000/candidates/5`

---

## VOTOS

### - Emitir un voto

**Método:** POST  
**URL:** `http://localhost:4000/votes`  
**Descripción:** Registra el voto de un votante hacia un candidato. *(Requiere token)*  
**Raw -> JSON**
```json
{
    "voterId": 1,
    "candidateId": 1
}
```

Respuestas posibles: **201** votó bien | **404** votante o candidato no existen | **409** el votante ya había votado

### - Obtener todos los votos

**Método:** GET  
**URL:** `http://localhost:4000/votes`   
**Descripción:** Obtiene todos los votos emitidos (paginados). *(Requiere token)*  
**Body:** sin cuerpo

Parámetros opcionales: `?page=0&size=10&sort=votedAt,desc`

Ejemplo: `http://localhost:4000/votes?page=0&size=10&sort=votedAt,desc`


### - Estadísticas de la votación

**Método:** GET  
**URL:** `http://localhost:4000/votes/statistics`  
**Descripción:** Total de votos por candidato, porcentaje por candidato y total de votantes que han votado. *(Requiere token)*  
**Body:** sin cuerpo