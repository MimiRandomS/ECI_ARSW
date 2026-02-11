### Escuela Colombiana de Ingeniería
### Arquitecturas de Software - ARSW


## Equipo
- [Sergio Andrey Silva Rodriguez](www.github.com/OneCode182)
- [Geronimo Martinez Nuñez](https://github.com/MimiRandomS)

## Escalamiento en Azure con Maquinas Virtuales, Sacale Sets y Service Plans

### Dependencias
* Cree una cuenta gratuita dentro de Azure. Para hacerlo puede guiarse de esta [documentación](https://azure.microsoft.com/es-es/free/students/). Al hacerlo usted contará con $100 USD para gastar durante 12 meses.
Antes de iniciar con el laboratorio, revise la siguiente documentación sobre las [Azure Functions](https://www.c-sharpcorner.com/article/an-overview-of-azure-functions/)

### Parte 0 - Entendiendo el escenario de calidad

Adjunto a este laboratorio usted podrá encontrar una aplicación totalmente desarrollada que tiene como objetivo calcular el enésimo valor de la secuencia de Fibonnaci.

**Escalabilidad**
Cuando un conjunto de usuarios consulta un enésimo número (superior a 1000000) de la secuencia de Fibonacci de forma concurrente y el sistema se encuentra bajo condiciones normales de operación, todas las peticiones deben ser respondidas y el consumo de CPU del sistema no puede superar el 70%.

### Escalabilidad Serverless (Functions)

1. Cree una Function App tal cual como se muestra en las  imagenes.

![](images/part3/part3-function-config.png)

![](images/part3/part3-function-configii.png)

2. Instale la extensión de **Azure Functions** para Visual Studio Code.

![](images/part3/part3-install-extension.png)

3. Despliegue la Function de Fibonacci a Azure usando Visual Studio Code. La primera vez que lo haga se le va a pedir autenticarse, siga las instrucciones.

![](images/part3/part3-deploy-function-1.png)

![](images/part3/part3-deploy-function-2.png)


Debido a que el proyecto tiene una versión predecada o desactualizada del `host.json` toca cambiar la versión a la mínima aceptable por azure actualmente que es la `v4.*`:
```js
extensionBundle.version = "[4.*, 5.0.0)"
```



4. Dirijase al portal de Azure y pruebe la function.

![](images/part3/part3-test-function.png)


> [!NOTE]
> **Prueba:**
> ![img](images/first-proove.png)

5. Modifique la coleción de POSTMAN con NEWMAN de tal forma que pueda enviar 10 peticiones concurrentes. Verifique los resultados y presente un informe.

Se instala `newman` via `npm` desde windows:
```cmd
npm install -g newman
```

Ahora, se ejecuta luego de haber creado los respectivos `environment.json` y `collection.json` en `./postman`:
```cmd
cd postman
newman run collection -e environment -n 10
```

![img](images/newman.png)


6. Cree una nueva Function que resuleva el problema de Fibonacci pero esta vez utilice un enfoque recursivo con memoization. Pruebe la función varias veces, después no haga nada por al menos 5 minutos. Pruebe la función de nuevo con los valores anteriores. ¿Cuál es el comportamiento?.

Se creo como `./FunctionProject/FibRecursive/`

![img](images/recursive.png)


**Preguntas**

- **¿Qué es un Azure Function?**
	Es un servicio serverless de Azure para ejecutar pequeñas unidades de código desencadenadas por eventos (HTTP, colas, timers). Justificación: facilita ejecutar lógica puntual sin gestionar servidores y escala según demanda.

- **¿Qué es serverless?**
	Modelo donde el proveedor gestiona la infraestructura; el desarrollador solo despliega funciones. Justificación: reduce operación y cobra por uso; límite: menor control (p. ej. cold starts).

- **¿Qué es el runtime y qué implica elegirlo al crear el Function App?**
	El runtime es el entorno (p. ej. Node.js, .NET, Python) que ejecuta la función. Implica compatibilidad de bibliotecas, comportamiento del host y herramientas; cambiarlo suele requerir refactorizar código.

- **¿Por qué es necesario crear un Storage Account junto al Function App?**
	Azure Functions usa Storage para metadatos del host, coordinar escalado y soportar triggers/bindings (blobs, queues). Sin él la Function no puede operar correctamente en la mayoría de planes.

- **¿Cuáles son los tipos de planes y sus diferencias (ventajas/desventajas)?**
	- *Consumption*: pago por ejecución (GB-s). Ventaja: económico y escala automático. Desventaja: cold starts y límites de duración.  
	- *Premium*: instancias pre-calientes, menos cold starts, VNET y ejecuciones más largas. Ventaja: mejor latencia; desventaja: mayor coste.  
	- *Dedicated/App Service*: instancias dedicadas, control total. Ventaja: estabilidad para cargas constantes; desventaja: coste fijo y gestión de escalado.

- **¿Por qué la memoization puede fallar?**
	Porque en serverless la memoria es efímera y no compartida entre instancias (cache local se pierde en cold starts o no está disponible en otras instancias). Otros problemas: claves incorrectas, crecimiento no controlado y condiciones de carrera.

- **¿Cómo funciona la facturación de las Function App?**
	Depende del plan: en *Consumption* se factura por ejecuciones y GB-segundo; en *Premium* se paga por capacidad (instancias) y puede incluir ejecución; en *Dedicated* se paga por el App Service Plan (instancia por tiempo). Además se cobran recursos asociados (Storage, egress, Application Insights).

- **Informe (qué incluir mínimo)**
	Objetivo, entorno (URL, plan, runtime), metodología (Newman command y payload), resultados (Newman JSON + resumen: total/passed/failed, tiempos), monitoreo (CPU durante prueba) y conclusiones/recomendaciones.
