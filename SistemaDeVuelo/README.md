# Sistema de ventas de pasajes aereos

Proyecto funcional desarrollado con Spring Boot y Thymeleaf.

El sistema no usa base de datos. Los datos de vuelos, categorias, usuarios, clientes, reservas y promociones son ejemplos cargados en memoria desde el servicio `DatosEjemploService`.

## Ejecucion

```bash
mvn spring-boot:run
```

Luego abrir:

```text
http://localhost:8080
```

En Visual Studio Code puedes abrir la carpeta del proyecto y ejecutar el comando anterior desde la terminal integrada.

Si Maven no esta instalado en el PATH, usa el Maven incluido con IntelliJ:

```powershell
& "C:\Program Files\JetBrains\IntelliJ IDEA 2026.1\plugins\maven\lib\maven3\bin\mvn.cmd" spring-boot:run
```

## Usuarios de prueba

| Tipo | Usuario | Contrasena | Acceso |
| --- | --- | --- | --- |
| Cliente | `Cliente` | `cliente123` | Inicio, Publicidad, Contacto y Salir |
| Administrador | `UsuarioAdmin` | `admin123` | Todas las paginas del sistema |

## Interfaces estaticas

| Pagina | Descripcion | Ruta |
| --- | --- | --- |
| Pagina Login | Ingreso de usuarios al sistema. | `/login` |
| Pagina Main principal | Inicio con resumen de vuelos disponibles. | `/main` |
| Pagina Contacto | Formulario para consultas comerciales. | `/contacto` |
| Pagina Gestion | Menu central de administracion. | `/gestion` |
| Pagina Publicidad | Ofertas y promociones de vuelos. | `/publicidad` |

## Interfaces dinamicas

| Pagina | Descripcion | Ruta |
| --- | --- | --- |
| CRUD de creacion de producto/evento | Gestion de vuelos vendidos como pasajes aereos. | `/gestion/vuelos` |
| CRUD de categoria de producto/evento | Gestion de categorias de tarifa o cabina. | `/gestion/categorias` |
| CRUD de usuarios | Administracion de operadores del sistema. | `/gestion/usuarios` |
| Metricas | Interfaz reservada; sin implementacion funcional en esta entrega. | `/gestion/metricas` |
| Adicional 1 | Reservas de pasajes: registra ventas o separaciones por cliente y vuelo. | `/gestion/reservas` |
| Adicional 2 | Clientes/pasajeros: mantiene los datos de compradores y viajeros. | `/gestion/clientes` |
| Adicional 3 | Promociones: administra ofertas publicitarias visibles al publico. | `/gestion/promociones` |
