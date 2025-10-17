package math;

public class PseudoRandomNumberGenerator {

    /**
     * Produziert eine Pseudozufallszahl mithilfe des reellen Teils einer Zahl
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param min Untergrenze (inklusiv)
     * @param max Obergrenze (exklusiv)
     * @return
     */
    public static int getRandomNumber(int seed, int index, int min, int max) {
        return (int) Math.floor((index * Math.sqrt(seed) % 1)*(max - min + 1)) + min;
    }
}
