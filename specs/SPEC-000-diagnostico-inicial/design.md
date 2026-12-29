# SPEC-000 — Estado Cero del Proyecto · Design

## 1. Enfoque (Estructura por features)
`
com.arpc.shop/
├── core/ (di, database, datastore, theme)
├── features/ (home, recetario, planificador, compras)
└── ARPCShopApplication.kt
`

## 2. Modelo de datos
Entidad dummy `TestEntity` para validar Room en la SPEC-000.⁠

## 3. Decisiones
- Koin sobre Hilt: Más simple, decisión cerrada.
- Paquetes por feature: Escalabilidad.
- Room con Flow: Integración moderna con Compose.︉
