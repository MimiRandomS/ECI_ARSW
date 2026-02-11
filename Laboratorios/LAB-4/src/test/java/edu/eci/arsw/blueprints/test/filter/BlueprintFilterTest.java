package edu.eci.arsw.blueprints.test.filter;

import edu.eci.arsw.blueprints.filter.impl.RedundancyFilter;
import edu.eci.arsw.blueprints.filter.impl.SubsamplingFilter;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests para los filtros de blueprints
 */
public class BlueprintFilterTest {

    @Test
    public void testRedundancyFilterRemovesDuplicateConsecutivePoints() {
        RedundancyFilter filter = new RedundancyFilter();

        // Crear blueprint con puntos redundantes consecutivos
        Point[] points = new Point[]{
                new Point(0, 0),    // Punto 1
                new Point(0, 0),    // Punto 2 (redundante con 1)
                new Point(10, 10),  // Punto 3
                new Point(10, 10),  // Punto 4 (redundante con 3)
                new Point(10, 10),  // Punto 5 (redundante con 4)
                new Point(20, 20)   // Punto 6
        };

        Blueprint blueprint = new Blueprint("test", "redundant", points);
        Blueprint filtered = filter.filter(blueprint);

        // Debe quedar con solo 3 puntos únicos: (0,0), (10,10), (20,20)
        assertEquals("El filtro de redundancia debería dejar 3 puntos únicos",
                3, filtered.getPoints().size());

        assertEquals("Primer punto debe ser (0,0)",
                0, filtered.getPoints().get(0).getX());
        assertEquals("Primer punto debe ser (0,0)",
                0, filtered.getPoints().get(0).getY());

        assertEquals("Segundo punto debe ser (10,10)",
                10, filtered.getPoints().get(1).getX());
        assertEquals("Segundo punto debe ser (10,10)",
                10, filtered.getPoints().get(1).getY());

        assertEquals("Tercer punto debe ser (20,20)",
                20, filtered.getPoints().get(2).getX());
        assertEquals("Tercer punto debe ser (20,20)",
                20, filtered.getPoints().get(2).getY());
    }

    @Test
    public void testRedundancyFilterWithNoRedundancy() {
        RedundancyFilter filter = new RedundancyFilter();

        Point[] points = new Point[]{
                new Point(0, 0),
                new Point(10, 10),
                new Point(20, 20)
        };

        Blueprint blueprint = new Blueprint("test", "noredundant", points);
        Blueprint filtered = filter.filter(blueprint);

        // No debe cambiar nada
        assertEquals("Sin redundancias, el número de puntos debe mantenerse",
                3, filtered.getPoints().size());

        // Verificar que los puntos son los mismos
        assertEquals(0, filtered.getPoints().get(0).getX());
        assertEquals(0, filtered.getPoints().get(0).getY());
        assertEquals(10, filtered.getPoints().get(1).getX());
        assertEquals(10, filtered.getPoints().get(1).getY());
        assertEquals(20, filtered.getPoints().get(2).getX());
        assertEquals(20, filtered.getPoints().get(2).getY());
    }

    @Test
    public void testRedundancyFilterWithEmptyBlueprint() {
        RedundancyFilter filter = new RedundancyFilter();

        Blueprint blueprint = new Blueprint("test", "empty");
        Blueprint filtered = filter.filter(blueprint);

        assertEquals("Blueprint vacío debe mantenerse vacío",
                0, filtered.getPoints().size());
    }

    @Test
    public void testRedundancyFilterWithSinglePoint() {
        RedundancyFilter filter = new RedundancyFilter();

        Point[] points = new Point[]{new Point(5, 5)};
        Blueprint blueprint = new Blueprint("test", "single", points);
        Blueprint filtered = filter.filter(blueprint);

        assertEquals("Blueprint con un solo punto debe mantener ese punto",
                1, filtered.getPoints().size());
        assertEquals(5, filtered.getPoints().get(0).getX());
        assertEquals(5, filtered.getPoints().get(0).getY());
    }

    @Test
    public void testRedundancyFilterMaintainsNonConsecutiveDuplicates() {
        RedundancyFilter filter = new RedundancyFilter();

        Point[] points = new Point[]{
                new Point(0, 0),    // Punto 1
                new Point(10, 10),  // Punto 2
                new Point(0, 0),    // Punto 3 (igual al 1, pero no consecutivo)
                new Point(20, 20)   // Punto 4
        };

        Blueprint blueprint = new Blueprint("test", "nonconsecutive", points);
        Blueprint filtered = filter.filter(blueprint);

        // Debe mantener todos los puntos porque ninguno es consecutivamente redundante
        assertEquals("Puntos duplicados no consecutivos deben mantenerse",
                4, filtered.getPoints().size());
    }
}