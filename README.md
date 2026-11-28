# Andes Fresh ERP · ERP Comercial y Logístico (v4.2)

Plataforma interna de **Andes Fresh S.A.C.** para la gestión de inventario agroexportable, pedidos corporativos,
personal y reportes, con una pasarela de integración B2B (REST JSON/XML) para clientes y operadores logísticos.

## Requisitos
- Java 17
- Maven 3.9+ (con acceso a Maven Central la primera vez)
- Puerto 8080 libre

## Ejecución
```bash
mvn spring-boot:run
```
Abrir http://localhost:8080 (redirige a `/inicio`, que exige iniciar sesión).
El entorno por defecto usa H2 en memoria: los datos maestros se recrean en cada arranque.

## Cuentas iniciales
| Usuario    | Contraseña  | Rol      |
|------------|-------------|----------|
| `admin`    | `Admin2026` | ADMIN    |
| `vendedor` | `Venta2026` | VENDEDOR |

Estas cuentas son de aprovisionamiento inicial: cámbielas antes de exponer el sistema a otros usuarios.
`/registro` crea usuarios con rol VENDEDOR (contraseña de 8 caracteres o más).

## Módulos
| Ruta | Acceso | Descripción |
|------|--------|-------------|
| `/login`, `/registro` | público | Inicio de sesión y alta de usuarios |
| `/inicio` | autenticado | Panel ejecutivo: KPIs, monitoreo de inventario y reposición, accesos directos |
| `/productos` | autenticado | Catálogo paginado (10 por página) con filtro instantáneo |
| `/productos/{id}` | autenticado | Ficha del producto |
| `/productos/nuevo`, `/productos/lote` | ADMIN | Alta individual y carga masiva |
| `POST /productos/{id}/reponer` | ADMIN | Registra un ingreso de mercadería (suma al stock) |
| `POST /productos/{id}/eliminar` | ADMIN | Eliminación |
| `/pedidos`, `/pedidos/nuevo` | autenticado | Pedidos corporativos (maestro-detalle) con filtro instantáneo |
| `/empleados` | autenticado | Directorio de personal con filtro instantáneo |
| `/empleados/nuevo`, `/empleados/editar/{id}` | ADMIN | Mantenimiento con validación |
| `/consultas/productos`, `/consultas/resumen` | autenticado | Consultas por marca/categoría y resumen valorizado |
| `/reportes/csv`, `/reportes/excel`, `/reportes/pdf` | autenticado | Inventario en CSV, Excel y PDF corporativo |
| `/reportes/empleados/excel` | autenticado | Planilla de personal en Excel |
| `/api-tester` | autenticado | Gateway B2B / API REST: prueba en vivo de los servicios REST |
| `/usuarios` | ADMIN | Administración de usuarios |

### Monitoreo de inventario
El panel principal resalta los productos con **menos de 60 unidades** (ámbar: reposición; rojo: crítico, menos de 30)
y permite a un administrador registrar la reposición directamente desde la alerta.

## Gateway B2B / API REST (pública)
| Método | Ruta | Respuesta |
|--------|------|-----------|
| GET | `/api/productos` | 200 JSON |
| GET | `/api/productos/xml` | 200 XML |
| GET | `/api/productos/{id}` | 200 / 404 |
| POST | `/api/productos` | 201 + cabecera `Location` (400 si los datos no son válidos) |
| PUT | `/api/productos/{id}` | 200 / 404 |
| DELETE | `/api/productos/{id}` | 204 / 404 |

```bash
# Sincronizar catálogo (JSON y XML)
curl http://localhost:8080/api/productos
curl http://localhost:8080/api/productos/xml

# Registrar un producto (201 + Location)
curl -i -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Lúcuma Pulpa 1kg","marca":"Valle Norte","categoria":"Frutas","precio":16.5,"cantidad":80}'
```
En PowerShell (Windows) use `curl.exe` con comillas dobles escapadas, o `Invoke-RestMethod`.

## Protección de datos personales (Ley N.° 29733)
- Login y registro exigen aceptar el tratamiento de datos personales; el registro lo valida también en el servidor.
- La Política de Privacidad (banco de datos, finalidad, BCrypt y derechos ARCO) se abre en un modal desde login, registro y el formulario de empleados.
- Menú de perfil (esquina superior derecha): **Cambiar de cuenta / rol** (`POST /logout?switch=true` → `/login?switch=true`) y **Cerrar sesión**.

## Base de datos
Consola H2 para soporte técnico en entornos de prueba: http://localhost:8080/h2-console

| Campo | Valor |
|-------|-------|
| JDBC URL | `jdbc:h2:mem:andesfresh` |
| Usuario | `sa` |
| Contraseña | (vacía) |

Deshabilite `spring.h2.console.enabled` y restrinja `/h2-console/**` en `SecurityConfig` antes de un despliegue productivo.

## Estructura
`com.andesfresh.portal` → `modelo`, `dto`, `repositorio`, `servicio`, `controlador`, `api`, `config`, `excepcion`.
Plantillas en `src/main/resources/templates` (layout en `fragments/layout.html`), JS/CSS en `static/`,
plantilla del PDF en `reportes/productos.jrxml`.

## Contacto corporativo
Andes Fresh S.A.C. · RUC 20608491523 · Av. Néstor Gambetta 4820, Callao – Lima, Perú · (01) 514-8920 · erp@andesfresh.com.pe
Soporte TI: mesa.ayuda@andesfresh.com.pe
