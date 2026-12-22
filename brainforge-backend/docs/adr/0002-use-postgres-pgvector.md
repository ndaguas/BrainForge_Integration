# 2. Utilizar PgVector para almacenar informacion en caso de utilizar un LLM.

**Fecha:** 2026-09-05
**Estado:** Aceptado

## Contexto
El aplicativo BrainForge necesita una base de datos que almacene la información de manera segura.
Opciones evaluadas:
1. PostgreSQL.
2. MariaDB.
3. SQLite.
4. MySQL.
5. PostgreSQL con extensión pgvector.

## Decisión
Se decidió utilizar **PostgreSQL con la extensión pgvector** con el fin de evitar migraciones futuras a otra base de datos y aprovechar la capacidad de almacenar vectores para el uso de LLMs.


## Consecuencias
* **Positivo:** Garantizamos que al momento de que el aplicativo introduzca un componente de IA se pueda almacenar información en embeddings.
* **Positivo:** Aprovechamos la robustez y seguridad de **PostgreSQL**.
* **Positivo:** Al ser una base de datos SQL "conocida" cualquier miembro podria integrarse sin problemas al desarrollo.
* **Negativo:** El rendimiento en consultas SQL simples es inferior al de **MariaDB**.
* **Negativo:** Implementar la extensión pgvector conlleva conflictos con OS como Windows. Como recomendación se debe crear un contenedor docker con pgvector.