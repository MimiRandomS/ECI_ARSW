package edu.eci.arsw.collabpaint.controller;

import edu.eci.arsw.collabpaint.model.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class STOMPMessagesHandler {

    @Autowired
    private SimpMessagingTemplate msgt;

    // Mapa thread-safe para mantener los puntos de cada dibujo independiente
    private Map<String, List<Point>> drawingPointsMap = new ConcurrentHashMap<>();

    @MessageMapping("/newpoint.{drawingId}")
    public void handlePointEvent(Point point, @DestinationVariable String drawingId) throws Exception {
        System.out.println("Nuevo punto recibido en el servidor para dibujo " + drawingId + ": " + point);

        // Reenviar el punto a todos los clientes suscritos
        msgt.convertAndSend("/topic/newpoint." + drawingId, point);

        // Obtener o crear la lista de puntos para este dibujo específico
        List<Point> points = drawingPointsMap.computeIfAbsent(drawingId, k -> new ArrayList<>());

        // Sincronizar el acceso a la lista para evitar condiciones de carrera
        synchronized (points) {
            points.add(point);

            // Si se han acumulado 4 puntos, crear y enviar el polígono
            if (points.size() >= 4) {
                System.out.println("Enviando polígono para dibujo " + drawingId + " con " + points.size() + " puntos");

                // Crear copia de los puntos para enviar
                List<Point> polygonPoints = new ArrayList<>(points);

                // Enviar el polígono
                msgt.convertAndSend("/topic/newpolygon." + drawingId, polygonPoints);

                // Limpiar la lista para el siguiente polígono
                points.clear();
            }
        }
    }
}