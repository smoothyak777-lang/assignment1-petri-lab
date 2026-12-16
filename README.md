# Petri Lab: Grow Your First Colony

## 1. What the Program Does
This Java program simulates a small microbial colony in a Petri dish using two classes: `Microbe` and `PetriDish`. Each microbe stores validated attributes (`name`, `species`, `energy`, `size`, `generation`, `alive`), spends energy based on its size, eats food without integer overflow, divides at energy 80 or above, and dies when energy reaches 0. `PetriDish` keeps microbes in a fixed-size array, moves time forward one tick at a time (running `live()` before `divide()`), and removes dead microbes with `removeDead()` while keeping their order. `Main` shows invalid input handling, division, starvation death, and final stats, while `PetriTests` checks 16 normal, boundary, and invalid cases.
 
## 2. How to Compile and Run
Requires Java 17 or newer.

~~~bash
javac -d out src/*.java
java -cp out Main
java -cp out PetriTests
~~~

## 3. Screenshots
### Main Output
![Main Output](docs/screenshots/main.png)

### PetriTests Output
![PetriTests Output](docs/screenshots/tests.png)

## 4. Reflection Questions
- **Why is there no setter for `species`, `energy`, and `generation`?**
  `species` is `final`, so a microbe cannot change species after creation. `energy` must only change through `eat()`, `live()`, and `divide()` so it stays in the `0-100` range and follows the simulation rules. `generation` must only increase in `divide()` so lineage tracking stays accurate.
- **Why does `tick()` save `before`, even though a daughter (`energy <= 50`) could not divide in its first tick anyway?**
  Because `count` increases when daughters are added during step 3. Saving `before` guarantees that both `live()` and `divide()` only run on the microbes that existed at the start of the tick, so newborns never act in the same tick they appear, even if the division threshold changes later.
- **One bug I met and how I fixed it:**
  In `eat(int food)`, checking `energy + food > 100` overflows when `food` is `Integer.MAX_VALUE` and turns negative. I fixed it by checking `food > 100 - energy` so large food values safely cap `energy` at `100`.

## 5. AI Use
Used Gemini to double-check edge cases (`eat()` integer overflow, `Double.NaN` range check, `removeDead()` compaction, `tick()` order), help write `Microbe.java`, `PetriDish.java`, `Main.java`, `PetriTests.java`, the PlantUML class diagram markup, and this `README.md`. IDE AI code completion was disabled.
