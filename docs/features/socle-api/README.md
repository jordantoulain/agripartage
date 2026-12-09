# Socle API — Swagger, Javadoc, Erreurs & CORS

Documentation technique du socle commun de l'API AgriPartage (`common/`).

## Documentation interactive (Swagger / OpenAPI 3)

Lorsque l'API est démarrée (`mvn spring-boot:run`) :

- **Interface Swagger UI** : `http://localhost:8080/swagger-ui/index.html`
- **Schéma JSON OpenAPI** : `http://localhost:8080/v3/api-docs`

La configuration `OpenApiConfig` déclare le schéma de sécurité `bearerAuth` (JWT Bearer) afin de pouvoir tester les routes protégées via le bouton **Authorize**.

## Génération de la Javadoc

Depuis le dossier `agripartage/api/` :

```bash
mvn javadoc:javadoc
```

Le site HTML généré est disponible dans :

`api/target/reports/apidocs/index.html`

## Format standard des erreurs (`ApiError`)

Les exceptions interceptées par `GlobalExceptionHandler` (`@RestControllerAdvice`) retournent un objet JSON `ApiError` :

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Données invalides",
  "timestamp": "2026-12-09T16:53:00",
  "details": {
    "nom": "Le nom est obligatoire"
  }
}
```

Correspondance des exceptions gérées :

- `IllegalArgumentException` → `400 Bad Request`
- `MethodArgumentNotValidException` (`@Valid`) → `400 Bad Request` (avec `details` par champ)
- `EntityNotFoundException` → `404 Not Found`
- `IllegalStateException` → `409 Conflict`

## Configuration CORS

La variable `CORS_ALLOWED_ORIGINS` (définie dans `.env` / `.env.example`, par défaut `http://localhost:3000`) alimente `app.cors.allowed-origins` et autorise les appels depuis le frontend Next.js (`web/`).
