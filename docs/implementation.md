Puesta en marcha de Hotel Manager - md salvador para que codex lo cocine
Guía para preparar el entorno local de desarrollo en Windows y ejecutar el proyecto por primera vez.

1. Requisitos
Instalar o comprobar que estén disponibles:
- JDK 17 o superior. El proyecto compila apuntando a Java 17.
- Apache Maven 3.9 o superior.
- MySQL Server 8.0.16 o superior.
- MySQL Workbench

Comprobar Maven
mvn -version
Debe mostrar la versión de Maven y la versión de Java que está utilizando.

Instalar Maven si no está disponible
1. Descargar Apache Maven desde: https://maven.apache.org/download.cgi
2. Descargar el archivo binario (Binary zip archive).
3. Extraerlo, por ejemplo, en C:\Program Files\Apache\apache-maven-3.9.x.
4. Crear la variable de entorno del sistema MAVEN_HOME con la ruta de esa carpeta.
5. Agregar %MAVEN_HOME%\bin a la variable Path.
6. Cerrar y volver a abrir PowerShell o VS Code.
7. Ejecutar mvn -version para verificar la instalación.
No es necesario descargar manualmente las dependencias Java: Maven las obtiene a partir de pom.xml.

2. Descargar el proyecto (ya lo tenes)

3. Configurar MySQL 
Asegurarse de que el servicio de MySQL Server esté iniciado. La configuración local de cada integrante puede usar su propio usuario y contraseña.

En la raíz del proyecto, donde está pom.xml:
1. Copiar .env.example.
2. Pegar la copia con el nombre .env.
3. Editar los valores de acuerdo con la instalación local de MySQL.
Ejemplo:
HOTEL_DB_URL=jdbc:mysql://localhost:3306/hotel_manager?serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
HOTEL_DB_USER=root
HOTEL_DB_PASSWORD="tu_contraseña_local"
Usar las credenciales propias de MySQL. Si la contraseña contiene caracteres especiales, mantenerla entre comillas dobles.

4. Importar la base de datos (te lo paso por ds)

importar el archivo completo
Se entrega el archivo hotel_manager_import.sql, que contiene el esquema y los datos iniciales de prueba.

En MySQL Workbench:
1. Abrir la conexión local de MySQL.
2. Ir a File → Open SQL Script y seleccionar hotel_manager_import.sql.
3. Ejecutar el script con el botón del rayo.
4. Esperar a que finalice sin errores.
El script crea la base hotel_manager, sus seis tablas y los datos de ejemplo.

Importante: ejecutar el import una sola vez sobre una base vacía. El esquema usa CREATE TABLE IF NOT EXISTS, pero los INSERT de prueba no son idempotentes y pueden fallar si ya existen esos registros.


5. Compilar y ejecutar
Desde la carpeta raíz del proyecto:

Ejecutar los tests:
mvn clean test
Compilar:
mvn clean compile
Iniciar la aplicación Swing:
mvn exec:java
Debe abrirse la ventana Hotel Manager.

La pantalla inicial y la navegación pueden probarse aunque todavía haya módulos que sean placeholders. La conexión JDBC se configura para cada equipo mediante .env.
67