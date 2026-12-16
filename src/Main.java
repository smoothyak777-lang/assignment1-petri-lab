public class Main {
    public static void main(String[] args) {
        Microbe invalid = new Microbe("", "E.coli", 500, -3);
        System.out.println("Invalid input -> " + invalid);

        PetriDish dish = new PetriDish("Dish A", 12); 
        dish.add(new Microbe("Shyngys", "E.coli", 70, 1.0));
        dish.add(new Microbe("Aigerim", "E.coli", 60, 1.5));
        dish.add(new Microbe("Bakter", "Bacillus", 80, 2.0));
        dish.add(new Microbe("Tiny", "Bacillus", 55, 0.5));
        dish.add(new Microbe("Titan", "Lactobacillus", 45, 5.0));
        dish.add(invalid);

        System.out.println();
        dish.printReport();

        for (int t = 1; t <= 8; t++) {
            System.out.println();
            if (t == 1) {
                dish.feedAll(25);
                System.out.println("Fed all microbes with 25 food.");
            }
            int born = dish.tick();
            System.out.println("New daughters added: " + born);
            dish.printReport();

            if (t == 6) {
                int removed = dish.removeDead();
                System.out.println("Removed dead microbes: " + removed);
            }
        }

        System.out.println();
        System.out.println(dish);
        System.out.println("Strongest: " + dish.strongest());
        System.out.printf("Average energy: %.1f%n", dish.averageEnergy());
    }
}
