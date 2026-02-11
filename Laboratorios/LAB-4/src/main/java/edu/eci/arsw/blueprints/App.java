package edu.eci.arsw.blueprints;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.services.BlueprintsServices;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.Set;

public class App {
    public static void main(String[] args) throws Exception {

        ApplicationContext ac = new ClassPathXmlApplicationContext("applicationContext.xml");
        BlueprintsServices bps = ac.getBean(BlueprintsServices.class);

        // Crear blueprints con puntos para probar los filtros

        // Blueprint con puntos redundantes consecutivos
        Blueprint bp1 = new Blueprint("alice", "house",
                new Point[]{
                        new Point(0, 0),
                        new Point(0, 0),    // Redundante
                        new Point(10, 10),
                        new Point(10, 10),  // Redundante
                        new Point(20, 20)
                });

        // Blueprint para probar submuestreo
        Blueprint bp2 = new Blueprint("alice", "car",
                new Point[]{
                        new Point(1, 1),    // Se mantiene (pos 0)
                        new Point(2, 2),    // Se elimina (pos 1)
                        new Point(3, 3),    // Se mantiene (pos 2)
                        new Point(4, 4),    // Se elimina (pos 3)
                        new Point(5, 5),    // Se mantiene (pos 4)
                        new Point(6, 6)     // Se elimina (pos 5)
                });

        Blueprint bp3 = new Blueprint("bob", "tree",
                new Point[]{new Point(5, 5), new Point(15, 15)});

        bps.addNewBlueprint(bp1);
        bps.addNewBlueprint(bp2);
        bps.addNewBlueprint(bp3);

        System.out.println("=== DEMOSTRACIÓN DE FILTROS ===\n");

        System.out.println("Blueprint original 'house' (con redundancias):");
        System.out.println("Puntos: (0,0), (0,0), (10,10), (10,10), (20,20)");

        System.out.println("\nBlueprint filtrado 'house':");
        Blueprint filteredHouse = bps.getBlueprint("alice", "house");
        System.out.print("Puntos filtrados: ");
        for (int i = 0; i < filteredHouse.getPoints().size(); i++) {
            Point p = filteredHouse.getPoints().get(i);
            System.out.print("(" + p.getX() + "," + p.getY() + ")");
            if (i < filteredHouse.getPoints().size() - 1) System.out.print(", ");
        }
        System.out.println();

        System.out.println("\n");

        System.out.println("\nBlueprint original 'car' (para submuestreo):");
        System.out.println("Puntos: (1,1), (2,2), (3,3), (4,4), (5,5), (6,6)");

        System.out.println("\nBlueprint filtrado 'car':");
        Blueprint filteredCar = bps.getBlueprint("alice", "car");
        System.out.print("Puntos filtrados: ");
        for (int i = 0; i < filteredCar.getPoints().size(); i++) {
            Point p = filteredCar.getPoints().get(i);
            System.out.print("(" + p.getX() + "," + p.getY() + ")");
            if (i < filteredCar.getPoints().size() - 1) System.out.print(", ");
        }
        System.out.println();

        System.out.println("\n");

        System.out.println("\nPlanos de Alice (filtrados):");
        Set<Blueprint> aliceBps = bps.getBlueprintsByAuthor("alice");
        for (Blueprint bp : aliceBps) {
            System.out.println(bp.getName() + " - Puntos: " + bp.getPoints().size());
        }

        System.out.println("\nTodos los planos (filtrados):");
        bps.getAllBlueprints().forEach(bp ->
                System.out.println(bp.getAuthor() + "." + bp.getName() +
                        " - Puntos: " + bp.getPoints().size()));

        System.out.println("\n=== INSTRUCCIONES ===");
        System.out.println("Para cambiar el filtro:");
        System.out.println("1. Redundancias: @Qualifier(\"redundancyFilter\") en BlueprintsServices");
        System.out.println("2. Submuestreo: @Qualifier(\"subsamplingFilter\") en BlueprintsServices");
        System.out.println("   y agregar @Component(\"subsamplingFilter\") en SubsamplingBlueprintFilter");
    }
}