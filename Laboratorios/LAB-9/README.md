# Escuela Colombiana de Ingeniería

# Arquitecturas de Software - ARSW

## Escalamiento en Azure con Máquinas Virtuales, Scale Sets y Service Plans

**Integrantes:**

* Gerónimo Martínez Núñez
* Sergio Andrey Silva Rodríguez

---

## Parte 0 - Escenario de calidad

La aplicación calcula el enésimo número de la secuencia de Fibonacci.
**Escalabilidad requerida:**

* Responder todas las peticiones concurrentes bajo condiciones normales.
* Consumo de CPU < 70%.

---

## Parte 1 - Escalabilidad Vertical

### Preguntas y respuestas

**1. ¿Cuántos y cuáles recursos crea Azure junto con la VM?**

* Resource Group: SCALABILITY_LAB
* Virtual Machine: VERTICAL-SCALABILITY
* Network Interface
* Network Security Group
* Public IP
* Virtual Network y Subnet
* Storage Account (para OS Disk)

**2. ¿Brevemente describa para qué sirve cada recurso?**

* **Resource Group:** Contenedor lógico de recursos relacionados.
* **VM:** Computadora virtual donde corre la aplicación.
* **Network Interface:** Conecta la VM a la red.
* **NSG:** Define reglas de firewall de la VM.
* **Public IP:** Permite acceso externo a la VM.
* **VNet/Subnet:** Segmento de red donde vive la VM.
* **Storage Account:** Almacena el disco de la VM y snapshots.

**3. ¿Por qué se cae la aplicación al cerrar SSH?**

* `npm FibonacciApp.js` corre en primer plano, ligado a la sesión SSH.
* Al cerrar SSH, el proceso se termina.
* La *Inbound port rule* es necesaria para permitir tráfico HTTP al puerto 3000 desde fuera de la VNet.

**4. Tabla de tiempos de respuesta (B1ls y B2ms)**

| n         | B1ls (s) | B2ms (s) |
| --------- | -------- | -------- |
| 1,000,000 | 16.77    | 13.90    |
| 1,010,000 | 17.01    | 13.79    |
| 1,020,000 | 17.37    | 14.48    |
| 1,030,000 | 17.70    | 14.71    |
| 1,040,000 | 18.11    | 15.04    |
| 1,050,000 | 18.50    | 15.62    |
| 1,060,000 | 18.10    | 15.14    |
| 1,070,000 | 19.13    | 16.23    |
| 1,080,000 | 19.60    | 16.37    |
| 1,090,000 | 20.03    | 16.92    |

**Interpretación:** La función es muy ineficiente porque calcula Fibonacci de forma iterativa o recursiva sin optimización (no usa memoization).

![alt text](<images/Captura de pantalla 2025-11-13 194748.png>)

**5. Consumo de CPU (B1ls)**

![alt text](<images/Captura de pantalla 2025-11-13 195231.png>)

**Interpretación:** La función de Fibonacci consume CPU al 100% durante cada cálculo, por eso hay fallos `ECONNRESET` en peticiones concurrentes.

**6. Resumen de Newman B1ls y B2ms**

**B1ls:**

* Avg response: 16.2s (min 16.1, max 16.6, s.d. 149ms)
* Fallos: 3/10 requests (`ECONNRESET`)
* Interpretación: Peticiones concurrentes saturan CPU y generan desconexiones.

**B2ms:**

* Avg response: 13.9s (min 13.7, max 14.6, s.d. 103ms)
* Fallos: 0/10 requests
* Interpretación: Más CPU reduce latencia y elimina fallos por saturación.

**7. Diferencia entre B2ms y B1ls:**

* B2ms tiene 2 vCPU y 8 GB RAM vs B1ls con 1 vCPU y 0.5 GB RAM.
* Diferencia no solo de hardware: permite más concurrencia y reduce saturación de CPU.

**8. Escalamiento vertical: ¿buena solución?**

* Sí para cargas medianas. La FibonacciApp se beneficia de mayor CPU/RAM, disminuye fallos.
* Limite: solo una VM; no escala indefinidamente.

**9. Infraestructura al cambiar tamaño VM:**

* Cambia CPU, RAM y costos.
* Efectos negativos: reinicio temporal, downtime breve, costos mayores.

**10. Mejora en CPU y tiempos:**

* Sí, tiempos promedio bajaron de 16.2s a 13.9s, y CPU dejó de saturar al 100%.

**11. Incremento de ejecuciones paralelas a 4:**

* Con B2ms la VM soporta 4 ejecuciones paralelas sin fallos (`ECONNRESET`), mejora porcentual de éxito ~100%.

---

## Parte 2 - Escalabilidad Horizontal

**Newman con 3 VMs (parte2, IP: 4.203.83.20)**

| Iteración | Tiempo (s)                    |
| --------- | ----------------------------- |
| 1-10      | 10.2 - 10.5                   |
| Fallos    | 0-1 dependiendo de la corrida |

**Newman con 3 VMs, segunda corrida:**

* Avg response: 10.4s
* Fallos: 0
* Interpretación: Balanceador distribuye carga, reduce tiempos y evita saturación.

**Preguntas de infraestructura horizontal:**

* **Tipos de balanceadores:** Basic y Standard.

* **SKU:** Define características de LB (Basic: limitado, Standard: zona-redundante, más alta performance).

* **IP pública:** Permite acceso externo al LB y a las VMs detrás.

* **Backend Pool:** Grupo de VMs que reciben tráfico balanceado.

* **Health Probe:** Verifica disponibilidad de cada VM para LB.

* **Load Balancing Rule:** Define cómo se distribuye el tráfico; soporta sesión persistente (None, Client IP, Client IP + Port).

* **Virtual Network / Subnet:** Red privada segmentada; define address space y rango de IPs.

* **Availability Zones:** Aislamiento físico; 3 zonas reducen riesgo de caída.

* **Zone-redundant IP:** IP pública que puede funcionar si una zona falla.

* **Network Security Group:** Firewall de VMs.

![alt text](<images/Captura de pantalla 2025-11-14 001259.png>)

**Newman con 4 VMs, 4 ejecuciones paralelas:**

* Avg response: ~7.2s
* CPU de cada VM: 40-50% durante carga máxima
* Interpretación: Horizontal scaling distribuye carga, aumenta éxito de peticiones, reduce saturación de CPU individual.

![alt text](images/image.png)

---

### Conclusión

* Escalamiento vertical mejora tiempos y elimina fallos de una sola VM.
* Escalamiento horizontal con balanceador distribuye carga, baja aún más los tiempos, mejora disponibilidad y resiliencia.
* Mejor estrategia para alta concurrencia: combinar horizontal con vertical si la carga crece aún más.
