# Examen de Acceso a Datos: Clínica veterinaria
`Javier García Mendoza`

Versión 1.0 La aplicación trata de un JSON (`mascotas.json`) donde carga las mascotas y genera en un fichero de texto la agenda de un día concreto.
Versión 2.0 Añadidos servicios de JDBC (importar mascotas, registrar visitas y facturación por mascota) e Hibernate (guardar mascota con visitas, buscar ficha completa, mover visita y listar visitas caras).

# IMPORTANTE
En la base de datos `veterinaria` el user es ``root`` y el password es ``root`` (configurable mediante las variables de entorno `DB_URL`, `DB_USER` y `DB_PASS`).

## Requisitos

- Java 21
- Maven 3.9+
- MySQL 8+

## Agentes de IA

-Gemini Pro (dudas de codigo)
-OpenCode (arreglo de codigo)

## Tecnologias Utilizadas

- Java 21
- Maven
- Jackson
- JDBC / HikariCP
- Hibernate 7
- MySQL

## Instalación

```bash
git clone "https://github.com/Yanvier-cesur/ExamenPracticoPrimertrimestre.git"

