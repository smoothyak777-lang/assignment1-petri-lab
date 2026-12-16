public class PetriTests {
    private static int passed = 0, failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) { passed++; System.out.println("PASS " + name); } 
        else           { failed++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] args) {
        // Normal cases (5)
        Microbe def = new Microbe("Bob", "E.coli");
        check("2-arg constructor sets defaults",
                def.getName().equals("Bob") && def.getSpecies().equals("E.coli")
                        && def.getEnergy() == 50 && def.getSize() == 1.0
                        && def.getGeneration() == 1 && def.isAlive());

        Microbe m1 = new Microbe("M1", "E.coli", 50, 1.0);
        Microbe m2 = new Microbe("M2", "E.coli", 50, 1.5);
        Microbe m3 = new Microbe("M3", "E.coli", 50, 2.0);
        check("metabolism matches ceil(size * 3)",
                m1.metabolism() == 3 && m2.metabolism() == 5 && m3.metabolism() == 6);

        Microbe eater = new Microbe("Eater", "E.coli", 40, 1.0);
        boolean ate = eater.eat(15);
        check("eat increases energy normally", ate && eater.getEnergy() == 55);

        Microbe parent = new Microbe("Bob", "E.coli", 90, 1.5);
        Microbe daughter = parent.divide();
        check("divide halves energy and creates next generation",
                daughter != null && parent.getEnergy() == 45 && daughter.getEnergy() == 45
                        && daughter.getName().equals("Bob-g2") && daughter.getGeneration() == 2
                        && daughter.getSpecies().equals("E.coli") && daughter.getSize() == 1.5);

        PetriDish compDish = new PetriDish("Comp", 5);
        Microbe a = new Microbe("A", "S", 50, 1.0);
        Microbe dead = new Microbe("D", "S", 0, 1.0);
        dead.live();
        Microbe b = new Microbe("B", "S", 60, 1.0);
        compDish.add(a);
        compDish.add(dead);
        compDish.add(b);
        int removed = compDish.removeDead();
        check("removeDead keeps order and clears trailing slots",
                removed == 1 && compDish.getCount() == 2
                        && compDish.get(0) == a && compDish.get(1) == b && compDish.get(2) == null);

        // Boundary cases (6)
        Microbe zero = new Microbe("Zero", "E.coli", 0, 1.0);
        boolean aliveAtStart = zero.isAlive();
        zero.live();
        check("energy 0 stays alive until first live()",
                aliveAtStart && zero.getEnergy() == 0 && !zero.isAlive());

        Microbe huge = new Microbe("Huge", "E.coli", 50, 1.0);
        check("eat Integer.MAX_VALUE caps energy at 100 without overflow",
                huge.eat(Integer.MAX_VALUE) && huge.getEnergy() == 100);

        Microbe odd = new Microbe("Odd", "E.coli", 81, 1.0);
        Microbe oddDaughter = odd.divide();
        check("divide with energy 81 gives both 40",
                oddDaughter != null && odd.getEnergy() == 40 && oddDaughter.getEnergy() == 40);

        Microbe border79 = new Microbe("B79", "S", 79, 1.0);
        PetriDish tieDish = new PetriDish("Tie", 4);
        Microbe t1 = new Microbe("T1", "S", 60, 1.0);
        Microbe t2 = new Microbe("T2", "S", 60, 1.0);
        tieDish.add(t1);
        tieDish.add(t2);
        check("divide at 79 fails and strongest returns first on tie",
                !border79.canDivide() && border79.divide() == null && tieDish.strongest() == t1);

        PetriDish fullDish = new PetriDish("Full", 1);
        Microbe fp = new Microbe("FP", "S", 90, 1.0);
        fullDish.add(fp);
        int lostBorn = fullDish.tick();
        check("full dish loses daughter while parent still halves energy",
                lostBorn == 0 && fp.getEnergy() == 43 && fullDish.getCount() == 1);

        PetriDish beforeDish = new PetriDish("Before", 4);
        Microbe bp = new Microbe("BP", "S", 90, 1.0);
        beforeDish.add(bp);
        int bornOnce = beforeDish.tick();
        check("tick skips newborn daughter on its birth tick",
                bornOnce == 1 && beforeDish.get(1).getEnergy() == 43);

        // Invalid cases (5)
        Microbe bad1 = new Microbe("   ", null, 500, Double.NaN);
        Microbe bad2 = new Microbe("", "E.coli", -5, 10.5);
        check("invalid constructor args fall back to defaults",
                bad1.getName().equals("microbe") && bad1.getSpecies().equals("unknown")
                        && bad1.getEnergy() == 50 && bad1.getSize() == 1.0
                        && bad2.getName().equals("microbe") && bad2.getEnergy() == 50
                        && bad2.getSize() == 1.0);

        Microbe rn = new Microbe("Valid", "S", 50, 1.0);
        check("setName rejects null and blank",
                !rn.setName(null) && !rn.setName("   ") && rn.getName().equals("Valid"));

        Microbe rs = new Microbe("Valid", "S", 50, 2.0);
        check("setSize rejects NaN and out-of-range values",
                !rs.setSize(Double.NaN) && !rs.setSize(0.4) && !rs.setSize(10.1)
                        && rs.getSize() == 2.0);

        Microbe invEat = new Microbe("IE", "S", 30, 1.0);
        boolean res0 = invEat.eat(0);
        boolean resNeg = invEat.eat(-10);
        boolean resDead = dead.eat(20);
        check("eat rejects zero, negative, and dead microbe",
                !res0 && !resNeg && !resDead && invEat.getEnergy() == 30 && dead.getEnergy() == 0);

        PetriDish badDish = new PetriDish("  ", 0);
        PetriDish bigDish = new PetriDish("Big", 101);
        check("dish rejects bad label, capacity, null add, bad get index",
                badDish.getLabel().equals("dish") && badDish.getCapacity() == 10
                        && bigDish.getCapacity() == 10 && badDish.averageEnergy() == 0.0
                        && !badDish.add(null) && badDish.get(-1) == null && badDish.get(0) == null);

        System.out.println("Passed: " + passed + ", Failed: " + failed);
    }
}
