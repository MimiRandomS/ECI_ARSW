## ARSW - Arquitecturas de Software | Escuela Colombiana de Ingeniería - Laboratorio No.4 Componentes y conectores 

**Integrantes (Grupo 1)**
  - Sergio Andrey Silva Rodríguez
  - Gerónimo Martínez Núñez


___



El ejercicio se debe traer terminado para el siguiente laboratorio (Parte II).

#### Middleware- gestión de planos.


## Antes de hacer este ejercicio, realice [el ejercicio introductorio al manejo de Spring y la configuración basada en anotaciones](https://github.com/ARSW-ECI/Spring_LightweightCont_Annotation-DI_Example).

En este ejercicio se va a construír un modelo de clases para la capa lógica de una aplicación que permita gestionar planos arquitectónicos de una prestigiosa compañia de diseño. 

![](img/ClassDiagram1.png)

* **1. Configure la aplicación para que funcione bajo un esquema de inyección de dependencias, tal como se muestra en el diagrama anterior.**


	Lo anterior requiere:

	* Agregar las dependencias de Spring.
	* Agregar la configuración de Spring.
	* Configurar la aplicación -mediante anotaciones- para que el esquema de persistencia sea inyectado al momento de ser creado el bean 'BlueprintServices'.



**Implementado:** La aplicación está configurada para funcionar bajo un esquema de inyección de dependencias usando Spring.

**Detalles técnicos:**
- Dependencias de Spring agregadas en `pom.xml`
- Configuración de Spring en `applicationContext.xml` con component-scan
- `BlueprintsServices` marcado con `@Service`
- `InMemoryBlueprintPersistence` marcado con `@Repository`
- Inyección automática con `@Autowired` entre capas

**Archivos involucrados:**
- `pom.xml`
- `src/main/resources/applicationContext.xml`
- `src/main/java/edu/eci/arsw/blueprints/services/BlueprintsServices.java`
- `src/main/java/edu/eci/arsw/blueprints/persistence/impl/InMemoryBlueprintPersistence.java`

---

* **2. Complete los operaciones getBluePrint() y getBlueprintsByAuthor(). Implemente todo lo requerido de las capas inferiores (por ahora, el esquema de persistencia disponible 'InMemoryBlueprintPersistence') agregando las pruebas correspondientes en 'InMemoryPersistenceTest'.**


**Implementado:** Métodos `getBluePrint()` y `getBlueprintsByAuthor()` completamente funcionales.

**Funcionalidades:**
- `getBlueprint(author, name)`: Retorna un plano específico por autor y nombre
- `getBlueprintsByAuthor(author)`: Retorna todos los planos de un autor específico
- `getAllBlueprints()`: Retorna todos los planos almacenados
- `saveBlueprint(blueprint)`: Guarda un nuevo plano (evita duplicados)

**Manejo de excepciones:**
- `BlueprintNotFoundException`: Cuando no se encuentra un plano o autor
- `BlueprintPersistenceException`: Cuando se intenta guardar un plano duplicado

**Tests implementados:**
- `InMemoryPersistenceTest.java` con casos de prueba completos


---

* **3. Haga un programa en el que cree (mediante Spring) una instancia de BlueprintServices, y rectifique la funcionalidad del mismo: registrar planos, consultar planos, registrar planos específicos, etc.**

**Implementado:** Aplicación de consola que demuestra todas las funcionalidades.

**Archivo:** `src/main/java/edu/eci/arsw/blueprints/App.java`

**Funcionalidades demostradas:**
- Creación de instancia de `BlueprintsServices` mediante Spring
- Registro de múltiples planos
- Consulta de planos por autor
- Consulta de plano específico
- Listado de todos los planos
- Demostración de filtros aplicados

---

* **4. Se quiere que las operaciones de consulta de planos realicen un proceso de filtrado, antes de retornar los planos consultados. Dichos filtros lo que buscan es reducir el tamaño de los planos, removiendo datos redundantes o simplemente submuestrando, antes de retornarlos. Ajuste la aplicación (agregando las abstracciones e implementaciones que considere) para que a la clase BlueprintServices se le inyecte uno de dos posibles 'filtros' (o eventuales futuros filtros). No se contempla el uso de más de uno a la vez:**

#### Archivos

```
Package: filter
├─ BlueprintFilter.java
├─ impl/
│  ├─ RedundancyFilter.java
│  └─ SubsamplingFilter.java
```


* **(A) Filtrado de redundancias: suprime del plano los puntos consecutivos que sean repetidos.**
* **(B) Filtrado de submuestreo: suprime 1 de cada 2 puntos del plano, de manera intercalada.**

#### Filtros disponibles:

**A) Filtro de redundancias (`RedundancyBlueprintFilter`):**
- Remueve puntos consecutivos idénticos
- Ejemplo: `[(0,0), (0,0), (10,10), (10,10), (20,20)]` → `[(0,0), (10,10), (20,20)]`

**B) Filtro de submuestreo (`SubsamplingBlueprintFilter`):**
- Remueve 1 de cada 2 puntos de manera intercalada
- Mantiene puntos en posiciones pares (0, 2, 4, ...)
- Ejemplo: `[(1,1), (2,2), (3,3), (4,4), (5,5), (6,6)]` → `[(1,1), (3,3), (5,5)]`

#### Aplicación automática:
Los filtros se aplican automáticamente en **todas** las operaciones de consulta:
- `getBlueprint(author, name)`
- `getBlueprintsByAuthor(author)`
- `getAllBlueprints()`



---

* **5. Agrege las pruebas correspondientes a cada uno de estos filtros, y pruebe su funcionamiento en el programa de prueba, comprobando que sólo cambiando la posición de las anotaciones -sin cambiar nada más-, el programa retorne los planos filtrados de la manera (A) o de la manera (B)**

**Implementado:** Sistema de intercambio de filtros mediante anotaciones Spring.

#### Cómo cambiar filtros:

**Para usar el filtro de REDUNDANCIAS:**

1. En `RedundancyBlueprintFilter.java`:
```java
@Component("redundancyFilter") // DESCOMENTAR
public class RedundancyBlueprintFilter implements BlueprintFilter {
```

2. En `SubsamplingBlueprintFilter.java`:
```java
// @Component("subsamplingFilter") // COMENTAR
public class SubsamplingBlueprintFilter implements BlueprintFilter {
```

3. En `BlueprintsServices.java`:
```java
@Qualifier("redundancyFilter") // USAR
BlueprintFilter blueprintFilter;
```

Aplicar la misma logica para usar el otro filtro `subsamplingFilter`


## Test

En el paquete de pruebas `/test/java/.../test/`

`/filter/BlueprintFilterTest.java`
![](img/test-1.png)


`/persistence/impl/InMemoryPersistenceTest.java`
![](img/test-2.png)


