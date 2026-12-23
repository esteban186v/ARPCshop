# C-GEM-0014-migraciones

SPEC-003 · T-001 · Codex en sustitución de Gemini · 2026-12-20

Se habilitó la exportación del esquema Room v4. Las dos rutas desde v1 conservan la entidad de prueba y una relación entre recetas. Se comprueba foreign_key_check. MigrationTest quedó incluido en el commit concurrente 06f6895.

OK (2 tests)

Base de diff.patch en 06f6895. Los parches son complementarios. Ver logs y la verificación conjunta de C-GEM-0019-regresion.
