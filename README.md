# Comparativa de Paradigmas 


## Arquitectura del Proyecto

El sistema tiene una arquitectura desacoplada de 4 capas, las cuales son:

*   Capa de Persistencia: Entidad JPA HardwareEntity mapped a la 
    tabla espe_tech_hardware y su respectiva interfaz HardwareRepository.
*   Capa de Negocio (Service): Interfaces y clases de servicio (HardwareService, HardwareServiceImpl) 
    que implementan los algoritmos de ambos enfoques, optimizados con Hibernate JDBC Batching para poblar
    los datos al iniciar.
*   Capa Web (Controller): Controlador REST HardwareController que expone el endpoint
    /espe-plus/api/hardware/inventario/comparativa.
*   Capa de AI (LangChain4j): Servicio declarativo ESPEPlusAIService que utiliza prompts 
    para generar resúmenes analíticos del inventario.


## Configuración 

El proyecto utiliza Spring Boot Docker Compose para orquestar y levantar automáticamente 
los contenedores de Docker al iniciar la aplicación.


### Usuarios y Puertos de Base de Datos
El contenedor de PostgreSQL mapea el puerto 5433.
Se inicializa con las credenciales que utilizamos durante clase, las cuales son:
*   Usuario: paulo
*   Contraseña: espe.123
*   Base de datos: espe_tech_db
*   Puerto de conexión: 5433



## 3. Pruebas del Endpoint

Se configuro dos perfiles el primero para Desarrollo (dev) y el segundo para Producción (prod):

*   Perfil de Desarrollo:
    *   Puerto: 8080
    *   Endpoint: http://localhost:8080/espe-plus/api/hardware/inventario/comparativa
*   Perfil de Producción
    *   Puerto: 8090
    *   Endpoint: http://localhost:8090/espe-plus/api/hardware/inventario/comparativa

    

## Análisis Comparativo de Paradigmas

Para el analisis se tomó en cuenta
* Filtrar los 10,000 registros por fecha y estado (ACTIVO).
* Agrupar por categoría por ejemplo laptop pc o servidor
* Calcular la sumatoria y el promedio de precio.
* Encontrar el equipo más caro de cada categoría.

A continuación se se observa  los criterios técnicos tomados en cuenta en este taller:

### A. Volumen Sintáctico y Líneas de Código 
*   Paradigma Imperativo : Requiere inicializaciones explícitas de mapas, estructuras iterativas manuales 
    usando el for, condicionales anidados con el if y else, comprobaciones de existencia de llaves en mapas 
    acumulaciones manuales de sumatorias y conteos, y un ciclo secundario para calcular los promedios.
*   Paradigma Funcional: Realiza todo el procesamiento en un único flujo sintáctico continuo.
    El uso de filter(), collect(groupingBy()) y operaciones de agregación del API de Streams 
    permite eliminandor las variables auxiliares y de estado transitorio.

### B. Facil de entender y ver
*   Paradigma Imperativo: Se enfoca en el "cómo"resolver el problema. 
    El desarrollador debe controlar manualmente el estado transitorio y la mutabilidad del mapa y sus DTOs. 
    esto dificulta la comprensión del propósito del algoritmo a simple vista.
*   Paradigma Funcional: Se enfoca en el "qué" resolver de forma declarativa. 
    El código se lee de forma fluida y autodocumentada por ejemplo "toma los equipos, filtra los activos comprados en 
    los últimos 5 años, agrúpalos por categoría y para cada lista calcula su tamaño, su suma, su promedio y 
    su elemento máximo. La intención del negocio se separa completamente del control de flujo de bajo nivel.

### C. Facilidad de Mantenimiento y Extensibilidad
*   Paradigma Imperativo: Es propenso a errores humanos comunes como cambio en los  datos, 
    errores de índice, referencias nulas o fallas en el cálculo al cambiar de categoría. 
    
*   Paradigma Funcional: Es extensible gracias al islamiento de operaciones y la inmutabilidad 
    inherente. Modificar el comportamiento es tan directo como añadir un operador .filter(...) 
    facilitando la creación de pruebas ya que esto no afectaria al resto.

### D. Rendimiento 
*   Imperativo: Suele tener tiempos de ejecución ligeramente inferiores 
    debido a la ausencia de asignación de objetos envolventes como lo son los Wrappers, tambi'en
    por la ausencia de llamadas a lambdas y operaciones directas sobre memoria física.

*   Funcional: Introduce una pequeña sobrecarga por la creación del stream y la 
    abstracción funcional de colecciones. Pero ya en las colecciones muy grandes es posible alternar 
    el stream por el parallelStream y de eta forma es posible aprovechar los procesadores  de mejor manera, 
    lo que resulta en algo mas complejo al momento de implementar si usamos el paradigma imperativo.



## 5. Conclusión

*   Como podemos observar cada paradigma tiene su parte buena y su parte no tan buena, por lo que ninguno de los 
    paradigmas es mejor que el otro, sin embargo, si se puede decir que cada uno es excelente cuando se usa de 
    manera correcta, por ejemplo, el paradigma funcional es util cuando necesitamos mantenibilidad y legibilidad,
    ya que se omite el código redundante, por otro lado, el paradigma imperativo es bueno en escenarios críticos
    de optimización de memoria y buen rendimiento en hilos individuales.
*   El uso de LangChain4j ayuda de gran medida a delegar los resúmenes a un modelo de lenguaje, lo cual
    permite alimentar los datos que ya están filtrados, y ayuda a transformar todas las métricas en 
    algo más entendible para la persona que lo lee.
